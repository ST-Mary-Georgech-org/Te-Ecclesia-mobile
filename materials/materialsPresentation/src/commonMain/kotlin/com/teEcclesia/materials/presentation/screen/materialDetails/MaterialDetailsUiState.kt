package com.teEcclesia.materials.presentation.screen.materialDetails

import com.teEcclesia.materials.domain.model.MaterialAttachment
import com.teEcclesia.materials.domain.model.StudentMaterialDetails

data class MaterialDetailsUiState(
    val materialId: Long = 0L,
    val initialTitle: String = "",
    val details: StudentMaterialDetails? = null,
    val isOfflineMode: Boolean = false,
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val isTogglingStudied: Boolean = false,
    val isTogglingBookmark: Boolean = false,
    val busyAttachmentIds: Set<Long> = emptySet(),
    val pdfViewerBytes: ByteArray? = null,
    val isPdfViewerVisible: Boolean = false,
    val isPdfLoading: Boolean = false,
    val isPdfError: Boolean = false,
    val activePdfAttachment: MaterialAttachment? = null,
    val imageViewerModel: Any? = null,
    val isImageViewerVisible: Boolean = false,
    val videoViewerSource: String? = null,
    val videoViewerTitle: String? = null,
    val isVideoViewerVisible: Boolean = false,
    val isVideoLoading: Boolean = false,
    val isVideoError: Boolean = false,
    val activeVideoAttachment: MaterialAttachment? = null,
    val showStartExamConfirmDialog: Boolean = false
)
