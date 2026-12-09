package com.teEcclesia.exams.presentation.screen.adminExamInsights.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.teEcclesia.designsystem.components.button.AppButton
import com.teEcclesia.designsystem.components.button.AppButtonSize
import com.teEcclesia.designsystem.components.button.AppButtonType
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.domain.model.ExamInsights
import com.teEcclesia.exams.domain.model.ExamType
import com.teEcclesia.exams.domain.model.ResultVisibilityMode
import com.teEcclesia.exams.domain.model.ScoreDistributionBucket
import com.teEcclesia.exams.presentation.screen.adminExamInsights.toLabelResource
import com.teEcclesia.exams.presentation.shared.components.ExamTagBadge
import com.teEcclesia.exams.presentation.shared.mapper.formatScore
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.insights_absent_count
import teecclesia.designsystem.generated.resources.insights_average_score
import teecclesia.designsystem.generated.resources.insights_bucket_count_percent
import teecclesia.designsystem.generated.resources.insights_default_passing_note
import teecclesia.designsystem.generated.resources.insights_eligible_count
import teecclesia.designsystem.generated.resources.insights_graded_count
import teecclesia.designsystem.generated.resources.insights_highest_lowest
import teecclesia.designsystem.generated.resources.insights_median_score
import teecclesia.designsystem.generated.resources.insights_not_submitted_count
import teecclesia.designsystem.generated.resources.insights_pass_rate
import teecclesia.designsystem.generated.resources.insights_pending_review_count
import teecclesia.designsystem.generated.resources.insights_score_distribution
import teecclesia.designsystem.generated.resources.passing_score_value
import teecclesia.designsystem.generated.resources.publish_results_action
import teecclesia.designsystem.generated.resources.results_hidden_banner
import teecclesia.designsystem.generated.resources.results_published_banner
import teecclesia.designsystem.generated.resources.update_publish_settings

@Composable
fun InsightsTabContent(
    insights: ExamInsights,
    onClickPublishOrEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PublishStatusBanner(
            insights = insights,
            onClickAction = onClickPublishOrEdit
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Theme.colorScheme.surface)
                .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(
                    Res.string.passing_score_value,
                    "${insights.passingScore.formatScore()} / ${insights.totalScore.formatScore()}"
                ),
                style = Theme.typography.titleSmall,
                color = Theme.colorScheme.onBackground
            )
            if (insights.usingDefaultPassingScore) {
                Text(
                    text = stringResource(Res.string.insights_default_passing_note),
                    style = Theme.typography.bodySmall,
                    color = Theme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightsKpiCard(
                label = stringResource(Res.string.insights_eligible_count),
                value = insights.eligibleCount.toString(),
                accentColor = Theme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            InsightsKpiCard(
                label = stringResource(Res.string.insights_graded_count),
                value = insights.gradedCount.toString(),
                accentColor = Theme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightsKpiCard(
                label = stringResource(Res.string.insights_pending_review_count),
                value = insights.pendingReviewCount.toString(),
                accentColor = Theme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            InsightsKpiCard(
                label = stringResource(Res.string.insights_absent_count),
                value = insights.absentCount.toString(),
                accentColor = Theme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightsKpiCard(
                label = stringResource(Res.string.insights_not_submitted_count),
                value = insights.notSubmittedCount.toString(),
                accentColor = Theme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            val passRateText = insights.passRatePercentage?.let { "${it.formatScore()}%" } ?: "-"
            InsightsKpiCard(
                label = stringResource(Res.string.insights_pass_rate),
                value = passRateText,
                accentColor = Theme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val avgText = insights.averageScore?.let { score ->
                val pct = insights.averagePercentage?.let { " (${it.formatScore()}%)" }.orEmpty()
                "${score.formatScore()}$pct"
            } ?: "-"
            InsightsKpiCard(
                label = stringResource(Res.string.insights_average_score),
                value = avgText,
                accentColor = Theme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            InsightsKpiCard(
                label = stringResource(Res.string.insights_median_score),
                value = insights.medianScore?.formatScore() ?: "-",
                accentColor = Theme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        val highest = insights.highestScore
        val lowest = insights.lowestScore
        val highLowText = if (highest != null && lowest != null) {
            "${highest.formatScore()} / ${lowest.formatScore()}"
        } else {
            "-"
        }
        InsightsKpiCard(
            label = stringResource(Res.string.insights_highest_lowest),
            value = highLowText,
            accentColor = Theme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth()
        )

        if (insights.scoreDistribution.isNotEmpty()) {
            ScoreDistributionCard(buckets = insights.scoreDistribution)
        }
    }
}

@Composable
private fun PublishStatusBanner(
    insights: ExamInsights,
    onClickAction: () -> Unit
) {
    val isPublished = insights.resultsPublished
    val containerColor = if (isPublished) {
        Theme.colorScheme.secondary.copy(alpha = 0.1f)
    } else {
        Theme.colorScheme.surfaceVariant
    }
    val borderColor = if (isPublished) {
        Theme.colorScheme.secondary.copy(alpha = 0.35f)
    } else {
        Theme.colorScheme.outlineVariant
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    if (isPublished) {
                        Res.string.results_published_banner
                    } else {
                        Res.string.results_hidden_banner
                    }
                ),
                style = Theme.typography.titleSmall,
                color = if (isPublished) Theme.colorScheme.secondary else Theme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            if (isPublished) {
                ExamTagBadge(
                    text = stringResource(insights.resultVisibilityMode.toLabelResource()),
                    color = Theme.colorScheme.secondary
                )
            }
        }

        AppButton(
            type = if (isPublished) AppButtonType.Secondary else AppButtonType.Primary,
            size = AppButtonSize.Small,
            text = stringResource(
                if (isPublished) {
                    Res.string.update_publish_settings
                } else {
                    Res.string.publish_results_action
                }
            ),
            onClick = onClickAction,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun InsightsKpiCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = Theme.typography.bodySmall,
            color = Theme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = Theme.typography.titleLarge,
            color = accentColor
        )
    }
}

@Composable
private fun ScoreDistributionCard(
    buckets: List<ScoreDistributionBucket>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.colorScheme.surface)
            .border(1.dp, Theme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.insights_score_distribution),
            style = Theme.typography.titleMedium,
            color = Theme.colorScheme.onBackground
        )

        buckets.forEach { bucket ->
            val fraction = (bucket.percentage / 100.0).toFloat().coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bucket.label,
                        style = Theme.typography.bodyMedium,
                        color = Theme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(
                            Res.string.insights_bucket_count_percent,
                            bucket.count,
                            bucket.percentage.formatScore()
                        ),
                        style = Theme.typography.bodySmall,
                        color = Theme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Theme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(5.dp))
                            .background(Theme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun InsightsTabContentPreview() {
    Theme {
        InsightsTabContent(
            insights = ExamInsights(
                examId = 1L,
                examTitle = "امتحان الألحان",
                examType = ExamType.DIRECT_GRADE,
                levelName = "المستوى الأول",
                totalScore = 20.0,
                passingScore = 10.0,
                usingDefaultPassingScore = true,
                resultsPublished = true,
                resultsPublishedAt = null,
                resultVisibilityMode = ResultVisibilityMode.SCORE_ONLY,
                showCorrectAnswers = false,
                eligibleCount = 40,
                submittedOnlineCount = 0,
                directGradedCount = 34,
                gradedCount = 34,
                pendingReviewCount = 0,
                inProgressCount = 0,
                absentCount = 3,
                notSubmittedCount = 3,
                archivedCount = 0,
                averageScore = 15.8,
                averagePercentage = 79.0,
                medianScore = 16.0,
                highestScore = 20.0,
                lowestScore = 8.0,
                passedCount = 30,
                failedCount = 4,
                passRatePercentage = 88.2,
                scoreDistribution = listOf(
                    ScoreDistributionBucket("0-49%", 0, 49, 4, 11.8),
                    ScoreDistributionBucket("50-64%", 50, 64, 5, 14.7),
                    ScoreDistributionBucket("65-74%", 65, 74, 7, 20.6),
                    ScoreDistributionBucket("75-84%", 75, 84, 8, 23.5),
                    ScoreDistributionBucket("85-100%", 85, 100, 10, 29.4)
                )
            ),
            onClickPublishOrEdit = {}
        )
    }
}
