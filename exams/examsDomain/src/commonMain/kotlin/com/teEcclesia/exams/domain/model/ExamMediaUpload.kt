package com.teEcclesia.exams.domain.model

data class ExamMediaUpload(
    val relativePath: String,
    val publicUrl: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long
)
