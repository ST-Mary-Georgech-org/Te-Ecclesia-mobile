package com.teEcclesia.exams.data.dataSource.local

interface ExamLocalFileStorage {
    suspend fun saveFile(
        examId: Long,
        attemptId: String,
        questionId: Long,
        fileName: String,
        bytes: ByteArray
    ): String

    suspend fun readFile(path: String): ByteArray
    suspend fun deleteFile(path: String)
}
