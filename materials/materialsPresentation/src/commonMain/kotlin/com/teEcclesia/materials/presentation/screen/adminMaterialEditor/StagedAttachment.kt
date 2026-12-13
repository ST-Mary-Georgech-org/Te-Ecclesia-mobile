package com.teEcclesia.materials.presentation.screen.adminMaterialEditor

import com.teEcclesia.designsystem.utils.UiText
import com.teEcclesia.materials.domain.model.MaterialAttachmentType

data class StagedAttachment(
    val localId: String,
    val attachmentType: MaterialAttachmentType,
    val title: String,
    val fileBytes: ByteArray?,
    val localPreviewPath: String?,
    val externalUrl: String?,
    val originalFileName: String?,
    val mimeType: String?,
    val durationSeconds: Int?,
    val uploadError: UiText?
)
