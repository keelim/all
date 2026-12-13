package com.keelim.nandadiagnosis.wellness.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.trace
import com.keelim.common.extensions.toUiNumber
import com.keelim.model.wellness.DailyCheckIn
import com.keelim.nandadiagnosis.R
import com.keelim.nandadiagnosis.wellness.WellnessUiState
import com.keelim.nandadiagnosis.wellness.domain.InsightCalculator
import com.keelim.nandadiagnosis.wellness.summarizePreviousWeek
import java.time.LocalDate

internal enum class ConditionMetric { SLEEP, STRESS, ENERGY, DESIRE, CONFIDENCE }

@Composable
internal fun InsightsScreen(
    uiState: WellnessUiState,
    privacyMode: Boolean,
    isActive: Boolean,
    onOpenCheckIn: () -> Unit,
    onChooseAction: (WeeklyReviewAction) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) = trace("InsightsScreen") {
    var periodDays by rememberSaveable { mutableIntStateOf(7) }
    var metric by rememberSaveable { mutableStateOf(ConditionMetric.SLEEP) }
    var showTrendValues by rememberSaveable(privacyMode) { mutableStateOf(false) }
    var showWeeklyReview by rememberSaveable(privacyMode) { mutableStateOf(false) }
    val insightsListState = rememberLazyListState()
    val today = LocalDate.now()
    val review = if (privacyMode || uiState.isLoading) {
        null
    } else {
        remember(today, uiState.checkIns, uiState.careCheckIns, uiState.routines, uiState.completions) {
            summarizePreviousWeek(
                today = today,
                checkIns = uiState.checkIns,
                careCheckIns = uiState.careCheckIns,
                routines = uiState.routines,
                completions = uiState.completions,
            )
        }
    }
    BackHandler(enabled = isActive && showWeeklyReview && review != null) { showWeeklyReview = false }
    if (showWeeklyReview && review != null) {
        WeeklyReviewDetails(
            review = review,
            onBack = { showWeeklyReview = false },
            onOpenCheckIn = {
                showWeeklyReview = false
                onOpenCheckIn()
            },
            onChooseAction = { action ->
                showWeeklyReview = false
                onChooseAction(action)
            },
            contentPadding = contentPadding,
        )
        return@trace
    }
    val checkInsByDate = remember(uiState.checkIns) { uiState.checkIns.associateBy { it.localDate } }
    val trendDates = remember(today, periodDays) {
        List(periodDays) { index -> today.minusDays((periodDays - 1 - index).toLong()) }
    }
    val trendRecords = remember(trendDates, checkInsByDate) {
        trendDates.map { checkInsByDate[it.toString()] }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = insightsListState,
        contentPadding = contentPadding.plus(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "insightsHeader") {
            Text(
                text = stringResource(R.string.wellness_insights_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item(key = "weeklyReview") {
            WeeklyReviewCard(
                review = review,
                privacyMode = privacyMode,
                onOpenReview = { showWeeklyReview = true },
            )
        }
        item(key = "recentRecords") {
            InsightSectionCard(title = stringResource(R.string.wellness_recent_records_title)) {
                WellnessRecordHistory(today, checkInsByDate, uiState.careCheckIns, privacyMode)
            }
        }
        item(key = "conditionTrend") {
            InsightSectionCard(title = stringResource(R.string.wellness_condition_trend)) {
                if (privacyMode) {
                    Text(
                        text = stringResource(R.string.wellness_chart_private),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    return@InsightSectionCard
                }
                Row(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(7, 28).forEach { days ->
                        ChoiceSegment(
                            label = stringResource(
                                if (days == 7) R.string.wellness_period_seven else R.string.wellness_period_twenty_eight,
                            ),
                            selected = periodDays == days,
                            onClick = { periodDays = days },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ConditionMetric.entries.forEach { option ->
                        FilterChip(
                            selected = metric == option,
                            shape = CircleShape,
                            onClick = { metric = option },
                            modifier = Modifier.semantics {
                                role = Role.RadioButton
                                selected = metric == option
                            },
                            border = BorderStroke(
                                1.dp,
                                if (metric == option) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            label = {
                                Text(
                                    text = metricLabel(option),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (metric == option) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                        )
                    }
                }
                val values = remember(trendRecords, metric) { trendRecords.map { it?.valueFor(metric) } }
                val recordCount = values.count { it != null }
                if (recordCount < 2) {
                    Text(
                        text = stringResource(R.string.wellness_insights_not_enough),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    ConditionChart(values)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = WellnessUiFormat.date(trendDates.first()),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = WellnessUiFormat.date(trendDates.last()),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.wellness_chart_summary,
                            recordCount.toUiNumber(),
                            metricLabel(metric),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (recordCount > 0) {
                    TextButton(modifier = Modifier.fillMaxWidth(), onClick = { showTrendValues = !showTrendValues }) {
                        Text(
                            text = stringResource(
                                if (showTrendValues) R.string.wellness_hide_trend_values
                                else R.string.wellness_show_trend_values,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (showTrendValues) {
                        trendDates.zip(values).asReversed().forEach { (date, value) ->
                            WellnessRecordValue(
                                label = WellnessUiFormat.date(date),
                                value = value?.toUiNumber()
                                    ?: stringResource(R.string.wellness_record_missing),
                            )
                        }
                    }
                }
            }
        }
        if (!privacyMode) {
            item(key = "patterns") {
                val insight = InsightCalculator.firstPattern(trendRecords.filterNotNull())
                InsightSectionCard(title = stringResource(R.string.wellness_patterns_title)) {
                    Text(
                        text = if (insight == null) {
                            stringResource(R.string.wellness_patterns_empty)
                        } else {
                            stringResource(
                                R.string.wellness_insight_sleep_energy,
                                insight.sampleDays.toUiNumber(),
                            )
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
internal fun InsightSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            content()
        }
    }
}

@Composable
private fun ConditionChart(values: List<Int?>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(values) {
        reveal.snapTo(0f)
        reveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(480, easing = FastOutSlowInEasing),
        )
    }
    val surface = MaterialTheme.colorScheme.surface
    Row(
        modifier = Modifier.fillMaxWidth().height(164.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            for (score in 5 downTo 1) {
                Text(
                    text = score.toUiNumber(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        val insetY = with(LocalDensity.current) { MaterialTheme.typography.labelMedium.lineHeight.toDp() / 2 }
        Canvas(Modifier.weight(1f).fillMaxHeight().padding(vertical = insetY)) {
            val inset = 5.dp.toPx()
            repeat(5) { index ->
                val y = size.height * index / 4f
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }
            clipRect(top = -inset, bottom = size.height + inset, right = size.width * reveal.value) {
                // A missing day breaks the line.
                fun point(index: Int): Offset? = values[index]?.let { value ->
                    Offset(
                        x = inset + (size.width - 2 * inset) * index / values.lastIndex,
                        y = size.height * (5 - value) / 4f,
                    )
                }
                for (index in 1 until values.size) {
                    val start = point(index - 1)
                    val end = point(index)
                    if (start != null && end != null) {
                        drawLine(lineColor, start, end, strokeWidth = if (values.size > 14) 2.dp.toPx() else 3.dp.toPx())
                    }
                }
                values.indices.forEach { index ->
                    val center = point(index) ?: return@forEach
                    val radius = if (values.size > 14) 3.dp.toPx() else 5.dp.toPx()
                    drawCircle(lineColor, radius = radius, center = center)
                    drawCircle(surface, radius = radius * 0.5f, center = center)
                }
            }
        }
    }
}

@Composable
internal fun metricLabel(metric: ConditionMetric): String =
    stringResource(
        when (metric) {
            ConditionMetric.SLEEP -> R.string.wellness_condition_sleep
            ConditionMetric.STRESS -> R.string.wellness_condition_stress
            ConditionMetric.ENERGY -> R.string.wellness_condition_energy
            ConditionMetric.DESIRE -> R.string.wellness_condition_desire
            ConditionMetric.CONFIDENCE -> R.string.wellness_condition_confidence
        },
    )

internal fun DailyCheckIn.valueFor(metric: ConditionMetric): Int =
    when (metric) {
        ConditionMetric.SLEEP -> sleep
        ConditionMetric.STRESS -> stress
        ConditionMetric.ENERGY -> energy
        ConditionMetric.DESIRE -> desire
        ConditionMetric.CONFIDENCE -> confidence
    }
