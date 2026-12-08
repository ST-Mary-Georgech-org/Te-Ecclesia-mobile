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
import com.teEcclesia.designsystem.modifier.thenIfNotNull
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.asString
import com.teEcclesia.identity.domain.model.UserSummary
import com.teEcclesia.identity.presentation.screen.requests.toText
import com.teEcclesia.identity.presentation.screen.reviewRequest.components.ReviewSectionCard
import com.teEcclesia.identity.presentation.screen.reviewRequest.toUiText
import com.teEcclesia.identity.presentation.screen.viewProfileDetails.ViewProfileDetailsInteractionListener
import com.teEcclesia.identity.presentation.screen.viewProfileDetails.ViewProfileDetailsUiState
import com.teEcclesia.identity.presentation.util.getDisplayFileName
import com.teEcclesia.shared.domain.model.UserRole
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.amount_paid
import teecclesia.designsystem.generated.resources.bishop_name
import teecclesia.designsystem.generated.resources.can_approve_new_requests
import teecclesia.designsystem.generated.resources.children
import teecclesia.designsystem.generated.resources.deacons_school_details
import teecclesia.designsystem.generated.resources.deacons_school_level
import teecclesia.designsystem.generated.resources.deacons_school_year
import teecclesia.designsystem.generated.resources.deacons_years_counter
import teecclesia.designsystem.generated.resources.deacons_school_status
import teecclesia.designsystem.generated.resources.educational_stage
import teecclesia.designsystem.generated.resources.educational_year
import teecclesia.designsystem.generated.resources.enrolled_in_deacons_school
import teecclesia.designsystem.generated.resources.father_deceased
import teecclesia.designsystem.generated.resources.father_info
import teecclesia.designsystem.generated.resources.father_phone
import teecclesia.designsystem.generated.resources.father_whatsapp
import teecclesia.designsystem.generated.resources.file_ordination_certificate
import teecclesia.designsystem.generated.resources.have_you_attended_a_deacon_school_before
import teecclesia.designsystem.generated.resources.ic_copy
import teecclesia.designsystem.generated.resources.ic_document
import teecclesia.designsystem.generated.resources.ic_family
import teecclesia.designsystem.generated.resources.ic_ordination
import teecclesia.designsystem.generated.resources.ic_profile_image_placeholder
import teecclesia.designsystem.generated.resources.ic_school
import teecclesia.designsystem.generated.resources.ic_user_settings
import teecclesia.designsystem.generated.resources.mother_deceased
import teecclesia.designsystem.generated.resources.mother_info
import teecclesia.designsystem.generated.resources.mother_phone
import teecclesia.designsystem.generated.resources.mother_whatsapp
import teecclesia.designsystem.generated.resources.no
import teecclesia.designsystem.generated.resources.no_children
import teecclesia.designsystem.generated.resources.no_file_uploaded
import teecclesia.designsystem.generated.resources.no_partner
import teecclesia.designsystem.generated.resources.ordination_info
import teecclesia.designsystem.generated.resources.ordination_place
import teecclesia.designsystem.generated.resources.ordination_year
import teecclesia.designsystem.generated.resources.paid
import teecclesia.designsystem.generated.resources.partner
import teecclesia.designsystem.generated.resources.payment_status
import teecclesia.designsystem.generated.resources.previous_step
import teecclesia.designsystem.generated.resources.rank
import teecclesia.designsystem.generated.resources.role
import teecclesia.designsystem.generated.resources.unpaid
import teecclesia.designsystem.generated.resources.yes

@Composable
fun ViewProfileDetailsStep2Content(
    state: ViewProfileDetailsUiState,
    listener: ViewProfileDetailsInteractionListener,
    onCopyPhoneNumber: (phone: String, isMobile: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ReviewSectionCard(
            title = stringResource(Res.string.role),
            icon = painterResource(Res.drawable.ic_user_settings)
        ) {
            CustomTextField(
                value = stringResource(state.selectedRole.toText()),
                onValueChange = {},
                labelText = stringResource(Res.string.role),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )
        }

        when (state.selectedRole) {
            UserRole.MAKHDOOM -> {
                StudentDetailsSection(
                    state = state,
                    listener = listener,
                    onCopyPhoneNumber = onCopyPhoneNumber
                )
            }
            UserRole.KHADEM -> {
                ServantDetailsSection(state = state, listener = listener)
            }
            UserRole.PARENT -> {
                ParentDetailsSection(state = state, listener = listener)
            }
            UserRole.KAHEN -> {
                KahenDetailsSection(state = state, listener = listener)
            }
            UserRole.ADMIN, UserRole.GUEST -> {}
        }

        AppButton(
            text = stringResource(Res.string.previous_step),
            onClick = { listener.onPreviousStep() },
            type = AppButtonType.Secondary,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StudentDetailsSection(
    state: ViewProfileDetailsUiState,
    listener: ViewProfileDetailsInteractionListener,
    onCopyPhoneNumber: (phone: String, isMobile: Boolean) -> Unit
) {
    ReviewSectionCard(
        title = stringResource(Res.string.deacons_school_details),
        icon = painterResource(Res.drawable.ic_school)
    ) {
        CustomTextField(
            value = stringResource(state.shamamsaStatus.toText()),
            onValueChange = {},
            labelText = stringResource(Res.string.have_you_attended_a_deacon_school_before),
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            enabled = false
        )

        CustomTextField(
            value = stringResource(if (state.isEnrolledInDeaconSchool) Res.string.yes else Res.string.no),
            onValueChange = {},
            labelText = stringResource(Res.string.enrolled_in_deacons_school),
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            enabled = false
        )

        if (state.isEnrolledInDeaconSchool) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = stringResource(if (state.isDeaconSchoolPaid) Res.string.paid else Res.string.unpaid),
                    onValueChange = {},
                    labelText = stringResource(Res.string.payment_status),
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = false
                )
                if (state.isDeaconSchoolPaid && state.deaconSchoolPaidAmount.isNotBlank()) {
                    CustomTextField(
                        value = state.deaconSchoolPaidAmount,
                        onValueChange = {},
                        labelText = stringResource(Res.string.amount_paid),
                        modifier = Modifier.weight(1f),
                        textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                        readOnly = true,
                        enabled = false
                    )
                }
            }

            state.deaconSchoolStatus?.let { status ->
                CustomTextField(
                    value = status.toUiText().asString(),
                    onValueChange = {},
                    labelText = stringResource(Res.string.deacons_school_status),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }

            if (state.deaconsSchoolLevelName.isNotBlank()) {
                CustomTextField(
                    value = state.deaconsSchoolLevelName,
                    onValueChange = {},
                    labelText = stringResource(Res.string.deacons_school_level),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }

            if (state.deaconsSchoolYearName.isNotBlank()) {
                CustomTextField(
                    value = state.deaconsSchoolYearName,
                    onValueChange = {},
                    labelText = stringResource(Res.string.deacons_school_year),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }

            CustomTextField(
                value = state.deaconsYearsCounter?.toString().orEmpty(),
                onValueChange = {},
                labelText = stringResource(Res.string.deacons_years_counter),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )
        }
    }

    if (state.studentEducationalStageName.isNotBlank()) {
        ReviewSectionCard(
            title = stringResource(Res.string.educational_stage),
            icon = painterResource(Res.drawable.ic_school)
        ) {
            CustomTextField(
                value = state.studentEducationalStageName,
                onValueChange = {},
                labelText = stringResource(Res.string.educational_stage),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )

            if (state.studentEducationalYearName.isNotBlank()) {
                CustomTextField(
                    value = state.studentEducationalYearName,
                    onValueChange = {},
                    labelText = stringResource(Res.string.educational_year),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }
        }
    }

    if (state.isOrdained || state.ordinationRankName.isNotBlank()) {
        OrdinationDetailsCard(state = state, listener = listener)
    }

    ParentsContactCard(state = state, onCopyPhoneNumber = onCopyPhoneNumber)
}

@Composable
private fun ServantDetailsSection(
    state: ViewProfileDetailsUiState,
    listener: ViewProfileDetailsInteractionListener
) {
    if (state.servantEducationalStageName.isNotBlank()) {
        ReviewSectionCard(
            title = stringResource(Res.string.educational_stage),
            icon = painterResource(Res.drawable.ic_school)
        ) {
            CustomTextField(
                value = state.servantEducationalStageName,
                onValueChange = {},
                labelText = stringResource(Res.string.educational_stage),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )

            if (state.servantEducationalYearName.isNotBlank()) {
                CustomTextField(
                    value = state.servantEducationalYearName,
                    onValueChange = {},
                    labelText = stringResource(Res.string.educational_year),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }

            CustomTextField(
                value = stringResource(if (state.canApproveNewRequests) Res.string.yes else Res.string.no),
                onValueChange = {},
                labelText = stringResource(Res.string.can_approve_new_requests),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )
        }
    }

    if (state.isOrdained || state.ordinationRankName.isNotBlank()) {
        OrdinationDetailsCard(state = state, listener = listener)
    }

    if (state.isAlsoParent) {
        ParentDetailsSection(state = state, listener = listener)
    }
}

@Composable
private fun KahenDetailsSection(
    state: ViewProfileDetailsUiState,
    listener: ViewProfileDetailsInteractionListener
) {
    if (state.kahenEducationalStagesNames.isNotEmpty()) {
        ReviewSectionCard(
            title = stringResource(Res.string.educational_stage),
            icon = painterResource(Res.drawable.ic_school)
        ) {
            state.kahenEducationalStagesNames.forEach { stageName ->
                CustomTextField(
                    value = stageName,
                    onValueChange = {},
                    labelText = stringResource(Res.string.educational_stage),
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
            }
        }
    }

    if (state.isOrdained || state.ordinationRankName.isNotBlank()) {
        OrdinationDetailsCard(state = state, listener = listener)
    }

    if (state.isAlsoParent) {
        ParentDetailsSection(state = state, listener = listener)
    }
}

@Composable
private fun ParentDetailsSection(
    state: ViewProfileDetailsUiState,
    listener: ViewProfileDetailsInteractionListener
) {
    ReviewSectionCard(
        title = stringResource(Res.string.partner),
        icon = painterResource(Res.drawable.ic_family)
    ) {
        state.selectedPartner?.let { partner ->
            UserSummaryItem(
                user = partner,
                onClick = { listener.onClickPartner(partner) }
            )
        } ?: Text(
            text = stringResource(Res.string.no_partner),
            style = Theme.typography.bodyMedium,
            color = Theme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }

    ReviewSectionCard(
        title = stringResource(Res.string.children),
        icon = painterResource(Res.drawable.ic_family)
    ) {
        if (state.selectedChildren.isNotEmpty()) {
            state.selectedChildren.forEach { child ->
                UserSummaryItem(
                    user = child,
                    onClick = { listener.onClickChild(child) }
                )
            }
        } else {
            Text(
                text = stringResource(Res.string.no_children),
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun OrdinationDetailsCard(
    state: ViewProfileDetailsUiState,
    listener: ViewProfileDetailsInteractionListener
) {
    ReviewSectionCard(
        title = stringResource(Res.string.ordination_info),
        icon = painterResource(Res.drawable.ic_ordination)
    ) {
        if (state.ordinationRankName.isNotBlank()) {
            CustomTextField(
                value = state.ordinationRankName,
                onValueChange = {},
                labelText = stringResource(Res.string.rank),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )
        }

        if (state.ordinationYear.isNotBlank()) {
            CustomTextField(
                value = state.ordinationYear,
                onValueChange = {},
                labelText = stringResource(Res.string.ordination_year),
                modifier = Modifier.fillMaxWidth(),
                textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                readOnly = true,
                enabled = false
            )
        }

        if (state.bishopName.isNotBlank()) {
            CustomTextField(
                value = state.bishopName,
                onValueChange = {},
                labelText = stringResource(Res.string.bishop_name),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )
        }

        if (state.ordinationPlace.isNotBlank()) {
            CustomTextField(
                value = state.ordinationPlace,
                onValueChange = {},
                labelText = stringResource(Res.string.ordination_place),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = false
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(Res.string.file_ordination_certificate),
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onSurfaceVariant
            )
            if (!state.ordinationCertificateFileName.isNullOrBlank() || state.ordinationCertificateBytes != null) {
                val displayFileName = getDisplayFileName(
                    fileTitle = stringResource(Res.string.file_ordination_certificate),
                    fileName = state.ordinationCertificateFileName,
                    fileBytes = state.ordinationCertificateBytes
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
                            .clickableNoRipple(onClick = listener::onClickOrdinationCertificate)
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
}

@Composable
private fun ParentsContactCard(
    state: ViewProfileDetailsUiState,
    onCopyPhoneNumber: (phone: String, isMobile: Boolean) -> Unit
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    ReviewSectionCard(
        title = stringResource(Res.string.father_info),
        icon = painterResource(Res.drawable.ic_family)
    ) {
        CustomTextField(
            value = stringResource(if (state.isFatherDeceased) Res.string.yes else Res.string.no),
            onValueChange = {},
            labelText = stringResource(Res.string.father_deceased),
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            enabled = false
        )

        if (!state.isFatherDeceased) {
            if (state.fatherPhone.isNotBlank()) {
                CustomTextField(
                    value = state.fatherPhone,
                    onValueChange = {},
                    labelText = stringResource(Res.string.father_phone),
                    modifier = Modifier.fillMaxWidth(),
                    prefixText = if (!isRtl && !state.fatherPhone.startsWith("+")) { "+2" } else null,
                    suffixText = if (isRtl && !state.fatherPhone.startsWith("+")) { "+2" } else null,
                    textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    readOnly = true,
                    enabled = false,
                    leadingIcon = if (isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onLeadingIconClick = if (isRtl) { { onCopyPhoneNumber(state.fatherPhone, true) } } else null,
                    trailingIcon = if (!isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onTrailingIconClick = if (!isRtl) { { onCopyPhoneNumber(state.fatherPhone, true) } } else null
                )
            }
            if (state.fatherWhatsapp.isNotBlank()) {
                CustomTextField(
                    value = state.fatherWhatsapp,
                    onValueChange = {},
                    labelText = stringResource(Res.string.father_whatsapp),
                    modifier = Modifier.fillMaxWidth(),
                    prefixText = if (!isRtl && !state.fatherWhatsapp.startsWith("+")) { "+2" } else null,
                    suffixText = if (isRtl && !state.fatherWhatsapp.startsWith("+")) { "+2" } else null,
                    textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    readOnly = true,
                    enabled = false,
                    leadingIcon = if (isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onLeadingIconClick = if (isRtl) { { onCopyPhoneNumber(state.fatherWhatsapp, true) } } else null,
                    trailingIcon = if (!isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onTrailingIconClick = if (!isRtl) { { onCopyPhoneNumber(state.fatherWhatsapp, true) } } else null
                )
            }
        }
    }

    ReviewSectionCard(
        title = stringResource(Res.string.mother_info),
        icon = painterResource(Res.drawable.ic_family)
    ) {
        CustomTextField(
            value = stringResource(if (state.isMotherDeceased) Res.string.yes else Res.string.no),
            onValueChange = {},
            labelText = stringResource(Res.string.mother_deceased),
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            enabled = false
        )

        if (!state.isMotherDeceased) {
            if (state.motherPhone.isNotBlank()) {
                CustomTextField(
                    value = state.motherPhone,
                    onValueChange = {},
                    labelText = stringResource(Res.string.mother_phone),
                    modifier = Modifier.fillMaxWidth(),
                    prefixText = if (!isRtl && !state.motherPhone.startsWith("+")) { "+2" } else null,
                    suffixText = if (isRtl && !state.motherPhone.startsWith("+")) { "+2" } else null,
                    textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    readOnly = true,
                    enabled = false,
                    leadingIcon = if (isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onLeadingIconClick = if (isRtl) { { onCopyPhoneNumber(state.motherPhone, true) } } else null,
                    trailingIcon = if (!isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onTrailingIconClick = if (!isRtl) { { onCopyPhoneNumber(state.motherPhone, true) } } else null
                )
            }
            if (state.motherWhatsapp.isNotBlank()) {
                CustomTextField(
                    value = state.motherWhatsapp,
                    onValueChange = {},
                    labelText = stringResource(Res.string.mother_whatsapp),
                    modifier = Modifier.fillMaxWidth(),
                    prefixText = if (!isRtl && !state.motherWhatsapp.startsWith("+")) { "+2" } else null,
                    suffixText = if (isRtl && !state.motherWhatsapp.startsWith("+")) { "+2" } else null,
                    textStyle = Theme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    readOnly = true,
                    enabled = false,
                    leadingIcon = if (isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onLeadingIconClick = if (isRtl) { { onCopyPhoneNumber(state.motherWhatsapp, true) } } else null,
                    trailingIcon = if (!isRtl) painterResource(Res.drawable.ic_copy) else null,
                    onTrailingIconClick = if (!isRtl) { { onCopyPhoneNumber(state.motherWhatsapp, true) } } else null
                )
            }
        }
    }
}

@Composable
private fun UserSummaryItem(
    user: UserSummary,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.colorScheme.surfaceContainerHigh)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .thenIfNotNull(onClick) { action ->
                clickableNoRipple(onClick = action)
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Theme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (!user.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = user.imageUrl,
                    contentDescription = user.name,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    painter = painterResource(Res.drawable.ic_profile_image_placeholder),
                    contentDescription = null,
                    tint = Theme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.name,
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onSurface
            )
            user.code?.let { code ->
                if (code.isNotBlank()) {
                    Text(
                        text = code,
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
@PreviewLightDark
private fun ViewProfileDetailsStep2ContentPreview() = Theme {
    val state = ViewProfileDetailsUiState(
        selectedRole = UserRole.MAKHDOOM
    )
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
    ViewProfileDetailsStep2Content(state = state, listener = listener, onCopyPhoneNumber = { _, _ -> })
}
