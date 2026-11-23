package com.teEcclesia.exams.presentation.screen.adminGradeSubmission

interface AdminGradeSubmissionInteractionListener {
    fun onClickBack()
    fun onReload()
    fun onToggleFilterNeedsReview(enabled: Boolean)
    fun onEnableOverride(answerId: Long)
    fun onEarnedPointsChange(answerId: Long, text: String)
    fun onQuickScore(answerId: Long, points: Double)
    fun onFeedbackChange(answerId: Long, text: String)
    fun onClickZoomImage(url: String)
    fun onDismissZoomImage()
    fun onClickOpenFile(url: String, mimeType: String?)
    fun onDismissPdfViewer()
    fun onRetryLoadPdf()
    fun onAudioPlaybackError(throwable: Throwable)
    fun onClickSaveGrading()
}
