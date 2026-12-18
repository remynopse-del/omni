package com.omni.assistant.speech

/**
 * AudioRecord.read() returns positive byte counts for data, zero when no data
 * is available yet, and negative error codes on failure.
 */
internal enum class AudioReadDisposition {
    DATA,
    RETRY,
    ERROR,
}

internal fun audioReadDisposition(bytesRead: Int): AudioReadDisposition = when {
    bytesRead > 0 -> AudioReadDisposition.DATA
    bytesRead == 0 -> AudioReadDisposition.RETRY
    else -> AudioReadDisposition.ERROR
}
