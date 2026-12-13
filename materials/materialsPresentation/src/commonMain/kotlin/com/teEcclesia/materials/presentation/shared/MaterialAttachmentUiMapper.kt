package com.teEcclesia.materials.presentation.shared

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.teEcclesia.materials.domain.model.MaterialActivityAction
import com.teEcclesia.materials.domain.model.MaterialAttachmentType
import com.teEcclesia.materials.domain.model.MaterialLinkProvider
import com.teEcclesia.materials.domain.model.MaterialStatus
import org.jetbrains.compose.resources.StringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.attachment_type_audio
import teecclesia.designsystem.generated.resources.attachment_type_document
import teecclesia.designsystem.generated.resources.attachment_type_image
import teecclesia.designsystem.generated.resources.attachment_type_link
import teecclesia.designsystem.generated.resources.attachment_type_pdf
import teecclesia.designsystem.generated.resources.attachment_type_video
import teecclesia.designsystem.generated.resources.material_action_archived
import teecclesia.designsystem.generated.resources.material_action_attachment_added
import teecclesia.designsystem.generated.resources.material_action_attachment_removed
import teecclesia.designsystem.generated.resources.material_action_created
import teecclesia.designsystem.generated.resources.material_action_deleted
import teecclesia.designsystem.generated.resources.material_action_pinned
import teecclesia.designsystem.generated.resources.material_action_published
import teecclesia.designsystem.generated.resources.material_action_scheduled
import teecclesia.designsystem.generated.resources.material_action_unarchived
import teecclesia.designsystem.generated.resources.material_action_unpinned
import teecclesia.designsystem.generated.resources.material_action_unpublished
import teecclesia.designsystem.generated.resources.material_action_updated
import teecclesia.designsystem.generated.resources.material_status_archived
import teecclesia.designsystem.generated.resources.material_status_draft
import teecclesia.designsystem.generated.resources.material_status_published
import teecclesia.designsystem.generated.resources.material_status_scheduled
import teecclesia.designsystem.generated.resources.provider_generic
import teecclesia.designsystem.generated.resources.provider_google_drive
import teecclesia.designsystem.generated.resources.provider_soundcloud
import teecclesia.designsystem.generated.resources.provider_telegram
import teecclesia.designsystem.generated.resources.provider_youtube

fun MaterialAttachmentType.toLabelResource(): StringResource = when (this) {
    MaterialAttachmentType.PDF -> Res.string.attachment_type_pdf
    MaterialAttachmentType.IMAGE -> Res.string.attachment_type_image
    MaterialAttachmentType.AUDIO -> Res.string.attachment_type_audio
    MaterialAttachmentType.VIDEO -> Res.string.attachment_type_video
    MaterialAttachmentType.DOCUMENT -> Res.string.attachment_type_document
    MaterialAttachmentType.LINK -> Res.string.attachment_type_link
}

fun MaterialAttachmentType.toBadgeColor(colorScheme: ColorScheme): Color = when (this) {
    MaterialAttachmentType.PDF -> colorScheme.error
    MaterialAttachmentType.IMAGE -> colorScheme.primary
    MaterialAttachmentType.AUDIO -> colorScheme.secondary
    MaterialAttachmentType.VIDEO -> colorScheme.tertiary
    MaterialAttachmentType.DOCUMENT -> colorScheme.onSurfaceVariant
    MaterialAttachmentType.LINK -> colorScheme.primary
}

fun MaterialLinkProvider.toLabelResource(): StringResource = when (this) {
    MaterialLinkProvider.YOUTUBE -> Res.string.provider_youtube
    MaterialLinkProvider.GOOGLE_DRIVE -> Res.string.provider_google_drive
    MaterialLinkProvider.SOUNDCLOUD -> Res.string.provider_soundcloud
    MaterialLinkProvider.TELEGRAM -> Res.string.provider_telegram
    MaterialLinkProvider.GENERIC -> Res.string.provider_generic
}

fun MaterialLinkProvider.toBrandColor(colorScheme: ColorScheme): Color = when (this) {
    MaterialLinkProvider.YOUTUBE -> Color(0xFFD32F2F)
    MaterialLinkProvider.GOOGLE_DRIVE -> Color(0xFF1976D2)
    MaterialLinkProvider.SOUNDCLOUD -> Color(0xFFFF5500)
    MaterialLinkProvider.TELEGRAM -> Color(0xFF0088CC)
    MaterialLinkProvider.GENERIC -> colorScheme.primary
}

fun MaterialStatus.toLabelResource(): StringResource = when (this) {
    MaterialStatus.DRAFT -> Res.string.material_status_draft
    MaterialStatus.SCHEDULED -> Res.string.material_status_scheduled
    MaterialStatus.PUBLISHED -> Res.string.material_status_published
    MaterialStatus.ARCHIVED -> Res.string.material_status_archived
}

fun MaterialStatus.toBadgeColor(colorScheme: ColorScheme): Color = when (this) {
    MaterialStatus.PUBLISHED -> colorScheme.primary
    MaterialStatus.SCHEDULED -> colorScheme.tertiary
    MaterialStatus.DRAFT -> colorScheme.onSurfaceVariant
    MaterialStatus.ARCHIVED -> colorScheme.outline
}

fun MaterialActivityAction.toLabelResource(): StringResource = when (this) {
    MaterialActivityAction.CREATED -> Res.string.material_action_created
    MaterialActivityAction.UPDATED -> Res.string.material_action_updated
    MaterialActivityAction.PUBLISHED -> Res.string.material_action_published
    MaterialActivityAction.SCHEDULED -> Res.string.material_action_scheduled
    MaterialActivityAction.UNPUBLISHED -> Res.string.material_action_unpublished
    MaterialActivityAction.ARCHIVED -> Res.string.material_action_archived
    MaterialActivityAction.UNARCHIVED -> Res.string.material_action_unarchived
    MaterialActivityAction.DELETED -> Res.string.material_action_deleted
    MaterialActivityAction.PINNED -> Res.string.material_action_pinned
    MaterialActivityAction.UNPINNED -> Res.string.material_action_unpinned
    MaterialActivityAction.ATTACHMENT_ADDED -> Res.string.material_action_attachment_added
    MaterialActivityAction.ATTACHMENT_REMOVED -> Res.string.material_action_attachment_removed
}
