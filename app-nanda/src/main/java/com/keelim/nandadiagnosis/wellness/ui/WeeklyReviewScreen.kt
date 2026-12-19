package com.keelim.nandadiagnosis.wellness.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.keelim.common.extensions.toUiNumber
import com.keelim.nandadiagnosis.R
import com.keelim.nandadiagnosis.wellness.WeeklyReview
import com.keelim.nandadiagnosis.wellness.domain.RoutineKind

internal enum class WeeklyReviewAction(@StringRes val labelRes: Int, val kind: RoutineKind) {
    WALK(R.string.wellness_review_action_walk, RoutineKind.RUNNING),
    WIND_DOWN(R.string.wellness_review_action_wind_down, RoutineKind.SLEEP),
    PAUSE(R.string.wellness_review_action_pause, RoutineKind.STRESS),
}

@Composable
internal fun WeeklyReviewCard(
    review: WeeklyReview?,
    privacyMode: Boolean,
    onOpenReview: () -> Unit,
) {
    WellnessSummary {
        Text(
            text = stringResource(R.string.wellness_review_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        when {
            privacyMode -> WeeklyReviewLine(stringResource(R.string.wellness_review_private))
            review == null -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            else -> {
                WeeklyReviewLine(weekRange(review))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.wellness_review_recorded_days, review.recordedDays.toUiNumber()),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    TextButton(onClick = onOpenReview) {
                        Text(
                            text = stringResource(R.string.wellness_review_open),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.padding(start = 6.dp).size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun WeeklyReviewDetails(
    review: WeeklyReview,
    onBack: () -> Unit,
    onOpenCheckIn: () -> Unit,
    onChooseAction: (WeeklyReviewAction) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding.plus(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "back") {
            TextButton(onClick = onBack) {
                Text(
                    text = stringResource(R.string.wellness_back),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        item(key = "summary") {
            InsightSectionCard(title = stringResource(R.string.wellness_review_title)) {
                WeeklyReviewLine(weekRange(review))
                if (review.hasActivity) {
                    WeeklyReviewLine(
                        stringResource(R.string.wellness_review_check_in_days, review.checkInDays.toUiNumber()),
                    )
                    WeeklyReviewLine(
                        stringResource(R.string.wellness_review_care_days, review.careCheckInDays.toUiNumber()),
                    )
                    review.mostCompletedRoutine?.let { routine ->
                        WeeklyReviewLine(
                            stringResource(
                                R.string.wellness_review_routine_completions,
                                routine.name,
                                routine.days.toUiNumber(),
                            ),
                        )
                    }
                } else {
                    WeeklyReviewLine(stringResource(R.string.wellness_review_empty))
                    Button(onClick = onOpenCheckIn) {
                        Text(
                            text = stringResource(R.string.wellness_review_check_in_today),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
        if (review.hasActivity) {
            item(key = "actions") {
                InsightSectionCard(title = stringResource(R.string.wellness_review_choose_action)) {
                    WeeklyReviewAction.entries.forEach { action ->
                        OutlinedButton(
                            onClick = { onChooseAction(action) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(action.labelRes),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun weekRange(review: WeeklyReview): String = stringResource(
    R.string.wellness_plan_week_range,
    WellnessUiFormat.date(review.startDate),
    WellnessUiFormat.date(review.endDate),
)

@Composable
private fun WeeklyReviewLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
