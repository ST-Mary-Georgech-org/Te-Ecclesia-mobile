package com.teEcclesia.identity.presentation.screen.adminControl

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.teEcclesia.designsystem.components.badge.Badge
import com.teEcclesia.designsystem.components.badge.NotificationBellButton
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.preview.PreviewThemes
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.academic_year
import teecclesia.designsystem.generated.resources.add_new_user
import teecclesia.designsystem.generated.resources.add_new_user_desc
import teecclesia.designsystem.generated.resources.admin_control
import teecclesia.designsystem.generated.resources.attendance
import teecclesia.designsystem.generated.resources.deletion_requests
import teecclesia.designsystem.generated.resources.edit
import teecclesia.designsystem.generated.resources.edit_area_suggestions
import teecclesia.designsystem.generated.resources.exam_managers
import teecclesia.designsystem.generated.resources.exam_managers_desc
import teecclesia.designsystem.generated.resources.ic_arrow_right
import teecclesia.designsystem.generated.resources.ic_bell
import teecclesia.designsystem.generated.resources.ic_calendar
import teecclesia.designsystem.generated.resources.ic_document
import teecclesia.designsystem.generated.resources.ic_edit
import teecclesia.designsystem.generated.resources.ic_folder
import teecclesia.designsystem.generated.resources.ic_plus
import teecclesia.designsystem.generated.resources.ic_school
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.ic_trash
import teecclesia.designsystem.generated.resources.manage_deacons_school_levels
import teecclesia.designsystem.generated.resources.manage_deacons_school_years
import teecclesia.designsystem.generated.resources.materials_storage_usage
import teecclesia.designsystem.generated.resources.materials_storage_usage_desc
import teecclesia.designsystem.generated.resources.quick_actions
import teecclesia.designsystem.generated.resources.search_users
import teecclesia.designsystem.generated.resources.search_users_desc
import teecclesia.designsystem.generated.resources.send_notification
import teecclesia.designsystem.generated.resources.system_settings
import teecclesia.designsystem.generated.resources.system_settings_desc
import teecclesia.designsystem.generated.resources.user_management
import teecclesia.designsystem.generated.resources.user_management_desc
import teecclesia.designsystem.generated.resources.deacons_school_details
import teecclesia.designsystem.generated.resources.deacons_school_desc

@Composable
fun AdminControlScreen(
    viewModel: AdminControlViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.loadUnreadNotificationsCount()
            viewModel.loadDeletionRequestsCount()
            viewModel.loadAcademicYear()
        }
    }

    AdminControlContent(
        state = state,
        listener = viewModel
    )
}

@Composable
private fun AdminControlContent(
    state: AdminControlUiState,
    listener: AdminControlInteractionListener,
    modifier: Modifier = Modifier
) {
    PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = listener::onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AdminControlHeader(
                unreadNotificationsCount = state.unreadNotificationsCount,
                onClickNotifications = listener::onClickNotifications
            )

            Spacer(modifier = Modifier.height(20.dp))

            AcademicYearCard(
                academicYear = state.currentAcademicYear,
                onEditClick = listener::onClickEditAcademicYear
            )

            Spacer(modifier = Modifier.height(20.dp))

            QuickActionsSection(
                deletionRequestsCount = state.deletionRequestsCount,
                onClickSendNotification = listener::onClickSendNotification,
                onClickDeletionRequests = listener::onClickDeletionRequests
            )

            Spacer(modifier = Modifier.height(24.dp))

            DashboardSection(
                title = stringResource(Res.string.user_management),
                description = stringResource(Res.string.user_management_desc)
            ) {
                DashboardItemRow(
                    icon = painterResource(Res.drawable.ic_search),
                    title = stringResource(Res.string.search_users),
                    description = stringResource(Res.string.search_users_desc),
                    onClick = listener::onClickSearchUsers
                )

                DashboardItemRow(
                    icon = painterResource(Res.drawable.ic_plus),
                    title = stringResource(Res.string.add_new_user),
                    description = stringResource(Res.string.add_new_user_desc),
                    onClick = listener::onClickAddUser
                )

                DashboardItemRow(
                    icon = painterResource(Res.drawable.ic_document),
                    title = stringResource(Res.string.attendance),
                    onClick = listener::onClickAttendance
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            DashboardSection(
                title = stringResource(Res.string.deacons_school_details),
                description = stringResource(Res.string.deacons_school_desc)
            ) {
                DashboardItemRow(
                    icon = painterResource(Res.drawable.ic_school),
                    title = stringResource(Res.string.manage_deacons_school_levels),
                    onClick = listener::onClickManageDeaconsLevels
                )

                DashboardItemRow(
                    icon = painterResource(Res.drawable.ic_calendar),
                    title = stringResource(Res.string.manage_deacons_school_years),
                    onClick = listener::onClickManageDeaconsYears
                )

                DashboardItemRow(
                    icon = painterResource(Res.drawable.ic_document),
                    title = stringResource(Res.string.exam_managers),
                    description = stringResource(Res.string.exam_managers_desc),
                    onClick = listener::onClickExamManagers
                )

                DashboardItemRow(
                    icon = painterResource(Res.drawable.ic_folder),
                    title = stringResource(Res.string.materials_storage_usage),
                    description = stringResource(Res.string.materials_storage_usage_desc),
                    onClick = listener::onClickMaterialsStorage
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            DashboardSection(
                title = stringResource(Res.string.system_settings),
                description = stringResource(Res.string.system_settings_desc)
            ) {
                DashboardItemRow(
                    icon = painterResource(Res.drawable.ic_edit),
                    title = stringResource(Res.string.edit_area_suggestions),
                    onClick = listener::onClickEditSuggestions
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun AdminControlHeader(
    unreadNotificationsCount: Long,
    onClickNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(Res.string.admin_control),
                style = Theme.typography.headlineMedium,
                color = Theme.colorScheme.onBackground
            )
        }

        NotificationBellButton(
            unreadCount = unreadNotificationsCount,
            onClick = onClickNotifications
        )
    }
}

@Composable
private fun AcademicYearCard(
    academicYear: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Theme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Theme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_calendar),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = Theme.colorScheme.onPrimaryContainer
                    )
                }

                Column {
                    Text(
                        text = stringResource(Res.string.academic_year),
                        style = Theme.typography.labelMedium,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = academicYear.ifBlank { "—" },
                        style = Theme.typography.titleLarge,
                        color = Theme.colorScheme.onBackground
                    )
                }
            }

            AppButton(
                type = AppButtonType.Secondary,
                onClick = onEditClick,
                text = stringResource(Res.string.edit)
            )
        }
    }
}

@Composable
private fun QuickActionsSection(
    deletionRequestsCount: Long,
    onClickSendNotification: () -> Unit,
    onClickDeletionRequests: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.quick_actions),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionTile(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                icon = painterResource(Res.drawable.ic_bell),
                title = stringResource(Res.string.send_notification),
                iconBackgroundColor = Theme.colorScheme.primary.copy(alpha = 0.12f),
                iconTint = Theme.colorScheme.primary,
                onClick = onClickSendNotification
            )

            QuickActionTile(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                icon = painterResource(Res.drawable.ic_trash),
                title = stringResource(Res.string.deletion_requests),
                badgeCount = deletionRequestsCount,
                iconBackgroundColor = Theme.colorScheme.error.copy(alpha = 0.12f),
                iconTint = Theme.colorScheme.error,
                onClick = onClickDeletionRequests
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: Painter,
    title: String,
    iconBackgroundColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Long = 0
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Theme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(iconBackgroundColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = iconTint
                    )
                }

                if (badgeCount > 0) {
                    Badge(
                        containerColor = Theme.colorScheme.error
                    ) {
                        Text(
                            text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                            style = Theme.typography.labelSmall,
                            color = Theme.colorScheme.onError
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun DashboardSection(
    title: String,
    description: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = Theme.typography.titleMedium,
                color = Theme.colorScheme.onBackground
            )
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = Theme.colorScheme.surfaceContainerHighest,
            border = BorderStroke(1.dp, Theme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun DashboardItemRow(
    icon: Painter,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Theme.colorScheme.primary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Theme.colorScheme.primary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = Theme.typography.titleSmall,
                    color = Theme.colorScheme.onBackground
                )
                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Icon(
            painter = painterResource(Res.drawable.ic_arrow_right),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = Theme.colorScheme.onSurfaceVariant
        )
    }
}

@PreviewThemes
@Composable
private fun AdminControlContentPreview() = Theme {
    AdminControlContent(
        state = AdminControlUiState(
            currentAcademicYear = "2025 / 2026",
            deletionRequestsCount = 3,
            unreadNotificationsCount = 5
        ),
        listener = object : AdminControlInteractionListener {
            override fun onClickNotifications() {}
            override fun onClickEditAcademicYear() {}
            override fun onClickSendNotification() {}
            override fun onClickDeletionRequests() {}
            override fun onClickSearchUsers() {}
            override fun onClickAddUser() {}
            override fun onClickManageDeaconsLevels() {}
            override fun onClickManageDeaconsYears() {}
            override fun onClickExamManagers() {}
            override fun onClickMaterialsStorage() {}
            override fun onClickEditSuggestions() {}
            override fun onClickAttendance() {}
            override fun onRefresh() {}
        }
    )
}
