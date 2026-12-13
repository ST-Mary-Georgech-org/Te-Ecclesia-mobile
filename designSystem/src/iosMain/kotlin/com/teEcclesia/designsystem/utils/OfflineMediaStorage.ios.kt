package com.teEcclesia.designsystem.utils

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.writeToFile
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual class OfflineMediaStorage {

    actual suspend fun saveFile(
        attachmentId: Long,
        fileName: String,
        bytes: ByteArray
    ): String = withContext(Dispatchers.IO) {
        val fileManager = NSFileManager.defaultManager
        val dirPath = offlineDirPath()
        fileManager.createDirectoryAtPath(
            path = dirPath,
            withIntermediateDirectories = true,
            attributes = null,
            error = null
        )
        val safeName = fileName.replace(SAFE_NAME_REGEX, "_")
        val fullPath = "$dirPath/${attachmentId}_$safeName"
        val nsData = if (bytes.isEmpty()) {
            NSData()
        } else {
            bytes.usePinned { pinned ->
                NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
            }
        }
        nsData.writeToFile(fullPath, atomically = true)
        fullPath
    }

    actual suspend fun readFile(localPath: String): ByteArray? = withContext(Dispatchers.IO) {
        val fileManager = NSFileManager.defaultManager
        if (!fileManager.fileExistsAtPath(localPath)) return@withContext null
        val data = NSData.dataWithContentsOfFile(localPath) ?: return@withContext null
        val length = data.length.toInt()
        if (length == 0) return@withContext ByteArray(0)
        val result = ByteArray(length)
        result.usePinned { pinned ->
            memcpy(pinned.addressOf(0), data.bytes, data.length)
        }
        result
    }

    actual suspend fun exists(localPath: String): Boolean = withContext(Dispatchers.IO) {
        NSFileManager.defaultManager.fileExistsAtPath(localPath)
    }

    actual suspend fun deleteFile(localPath: String): Boolean = withContext(Dispatchers.IO) {
        val fileManager = NSFileManager.defaultManager
        if (fileManager.fileExistsAtPath(localPath)) {
            fileManager.removeItemAtPath(localPath, error = null)
        } else {
            false
        }
    }

    actual suspend fun getTotalSizeBytes(): Long = withContext(Dispatchers.IO) {
        val fileManager = NSFileManager.defaultManager
        val dirPath = offlineDirPath()
        if (!fileManager.fileExistsAtPath(dirPath)) return@withContext 0L
        val subpaths = fileManager.subpathsAtPath(dirPath) ?: return@withContext 0L
        var totalSize = 0L
        for (entry in subpaths) {
            val relativePath = entry as? String ?: continue
            val fullPath = "$dirPath/$relativePath"
            val attrs = fileManager.attributesOfItemAtPath(fullPath, error = null) ?: continue
            val sizeNumber = attrs[NSFileSize] as? NSNumber ?: continue
            totalSize += sizeNumber.longLongValue
        }
        totalSize
    }

    actual suspend fun clearAll() {
        withContext(Dispatchers.IO) {
            val fileManager = NSFileManager.defaultManager
            val dirPath = offlineDirPath()
            if (fileManager.fileExistsAtPath(dirPath)) {
                fileManager.removeItemAtPath(dirPath, error = null)
            }
        }
    }

    private fun offlineDirPath(): String {
        val appSupportDir = NSSearchPathForDirectoriesInDomains(
            NSApplicationSupportDirectory,
            NSUserDomainMask,
            true
        ).firstOrNull() as? String ?: ""
        return "$appSupportDir/$OFFLINE_DIR"
    }

    private companion object {
        const val OFFLINE_DIR = "offline_materials"
        val SAFE_NAME_REGEX = Regex("[^A-Za-z0-9._-]")
    }
}
