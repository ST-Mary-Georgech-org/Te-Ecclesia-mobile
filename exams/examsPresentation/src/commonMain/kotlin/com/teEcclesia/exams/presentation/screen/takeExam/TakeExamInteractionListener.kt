package com.teEcclesia.exams.presentation.screen.takeExam

import com.teEcclesia.exams.domain.model.TakeExamQuestion
import com.teEcclesia.exams.presentation.audio.AudioRecordingData

interface TakeExamInteractionListener {
    fun onClickBack()
    fun onClickSubmit()
    fun onConfirmSubmit()
    fun onDismissConfirmDialog()
    fun onConfirmExitExam()
    fun onDismissExitConfirmDialog()
    fun onReturnedFromBackground()
    fun onScreenshotDetected()
    fun onReload()
    fun onToggleHint(questionId: Long)
    fun onClickZoomImage(url: String)
    fun onDismissZoomImage()
    fun onSelectSingleOption(questionId: Long, optionId: Long)
    fun onToggleMultiOption(questionId: Long, optionId: Long)
    fun onSelectBoolean(questionId: Long, value: Boolean)
    fun onSelectMatchingLeft(questionId: Long, leftOptionId: Long)
    fun onSelectMatchingRight(questionId: Long, rightMatchKey: String)
    fun onClearMatchingPair(questionId: Long, leftOptionId: Long)
    fun onMoveOrderingItem(questionId: Long, fromIndex: Int, toIndex: Int)
    fun onTextAnswerChange(questionId: Long, text: String)
    fun onBlankAnswerChange(questionId: Long, blankIndex: Int, text: String)
    fun onPickFileForQuestion(question: TakeExamQuestion)
    fun onCapturePhotoForQuestion(question: TakeExamQuestion)
    fun onRemoveUploadedFile(questionId: Long)
    fun onPreviewUploadedFile(questionId: Long)
    fun onDismissPdfViewer()
    fun onRetryLoadPdf()
    fun onAudioRecorded(questionId: Long, recording: AudioRecordingData)
    fun onAudioError(throwable: Throwable)
    fun onRemoveAudio(questionId: Long)
}
