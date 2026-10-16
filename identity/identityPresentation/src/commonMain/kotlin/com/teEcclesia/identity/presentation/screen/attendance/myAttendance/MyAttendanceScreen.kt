package com.teEcclesia.identity.presentation.screen.attendance.myAttendance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.identity.domain.model.attendance.UserAttendanceHistory
import com.teEcclesia.identity.presentation.screen.attendance.history.components.AttendanceHistoryCard
import com.teEcclesia.identity.presentation.screen.attendance.history.components.AttendanceHistoryCardShimmer
import com.teEcclesia.identity.presentation.screen.attendance.myAttendance.components.AttendanceMemberCard
import com.teEcclesia.shared.domain.utils.getNow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.my_attendance
import teecclesia.designsystem.generated.resources.no_attendance_history_found

@Composable
fun MyAttendanceScreen(
    viewModel: MyAttendanceViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = viewModel::onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        MyAttendanceContent(
            state = state,
            listener = viewModel
        )
    }
}

@Composable
private fun MyAttendanceContent(
    state: MyAttendanceUiState,
    listener: MyAttendanceInteractionListener,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(Res.string.my_attendance),
                    style = Theme.typography.headlineSmall,
                    color = Theme.colorScheme.onBackground
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Theme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${state.totalItems}",
                        style = Theme.typography.titleMedium,
                        color = Theme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (state.hasMultipleMembers) {
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(
                        items = state.members,
                        key = { it.id ?: "parent" }
                    ) { member ->
                        AttendanceMemberCard(
                            member = member,
                            isSelected = member == state.selectedMember,
                            onClick = { listener.onSelectMember(member) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.isLoading && !state.isRefreshing) {
                    items(count = 6) {
                        AttendanceHistoryCardShimmer()
                    }
                } else if (state.history.isEmpty()) {
                    item(key = "empty_history") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillParentMaxHeight(0.6f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(Res.string.no_attendance_history_found),
                                style = Theme.typography.bodyMedium,
                                color = Theme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(state.history, key = { it.id }) { item ->
                        AttendanceHistoryCard(history = item)
                    }

                    if (state.isPagingLoading) {
                        item(key = "paging_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Theme.colorScheme.primary,
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        PaginationTrigger(
            list = state.history,
            listState = listState,
            remainingItemsToLoadNextPage = 5,
            loadNextItems = listener::onLoadMore
        )
    }
}

@PreviewLightDark
@Composable
private fun MyAttendancePreview() = Theme {
    MyAttendanceContent(
        state = MyAttendanceUiState(
            members = listOf(
                MyAttendanceMemberUi(id = null, name = "يوسف", imageUrl = null, isParent = true),
                MyAttendanceMemberUi(id = "1", name = "جورج يوسف", imageUrl = null, isParent = false),
                MyAttendanceMemberUi(id = "2", name = "مارينا يوسف", imageUrl = null, isParent = false)
            ),
            selectedMember = MyAttendanceMemberUi(id = null, name = "يوسف", imageUrl = null, isParent = true),
            totalItems = 1,
            history = listOf(
                UserAttendanceHistory(
                    id = 1,
                    eventId = 1,
                    serviceId = 1,
                    serviceName = "اجتماع إعدادي",
                    eventName = "درس الجمعة",
                    eventDate = LocalDate(2026, 9, 12),
                    startTime = LocalTime(18, 0),
                    endTime = LocalTime(20, 0),
                    registeredAt = getNow()
                )
            )
        ),
        listener = object : MyAttendanceInteractionListener {
            override fun onSelectMember(member: MyAttendanceMemberUi) {}
            override fun onRefresh() {}
            override fun onLoadMore() {}
        }
    )
}
