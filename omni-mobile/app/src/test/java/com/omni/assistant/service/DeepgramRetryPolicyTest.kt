package com.omni.assistant.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepgramRetryPolicyTest {
    @Test
    fun usesExponentialBackoffAndStopsAfterMaximumAttempts() {
        assertEquals(1_000L, DeepgramRetryPolicy.delayMillis(0))
        assertEquals(2_000L, DeepgramRetryPolicy.delayMillis(1))
        assertEquals(4_000L, DeepgramRetryPolicy.delayMillis(2))
        assertEquals(8_000L, DeepgramRetryPolicy.delayMillis(3))
        assertEquals(16_000L, DeepgramRetryPolicy.delayMillis(4))
        assertNull(DeepgramRetryPolicy.delayMillis(5))
        assertNull(DeepgramRetryPolicy.delayMillis(-1))
    }

    @Test
    fun identifiesFatalMicrophoneFailures() {
        assertTrue(DeepgramRetryPolicy.isFatalMicrophoneError("Microphone permission not granted"))
        assertTrue(DeepgramRetryPolicy.isFatalMicrophoneError("No microphone source could enter recording state"))
        assertTrue(DeepgramRetryPolicy.isFatalMicrophoneError("Microphone stream is silent"))
        assertTrue(DeepgramRetryPolicy.isFatalMicrophoneError("Invalid microphone buffer size"))
        assertFalse(DeepgramRetryPolicy.isFatalMicrophoneError("Speech connection failed"))
    }

    @Test
    fun identifiesAuthenticationFailures() {
        assertTrue(DeepgramRetryPolicy.isFatalSessionError("Speech session failed (HTTP 401)"))
        assertTrue(DeepgramRetryPolicy.isFatalSessionError("HTTP 403 forbidden"))
        assertTrue(DeepgramRetryPolicy.isFatalSessionError("Deepgram error event (code=401)"))
        assertFalse(DeepgramRetryPolicy.isFatalSessionError("HTTP 503"))
    }
}
