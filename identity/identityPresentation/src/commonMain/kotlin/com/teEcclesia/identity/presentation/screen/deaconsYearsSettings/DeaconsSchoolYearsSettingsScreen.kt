package com.teEcclesia.identity.presentation.screen.deaconsYearsSettings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.icon.Icon
import com.teEcclesia.designsystem.components.icon.IconButton
import com.teEcclesia.designsystem.components.indicator.PullToRefresh
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.Preview
import com.teEcclesia.designsystem.utils.pagination.PaginationTrigger
import com.teEcclesia.identity.presentation.screen.areaSuggestion.components.AreaSuggestionsCardShimmer
import com.teEcclesia.identity.presentation.screen.deaconsYearsSettings.components.AddEditDeaconsSchoolYearSheet
import com.teEcclesia.identity.presentation.screen.deaconsYearsSettings.components.DeleteDeaconsSchoolYearConfirmSheet
import com.teEcclesia.identity.presentation.shared.components.ScreenHeader
import com.teEcclesia.lookups.domain.model.LookupResponse
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.deacons_school_year
import teecclesia.designsystem.generated.resources.failed_to_load_school_years
import teecclesia.designsystem.generated.resources.ic_close
import teecclesia.designsystem.generated.resources.ic_edit
import teecclesia.designsystem.generated.resources.ic_search
import teecclesia.designsystem.generated.resources.manage_deacons_school_years
import teecclesia.designsystem.generated.resources.no_years_found
import teecclesia.designsystem.generated.resources.retry
import teecclesia.designsystem.generated.resources.search_years_hint

@Composable
fun DeaconsSchoolYearsSettingsScreen(
    viewModel: DeaconsSchoolYearsSettingsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    DeaconsSchoolYearsSettingsContent(
        state = state,
        listener = viewModel
    )
}

@Composable
private fun DeaconsSchoolYearsSettingsContent(
    state: DeaconsSchoolYearsSettingsUiState,
    listener: DeaconsSchoolYearsSettingsInteractionListener
) {
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = stringResource(Res.string.manage_deacons_school_years),
            subtitle = "${state.totalSize} ${stringResource(Res.string.deacons_school_year)}",
            onClickBack = listener::onClickBack,
            onAddClick = listener::onClickAddYear
        )

        CustomTextField(
            value = state.searchQuery,
            shape = RoundedCornerShape(28.dp),
            onValueChange = listener::onSearchQueryChanged,
            labelText = stringResource(Res.string.search_years_hint),
            leadingIcon = painterResource(Res.drawable.ic_search),
            backgroundColor = Theme.colorScheme.background,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        PullToRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = listener::onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            ) {
                if (state.isLoading) {
                    items(6) {
                        AreaSuggestionsCardShimmer()
                    }
                } else if (state.isLoadFailed) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(Res.string.failed_to_load_school_years),
                                style = Theme.typography.bodyLarge,
                                color = Theme.colorScheme.error,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            AppButton(
                                type = AppButtonType.Primary,
                                text = stringResource(Res.string.retry),
                                onClick = listener::onRetryLoad
                            )
                        }
                    }
                } else if (state.years.isEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(200.dp))
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(Res.string.no_years_found),
                                style = Theme.typography.bodyMedium,
                                color = Theme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(state.years, key = { it.id }) { year ->
                        YearCard(
                            year = year,
                            onClick = { listener.onClickYear(year) },
                            onEdit = { listener.onClickEditYear(year) },
                            onDelete = { listener.onClickDeleteYear(year) }
                        )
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

        AddEditDeaconsSchoolYearSheet(state = state, listener = listener)
        DeleteDeaconsSchoolYearConfirmSheet(state = state, listener = listener)

        PaginationTrigger(
            list = state.years,
            listState = listState,
            remainingItemsToLoadNextPage = 5,
            loadNextItems = listener::onLoadMore
        )
    }
}

@Composable
private fun YearCard(
    year: LookupResponse,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Theme.colorScheme.surfaceContainerHighest
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = year.name,
                    style = Theme.typography.titleMedium,
                    color = Theme.colorScheme.onSurface
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_edit),
                        contentDescription = "Edit year",
                        tint = Theme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = "Delete year",
                        tint = Theme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DeaconsSchoolYearsSettingsScreenPreview() = Theme {
    Preview {
        DeaconsSchoolYearsSettingsContent(
            state = DeaconsSchoolYearsSettingsUiState(
                years = listOf(
                    LookupResponse(1, "السنة الأولى", emptyList()),
                    LookupResponse(2, "السنة الثانية", emptyList()),
                    LookupResponse(3, "السنة الثالثة", emptyList())
                ),
                isLoading = false,
                isPagingLoading = false,
                totalSize = 3
            ),
            listener = object : DeaconsSchoolYearsSettingsInteractionListener {
                override fun onLoadMore() {}
                override fun onSearchQueryChanged(query: String) {}
                override fun onClickAddYear() {}
                override fun onYearNameChanged(name: String) {}
                override fun onClickYear(year: LookupResponse) {}
                override fun onClickEditYear(year: LookupResponse) {}
                override fun onClickDeleteYear(year: LookupResponse) {}
                override fun onClickSaveYear() {}
                override fun onConfirmYearDelete() {}
                override fun onDismissSheet() {}
                override fun onDismissConfirmDialog() {}
                override fun onClickBack() {}
                override fun onRetryLoad() {}
                override fun onRefresh() {}
            }
        )
    }
}
