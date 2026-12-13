package com.teEcclesia.materials.presentation.screen.adminMaterialEditor

import com.teEcclesia.designsystem.components.audio.AudioRecordingResult
import com.teEcclesia.designsystem.navigation.BaseViewModel
import com.teEcclesia.designsystem.utils.OfflineMediaStorage
import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.designsystem.utils.compressImage
import com.teEcclesia.designsystem.utils.getLocalizedErrorMessage
import com.teEcclesia.exams.domain.model.AdminExamSummary
import com.teEcclesia.exams.domain.model.QuestionTopic
import com.teEcclesia.exams.domain.model.QuestionTopicLesson
import com.teEcclesia.exams.domain.repository.ExamRepository
import com.teEcclesia.lookups.domain.repository.LookupRepository
import com.teEcclesia.materials.domain.model.AdminMaterial
import com.teEcclesia.materials.domain.model.CreateMaterialParam
import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.UpdateMaterialParam
import com.teEcclesia.materials.domain.repository.MaterialRepository
import com.teEcclesia.materials.presentation.screen.adminLevelMaterials.AdminLevelMaterialsViewModel.Companion.MATERIAL_SAVED
import com.teEcclesia.shared.domain.config.AppFlavorConfig
import com.teEcclesia.shared.domain.utils.PageQuery
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitCameraType
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openCameraPicker
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.getString
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.failed_to_delete_attachment
import teecclesia.designsystem.generated.resources.failed_to_delete_material
import teecclesia.designsystem.generated.resources.failed_to_load_material_details
import teecclesia.designsystem.generated.resources.failed_to_open_attachment
import teecclesia.designsystem.generated.resources.failed_to_publish_material
import teecclesia.designsystem.generated.resources.failed_to_save_material
import teecclesia.designsystem.generated.resources.failed_to_send_material_notification
import teecclesia.designsystem.generated.resources.failed_to_upload_attachment
import teecclesia.designsystem.generated.resources.file_exceeds_max_size
import teecclesia.designsystem.generated.resources.material_deleted_successfully
import teecclesia.designsystem.generated.resources.material_notification_sent_successfully
import teecclesia.designsystem.generated.resources.material_published_successfully
import teecclesia.designsystem.generated.resources.material_saved_successfully
import teecclesia.designsystem.generated.resources.material_scheduled_successfully
import teecclesia.designsystem.generated.resources.material_title_required
import teecclesia.designsystem.generated.resources.material_years_required
import teecclesia.designsystem.generated.resources.max_attachments_reached

class AdminMaterialEditorViewModel(
    private val levelId: Long,
    private val levelName: String,
    private val initialMaterialId: Long?,
    private val materialRepository: MaterialRepository,
    private val examRepository: ExamRepository,
    private val lookupRepository: LookupRepository,
    private val offlineMediaStorage: OfflineMediaStorage,
    appFlavorConfig: AppFlavorConfig
) : BaseViewModel<AdminMaterialEditorUiState>(
    AdminMaterialEditorUiState(
        levelId = levelId,
        levelName = levelName,
        materialId = initialMaterialId,
        isCameraSupported = appFlavorConfig.isCameraSupported,
        isLoading = initialMaterialId != null
    )
), AdminMaterialEditorInteractionListener {

    private var stagedIdCounter = 0L

    init {
        loadReferenceData()
        if (initialMaterialId != null) {
            loadMaterialDetails(initialMaterialId)
        }
    }

    private fun loadReferenceData() {
        launch(
            block = {
                val years = lookupRepository.getDeaconsSchoolYears(
                    query = null,
                    pageQuery = PageQuery(page = 0, size = 50)
                ).data
                updateState { current ->
                    val defaultYears = if (current.materialId == null && current.selectedYearIds.isEmpty()) {
                        years.map { it.id }.toSet()
                    } else {
                        current.selectedYearIds
                    }
                    current.copy(
                        availableYears = years,
                        selectedYearIds = defaultYears
                    )
                }
            },
            onException = { }
        )
        launch(
            block = {
                val topics = examRepository.getTopics(levelId)
                updateState { it.copy(topics = topics) }
            },
            onException = { }
        )
        launch(
            block = {
                val exams = examRepository.getAdminExamsByLevel(
                    levelId = levelId,
                    pageQuery = PageQuery(page = 0, size = 50)
                ).data
                updateState { it.copy(availableExams = exams) }
            },
            onException = { }
        )
    }

    private fun loadMaterialDetails(materialId: Long) {
        updateState { it.copy(isLoading = true, isError = false) }
        launch(
            block = {
                val material = materialRepository.getAdminMaterialDetails(materialId)
                applyLoadedMaterial(material)
            },
            onException = { throwable ->
                updateState { it.copy(isLoading = false, isError = true) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_load_material_details),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun applyLoadedMaterial(material: AdminMaterial) {
        updateState { current ->
            val matchedTopic = current.topics.firstOrNull { it.id == material.topicId }
                ?: material.topicId?.let { id ->
                    QuestionTopic(id = id, levelId = material.levelId, name = material.topicName.orEmpty(), lessons = emptyList())
                }
            val matchedLesson = matchedTopic?.lessons?.firstOrNull { it.id == material.lessonId }
                ?: material.lessonId?.let { id ->
                    QuestionTopicLesson(
                        id = id,
                        topicId = material.topicId ?: 0L,
                        lessonNumber = 0,
                        title = material.lessonName
                    )
                }
            val matchedExam = current.availableExams.firstOrNull { it.id == material.linkedExamId }
            current.copy(
                materialId = material.id,
                status = material.status,
                title = material.title,
                description = material.description.orEmpty(),
                notifyStudents = material.notifyOnPublish,
                notificationSentAt = material.notificationSentAt,
                selectedYearIds = material.targetYears.map { it.id }.toSet(),
                selectedTopic = matchedTopic,
                selectedLesson = matchedLesson,
                selectedExam = matchedExam,
                attachments = material.attachments,
                editableExistingTitles = material.attachments.associate { it.id to it.title },
                hasUnsavedChanges = false,
                isLoading = false,
                isError = false
            )
        }
    }

    private fun validateForm(): Boolean {
        val current = state.value
        if (current.title.isBlank()) {
            showSnackBar(title = UiText.StringRes(Res.string.material_title_required), isSuccess = false)
            return false
        }
        if (current.selectedYearIds.isEmpty()) {
            showSnackBar(title = UiText.StringRes(Res.string.material_years_required), isSuccess = false)
            return false
        }
        return true
    }

    private suspend fun saveOrCreateMaterial(): AdminMaterial? {
        if (!validateForm()) return null
        val current = state.value
        val id = current.materialId
        return if (id == null) {
            materialRepository.createMaterial(
                CreateMaterialParam(
                    title = current.title.trim(),
                    description = current.description.trim().ifEmpty { null },
                    levelId = levelId,
                    topicId = current.selectedTopic?.id,
                    lessonId = current.selectedLesson?.id,
                    linkedExamId = current.selectedExam?.id,
                    targetYearIds = current.selectedYearIds.toList(),
                    pinnedByAdmin = false
                )
            )
        } else {
            materialRepository.updateMaterial(
                materialId = id,
                param = UpdateMaterialParam(
                    title = current.title.trim(),
                    description = current.description.trim().ifEmpty { null },
                    topicId = current.selectedTopic?.id,
                    lessonId = current.selectedLesson?.id,
                    linkedExamId = current.selectedExam?.id,
                    targetYearIds = current.selectedYearIds.toList(),
                    pinnedByAdmin = false
                )
            )
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun saveAndUploadAll(): AdminMaterial? {
        val saved = saveOrCreateMaterial() ?: return null
        val materialId = saved.id
        updateState { it.copy(materialId = materialId, status = saved.status) }

        val currentAttachments = state.value.attachments
        val editedTitles = state.value.editableExistingTitles
        val updatedExisting = mutableListOf<MaterialAttachment>()
        for (att in currentAttachments) {
            val newTitle = editedTitles[att.id]?.trim().orEmpty()
            if (newTitle.isNotBlank() && newTitle != att.title) {
                val renamed = materialRepository.updateAttachmentTitle(materialId, att.id, newTitle)
                updatedExisting.add(renamed)
            } else {
                updatedExisting.add(att)
            }
        }
        updateState { it.copy(attachments = updatedExisting) }

        val staged = state.value.stagedAttachments
        if (staged.isEmpty()) {
            val refreshed = materialRepository.getAdminMaterialDetails(materialId)
            applyLoadedMaterial(refreshed)
            return refreshed
        }

        updateState { it.copy(uploadProgressCurrent = 0, uploadProgressTotal = staged.size) }
        val remainingFailed = mutableListOf<StagedAttachment>()
        var allSucceeded = true

        staged.forEachIndexed { index, item ->
            updateState { it.copy(uploadProgressCurrent = index + 1) }
            try {
                val uploaded = uploadSingleStagedItem(materialId, item)
                item.localPreviewPath?.let { offlineMediaStorage.deleteFile(it) }
                updateState { current ->
                    current.copy(
                        attachments = current.attachments + uploaded,
                        editableExistingTitles = current.editableExistingTitles + (uploaded.id to uploaded.title)
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                allSucceeded = false
                val msg = getLocalizedErrorMessage(e)
                remainingFailed.add(item.copy(uploadError = msg))
            }
        }

        updateState {
            it.copy(
                stagedAttachments = remainingFailed,
                uploadProgressCurrent = 0,
                uploadProgressTotal = 0,
                hasUnsavedChanges = remainingFailed.isNotEmpty()
            )
        }

        if (!allSucceeded) {
            showSnackBar(
                title = UiText.StringRes(Res.string.failed_to_upload_attachment),
                isSuccess = false
            )
            return null
        }

        val refreshed = materialRepository.getAdminMaterialDetails(materialId)
        applyLoadedMaterial(refreshed)
        return refreshed
    }

    private suspend fun uploadSingleStagedItem(
        materialId: Long,
        item: StagedAttachment
    ): MaterialAttachment {
        val cleanTitle = item.title.trim().ifBlank { item.originalFileName ?: "Attachment" }
        return if (item.attachmentType == MaterialAttachmentType.LINK) {
            materialRepository.addLinkAttachment(
                materialId = materialId,
                title = cleanTitle,
                url = item.externalUrl.orEmpty()
            )
        } else {
            materialRepository.uploadAttachment(
                materialId = materialId,
                attachmentType = item.attachmentType,
                title = cleanTitle,
                fileBytes = item.fileBytes ?: ByteArray(0),
                fileName = item.originalFileName ?: "file",
                mimeType = item.mimeType ?: "application/octet-stream",
                durationSeconds = item.durationSeconds
            )
        }
    }

    override fun onClickBack() {
        val current = state.value
        if (current.hasUnsavedChanges || current.stagedAttachments.isNotEmpty()) {
            updateState { it.copy(showUnsavedChangesDialog = true) }
        } else {
            popBackStack()
        }
    }

    override fun onConfirmDiscardChanges() {
        val stagedPaths = state.value.stagedAttachments.mapNotNull { it.localPreviewPath }
        updateState { it.copy(showUnsavedChangesDialog = false) }
        launch(
            block = { stagedPaths.forEach { offlineMediaStorage.deleteFile(it) } },
            onException = { }
        )
        popBackStack()
    }

    override fun onDismissUnsavedChanges() {
        updateState { it.copy(showUnsavedChangesDialog = false) }
    }

    override fun onReload() {
        val id = state.value.materialId
        if (id != null) {
            loadMaterialDetails(id)
        } else {
            loadReferenceData()
        }
    }

    override fun onTitleChange(value: String) {
        updateState { it.copy(title = value, hasUnsavedChanges = true) }
    }

    override fun onDescriptionChange(value: String) {
        updateState { it.copy(description = value, hasUnsavedChanges = true) }
    }

    override fun onToggleCopticKeyboard() {
        updateState { it.copy(isCopticKeyboardEnabled = !it.isCopticKeyboardEnabled) }
    }

    override fun onToggleYear(yearId: Long) {
        updateState { current ->
            val updated = if (yearId in current.selectedYearIds) {
                current.selectedYearIds - yearId
            } else {
                current.selectedYearIds + yearId
            }
            current.copy(selectedYearIds = updated, hasUnsavedChanges = true)
        }
    }

    override fun onToggleNotifyStudents(notify: Boolean) {
        updateState { it.copy(notifyStudents = notify, hasUnsavedChanges = true) }
    }

    override fun onRequestNotifyStudents() {
        updateState { it.copy(showNotifyConfirmDialog = true) }
    }

    override fun onConfirmNotifyStudents() {
        val id = state.value.materialId ?: return
        if (state.value.isSendingNotification) return
        updateState { it.copy(showNotifyConfirmDialog = false, isSendingNotification = true) }
        launch(
            block = {
                val updated = materialRepository.notifyPublishedMaterial(id)
                updateState {
                    it.copy(
                        isSendingNotification = false,
                        notificationSentAt = updated.notificationSentAt
                    )
                }
                showSnackBar(
                    title = UiText.StringRes(Res.string.material_notification_sent_successfully),
                    isSuccess = true
                )
            },
            onException = { throwable ->
                updateState { it.copy(isSendingNotification = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_send_material_notification),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onDismissNotifyStudents() {
        updateState { it.copy(showNotifyConfirmDialog = false) }
    }

    override fun onClickSelectTopic() {
        updateState { it.copy(isTopicSheetVisible = true) }
    }

    override fun onSelectTopic(topic: QuestionTopic?) {
        updateState {
            it.copy(
                selectedTopic = topic,
                selectedLesson = null,
                isTopicSheetVisible = false,
                hasUnsavedChanges = true
            )
        }
    }

    override fun onDismissTopicSheet() {
        updateState { it.copy(isTopicSheetVisible = false) }
    }

    override fun onClickSelectLesson() {
        updateState { it.copy(isLessonSheetVisible = true) }
    }

    override fun onSelectLesson(lesson: QuestionTopicLesson?) {
        updateState { it.copy(selectedLesson = lesson, isLessonSheetVisible = false, hasUnsavedChanges = true) }
    }

    override fun onDismissLessonSheet() {
        updateState { it.copy(isLessonSheetVisible = false) }
    }

    override fun onClickSelectExam() {
        updateState { it.copy(isExamSheetVisible = true) }
    }

    override fun onSelectExam(exam: AdminExamSummary?) {
        updateState { it.copy(selectedExam = exam, isExamSheetVisible = false, hasUnsavedChanges = true) }
    }

    override fun onDismissExamSheet() {
        updateState { it.copy(isExamSheetVisible = false) }
    }

    override fun onSaveDraft() {
        if (state.value.isSaving || state.value.isPublishing) return
        updateState { it.copy(isSaving = true) }
        launch(
            block = {
                val saved = saveAndUploadAll()
                if (saved != null) {
                    showSnackBar(
                        title = UiText.StringRes(Res.string.material_saved_successfully),
                        isSuccess = true
                    )
                    popBackStack(MATERIAL_SAVED to true)
                }
                updateState { it.copy(isSaving = false) }
            },
            onException = { throwable ->
                updateState { it.copy(isSaving = false, uploadProgressCurrent = 0, uploadProgressTotal = 0) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_material),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onPublish() {
        if (state.value.isSaving || state.value.isPublishing) return
        updateState { it.copy(isPublishing = true) }
        launch(
            block = {
                val saved = saveAndUploadAll()
                if (saved != null) {
                    val published = materialRepository.publishMaterial(
                        materialId = saved.id,
                        notifyStudents = state.value.notifyStudents
                    )
                    applyLoadedMaterial(published)
                    showSnackBar(
                        title = UiText.StringRes(Res.string.material_published_successfully),
                        isSuccess = true
                    )
                    popBackStack(MATERIAL_SAVED to true)
                }
                updateState { it.copy(isPublishing = false) }
            },
            onException = { throwable ->
                updateState { it.copy(isPublishing = false, uploadProgressCurrent = 0, uploadProgressTotal = 0) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_publish_material),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onClickSchedule() {
        if (!validateForm()) return
        updateState { it.copy(isScheduleDateDialogVisible = true) }
    }

    override fun onScheduleDateSelected(date: LocalDate) {
        updateState {
            it.copy(
                pendingScheduleDate = date,
                isScheduleDateDialogVisible = false,
                isScheduleTimeDialogVisible = true
            )
        }
    }

    override fun onDismissScheduleDateDialog() {
        updateState { it.copy(isScheduleDateDialogVisible = false) }
    }

    override fun onScheduleTimeSelected(time: LocalTime) {
        updateState { it.copy(pendingScheduleTime = time, isScheduleTimeDialogVisible = false) }
        val scheduledAt = LocalDateTime(state.value.pendingScheduleDate, time)
        updateState { it.copy(isPublishing = true) }
        launch(
            block = {
                val saved = saveAndUploadAll()
                if (saved != null) {
                    val scheduled = materialRepository.scheduleMaterial(
                        materialId = saved.id,
                        scheduledPublishAt = scheduledAt,
                        notifyOnPublish = state.value.notifyStudents
                    )
                    applyLoadedMaterial(scheduled)
                    showSnackBar(
                        title = UiText.StringRes(Res.string.material_scheduled_successfully),
                        isSuccess = true
                    )
                    popBackStack(MATERIAL_SAVED to true)
                }
                updateState { it.copy(isPublishing = false) }
            },
            onException = { throwable ->
                updateState { it.copy(isPublishing = false, uploadProgressCurrent = 0, uploadProgressTotal = 0) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_publish_material),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onDismissScheduleTimeDialog() {
        updateState { it.copy(isScheduleTimeDialogVisible = false) }
    }

    override fun onUnpublish() {
        val id = state.value.materialId ?: return
        updateState { it.copy(isPublishing = true) }
        launch(
            block = {
                val updated = materialRepository.unpublishMaterial(id)
                applyLoadedMaterial(updated)
                updateState { it.copy(isPublishing = false) }
                popBackStack(MATERIAL_SAVED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isPublishing = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_material),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onArchive() {
        val id = state.value.materialId ?: return
        updateState { it.copy(isPublishing = true) }
        launch(
            block = {
                val updated = materialRepository.archiveMaterial(id)
                applyLoadedMaterial(updated)
                updateState { it.copy(isPublishing = false) }
                popBackStack(MATERIAL_SAVED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isPublishing = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_material),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onUnarchive() {
        val id = state.value.materialId ?: return
        updateState { it.copy(isPublishing = true) }
        launch(
            block = {
                val updated = materialRepository.unarchiveMaterial(id)
                applyLoadedMaterial(updated)
                updateState { it.copy(isPublishing = false) }
                popBackStack(MATERIAL_SAVED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isPublishing = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_save_material),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onRequestDelete() {
        updateState { it.copy(isDeleteConfirmVisible = true) }
    }

    override fun onConfirmDelete() {
        val id = state.value.materialId ?: return
        updateState { it.copy(isDeleteConfirmVisible = false, isPublishing = true) }
        launch(
            block = {
                materialRepository.deleteMaterial(id)
                showSnackBar(
                    title = UiText.StringRes(Res.string.material_deleted_successfully),
                    isSuccess = true
                )
                popBackStack(MATERIAL_SAVED to true)
            },
            onException = { throwable ->
                updateState { it.copy(isPublishing = false) }
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_delete_material),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onDismissDelete() {
        updateState { it.copy(isDeleteConfirmVisible = false) }
    }

    private fun checkAttachmentLimit(): Boolean {
        val current = state.value
        if (current.attachments.size + current.stagedAttachments.size >= MAX_ATTACHMENTS_PER_MATERIAL) {
            showSnackBar(title = UiText.StringRes(Res.string.max_attachments_reached), isSuccess = false)
            return false
        }
        return true
    }

    override fun onPickImageGallery() {
        pickAndStageFile(
            type = MaterialAttachmentType.IMAGE,
            fileKitType = FileKitType.Image,
            fallbackMime = "image/jpeg"
        )
    }

    override fun onPickImageCamera() {
        if (!state.value.isCameraSupported || !checkAttachmentLimit()) return
        launch(
            block = {
                val file = FileKit.openCameraPicker(type = FileKitCameraType.Photo) ?: return@launch
                stagePickedBytes(
                    type = MaterialAttachmentType.IMAGE,
                    title = file.name.substringBeforeLast('.').ifBlank { "Photo" },
                    rawBytes = file.readBytes(),
                    fileName = file.name,
                    mimeType = "image/jpeg",
                    durationSeconds = null
                )
            },
            onException = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_upload_attachment),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onPickAudioFile() {
        pickAndStageFile(
            type = MaterialAttachmentType.AUDIO,
            fileKitType = FileKitType.File(extensions = listOf("m4a", "aac", "mp3", "wav", "ogg")),
            fallbackMime = "audio/mpeg"
        )
    }

    override fun onPickPdf() {
        pickAndStageFile(
            type = MaterialAttachmentType.PDF,
            fileKitType = FileKitType.File(extensions = listOf("pdf")),
            fallbackMime = "application/pdf"
        )
    }

    override fun onPickDocument() {
        pickAndStageFile(
            type = MaterialAttachmentType.DOCUMENT,
            fileKitType = FileKitType.File(extensions = listOf("doc", "docx", "ppt", "pptx", "xls", "xlsx", "txt")),
            fallbackMime = "application/octet-stream"
        )
    }

    override fun onPickVideo() {
        pickAndStageFile(
            type = MaterialAttachmentType.VIDEO,
            fileKitType = FileKitType.File(extensions = listOf("mp4", "mov")),
            fallbackMime = "video/mp4"
        )
    }

    private fun pickAndStageFile(
        type: MaterialAttachmentType,
        fileKitType: FileKitType,
        fallbackMime: String
    ) {
        if (!checkAttachmentLimit()) return
        launch(
            block = {
                val file = FileKit.openFilePicker(
                    type = fileKitType,
                    mode = FileKitMode.Single
                ) ?: return@launch
                val bytes = file.readBytes()
                val mime = guessMimeType(file.name, fallbackMime)
                stagePickedBytes(
                    type = type,
                    title = file.name.substringBeforeLast('.').ifBlank { file.name },
                    rawBytes = bytes,
                    fileName = file.name,
                    mimeType = mime,
                    durationSeconds = null
                )
            },
            onException = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_upload_attachment),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onAudioRecordingCompleted(result: AudioRecordingResult) {
        if (!checkAttachmentLimit()) return
        launch(
            block = {
                stagePickedBytes(
                    type = MaterialAttachmentType.AUDIO,
                    title = result.fileName.substringBeforeLast('.'),
                    rawBytes = result.bytes,
                    fileName = result.fileName,
                    mimeType = result.mimeType,
                    durationSeconds = result.durationSeconds
                )
            },
            onException = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_upload_attachment),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    override fun onAudioRecordingError(throwable: Throwable) {
        showSnackBar(
            title = UiText.StringRes(Res.string.failed_to_upload_attachment),
            message = getLocalizedErrorMessage(throwable),
            isSuccess = false
        )
    }

    private suspend fun stagePickedBytes(
        type: MaterialAttachmentType,
        title: String,
        rawBytes: ByteArray,
        fileName: String,
        mimeType: String,
        durationSeconds: Int?
    ) {
        if (!checkAttachmentLimit()) return
        val processedBytes = if (type == MaterialAttachmentType.IMAGE) {
            compressImage(rawBytes, maxDimension = IMAGE_MAX_DIMENSION, quality = IMAGE_COMPRESSION_QUALITY)
        } else {
            rawBytes
        }
        val maxMb = maxSizeMbFor(type)
        if (processedBytes.size.toLong() > maxMb * BYTES_PER_MB) {
            showSnackBar(
                title = UiText.DynamicString(getString(Res.string.file_exceeds_max_size, maxMb)),
                isSuccess = false
            )
            return
        }
        val effectiveFileName = if (type == MaterialAttachmentType.IMAGE) {
            "${fileName.substringBeforeLast('.').ifBlank { "image" }}.jpg"
        } else {
            fileName
        }
        val effectiveMime = if (type == MaterialAttachmentType.IMAGE) "image/jpeg" else mimeType
        stagedIdCounter += 1
        val localId = "staged_$stagedIdCounter"
        val previewPath = if (type == MaterialAttachmentType.VIDEO) {
            offlineMediaStorage.saveFile(-stagedIdCounter, effectiveFileName, processedBytes)
        } else {
            null
        }
        val staged = StagedAttachment(
            localId = localId,
            attachmentType = type,
            title = title,
            fileBytes = processedBytes,
            localPreviewPath = previewPath,
            externalUrl = null,
            originalFileName = effectiveFileName,
            mimeType = effectiveMime,
            durationSeconds = durationSeconds,
            uploadError = null
        )
        updateState { current ->
            current.copy(
                stagedAttachments = current.stagedAttachments + staged,
                hasUnsavedChanges = true
            )
        }
    }

    override fun onOpenAddLinkDialog() {
        if (!checkAttachmentLimit()) return
        updateState { it.copy(isLinkDialogVisible = true, linkTitleInput = "", linkUrlInput = "") }
    }

    override fun onDismissAddLinkDialog() {
        updateState { it.copy(isLinkDialogVisible = false) }
    }

    override fun onLinkTitleChange(value: String) {
        updateState { it.copy(linkTitleInput = value) }
    }

    override fun onLinkUrlChange(value: String) {
        updateState { it.copy(linkUrlInput = value) }
    }

    override fun onConfirmAddLink() {
        val title = state.value.linkTitleInput.trim()
        val url = state.value.linkUrlInput.trim()
        if (title.isBlank() || url.isBlank() || !checkAttachmentLimit()) return
        stagedIdCounter += 1
        val staged = StagedAttachment(
            localId = "staged_$stagedIdCounter",
            attachmentType = MaterialAttachmentType.LINK,
            title = title,
            fileBytes = null,
            localPreviewPath = null,
            externalUrl = url,
            originalFileName = null,
            mimeType = null,
            durationSeconds = null,
            uploadError = null
        )
        updateState { current ->
            current.copy(
                isLinkDialogVisible = false,
                stagedAttachments = current.stagedAttachments + staged,
                hasUnsavedChanges = true
            )
        }
    }

    override fun onExistingAttachmentTitleChange(attachmentId: Long, title: String) {
        updateState { current ->
            current.copy(
                editableExistingTitles = current.editableExistingTitles + (attachmentId to title),
                hasUnsavedChanges = true
            )
        }
    }

    override fun onStagedAttachmentTitleChange(localId: String, title: String) {
        updateState { current ->
            current.copy(
                stagedAttachments = current.stagedAttachments.map { item ->
                    if (item.localId == localId) item.copy(title = title) else item
                },
                hasUnsavedChanges = true
            )
        }
    }

    override fun onRemoveStagedAttachment(localId: String) {
        val target = state.value.stagedAttachments.firstOrNull { it.localId == localId }
        updateState { current ->
            current.copy(
                stagedAttachments = current.stagedAttachments.filterNot { it.localId == localId }
            )
        }
        target?.localPreviewPath?.let { path ->
            launch(block = { offlineMediaStorage.deleteFile(path) }, onException = { })
        }
    }

    override fun onRetryStagedUpload(localId: String) {
        val item = state.value.stagedAttachments.firstOrNull { it.localId == localId } ?: return
        if (state.value.isSaving || state.value.isPublishing) return
        updateState { it.copy(isSaving = true) }
        launch(
            block = {
                val saved = saveOrCreateMaterial()
                if (saved != null) {
                    val uploaded = uploadSingleStagedItem(saved.id, item)
                    item.localPreviewPath?.let { offlineMediaStorage.deleteFile(it) }
                    updateState { current ->
                        current.copy(
                            materialId = saved.id,
                            attachments = current.attachments + uploaded,
                            editableExistingTitles = current.editableExistingTitles + (uploaded.id to uploaded.title),
                            stagedAttachments = current.stagedAttachments.filterNot { it.localId == localId },
                            isSaving = false
                        )
                    }
                } else {
                    updateState { it.copy(isSaving = false) }
                }
            },
            onException = { throwable ->
                val msg = getLocalizedErrorMessage(throwable)
                updateState { current ->
                    current.copy(
                        isSaving = false,
                        stagedAttachments = current.stagedAttachments.map {
                            if (it.localId == localId) it.copy(uploadError = msg) else it
                        }
                    )
                }
            }
        )
    }

    override fun onPreviewExistingAttachment(attachment: MaterialAttachment) {
        when (attachment.attachmentType) {
            MaterialAttachmentType.IMAGE -> {
                val model = attachment.localOfflinePath ?: attachment.fileUrl ?: return
                updateState { it.copy(previewImageModel = model, isPreviewImageVisible = true) }
            }
            MaterialAttachmentType.PDF -> {
                updateState { it.copy(isPreviewPdfVisible = true, isPreviewPdfLoading = true, previewPdfBytes = null) }
                launch(
                    block = {
                        val bytes = materialRepository.downloadAttachmentBytes(attachment)
                        updateState { it.copy(previewPdfBytes = bytes, isPreviewPdfLoading = false) }
                    },
                    onException = { throwable ->
                        updateState { it.copy(isPreviewPdfVisible = false, isPreviewPdfLoading = false) }
                        showSnackBar(
                            title = UiText.StringRes(Res.string.failed_to_open_attachment),
                            message = getLocalizedErrorMessage(throwable),
                            isSuccess = false
                        )
                    }
                )
            }
            MaterialAttachmentType.VIDEO -> {
                val source = attachment.localOfflinePath ?: attachment.fileUrl ?: return
                updateState {
                    it.copy(
                        previewVideoSource = source,
                        previewVideoTitle = attachment.title,
                        isPreviewVideoVisible = true
                    )
                }
            }
            MaterialAttachmentType.AUDIO,
            MaterialAttachmentType.DOCUMENT,
            MaterialAttachmentType.LINK -> Unit
        }
    }

    override fun onPreviewStagedAttachment(attachment: StagedAttachment) {
        when (attachment.attachmentType) {
            MaterialAttachmentType.IMAGE -> {
                val bytes = attachment.fileBytes ?: return
                updateState { it.copy(previewImageModel = bytes, isPreviewImageVisible = true) }
            }
            MaterialAttachmentType.PDF -> {
                val bytes = attachment.fileBytes ?: return
                updateState { it.copy(previewPdfBytes = bytes, isPreviewPdfVisible = true, isPreviewPdfLoading = false) }
            }
            MaterialAttachmentType.VIDEO -> {
                val path = attachment.localPreviewPath ?: return
                updateState {
                    it.copy(
                        previewVideoSource = path,
                        previewVideoTitle = attachment.title,
                        isPreviewVideoVisible = true
                    )
                }
            }
            MaterialAttachmentType.AUDIO,
            MaterialAttachmentType.DOCUMENT,
            MaterialAttachmentType.LINK -> Unit
        }
    }

    override fun onDismissPreviewImage() {
        updateState { it.copy(isPreviewImageVisible = false, previewImageModel = null) }
    }

    override fun onDismissPreviewPdf() {
        updateState { it.copy(isPreviewPdfVisible = false, previewPdfBytes = null, isPreviewPdfLoading = false) }
    }

    override fun onDismissPreviewVideo() {
        updateState { it.copy(isPreviewVideoVisible = false, previewVideoSource = null, previewVideoTitle = null) }
    }

    override fun onMoveAttachmentUp(attachment: MaterialAttachment) {
        reorderAttachment(attachment, -1)
    }

    override fun onMoveAttachmentDown(attachment: MaterialAttachment) {
        reorderAttachment(attachment, 1)
    }

    private fun reorderAttachment(attachment: MaterialAttachment, delta: Int) {
        val materialId = state.value.materialId ?: return
        val list = state.value.attachments.toMutableList()
        val index = list.indexOfFirst { it.id == attachment.id }
        if (index == -1) return
        val targetIndex = index + delta
        if (targetIndex !in list.indices) return
        val item = list.removeAt(index)
        list.add(targetIndex, item)
        updateState { it.copy(attachments = list) }
        launch(
            block = {
                val updated = materialRepository.reorderAttachments(
                    materialId = materialId,
                    attachmentIds = list.map { it.id }
                )
                updateState { it.copy(attachments = updated) }
            },
            onException = { }
        )
    }

    override fun onDeleteAttachment(attachment: MaterialAttachment) {
        val materialId = state.value.materialId ?: return
        launch(
            block = {
                materialRepository.deleteAttachment(materialId, attachment.id)
                updateState { current ->
                    current.copy(
                        attachments = current.attachments.filterNot { it.id == attachment.id },
                        editableExistingTitles = current.editableExistingTitles - attachment.id
                    )
                }
            },
            onException = { throwable ->
                showSnackBar(
                    title = UiText.StringRes(Res.string.failed_to_delete_attachment),
                    message = getLocalizedErrorMessage(throwable),
                    isSuccess = false
                )
            }
        )
    }

    private fun maxSizeMbFor(type: MaterialAttachmentType): Int {
        return when (type) {
            MaterialAttachmentType.IMAGE -> 5
            MaterialAttachmentType.AUDIO -> 15
            MaterialAttachmentType.PDF -> 15
            MaterialAttachmentType.DOCUMENT -> 10
            MaterialAttachmentType.VIDEO -> 20
            MaterialAttachmentType.LINK -> Int.MAX_VALUE
        }
    }

    private fun guessMimeType(fileName: String, fallback: String): String {
        return when (fileName.substringAfterLast('.', "").lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "pdf" -> "application/pdf"
            "mp4" -> "video/mp4"
            "mov" -> "video/quicktime"
            "m4a" -> "audio/mp4"
            "aac" -> "audio/aac"
            "mp3" -> "audio/mpeg"
            "wav" -> "audio/wav"
            "ogg" -> "audio/ogg"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "ppt" -> "application/vnd.ms-powerpoint"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            "xls" -> "application/vnd.ms-excel"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "txt" -> "text/plain"
            else -> fallback
        }
    }

    private companion object {
        const val MAX_ATTACHMENTS_PER_MATERIAL = 10
        const val BYTES_PER_MB = 1024L * 1024L
        const val IMAGE_MAX_DIMENSION = 1600
        const val IMAGE_COMPRESSION_QUALITY = 75
    }
}
