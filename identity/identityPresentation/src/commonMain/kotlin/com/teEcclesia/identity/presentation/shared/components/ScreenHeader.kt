package com.teEcclesia.identity.presentation.shared.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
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
    onClickBack: () -> Unit,
    modifier: Modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    subtitle: String? = null,
    onAddClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onClickBack) {
            Icon(
                painter = painterResource(Res.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = Theme.colorScheme.onBackground
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = title,
                style = Theme.typography.titleMedium,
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
                    contentDescription = "Add",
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
