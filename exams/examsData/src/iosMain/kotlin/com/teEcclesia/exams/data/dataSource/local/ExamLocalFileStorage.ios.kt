package com.teEcclesia.exams.data.dataSource.local

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.writeToFile
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class IosExamLocalFileStorage : ExamLocalFileStorage {

    override suspend fun saveFile(
        examId: Long,
        attemptId: String,
        questionId: Long,
        fileName: String,
        bytes: ByteArray
    ): String = withContext(Dispatchers.IO) {
        val fileManager = NSFileManager.defaultManager
        val docsDir = NSSearchPathForDirectoriesInDomains(
            NSDocumentDirectory,
            NSUserDomainMask,
            true
        ).firstOrNull() as? String ?: ""
        val dirPath = "$docsDir/$STAGED_DIR/$examId/$attemptId"
        fileManager.createDirectoryAtPath(
            path = dirPath,
            withIntermediateDirectories = true,
            attributes = null,
            error = null
        )
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val fullPath = "$dirPath/${questionId}_$safeName"
        val nsData = bytes.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
        }
        nsData.writeToFile(fullPath, atomically = true)
        fullPath
    }

    override suspend fun readFile(path: String): ByteArray = withContext(Dispatchers.IO) {
        val data = NSData.dataWithContentsOfFile(path) ?: return@withContext ByteArray(0)
        val length = data.length.toInt()
        if (length == 0) return@withContext ByteArray(0)
        val result = ByteArray(length)
        result.usePinned { pinned ->
            memcpy(pinned.addressOf(0), data.bytes, data.length)
        }
        result
    }

    override suspend fun deleteFile(path: String) = withContext(Dispatchers.IO) {
        val fileManager = NSFileManager.defaultManager
        if (fileManager.fileExistsAtPath(path)) {
            fileManager.removeItemAtPath(path, error = null)
        }
    }

    private companion object {
        const val STAGED_DIR = "exam_staged_media"
    }
}
