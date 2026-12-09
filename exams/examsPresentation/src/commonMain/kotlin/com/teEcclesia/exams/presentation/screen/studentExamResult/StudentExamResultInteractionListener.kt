package com.teEcclesia.exams.presentation.screen.studentExamResult

interface StudentExamResultInteractionListener {
    fun onClickBack()
    fun onRetry()
    fun onClickZoomImage(imageUrl: String)
    fun onDismissImageViewer()
    fun onClickOpenFile(url: String, mimeType: String?)
    fun onDismissPdfViewer()
    fun onRetryLoadPdf()
    fun onAudioPlaybackError(throwable: Throwable)
}
