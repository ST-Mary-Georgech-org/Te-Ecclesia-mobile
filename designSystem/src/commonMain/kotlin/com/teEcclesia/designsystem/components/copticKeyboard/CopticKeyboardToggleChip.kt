package com.teEcclesia.designsystem.components.copticKeyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.modifier.clickableNoRipple
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.rememberCopticFontFamily
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.coptic_keyboard_space_label

@Composable
fun CopticKeyboardToggleChip(
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Theme.colorScheme
    val copticFontFamily = rememberCopticFontFamily()

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isActive) colors.primary else colors.primary.copy(alpha = 0.12f)
            )
            .border(
                width = 1.dp,
                color = if (isActive) colors.primary else colors.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickableNoRipple(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "\u2C80",
            style = Theme.typography.labelLarge.copy(fontFamily = copticFontFamily),
            color = if (isActive) colors.onPrimary else colors.primary
        )
        Text(
            text = stringResource(Res.string.coptic_keyboard_space_label),
            style = Theme.typography.labelMedium,
            color = if (isActive) colors.onPrimary else colors.primary
        )
    }
}

@Preview
@Composable
private fun CopticKeyboardToggleChipPreview() {
    Theme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CopticKeyboardToggleChip(isActive = false, onClick = {})
            CopticKeyboardToggleChip(isActive = true, onClick = {})
        }
    }
}
