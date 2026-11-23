package com.teEcclesia.designsystem.components.badge

import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.icon.IconButton
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import org.jetbrains.compose.resources.painterResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_bell

@Composable
fun NotificationBellButton(
    unreadCount: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BadgedBox(
        modifier = modifier,
        badge = {
            if (unreadCount > 0) {
                Badge(
                    modifier = Modifier.offset(x = (-6).dp, y = 6.dp)
                ) {
                    Text(
                        text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                        style = Theme.typography.labelSmall,
                        color = Theme.colorScheme.onError
                    )
                }
            }
        }
    ) {
        IconButton(onClick = onClick) {
            Icon(
                painter = painterResource(Res.drawable.ic_bell),
                contentDescription = "Notifications",
                tint = Theme.colorScheme.onBackground
            )
        }
    }
}
