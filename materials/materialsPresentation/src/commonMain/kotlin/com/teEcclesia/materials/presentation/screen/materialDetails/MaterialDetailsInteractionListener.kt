package com.teEcclesia.materials.presentation.screen.materialDetails

import com.teEcclesia.materials.domain.model.MaterialAttachment

interface MaterialDetailsInteractionListener {
    fun onClickBack()
    fun onRetry()
    fun onToggleStudied()
    fun onToggleBookmark()
    fun onRequestStartLinkedExam()
    fun onConfirmStartLinkedExam()
    fun onDismissStartExamDialog()
    fun onClickViewLinkedExamResult()
    fun onOpenAttachment(attachment: MaterialAttachment)
    fun onSaveAttachment(attachment: MaterialAttachment)
    fun onClickExternalLink(attachment: MaterialAttachment)
    fun onCopyLink(attachment: MaterialAttachment)
    fun onDismissPdfViewer()
    fun onRetryPdfViewer()
    fun onDismissImageViewer()
    fun onDismissVideoViewer()
    fun onRetryVideoViewer()
}
