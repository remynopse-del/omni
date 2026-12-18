package com.omni.assistant.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.os.PowerManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.core.app.NotificationCompat
import com.omni.assistant.OmniApplication
import com.omni.assistant.agent.AgentController
import com.omni.assistant.data.AgentStatus
import com.omni.assistant.speech.AudioRecorder
import com.omni.assistant.speech.DeepgramClient
import com.omni.assistant.speech.DeepgramSessionClient
import com.omni.assistant.speech.ListenMode
import com.omni.assistant.speech.WhisperClient
import com.omni.assistant.ui.MainActivity
import com.omni.assistant.util.SpeechCorrector
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.net.URLEncoder

class OmniListenerService : Service() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var speechRecognizer: SpeechRecognizer? = null
    private var deepgramClient: DeepgramClient? = null
    private var commandRecorder: AudioRecorder? = null
    private var isListeningForWakeWord = false
    private var isListeningForCommand = false
    private var startedFromWakeWord = false
    private var useDeepgramForAll = false
    private var wakeWordEnabled = true
    private var speechProvider = "deepgram"
    private var deepgramRequestId = 0
    private var pendingDeepgramMode: ListenMode? = null
    private var pendingDeepgramConfig: String? = null
    private var deepgramRetryAttempt = 0
    private var activeDeepgramMode: ListenMode? = null
    private var activeDeepgramConfig: String? = null
    private var activeCommandId = 0
    private var returnToWakeJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private lateinit var agentController: AgentController

    // Cached settings
    private var cachedSpeechLanguage = ""
    private var cachedWakeWord = "hey omni"

    override fun onCreate() {
        super.onCreate()
        agentController = AgentController.getInstance(application as OmniApplication)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // A sticky/system restart has no user-initiated start action. Do not
        // attempt to recreate a microphone FGS from the background on Android 12+.
        if (intent == null) {
            Log.w(TAG, "Ignoring system restart without an explicit listening action")
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val action = intent.action
        if (action == ACTION_STOP) {
            shutdown()
            return START_NOT_STICKY
        }
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "Microphone permission missing; refusing to start listening service")
            stopSelf(startId)
            return START_NOT_STICKY
        }
        try {
            startForeground(NOTIF_ID, buildNotification("Omni is listening..."))
            if (wakeLock?.isHeld != true) {
                val pm = getSystemService(POWER_SERVICE) as PowerManager
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "omni:listener").apply {
                    acquire()
                }
            }
        } catch (error: Exception) {
            Log.e(TAG, "Unable to start microphone foreground service (${error.javaClass.simpleName})")
            stopSelf(startId)
            return START_NOT_STICKY
        }

        scope.launch {
            try {
                reloadSettings()
                when (action) {
                    ACTION_START_COMMAND_LISTENING -> {
                        Log.d(TAG, "Manual command listening requested")
                        cancelReturnToWake()
                        startedFromWakeWord = false
                        agentController.onWakeWordDetected()
                        startCommandListening()
                    }
                    ACTION_START_WAKE_WORD -> {
                        cancelReturnToWake()
                        startedFromWakeWord = true
                        startWakeWordListening()
                    }
                    ACTION_STOP_COMMAND -> {
                        cancelReturnToWake()
                        activeCommandId += 1
                        isListeningForCommand = false
                        commandRecorder?.stop()
                        commandRecorder = null
                        agentController.reset()
                        if (wakeWordEnabled && useDeepgramForAll) {
                            startWakeWordListening()
                        } else {
                            shutdown()
                        }
                    }
                    else -> startWakeWordListening()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Log.e(TAG, "Listener startup failed (${error.javaClass.simpleName})")
                shutdown()
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        invalidatePendingDeepgramRequest()
        cancelReturnToWake()
        activeCommandId++
        isListeningForWakeWord = false
        isListeningForCommand = false
        commandRecorder?.let { recorder -> runCatching { recorder.stop() } }
        commandRecorder = null
        speechRecognizer?.destroy()
        speechRecognizer = null
        deepgramClient?.stop()
        deepgramClient = null
        activeDeepgramMode = null
        activeDeepgramConfig = null
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
        scope.cancel()
        super.onDestroy()
    }

    // ─── Settings ────────────────────────────────────────────────────────────

    private suspend fun reloadSettings() {
        val repo = (application as OmniApplication).settingsRepository
        cachedSpeechLanguage = repo.speechLanguage.first()
        cachedWakeWord = repo.wakeWord.first().lowercase()
        wakeWordEnabled = repo.wakeWordEnabled.first()
        speechProvider = repo.speechProvider.first().lowercase()
        useDeepgramForAll = repo.authToken.first().isNotBlank() && speechProvider == "deepgram"
        Log.d(
            TAG,
            "Settings: backendSpeech=$useDeepgramForAll, provider=$speechProvider, wakeEnabled=$wakeWordEnabled, lang=$cachedSpeechLanguage, wake=$cachedWakeWord"
        )
    }

    // ─── Listening Modes ─────────────────────────────────────────────────────

    private fun invalidatePendingDeepgramRequest() {
        deepgramRequestId++
        pendingDeepgramMode = null
        pendingDeepgramConfig = null
    }

    private fun scheduleDeepgramRetry(mode: ListenMode) {
        if (mode != ListenMode.WAKE_WORD || !isListeningForWakeWord) return
        val waitMs = DeepgramRetryPolicy.delayMillis(deepgramRetryAttempt)
        if (waitMs == null) {
            isListeningForWakeWord = false
            updateNotification("Speech service unavailable. Check your connection and try again.")
            return
        }
        deepgramRetryAttempt++
        val generation = deepgramRequestId
        scope.launch {
            delay(waitMs)
            if (generation == deepgramRequestId && isListeningForWakeWord) {
                startOrSwitchDeepgram(mode)
            }
        }
    }

    private fun startWakeWordListening() {
        if (!wakeWordEnabled) {
            deepgramRetryAttempt = 0
            invalidatePendingDeepgramRequest()
            Log.d(TAG, "Wake word disabled in settings")
            updateNotification("Wake word disabled")
            isListeningForWakeWord = false
            isListeningForCommand = false
            speechRecognizer?.destroy()
            speechRecognizer = null
            deepgramClient?.stop()
            deepgramClient = null
            activeDeepgramMode = null
            activeDeepgramConfig = null
            return
        }
        if (!useDeepgramForAll) {
            deepgramRetryAttempt = 0
            invalidatePendingDeepgramRequest()
            Log.d(TAG, "Skipping wake word until Deepgram speech is available. Use Start Listening button instead.")
            updateNotification("Deepgram required for wake word")
            isListeningForWakeWord = false
            isListeningForCommand = false
            speechRecognizer?.destroy()
            speechRecognizer = null
            deepgramClient?.stop()
            deepgramClient = null
            activeDeepgramMode = null
            activeDeepgramConfig = null
            return
        }
        if (
            (pendingDeepgramMode == ListenMode.WAKE_WORD &&
                pendingDeepgramConfig == deepgramConfig(ListenMode.WAKE_WORD)) ||
            (isListeningForWakeWord &&
                activeDeepgramMode == ListenMode.WAKE_WORD &&
                activeDeepgramConfig == deepgramConfig(ListenMode.WAKE_WORD) &&
                deepgramClient?.isConnected == true)
        ) {
            Log.d(TAG, "Wake-word listener already active or provisioning")
            return
        }
        if (!isListeningForWakeWord) deepgramRetryAttempt = 0
        isListeningForWakeWord = true
        isListeningForCommand = false
        updateNotification("Listening for \"$cachedWakeWord\"...")
        commandRecorder?.stop()
        commandRecorder = null
        speechRecognizer?.destroy()
        speechRecognizer = null
        startOrSwitchDeepgram(ListenMode.WAKE_WORD)
    }

    private fun startCommandListening() {
        cancelReturnToWake()
        invalidatePendingDeepgramRequest()
        isListeningForWakeWord = false
        isListeningForCommand = true
        updateNotification("Listening... speak your command")
        Log.d(TAG, "Starting command listening")

        // Stop wake word listener — mic can't be shared
        deepgramClient?.stop()
        deepgramClient = null
        activeDeepgramMode = null
        activeDeepgramConfig = null
        speechRecognizer?.destroy()
        speechRecognizer = null

        // Record audio locally, then send to Whisper for transcription
        commandRecorder = AudioRecorder(
            onAudioLevel = { level ->
                scope.launch {
                    if (isListeningForCommand) {
                        agentController.onSpeechLevelChanged(level)
                    }
                }
            },
            onNoSpeechTimeout = {
                if (isListeningForCommand) {
                    Log.d(TAG, "Command recorder timed out before speech")
                    handleNoCommand()
                }
            },
            onSilenceTimeout = { audio ->
                if (isListeningForCommand) {
                    isListeningForCommand = false
                    updateNotification("Transcribing...")
                    agentController.onTranscriptionUpdated("Transcribing...")
                    scope.launch {
                        Log.d(TAG, "Sending ${audio.size / 1024}KB command audio to Whisper")
                        val result = withTimeoutOrNull(COMMAND_TRANSCRIBE_TIMEOUT_MS) {
                            WhisperClient(application as OmniApplication)
                                .transcribe(audio, cachedSpeechLanguage)
                        }
                        if (result != null && result.text.isNotBlank()) {
                            Log.d(TAG, "Whisper transcription received (${result.text.length} chars, lang=${result.language})")
                            val text = result.text.lowercase()
                            handleCommandResult(text, listOf(text))
                        } else {
                            Log.d(TAG, "Whisper returned empty or timed out, no command")
                            handleNoCommand()
                        }
                    }
                }
            },
        )
        scope.launch {
            delay(MIC_RELEASE_DELAY_MS)
            if (!isListeningForCommand) return@launch
            val started = commandRecorder?.start(this@OmniListenerService) == true
            if (!started) {
                Log.w(TAG, "Command recorder failed to start, falling back to built-in recognizer")
                commandRecorder = null
                startBuiltinRecognizer(wakeWordMode = false)
            }
        }
    }

    private fun shutdown() {
        cancelReturnToWake()
        invalidatePendingDeepgramRequest()
        isListeningForWakeWord = false
        isListeningForCommand = false
        speechRecognizer?.destroy()
        speechRecognizer = null
        deepgramClient?.stop()
        deepgramClient = null
        commandRecorder?.stop()
        commandRecorder = null
        activeDeepgramMode = null
        activeDeepgramConfig = null
        hideOverlay()
        stopSelf()
    }

    // ─── Deepgram ────────────────────────────────────────────────────────────

    private fun startOrSwitchDeepgram(mode: ListenMode) {
        val existing = deepgramClient
        val config = deepgramConfig(mode)
        if (
            mode == activeDeepgramMode &&
            config == activeDeepgramConfig &&
            existing != null &&
            existing.isConnected
        ) {
            Log.d(TAG, "Keeping active Deepgram connection for $mode")
            existing.switchMode(mode)
            return
        }
        if (pendingDeepgramMode == mode && pendingDeepgramConfig == config) {
            Log.d(TAG, "Deepgram session request already in flight for $mode")
            return
        }

        Log.d(TAG, "Creating fresh backend-provisioned Deepgram connection for $mode")
        deepgramClient?.stop()
        deepgramClient = null
        activeDeepgramMode = null
        activeDeepgramConfig = null
        val requestId = ++deepgramRequestId
        pendingDeepgramMode = mode
        pendingDeepgramConfig = config

        scope.launch {
            val session = runCatching {
                val model = if (mode == ListenMode.WAKE_WORD) DEEPGRAM_WAKE_MODEL else DEEPGRAM_COMMAND_MODEL
                val keyterms = if (mode == ListenMode.COMMAND) collectKeyterms() else emptyList()
                DeepgramSessionClient(application as OmniApplication)
                    .create(cachedSpeechLanguage, model, keyterms)
            }.getOrElse { error ->
                if (requestId != deepgramRequestId) return@launch
                pendingDeepgramMode = null
                pendingDeepgramConfig = null
                Log.e(TAG, "Deepgram session setup failed (${error.javaClass.simpleName})")
                if (mode == ListenMode.COMMAND && isListeningForCommand) {
                    Log.d(TAG, "Falling back to built-in recognizer for command")
                    updateNotification("Listening... speak your command")
                    startBuiltinRecognizer(wakeWordMode = false)
                } else if (mode == ListenMode.WAKE_WORD && isListeningForWakeWord) {
                    val message = error.message.orEmpty()
                    if (DeepgramRetryPolicy.isFatalSessionError(message)) {
                        isListeningForWakeWord = false
                        updateNotification("Speech provider authentication failed. Check provider configuration.")
                    } else {
                        invalidatePendingDeepgramRequest()
                        scheduleDeepgramRetry(mode)
                    }
                } else {
                    updateNotification("Speech service unavailable")
                }
                return@launch
            }
            if (requestId != deepgramRequestId) return@launch
            pendingDeepgramMode = null
            pendingDeepgramConfig = null
            activeDeepgramMode = mode
            activeDeepgramConfig = config

            val client = DeepgramClient(
                websocketUrl = prepareDeepgramUrl(session.url, mode),
                accessToken = session.accessToken,
                language = cachedSpeechLanguage,
                wakeWord = cachedWakeWord,
                onWakeWordDetected = {
                    scope.launch {
                        if (requestId == deepgramRequestId &&
                            mode == ListenMode.WAKE_WORD &&
                            isListeningForWakeWord
                        ) {
                            onWakeWordDetected()
                        }
                    }
                },
                onStopWordDetected = {
                    scope.launch {
                        if (requestId != deepgramRequestId ||
                            mode != ListenMode.COMMAND ||
                            !isListeningForCommand
                        ) return@launch
                        Log.d(TAG, "Stop word detected — resetting agent")
                        cancelReturnToWake()
                        activeCommandId += 1
                        isListeningForCommand = false
                        agentController.reset()
                        startWakeWordListening()
                    }
                },
                onPartialResult = { partial ->
                    scope.launch {
                        if (requestId != deepgramRequestId) return@launch
                        if (mode == ListenMode.COMMAND && isListeningForCommand) {
                            agentController.onTranscriptionUpdated(partial)
                            updateNotification("Listening...")
                        }
                    }
                },
                onFinalResult = { final ->
                    Log.d(TAG, "Deepgram final received (${final.length} chars)")
                    scope.launch {
                        if (requestId != deepgramRequestId) return@launch
                        if (mode == ListenMode.COMMAND && isListeningForCommand) {
                            agentController.onTranscriptionUpdated(final)
                        }
                    }
                },
                onCommandComplete = { deepgramText ->
                    scope.launch {
                        if (requestId != deepgramRequestId) return@launch
                        if (mode == ListenMode.COMMAND && isListeningForCommand) {
                            // Grab buffered audio and send to Whisper for better accuracy
                            val audio = deepgramClient?.getCommandAudio()
                            if (audio != null && audio.size > 6400) { // >0.2s of audio
                                Log.d(TAG, "Sending ${audio.size / 1024}KB to Whisper for refinement")
                                agentController.onTranscriptionUpdated("$deepgramText (refining...)")
                                val whisperResult = WhisperClient(application as OmniApplication)
                                    .transcribe(audio, cachedSpeechLanguage)
                                if (requestId != deepgramRequestId || !isListeningForCommand) return@launch
                                if (whisperResult != null && whisperResult.text.isNotBlank()) {
                                    Log.d(TAG, "Whisper refinement received (${whisperResult.text.length} chars)")
                                    val text = whisperResult.text.lowercase()
                                    handleCommandResult(text, listOf(text, deepgramText.lowercase()))
                                } else {
                                    Log.d(TAG, "Whisper failed, falling back to Deepgram")
                                    handleCommandResult(deepgramText.lowercase(), listOf(deepgramText.lowercase()))
                                }
                            } else {
                                handleCommandResult(deepgramText.lowercase(), listOf(deepgramText.lowercase()))
                            }
                        }
                    }
                },
                onNoCommand = {
                    scope.launch {
                        if (requestId == deepgramRequestId &&
                            mode == ListenMode.COMMAND &&
                            isListeningForCommand
                        ) handleNoCommand()
                    }
                },
                onAudioLevel = { level ->
                    scope.launch {
                        if (requestId != deepgramRequestId) return@launch
                        if (mode == ListenMode.COMMAND && isListeningForCommand) {
                            agentController.onSpeechLevelChanged(level)
                        }
                    }
                },
                onError = { error ->
                    scope.launch {
                        if (requestId != deepgramRequestId) return@launch
                        // Invalidate this client immediately so duplicate/late error
                        // callbacks cannot schedule multiple retries or stop a new client.
                        invalidatePendingDeepgramRequest()
                        Log.e(TAG, "Deepgram audio stream failed")
                        deepgramClient?.stop()
                        deepgramClient = null
                        activeDeepgramMode = null
                        activeDeepgramConfig = null
                        if (DeepgramRetryPolicy.isFatalMicrophoneError(error)) {
                            isListeningForCommand = false
                            isListeningForWakeWord = false
                            updateNotification("Microphone unavailable. Check permission and microphone settings.")
                            return@launch
                        }
                        if (isListeningForCommand) {
                            Log.d(TAG, "Falling back to built-in recognizer after Deepgram error")
                            startBuiltinRecognizer(wakeWordMode = false)
                            return@launch
                        }
                        if (DeepgramRetryPolicy.isFatalSessionError(error)) {
                            isListeningForWakeWord = false
                            updateNotification("Speech provider authentication failed. Check provider configuration.")
                            return@launch
                        }
                        scheduleDeepgramRetry(mode)
                    }
                },
            )
            client.setOnConnectedListener {
                scope.launch {
                    if (requestId == deepgramRequestId) deepgramRetryAttempt = 0
                }
            }
            deepgramClient = client
            client.start(this@OmniListenerService, mode)
        }
    }

    // ─── Built-in Speech Recognition (fallback) ─────────────────────────────

    private fun startBuiltinRecognizer(wakeWordMode: Boolean) {
        speechRecognizer?.destroy()
        speechRecognizer = createRecognizer(wakeWordMode)
        speechRecognizer?.setRecognitionListener(SpeechListener(wakeWordMode))
        speechRecognizer?.startListening(buildRecognizerIntent(wakeWordMode))
    }

    private fun createRecognizer(wakeWordMode: Boolean): SpeechRecognizer {
        if (!wakeWordMode && cachedSpeechLanguage.isBlank() &&
            android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
            Log.d(TAG, "Using on-device recognizer")
            return SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
        }
        Log.d(TAG, "Using default recognizer (lang=$cachedSpeechLanguage)")
        return SpeechRecognizer.createSpeechRecognizer(this)
    }

    private val appNames: ArrayList<String> by lazy {
        val pm = packageManager
        val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(launchIntent, PackageManager.MATCH_ALL)
        ArrayList(apps.map { it.activityInfo.loadLabel(pm).toString() })
    }

    private val speechCorrector: SpeechCorrector by lazy { SpeechCorrector(appNames) }

    private fun buildRecognizerIntent(wakeWordMode: Boolean): Intent {
        val silenceMs = if (wakeWordMode) 1500L else 10000L
        val partialSilenceMs = if (wakeWordMode) 1000L else 7000L
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, silenceMs)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, partialSilenceMs)
            val biasingStrings = if (wakeWordMode) {
                listOf(cachedWakeWord, "hey omni")
            } else {
                appNames
            }
            putStringArrayListExtra(RecognizerIntent.EXTRA_BIASING_STRINGS, ArrayList(biasingStrings))
            val recognizerLanguage = cachedSpeechLanguage.ifBlank { "en-US" }
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, recognizerLanguage)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, recognizerLanguage)
        }
    }

    private inner class SpeechListener(private val wakeWordMode: Boolean) : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            Log.d(TAG, "Recognizer ready (wakeWord=$wakeWordMode)")
        }

        override fun onBeginningOfSpeech() {
            Log.d(TAG, "Recognizer speech started (wakeWord=$wakeWordMode)")
        }

        override fun onRmsChanged(rmsdB: Float) {
            if (!wakeWordMode && isListeningForCommand) {
                val level = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                agentController.onSpeechLevelChanged(level)
            }
        }
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {
            Log.d(TAG, "Recognizer speech ended (wakeWord=$wakeWordMode)")
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onError(error: Int) {
            Log.w(TAG, "Recognition error=$error (wakeWord=$wakeWordMode)")
            scope.launch {
                delay(300)
                when {
                    isListeningForWakeWord -> startBuiltinRecognizer(wakeWordMode = true)
                    isListeningForCommand -> startBuiltinRecognizer(wakeWordMode = false)
                }
            }
        }

        override fun onResults(results: Bundle?) {
            val candidates = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) ?: return
            val text = candidates.firstOrNull()?.lowercase() ?: return
            Log.d(TAG, "Recognizer results received (wakeWord=$wakeWordMode, candidates=${candidates.size})")

            if (wakeWordMode) {
                handleWakeWordResult(text)
            } else {
                handleCommandResult(text, candidates.map { it.lowercase() })
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()?.lowercase() ?: return
            Log.d(TAG, "Recognizer partial received (wakeWord=$wakeWordMode, chars=${partial.length})")
            if (wakeWordMode) {
                if (isWakeWordMatch(partial)) speechRecognizer?.stopListening()
            } else {
                agentController.onTranscriptionUpdated(partial)
                            updateNotification("Listening...")
            }
        }
    }

    // ─── Result Handlers ─────────────────────────────────────────────────────

    private fun handleWakeWordResult(text: String) {
        scope.launch {
            if (isWakeWordMatch(text)) {
                Log.d(TAG, "Wake word detected from recognizer")
                onWakeWordDetected()
            } else {
                Log.d(TAG, "Wake word not matched")
                delay(100)
                startBuiltinRecognizer(wakeWordMode = true)
            }
        }
    }

    private fun isWakeWordMatch(text: String): Boolean {
        val normalizedText = text.lowercase().replace(Regex("[^a-z ]"), " ").replace(Regex("\\s+"), " ").trim()
        val normalizedWake = cachedWakeWord.lowercase().replace(Regex("[^a-z ]"), " ").replace(Regex("\\s+"), " ").trim()
        return normalizedText.contains(normalizedWake) ||
            normalizedText.contains("hey omni")
    }

    private fun handleCommandResult(text: String, candidates: List<String>) {
        val stopWords = listOf("stop omni", "stop, omni", "para omni", "pare omni")
        if (stopWords.any { text.contains(it) }) {
            cancelReturnToWake()
            activeCommandId += 1
            isListeningForCommand = false
            agentController.reset()
            startWakeWordListening()
            return
        }

        val corrected = speechCorrector.correct(text)
        val correctedCandidates = candidates.map { speechCorrector.correct(it) }
        Log.d(TAG, "Command transcription ready (chars=${corrected.length})")
        isListeningForCommand = false
        onCommandReceived(corrected, correctedCandidates)
    }

    private fun handleNoCommand() {
        Log.d(TAG, "No command captured, returning to wake word listening")
        activeCommandId += 1
        isListeningForCommand = false
        agentController.reset()
        updateNotification("No command heard")
        startWakeWordListening()
    }

    // ─── Callbacks ───────────────────────────────────────────────────────────

    private fun onWakeWordDetected() {
        if (!isListeningForWakeWord) return
        isListeningForWakeWord = false
        isListeningForCommand = true
        startedFromWakeWord = true
        updateNotification("Wake word detected!")
        agentController.onWakeWordDetected()

        if (!isAppInForeground()) {
            val overlayIntent = Intent(this, OmniOverlayService::class.java).apply {
                action = OmniOverlayService.ACTION_SHOW
            }
            startForegroundService(overlayIntent)
        }

        startCommandListening()
    }

    private fun isAppInForeground(): Boolean {
        val am = getSystemService(android.app.ActivityManager::class.java)
        return am.appTasks.any { it.taskInfo?.topActivity?.packageName == packageName }
    }

    private fun onCommandReceived(command: String, candidates: List<String> = listOf(command)) {
        updateNotification("Processing your command...")
        val commandId = ++activeCommandId
        cancelReturnToWake()
        agentController.onCommandReceived(command, candidates)

        // Start wake word listening immediately so "Stop Omni" works during execution
        startWakeWordListening()

        returnToWakeJob = scope.launch {
            var sawAgentRun = false
            withTimeoutOrNull(AGENT_RETURN_TO_WAKE_TIMEOUT_MS) {
                agentController.status.first { status ->
                    if (status is AgentStatus.Processing || status is AgentStatus.Executing) {
                        sawAgentRun = true
                    }
                    status is AgentStatus.Done ||
                        status is AgentStatus.Error ||
                        (sawAgentRun && status is AgentStatus.Idle)
                }
            }
            if (commandId == activeCommandId && !isListeningForCommand) {
                // Wait for TTS to finish so the mic doesn't pick up spoken output
                withTimeoutOrNull(TTS_FINISH_TIMEOUT_MS) {
                    agentController.ttsActive.first { !it }
                }
                delay(RETURN_TO_WAKE_COOLDOWN_MS)
                startWakeWordListening()
            }
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private fun hideOverlay() {
        try {
            startService(Intent(this, OmniOverlayService::class.java).apply {
                action = OmniOverlayService.ACTION_HIDE
            })
        } catch (_: Exception) {}
    }

    private fun buildNotification(text: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, OmniApplication.CHANNEL_LISTENING)
            .setContentTitle("Omni Assistant")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification(text: String) {
        getSystemService(android.app.NotificationManager::class.java)
            .notify(NOTIF_ID, buildNotification(text))
    }

    private fun cancelReturnToWake() {
        returnToWakeJob?.cancel()
        returnToWakeJob = null
    }

    private fun collectKeyterms(): List<String> {
        val terms = mutableListOf<String>()
        // App names — what the user is most likely to invoke by voice
        terms.addAll(appNames)
        // Visible screen text from accessibility — current context (page titles, buttons,
        // search results, contact names, app-specific terms like artist names in Spotify)
        OmniAccessibilityService.instance?.getScreenElements()?.forEach { el ->
            el.text?.takeIf { it.isNotBlank() }?.let { terms.add(it) }
            el.contentDescription?.takeIf { it.isNotBlank() }?.let { terms.add(it) }
        }
        return terms
            .map { it.trim() }
            .filter { it.length in 2..40 }
            .map { it.replace(Regex("\\s+"), " ") }
            .distinct()
            .take(100)
    }

    private fun prepareDeepgramUrl(url: String, mode: ListenMode): String {
        if (mode != ListenMode.WAKE_WORD) return url
        val base = if (url.contains("/v1/listen")) {
            "${url.substringBefore("/v1/listen")}/v2/listen"
        } else {
            url.substringBefore("?")
        }
        val params = listOf(
            "model" to DEEPGRAM_WAKE_MODEL,
            "encoding" to "linear16",
            "sample_rate" to "16000",
            "eot_timeout_ms" to "1000",
            "keyterm" to "Omni",
            "keyterm" to "Hey Omni",
            "keyterm" to "Stop Omni",
        ).joinToString("&") { (key, value) ->
            "$key=${URLEncoder.encode(value, "UTF-8")}"
        }
        return "$base?$params"
    }

    private fun deepgramConfig(mode: ListenMode): String {
        return listOf(
            mode.name,
            cachedSpeechLanguage,
            if (mode == ListenMode.WAKE_WORD) cachedWakeWord else "",
        ).joinToString("|")
    }

    companion object {
        private const val TAG = "OmniListener"
        private const val AGENT_RETURN_TO_WAKE_TIMEOUT_MS = 10 * 60 * 1000L
        private const val RETURN_TO_WAKE_COOLDOWN_MS = 1500L
        private const val TTS_FINISH_TIMEOUT_MS = 15_000L
        private const val COMMAND_TRANSCRIBE_TIMEOUT_MS = 35_000L
        private const val MIC_RELEASE_DELAY_MS = 180L
        private const val DEEPGRAM_WAKE_MODEL = "flux-general-en"
        private const val DEEPGRAM_COMMAND_MODEL = "nova-3"
        const val NOTIF_ID = 1001
        const val ACTION_START_COMMAND_LISTENING = "com.omni.START_COMMAND"
        const val ACTION_START_WAKE_WORD = "com.omni.START_WAKE_WORD"
        const val ACTION_STOP = "com.omni.STOP"
        const val ACTION_STOP_COMMAND = "com.omni.STOP_COMMAND"
        const val ACTION_WAKE_WORD_DETECTED = "com.omni.WAKE_WORD"
    }
}
