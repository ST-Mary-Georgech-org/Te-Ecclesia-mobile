package com.teEcclesia.exams.data.dataSource.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class AndroidExamLocalFileStorage(
    private val context: Context
) : ExamLocalFileStorage {

    override suspend fun saveFile(
        examId: Long,
        attemptId: String,
        questionId: Long,
        fileName: String,
        bytes: ByteArray
    ): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "$STAGED_DIR/$examId/$attemptId")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val target = File(dir, "${questionId}_$safeName")
        target.writeBytes(bytes)
        target.absolutePath
    }

    override suspend fun readFile(path: String): ByteArray = withContext(Dispatchers.IO) {
        File(path).readBytes()
    }

    override suspend fun deleteFile(path: String) = withContext(Dispatchers.IO) {
        val file = File(path)
        if (file.exists()) {
            file.delete()
        }
    }

    private companion object {
        const val STAGED_DIR = "exam_staged_media"
    }
}
