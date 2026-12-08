package com.teEcclesia.identity.presentation.screen.attendance.myAttendance.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.identity.presentation.screen.attendance.myAttendance.MyAttendanceMemberUi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.ic_profile_image_placeholder
import teecclesia.designsystem.generated.resources.me
import teecclesia.designsystem.generated.resources.parent_me_format

@Composable
fun AttendanceMemberCard(
    member: MyAttendanceMemberUi,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.outline
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val backgroundColor = if (isSelected) {
        Theme.colorScheme.primary.copy(alpha = 0.08f)
    } else {
        Theme.colorScheme.surface
    }

    val displayName = if (member.isParent) {
        if (member.name.isNotBlank()) {
            stringResource(Res.string.parent_me_format, member.name)
        } else {
            stringResource(Res.string.me)
        }
    } else {
        member.name
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!member.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = member.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
            )
        } else {
            Icon(
                painter = painterResource(Res.drawable.ic_profile_image_placeholder),
                contentDescription = null,
                tint = Theme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Theme.colorScheme.secondaryContainer)
                    .padding(6.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = displayName,
            style = Theme.typography.titleMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) Theme.colorScheme.primary else Theme.colorScheme.onSurface
        )
    }
}

@PreviewLightDark
@Composable
private fun AttendanceMemberCardPreview() = Theme {
    AttendanceMemberCard(
        member = MyAttendanceMemberUi(
            id = null,
            name = "يوسف",
            imageUrl = null,
            isParent = true
        ),
        isSelected = true,
        onClick = {}
    )
}
