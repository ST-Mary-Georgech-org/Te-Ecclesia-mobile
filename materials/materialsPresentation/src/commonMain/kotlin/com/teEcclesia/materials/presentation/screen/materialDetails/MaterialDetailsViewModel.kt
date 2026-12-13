package com.teEcclesia.materials.presentation.screen.materialDetails

import androidx.lifecycle.viewModelScope
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.OfflineMediaStorage
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.api.StudentExamResultRoute
import com.teEcclesia.exams.api.TakeExamRoute
import com.teEcclesia.exams.domain.model.StudentExamStatus
import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.MaterialInteractionType
import com.teEcclesia.materials.domain.repository.MaterialRepository
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.attachment_saved_successfully
import teecclesia.designsystem.generated.resources.failed_to_download_attachment
import teecclesia.designsystem.generated.resources.failed_to_open_attachment
import teecclesia.designsystem.generated.resources.failed_to_toggle_bookmark
import teecclesia.designsystem.generated.resources.failed_to_toggle_studied
import teecclesia.designsystem.generated.resources.link_copied

class MaterialDetailsViewModel(
    private val materialId: Long,
    initialTitle: String,
    private val materialRepository: MaterialRepository,
    private val offlineMediaStorage: OfflineMediaStorage
) : BaseViewModel<MaterialDetailsUiState>(
    MaterialDetailsUiState(materialId = materialId, initialTitle = initialTitle)
), MaterialDetailsInteractionListener {

    init {
        loadDetails()
        recordOpenMaterial()
        listenForExamSubmitted()
    }

    private fun listenForExamSubmitted() {
        viewModelScope.launch {
            getResult<Boolean>(EXAM_SUBMITTED_RESULT_KEY, consume = true).collectLatest { submitted ->
                if (submitted == true) {
                    loadDetails()
                }
            }
        }
    }

    private fun loadDetails() {
        launch(
            block = {
                val cached = materialRepository.getCachedMaterialDetailsOffline(materialId)
                if (cached != null) {
                    updateState {
                        it.copy(
                            details = cached,
                            isLoading = false,
                            isError = false
                        )
                    }
                } else {
                    updateState { it.copy(isLoading = true, isError = false) }
                }
                refreshDetailsFromServer()
            },
            onException = {
                updateState { it.copy(isLoading = state.value.details == null, isError = false) }
                refreshDetailsFromServer()
            }
        )
    }

    private fun refreshDetailsFromServer() {
        launch(
            block = {
                val details = materialRepository.getStudentMaterialDetails(materialId)
                updateState {
                    it.copy(
                        details = details,
                        isOfflineMode = false,
                        isLoading = false,
                        isError = false
                    )
                }
            },
            onException = {
                updateState { current ->
                    current.copy(
                        isOfflineMode = true,
                        isLoading = false,
                        isError = current.details == null
                    )
                }
            }
        )
    }

    private fun recordOpenMaterial() {
        launch(
            block = {
                materialRepository.recordInteraction(
                    materialId = materialId,
                    interactionType = MaterialInteractionType.OPEN_MATERIAL,
                    attachmentId = null
                )
            },
            onException = { }
        )
    }

    private fun recordAttachmentInteraction(
        attachmentId: Long,
        type: MaterialInteractionType
    ) {
        launch(
            block = {
                materialRepository.recordInteraction(
                    materialId = materialId,
                    interactionType = type,
                    attachmentId = attachmentId
                )
            },
            onException = { }
        )
    }

    override fun onClickBack() {
        popBackStack()
    }

    override fun onRetry() {
        loadDetails()
    }

    override fun onToggleStudied() {
        if (state.value.isTogglingStudied) return
        updateState { it.copy(isTogglingStudied = true) }
        launch(
            block = {
                val result = materialRepository.toggleStudied(materialId)
                updateState { current ->
                    current.copy(
                        isTogglingStudied = false,
                        details = current.details?.copy(
                            studied = result.studied,
                            studiedAt = result.studiedAt
                        )
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isTogglingStudied = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_toggle_studied),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onToggleBookmark() {
        if (state.value.isTogglingBookmark) return
        updateState { it.copy(isTogglingBookmark = true) }
        launch(
            block = {
                val result = materialRepository.toggleBookmark(materialId)
                updateState { current ->
                    current.copy(
                        isTogglingBookmark = false,
                        details = current.details?.copy(
                            bookmarked = result.bookmarked,
                            bookmarkedAt = result.bookmarkedAt
                        )
                    )
                }
            },
            onException = { throwable ->
                updateState { it.copy(isTogglingBookmark = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_toggle_bookmark),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onRequestStartLinkedExam() {
        val linked = state.value.details?.linkedExam ?: return
        if (linked.status != StudentExamStatus.ACTIVE) return
        if (linked.hasInProgressAttempt) {
            navigate(TakeExamRoute(examId = linked.id, examTitle = linked.title, isPreview = false))
        } else {
            updateState { it.copy(showStartExamConfirmDialog = true) }
        }
    }

    override fun onConfirmStartLinkedExam() {
        val linked = state.value.details?.linkedExam ?: return
        updateState { it.copy(showStartExamConfirmDialog = false) }
        navigate(TakeExamRoute(examId = linked.id, examTitle = linked.title, isPreview = false))
    }

    override fun onDismissStartExamDialog() {
        updateState { it.copy(showStartExamConfirmDialog = false) }
    }

    override fun onClickViewLinkedExamResult() {
        val linked = state.value.details?.linkedExam ?: return
        if (!linked.canViewDetailedReview) return
        navigate(StudentExamResultRoute(examId = linked.id, examTitle = linked.title))
    }

    override fun onOpenAttachment(attachment: MaterialAttachment) {
        when (attachment.attachmentType) {
            MaterialAttachmentType.PDF -> openPdfAttachment(attachment)
            MaterialAttachmentType.IMAGE -> openImageAttachment(attachment)
            MaterialAttachmentType.VIDEO -> openVideoAttachment(attachment)
            MaterialAttachmentType.DOCUMENT -> onSaveAttachment(attachment)
            MaterialAttachmentType.LINK -> onClickExternalLink(attachment)
            MaterialAttachmentType.AUDIO -> Unit
        }
    }

    private fun openPdfAttachment(attachment: MaterialAttachment) {
        updateState {
            it.copy(
                activePdfAttachment = attachment,
                isPdfViewerVisible = true,
                isPdfLoading = true,
                isPdfError = false,
                pdfViewerBytes = null
            )
        }
        recordAttachmentInteraction(attachment.id, MaterialInteractionType.OPEN_ATTACHMENT)
        launch(
            block = {
                val localPath = materialRepository.openOrDownloadAttachmentOffline(attachment)
                val bytes = offlineMediaStorage.readFile(localPath)
                    ?: materialRepository.downloadAttachmentBytes(attachment)
                updateAttachmentLocalPath(attachment.id, localPath)
                updateState {
                    it.copy(
                        pdfViewerBytes = bytes,
                        isPdfLoading = false,
                        isPdfError = false
                    )
                }
            },
            onException = {
                updateState { it.copy(isPdfLoading = false, isPdfError = true) }
            }
        )
    }

    private fun openImageAttachment(attachment: MaterialAttachment) {
        recordAttachmentInteraction(attachment.id, MaterialInteractionType.OPEN_ATTACHMENT)
        val initialModel = attachment.localOfflinePath ?: attachment.fileUrl
        updateState {
            it.copy(
                imageViewerModel = initialModel,
                isImageViewerVisible = initialModel != null
            )
        }
        if (attachment.localOfflinePath == null) {
            launch(
                block = {
                    val localPath = materialRepository.openOrDownloadAttachmentOffline(attachment)
                    updateAttachmentLocalPath(attachment.id, localPath)
                },
                onException = { }
            )
        }
    }

    private fun openVideoAttachment(attachment: MaterialAttachment) {
        updateState {
            it.copy(
                activeVideoAttachment = attachment,
                videoViewerTitle = attachment.title,
                isVideoViewerVisible = true,
                isVideoLoading = true,
                isVideoError = false,
                videoViewerSource = attachment.localOfflinePath
            )
        }
        recordAttachmentInteraction(attachment.id, MaterialInteractionType.OPEN_ATTACHMENT)
        launch(
            block = {
                val localPath = materialRepository.openOrDownloadAttachmentOffline(attachment)
                updateAttachmentLocalPath(attachment.id, localPath)
                updateState {
                    it.copy(
                        videoViewerSource = localPath,
                        isVideoLoading = false,
                        isVideoError = false
                    )
                }
            },
            onException = {
                val fallback = attachment.fileUrl
                if (fallback != null) {
                    updateState {
                        it.copy(
                            videoViewerSource = fallback,
                            isVideoLoading = false,
                            isVideoError = false
                        )
                    }
                } else {
                    updateState { it.copy(isVideoLoading = false, isVideoError = true) }
                }
            }
        )
    }

    suspend fun cacheAudioOffline(attachment: MaterialAttachment): String? {
        recordAttachmentInteraction(attachment.id, MaterialInteractionType.OPEN_ATTACHMENT)
        return try {
            val path = materialRepository.openOrDownloadAttachmentOffline(attachment)
            updateAttachmentLocalPath(attachment.id, path)
            path
        } catch (_: Exception) {
            null
        }
    }

    private fun updateAttachmentLocalPath(attachmentId: Long, localPath: String) {
        updateState { current ->
            val details = current.details ?: return@updateState current
            current.copy(
                details = details.copy(
                    attachments = details.attachments.map { att ->
                        if (att.id == attachmentId) att.copy(localOfflinePath = localPath) else att
                    }
                )
            )
        }
    }

    override fun onSaveAttachment(attachment: MaterialAttachment) {
        if (attachment.id in state.value.busyAttachmentIds) return
        updateState { it.copy(busyAttachmentIds = it.busyAttachmentIds + attachment.id) }
        launch(
            block = {
                val bytes = attachment.localOfflinePath?.let { offlineMediaStorage.readFile(it) }
                    ?: materialRepository.downloadAttachmentBytes(attachment)
                val rawName = attachment.originalFileName ?: attachment.title
                val ext = rawName.substringAfterLast('.', "").lowercase().ifBlank {
                    when (attachment.attachmentType) {
                        MaterialAttachmentType.PDF -> "pdf"
                        MaterialAttachmentType.IMAGE -> "jpg"
                        MaterialAttachmentType.AUDIO -> "m4a"
                        MaterialAttachmentType.VIDEO -> "mp4"
                        MaterialAttachmentType.DOCUMENT -> "docx"
                        MaterialAttachmentType.LINK -> "txt"
                    }
                }
                val cleanName = rawName.substringBeforeLast('.').ifBlank { "attachment_${attachment.id}" }
                val targetFile = FileKit.openFileSaver(
                    suggestedName = cleanName,
                    extension = ext
                )
                if (targetFile != null) {
                    targetFile.write(bytes)
                    recordAttachmentInteraction(attachment.id, MaterialInteractionType.DOWNLOAD_ATTACHMENT)
                    showSnackBar(
                        title = UiText.StringRes(Res.string.attachment_saved_successfully),
                        isSuccess = true
                    )
                }
                updateState { it.copy(busyAttachmentIds = it.busyAttachmentIds - attachment.id) }
            },
            onException = { throwable ->
                updateState { it.copy(busyAttachmentIds = it.busyAttachmentIds - attachment.id) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_download_attachment),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickExternalLink(attachment: MaterialAttachment) {
        recordAttachmentInteraction(attachment.id, MaterialInteractionType.CLICK_LINK)
    }

    override fun onCopyLink(attachment: MaterialAttachment) {
        showSnackBar(
            title = UiText.StringRes(Res.string.link_copied),
            isSuccess = true
        )
    }

    fun showAudioOpenError(throwable: Throwable) {
        showSnackBar(
            title = UiText.StringRes(Res.string.failed_to_open_attachment),
            message = getLocalizedErrorMessage(throwable),
            isSuccess = false
        )
    }

    override fun onDismissPdfViewer() {
        updateState {
            it.copy(
                isPdfViewerVisible = false,
                pdfViewerBytes = null,
                activePdfAttachment = null
            )
        }
    }

    override fun onRetryPdfViewer() {
        state.value.activePdfAttachment?.let(::openPdfAttachment)
    }

    override fun onDismissImageViewer() {
        updateState { it.copy(isImageViewerVisible = false, imageViewerModel = null) }
    }

    override fun onDismissVideoViewer() {
        updateState {
            it.copy(
                isVideoViewerVisible = false,
                videoViewerSource = null,
                activeVideoAttachment = null
            )
        }
    }

    override fun onRetryVideoViewer() {
        state.value.activeVideoAttachment?.let(::openVideoAttachment)
    }

    private companion object {
        const val EXAM_SUBMITTED_RESULT_KEY = "exam_submitted"
    }
}
