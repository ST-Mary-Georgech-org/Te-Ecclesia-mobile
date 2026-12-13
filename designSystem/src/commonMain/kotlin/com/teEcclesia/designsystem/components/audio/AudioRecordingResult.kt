package com.teEcclesia.designsystem.components.audio

data class AudioRecordingResult(
    val bytes: ByteArray,
    val fileName: String,
    val mimeType: String,
    val durationSeconds: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AudioRecordingResult) return false
        return bytes.contentEquals(other.bytes) &&
            fileName == other.fileName &&
            mimeType == other.mimeType &&
            durationSeconds == other.durationSeconds
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + fileName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + durationSeconds
        return result
    }
}
