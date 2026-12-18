package com.omni.assistant.receiver

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.omni.assistant.OmniApplication
import com.omni.assistant.R
import com.omni.assistant.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // Android 14+ forbids starting a microphone foreground service from
        // BOOT_COMPLETED. Ask the user to open Omni instead; MainActivity starts
        // the listener only after the user brings the app to the foreground.
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val repo = (context.applicationContext as OmniApplication).settingsRepository
                val shouldResume = repo.wakeWordEnabled.first() &&
                    repo.authToken.first().isNotBlank() &&
                    repo.onboardingComplete.first() &&
                    repo.subscriptionStatus.first() == "active" &&
                    repo.subscriptionPlan.first() != "free"
                if (!shouldResume) return@launch

                if (
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return@launch
                }

                val openApp = PendingIntent.getActivity(
                    context,
                    NOTIFICATION_ID,
                    Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                val notification = NotificationCompat.Builder(
                    context,
                    OmniApplication.CHANNEL_LISTENING,
                )
                    .setContentTitle("Omni can resume listening")
                    .setContentText("Open Omni to restart wake-word listening after reboot.")
                    .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                    .setContentIntent(openApp)
                    .setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_LOW)
                    .build()

                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            } catch (error: Exception) {
                Log.w(TAG, "Unable to post wake-word resume notification: ${error.message}")
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "OmniBootReceiver"
        private const val NOTIFICATION_ID = 1002
    }
}
