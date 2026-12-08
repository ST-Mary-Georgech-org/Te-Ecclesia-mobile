package com.teEcclesia.designsystem.components.header

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.icon.IconButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.Preview
import org.jetbrains.compose.resources.painterResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_arrow_back
import teecclesia.designsystem.generated.resources.ic_plus

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    onClickBack: (() -> Unit)? = null,
    subtitle: String? = null,
    onAddClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onClickBack != null) {
            IconButton(onClick = onClickBack) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_back),
                    contentDescription = null,
                    tint = Theme.colorScheme.onBackground,
                    modifier = Modifier.graphicsLayer {
                        scaleX = if (isRtl) -1f else 1f
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = if (onClickBack != null) 8.dp else 0.dp)
        ) {
            Text(
                text = title,
                style = if (subtitle.isNullOrBlank()) Theme.typography.titleLarge else Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (onAddClick != null) {
            IconButton(onClick = onAddClick) {
                Icon(
                    painter = painterResource(Res.drawable.ic_plus),
                    contentDescription = null,
                    tint = Theme.colorScheme.primary
                )
            }
        } else if (trailingContent != null) {
            trailingContent()
        }
    }
}

@Preview
@Composable
private fun ScreenHeaderPreview() = Theme {
    Preview {
        ScreenHeader(
            title = "Title",
            subtitle = "10 items",
            onClickBack = {},
            onAddClick = {}
        )
    }
}
