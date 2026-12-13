package com.teEcclesia.designsystem.utils

expect class OfflineMediaStorage {
    suspend fun saveFile(attachmentId: Long, fileName: String, bytes: ByteArray): String
    suspend fun readFile(localPath: String): ByteArray?
    suspend fun exists(localPath: String): Boolean
    suspend fun deleteFile(localPath: String): Boolean
    suspend fun getTotalSizeBytes(): Long
    suspend fun clearAll()
}
