package com.teEcclesia.exams.presentation.screen.studentExamResult

import com.teEcclesia.exams.domain.model.StudentExamResultDetail

data class StudentExamResultUiState(
    val examTitle: String = "",
    val detail: StudentExamResultDetail? = null,
    val zoomImageUrl: String? = null,
    val isPdfViewerVisible: Boolean = false,
    val pdfBytes: ByteArray? = null,
    val isLoadingPdf: Boolean = false,
    val isPdfError: Boolean = false,
    val currentPdfUrl: String? = null,
    val isLoading: Boolean = true,
    val isError: Boolean = false
)
