package com.omni.assistant.service

internal object DeepgramRetryPolicy {
    const val MAX_ATTEMPTS = 5

    fun delayMillis(attempt: Int): Long? {
        if (attempt !in 0 until MAX_ATTEMPTS) return null
        return minOf(1_000L * (1 shl attempt), 30_000L)
    }

    fun isFatalMicrophoneError(message: String): Boolean {
        val value = message.lowercase()
        return listOf(
            "microphone permission not granted",
            "invalid microphone buffer size",
            "no microphone source",
            "microphone stream is silent",
            "microphone did not enter recording state",
            "failed to start microphone capture"
        ).any(value::contains)
    }

    fun isFatalSessionError(message: String): Boolean {
        val value = message.lowercase()
        return value.contains("401") || value.contains("403") ||
            listOf("unauthorized", "forbidden", "invalid token").any(value::contains)
    }
}
