package com.teEcclesia.designsystem.utils

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

actual class OfflineMediaStorage(
    private val context: Context
) {
    actual suspend fun saveFile(
        attachmentId: Long,
        fileName: String,
        bytes: ByteArray
    ): String = withContext(Dispatchers.IO) {
        val dir = offlineDir()
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val safeName = fileName.replace(SAFE_NAME_REGEX, "_")
        val target = File(dir, "${attachmentId}_$safeName")
        target.writeBytes(bytes)
        target.absolutePath
    }

    actual suspend fun readFile(localPath: String): ByteArray? = withContext(Dispatchers.IO) {
        val file = File(localPath)
        if (!file.exists() || !file.isFile) {
            null
        } else {
            file.readBytes()
        }
    }

    actual suspend fun exists(localPath: String): Boolean = withContext(Dispatchers.IO) {
        val file = File(localPath)
        file.exists() && file.isFile
    }

    actual suspend fun deleteFile(localPath: String): Boolean = withContext(Dispatchers.IO) {
        val file = File(localPath)
        if (file.exists()) {
            file.delete()
        } else {
            false
        }
    }

    actual suspend fun getTotalSizeBytes(): Long = withContext(Dispatchers.IO) {
        val dir = offlineDir()
        if (!dir.exists()) return@withContext 0L
        dir.walkTopDown()
            .filter { it.isFile }
            .sumOf { it.length() }
    }

    actual suspend fun clearAll() {
        withContext(Dispatchers.IO) {
            val dir = offlineDir()
            if (dir.exists()) {
                dir.deleteRecursively()
            }
        }
    }

    private fun offlineDir(): File = File(context.filesDir, OFFLINE_DIR)

    private companion object {
        const val OFFLINE_DIR = "offline_materials"
        val SAFE_NAME_REGEX = Regex("[^A-Za-z0-9._-]")
    }
}
