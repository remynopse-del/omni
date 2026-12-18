package com.omni.assistant.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class AudioReadPolicyTest {
    @Test
    fun positiveReadIsData() {
        assertEquals(AudioReadDisposition.DATA, audioReadDisposition(1))
        assertEquals(AudioReadDisposition.DATA, audioReadDisposition(4096))
    }

    @Test
    fun zeroReadRequestsShortRetry() {
        assertEquals(AudioReadDisposition.RETRY, audioReadDisposition(0))
    }

    @Test
    fun negativePlatformErrorStopsOrTriggersFallback() {
        assertEquals(AudioReadDisposition.ERROR, audioReadDisposition(-1))
        assertEquals(AudioReadDisposition.ERROR, audioReadDisposition(-3))
        assertEquals(AudioReadDisposition.ERROR, audioReadDisposition(-6))
    }
}
