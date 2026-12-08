package com.teEcclesia.identity.presentation.shared.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.checkbox.Checkbox
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.Preview
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_copy
import teecclesia.designsystem.generated.resources.father_deceased
import teecclesia.designsystem.generated.resources.father_info
import teecclesia.designsystem.generated.resources.father_phone
import teecclesia.designsystem.generated.resources.father_whatsapp
import teecclesia.designsystem.generated.resources.mother_deceased
import teecclesia.designsystem.generated.resources.mother_info
import teecclesia.designsystem.generated.resources.mother_phone
import teecclesia.designsystem.generated.resources.mother_whatsapp
import teecclesia.designsystem.generated.resources.whatsapp

@Composable
fun ParentsContactFields(
    isFatherDeceased: Boolean,
    onToggleFatherDeceased: (Boolean) -> Unit,
    fatherPhone: String,
    onFatherPhoneChange: (String) -> Unit,
    fatherPhoneError: String?,
    fatherWhatsapp: String,
    onFatherWhatsappChange: (String) -> Unit,
    fatherWhatsappError: String?,
    isFatherWhatsappSameAsPhone: Boolean = true,
    onToggleFatherWhatsappSameAsPhone: (Boolean) -> Unit = {},
    isMotherDeceased: Boolean,
    onToggleMotherDeceased: (Boolean) -> Unit,
    motherPhone: String,
    onMotherPhoneChange: (String) -> Unit,
    motherPhoneError: String?,
    motherWhatsapp: String,
    onMotherWhatsappChange: (String) -> Unit,
    motherWhatsappError: String?,
    isMotherWhatsappSameAsPhone: Boolean = true,
    onToggleMotherWhatsappSameAsPhone: (Boolean) -> Unit = {},
    onCopyFatherPhone: (() -> Unit)? = null,
    onCopyFatherWhatsapp: (() -> Unit)? = null,
    onCopyMotherPhone: (() -> Unit)? = null,
    onCopyMotherWhatsapp: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.father_info),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = isFatherDeceased,
                onCheckedChange = onToggleFatherDeceased
            )
            Text(
                text = stringResource(Res.string.father_deceased),
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onBackground,
                modifier = Modifier.clickableNoRipple { onToggleFatherDeceased(!isFatherDeceased) }
            )
        }

        AnimatedVisibility(visible = !isFatherDeceased) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = fatherPhone,
                        onValueChange = onFatherPhoneChange,
                        labelText = stringResource(Res.string.father_phone),
                        modifier = Modifier.weight(1f),
                        prefixText = if (!isRtl && !fatherPhone.startsWith("+")) { "+2" } else null,
                        suffixText = if (isRtl && !fatherPhone.startsWith("+")) { "+2" } else null,
                        errorText = fatherPhoneError,
                        textStyle = Theme.typography.bodyLarge.copy(
                            textDirection = TextDirection.Ltr
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = if (isRtl && onCopyFatherPhone != null && fatherPhone.isNotBlank()) painterResource(Res.drawable.ic_copy) else null,
                        onLeadingIconClick = if (isRtl) onCopyFatherPhone else null,
                        trailingIcon = if (!isRtl && onCopyFatherPhone != null && fatherPhone.isNotBlank()) painterResource(Res.drawable.ic_copy) else null,
                        onTrailingIconClick = if (!isRtl) onCopyFatherPhone else null
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickableNoRipple { onToggleFatherWhatsappSameAsPhone(!isFatherWhatsappSameAsPhone) }
                    ) {
                        Checkbox(
                            checked = isFatherWhatsappSameAsPhone,
                            onCheckedChange = onToggleFatherWhatsappSameAsPhone
                        )
                        Text(
                            text = stringResource(Res.string.whatsapp),
                            style = Theme.typography.labelSmall,
                            color = if (isFatherWhatsappSameAsPhone) Theme.colorScheme.primary else Theme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(visible = !isFatherWhatsappSameAsPhone) {
                    CustomTextField(
                        value = fatherWhatsapp,
                        onValueChange = onFatherWhatsappChange,
                        labelText = stringResource(Res.string.father_whatsapp),
                        modifier = Modifier.fillMaxWidth(),
                        errorText = fatherWhatsappError,
                        prefixText = if (!isRtl && !fatherWhatsapp.startsWith("+")) { "+2" } else null,
                        suffixText = if (isRtl && !fatherWhatsapp.startsWith("+")) { "+2" } else null,
                        singleLine = true,
                        textStyle = Theme.typography.bodyLarge.copy(
                            textDirection = TextDirection.Ltr
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = if (isRtl && onCopyFatherWhatsapp != null && fatherWhatsapp.isNotBlank()) painterResource(Res.drawable.ic_copy) else null,
                        onLeadingIconClick = if (isRtl) onCopyFatherWhatsapp else null,
                        trailingIcon = if (!isRtl && onCopyFatherWhatsapp != null && fatherWhatsapp.isNotBlank()) painterResource(Res.drawable.ic_copy) else null,
                        onTrailingIconClick = if (!isRtl) onCopyFatherWhatsapp else null
                    )
                }
            }
        }

        HorizontalDivider(
            color = Theme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            modifier = Modifier.padding(vertical = 4.dp)
        )

        Text(
            text = stringResource(Res.string.mother_info),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = isMotherDeceased,
                onCheckedChange = onToggleMotherDeceased
            )
            Text(
                text = stringResource(Res.string.mother_deceased),
                style = Theme.typography.bodyMedium,
                color = Theme.colorScheme.onBackground,
                modifier = Modifier.clickableNoRipple { onToggleMotherDeceased(!isMotherDeceased) }
            )
        }

        AnimatedVisibility(visible = !isMotherDeceased) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = motherPhone,
                        onValueChange = onMotherPhoneChange,
                        labelText = stringResource(Res.string.mother_phone),
                        modifier = Modifier.weight(1f),
                        errorText = motherPhoneError,
                        prefixText = if (!isRtl && !motherPhone.startsWith("+")) { "+2" } else null,
                        suffixText = if (isRtl && !motherPhone.startsWith("+")) { "+2" } else null,
                        singleLine = true,
                        textStyle = Theme.typography.bodyLarge.copy(
                            textDirection = TextDirection.Ltr
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = if (isRtl && onCopyMotherPhone != null && motherPhone.isNotBlank()) painterResource(Res.drawable.ic_copy) else null,
                        onLeadingIconClick = if (isRtl) onCopyMotherPhone else null,
                        trailingIcon = if (!isRtl && onCopyMotherPhone != null && motherPhone.isNotBlank()) painterResource(Res.drawable.ic_copy) else null,
                        onTrailingIconClick = if (!isRtl) onCopyMotherPhone else null
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickableNoRipple { onToggleMotherWhatsappSameAsPhone(!isMotherWhatsappSameAsPhone) }
                    ) {
                        Checkbox(
                            checked = isMotherWhatsappSameAsPhone,
                            onCheckedChange = onToggleMotherWhatsappSameAsPhone
                        )
                        Text(
                            text = stringResource(Res.string.whatsapp),
                            style = Theme.typography.labelSmall,
                            color = if (isMotherWhatsappSameAsPhone) Theme.colorScheme.primary else Theme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(visible = !isMotherWhatsappSameAsPhone) {
                    CustomTextField(
                        value = motherWhatsapp,
                        onValueChange = onMotherWhatsappChange,
                        labelText = stringResource(Res.string.mother_whatsapp),
                        modifier = Modifier.fillMaxWidth(),
                        errorText = motherWhatsappError,
                        prefixText = if (!isRtl && !motherWhatsapp.startsWith("+")) { "+2" } else null,
                        suffixText = if (isRtl && !motherWhatsapp.startsWith("+")) { "+2" } else null,
                        singleLine = true,
                        textStyle = Theme.typography.bodyLarge.copy(
                            textDirection = TextDirection.Ltr
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = if (isRtl && onCopyMotherWhatsapp != null && motherWhatsapp.isNotBlank()) painterResource(Res.drawable.ic_copy) else null,
                        onLeadingIconClick = if (isRtl) onCopyMotherWhatsapp else null,
                        trailingIcon = if (!isRtl && onCopyMotherWhatsapp != null && motherWhatsapp.isNotBlank()) painterResource(Res.drawable.ic_copy) else null,
                        onTrailingIconClick = if (!isRtl) onCopyMotherWhatsapp else null
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ParentsContactFieldsPreview() {
    Theme(darkTheme = Theme.isDarkTheme) {
        Preview(darkTheme = Theme.isDarkTheme) {
            ParentsContactFields(
                isFatherDeceased = false,
                onToggleFatherDeceased = {},
                fatherPhone = "",
                onFatherPhoneChange = {},
                fatherPhoneError = null,
                fatherWhatsapp = "",
                onFatherWhatsappChange = {},
                fatherWhatsappError = null,
                isFatherWhatsappSameAsPhone = true,
                onToggleFatherWhatsappSameAsPhone = {},
                isMotherDeceased = false,
                onToggleMotherDeceased = {},
                motherPhone = "",
                onMotherPhoneChange = {},
                motherPhoneError = null,
                motherWhatsapp = "",
                onMotherWhatsappChange = {},
                motherWhatsappError = null,
                isMotherWhatsappSameAsPhone = true,
                onToggleMotherWhatsappSameAsPhone = {}
            )
        }
    }
}
