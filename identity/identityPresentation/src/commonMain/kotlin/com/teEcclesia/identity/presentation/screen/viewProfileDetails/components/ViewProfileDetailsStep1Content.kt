package com.teEcclesia.identity.presentation.screen.viewProfileDetails.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.identity.domain.model.UserSummary
import com.teEcclesia.identity.presentation.screen.reviewRequest.components.ReviewSectionCard
import com.teEcclesia.identity.presentation.screen.viewProfileDetails.ViewProfileDetailsInteractionListener
import com.teEcclesia.identity.presentation.screen.viewProfileDetails.ViewProfileDetailsUiState
import com.teEcclesia.identity.presentation.util.getDisplayFileName
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.account_contact_info
import teecclesia.designsystem.generated.resources.address_info
import teecclesia.designsystem.generated.resources.apartment
import teecclesia.designsystem.generated.resources.area
import teecclesia.designsystem.generated.resources.branching_from
import teecclesia.designsystem.generated.resources.building_no
import teecclesia.designsystem.generated.resources.code
import teecclesia.designsystem.generated.resources.confession_priest
import teecclesia.designsystem.generated.resources.confession_priest_church
import teecclesia.designsystem.generated.resources.confession_priest_phone
import teecclesia.designsystem.generated.resources.display_name
import teecclesia.designsystem.generated.resources.email_optional
import teecclesia.designsystem.generated.resources.file_identity_card
import teecclesia.designsystem.generated.resources.first_name
import teecclesia.designsystem.generated.resources.floor
import teecclesia.designsystem.generated.resources.home_phone
import teecclesia.designsystem.generated.resources.ic_church_mark
import teecclesia.designsystem.generated.resources.ic_contact
import teecclesia.designsystem.generated.resources.ic_copy
import teecclesia.designsystem.generated.resources.ic_document
import teecclesia.designsystem.generated.resources.ic_home_mark
import teecclesia.designsystem.generated.resources.ic_profile_image_placeholder
import teecclesia.designsystem.generated.resources.ic_profile_mark
import teecclesia.designsystem.generated.resources.job
import teecclesia.designsystem.generated.resources.last_name
import teecclesia.designsystem.generated.resources.national_id
import teecclesia.designsystem.generated.resources.next_step
import teecclesia.designsystem.generated.resources.no_file_uploaded
import teecclesia.designsystem.generated.resources.personal_info
import teecclesia.designsystem.generated.resources.phone_number
import teecclesia.designsystem.generated.resources.second_name
import teecclesia.designsystem.generated.resources.special_mark
import teecclesia.designsystem.generated.resources.street
import teecclesia.designsystem.generated.resources.third_name

@Composable
fun ViewProfileDetailsStep1Content(
    state: ViewProfileDetailsUiState,
    listener: ViewProfileDetailsInteractionListener,
    onCopyPhoneNumber: (phone: String, isMobile: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ReviewSectionCard(
            title = stringResource(Res.string.personal_info),
            icon = painterResource(Res.drawable.ic_profile_mark)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Theme.colorScheme.secondaryContainer)
                        .clickableNoRipple(onClick = listener::onClickProfileImage),
                    contentAlignment = Alignment.Center
                ) {
                    if (!state.imageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = state.imageUrl,
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            painter = painterResource(Res.drawable.ic_profile_image_placeholder),
                            contentDescription = "Profile Picture Placeholder",
                            tint = Theme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }
            }

            if (state.userCode.isNotBlank()) {
                CustomTextField(
                    value = state.userCode,
                    onValueChange = {},
                    labelText = stringResource(Res.string.code),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    readOnly = true,
                    enabled = false
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = state.firstName,
                    onValueChange = {},
                    labelText = stringResource(Res.string.first_name),
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = false
                )
                CustomTextField(
                    value = state.secondName,
                    onValueChange = {},
                    labelText = stringResource(Res.string.second_name),
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = false
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = state.thirdName,
                    onValueChange = {},
                    labelText = stringResource(Res.string.third_name),
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = false
                )
                CustomTextField(
                    value = state.lastName,
                    onValueChange = {},
                    labelText = stringResource(Res.string.last_name),
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = false
                )
            }

            CustomTextField(
                value = state.displayName,
                onValueChange = {},
                labelText = stringResource(Res.string.display_name),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )

            CustomTextField(
                value = state.nationalId,
                onValueChange = {},
                labelText = stringResource(Res.string.national_id),
                modifier = Modifier.fillMaxWidth(),
                textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                readOnly = true,
                enabled = false
            )

            if (state.isIdentityDocumentUploadEnabled) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.file_identity_card),
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                    if (!state.identityDocumentFileName.isNullOrBlank() || state.identityDocumentBytes != null) {
                        val displayFileName = getDisplayFileName(
                            fileTitle = stringResource(Res.string.file_identity_card),
                            fileName = state.identityDocumentFileName,
                            fileBytes = state.identityDocumentBytes
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .border(
                                        width = 1.dp,
                                        color = Theme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickableNoRipple(onClick = listener::onClickIdentityCertificate)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_document),
                                    contentDescription = null,
                                    tint = Theme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = displayFileName,
                                    style = Theme.typography.bodyMedium,
                                    color = Theme.colorScheme.onSurface
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(Res.string.no_file_uploaded),
                            style = Theme.typography.bodyMedium,
                            color = Theme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            if (state.job.isNotBlank()) {
                CustomTextField(
                    value = state.job,
                    onValueChange = {},
                    labelText = stringResource(Res.string.job),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }
        }

        ReviewSectionCard(
            title = stringResource(Res.string.confession_priest),
            icon = painterResource(Res.drawable.ic_church_mark)
        ) {
            CustomTextField(
                value = state.confessionPriestName,
                onValueChange = {},
                labelText = stringResource(Res.string.confession_priest),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )

            if (state.isFromAnotherChurch) {
                if (state.confessionPriestChurch.isNotBlank()) {
                    CustomTextField(
                        value = state.confessionPriestChurch,
                        onValueChange = {},
                        labelText = stringResource(Res.string.confession_priest_church),
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        enabled = false
                    )
                }
                if (state.confessionPriestPhone.isNotBlank()) {
                    CustomTextField(
                        value = state.confessionPriestPhone,
                        onValueChange = {},
                        labelText = stringResource(Res.string.confession_priest_phone),
                        modifier = Modifier.fillMaxWidth(),
                        prefixText = if (!isRtl && !state.confessionPriestPhone.startsWith("+")) { "+2" } else null,
                        suffixText = if (isRtl && !state.confessionPriestPhone.startsWith("+")) { "+2" } else null,
                        textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                        readOnly = true,
                        enabled = false,
                        leadingIcon = if (isRtl) painterResource(Res.drawable.ic_copy) else null,
                        onLeadingIconClick = if (isRtl) { { onCopyPhoneNumber(state.confessionPriestPhone, true) } } else null,
                        trailingIcon = if (!isRtl) painterResource(Res.drawable.ic_copy) else null,
                        onTrailingIconClick = if (!isRtl) { { onCopyPhoneNumber(state.confessionPriestPhone, true) } } else null
                    )
                }
            }
        }

        ReviewSectionCard(
            title = stringResource(Res.string.account_contact_info),
            icon = painterResource(Res.drawable.ic_contact)
        ) {
            CustomTextField(
                value = state.phone,
                onValueChange = {},
                labelText = stringResource(Res.string.phone_number),
                modifier = Modifier.fillMaxWidth(),
                prefixText = if (!isRtl && !state.phone.startsWith("+")) { "+2" } else null,
                suffixText = if (isRtl && !state.phone.startsWith("+")) { "+2" } else null,
                textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                readOnly = true,
                enabled = false,
                leadingIcon = if (isRtl) painterResource(Res.drawable.ic_copy) else null,
                onLeadingIconClick = if (isRtl) { { onCopyPhoneNumber(state.phone, true) } } else null,
                trailingIcon = if (!isRtl) painterResource(Res.drawable.ic_copy) else null,
                onTrailingIconClick = if (!isRtl) { { onCopyPhoneNumber(state.phone, true) } } else null
            )

            if (state.homePhone.isNotBlank()) {
                CustomTextField(
                    value = state.homePhone,
                    onValueChange = {},
                    labelText = stringResource(Res.string.home_phone),
                    modifier = Modifier.fillMaxWidth(),
                    prefixText = if (!isRtl) { "02" } else null,
                    suffixText = if (isRtl) { "02" } else null,
                    textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    readOnly = true,
                    enabled = false,
                    leadingIcon = if (isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onLeadingIconClick = if (isRtl) { { onCopyPhoneNumber(state.homePhone, false) } } else null,
                    trailingIcon = if (!isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onTrailingIconClick = if (!isRtl) { { onCopyPhoneNumber(state.homePhone, false) } } else null
                )
            }

            if (state.email.isNotBlank()) {
                CustomTextField(
                    value = state.email,
                    onValueChange = {},
                    labelText = stringResource(Res.string.email_optional),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }
        }

        ReviewSectionCard(
            title = stringResource(Res.string.address_info),
            icon = painterResource(Res.drawable.ic_home_mark)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = state.buildingNo,
                    onValueChange = {},
                    labelText = stringResource(Res.string.building_no),
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = false
                )
                CustomTextField(
                    value = state.floor,
                    onValueChange = {},
                    labelText = stringResource(Res.string.floor),
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = false
                )
                CustomTextField(
                    value = state.apartment,
                    onValueChange = {},
                    labelText = stringResource(Res.string.apartment),
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = false
                )
            }

            CustomTextField(
                value = state.street,
                onValueChange = {},
                labelText = stringResource(Res.string.street),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )

            if (state.streetBranch.isNotBlank()) {
                CustomTextField(
                    value = state.streetBranch,
                    onValueChange = {},
                    labelText = stringResource(Res.string.branching_from),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }

            CustomTextField(
                value = state.area,
                onValueChange = {},
                labelText = stringResource(Res.string.area),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )

            if (state.specialMark.isNotBlank()) {
                CustomTextField(
                    value = state.specialMark,
                    onValueChange = {},
                    labelText = stringResource(Res.string.special_mark),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }
        }

        AppButton(
            text = stringResource(Res.string.next_step),
            onClick = { listener.onNextStep() },
            type = AppButtonType.Primary,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
@PreviewLightDark
private fun ViewProfileDetailsStep1ContentPreview() = Theme {
    val state = ViewProfileDetailsUiState()
    val listener = object : ViewProfileDetailsInteractionListener {
        override fun onClickBack() {}
        override fun onNextStep() {}
        override fun onPreviousStep() {}
        override fun onRefresh() {}
        override fun onClickProfileImage() {}
        override fun onClickIdentityCertificate() {}
        override fun onClickOrdinationCertificate() {}
        override fun onDismissImageViewer() {}
        override fun onDismissPdfViewer() {}
        override fun onRetryPdfViewer() {}
        override fun onClickChild(child: UserSummary) {}
        override fun onClickPartner(partner: UserSummary) {}
    }
    ViewProfileDetailsStep1Content(state = state, listener = listener, onCopyPhoneNumber = { _, _ -> })
}
