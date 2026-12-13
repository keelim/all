package com.keelim.nandadiagnosis.wellness.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.trace
import com.keelim.common.extensions.toUiNumber
import com.keelim.model.wellness.CareCheckIn
import com.keelim.model.wellness.CareCondition
import com.keelim.model.wellness.DailyCheckIn
import com.keelim.model.wellness.Routine
import com.keelim.nandadiagnosis.R
import com.keelim.nandadiagnosis.wellness.WellnessUiState
import com.keelim.nandadiagnosis.wellness.domain.InsightCalculator
import com.keelim.nandadiagnosis.wellness.domain.WellnessRules
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
internal fun TodayScreen(
    uiState: WellnessUiState,
    privacyMode: Boolean,
    onSaveCheckIn: (DailyCheckIn) -> Boolean,
    onSaveCareCheckIn: (CareCondition, Boolean?, Boolean?, Boolean?) -> Unit,
    onDeleteCheckIn: (String) -> Unit,
    onSetRoutineCompletion: (Routine, Boolean, Int?) -> Unit,
    showCheckIn: Boolean,
    onShowCheckInChange: (Boolean) -> Unit,
    onOpenPlan: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
    listState: LazyListState? = null,
) = trace("TodayScreen") {
    val today = remember { LocalDate.now() }
    val todayIso = today.toString()
    val todayCheckIn = uiState.checkIns.firstOrNull { it.localDate == todayIso }
    val todayCareCheckIn = uiState.careCheckIns.firstOrNull { it.localDate == todayIso }
    val todayCompletions = uiState.completions.filter { it.localDate == todayIso }
    val visibleRoutines = uiState.routines.take(3)
    val summaries = uiState.routines.map { routine ->
        WellnessRules.sevenDaySummary(
            today = today,
            createdLocalDate = runCatching {
                LocalDate.parse(routine.createdLocalDate)
            }.getOrDefault(today),
            completedLocalDates = uiState.completions
                .filter { it.routineId == routine.id }
                .mapNotNull { runCatching { LocalDate.parse(it.localDate) }.getOrNull() }
                .toSet(),
        )
    }
    val completed = summaries.sumOf { it.completedDays }
    val eligible = summaries.sumOf { it.eligibleDays }
    val progress = if (eligible == 0) 0f else completed.toFloat() / eligible
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(500),
        label = "todayWeeklyProgress",
    )
    val insight = if (privacyMode) null else InsightCalculator.firstPattern(uiState.checkIns)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val savedMessage = stringResource(R.string.wellness_checkin_saved)
    val careSavedMessage = stringResource(R.string.wellness_care_weather_saved)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = contentPadding.calculateBottomPadding()),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().consumeWindowInsets(padding),
            state = listState ?: rememberLazyListState(),
            contentPadding = contentPadding.plus(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (uiState.isLoading) {
                item(key = "loading") {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }
            item(key = "checkIn") {
                CheckInCard(
                    date = today,
                    checkIn = todayCheckIn,
                    privacyMode = privacyMode,
                    onClick = { onShowCheckInChange(true) },
                )
            }
            item(key = "careWeather") {
                CareWeatherSection(
                    date = today,
                    checkIn = todayCareCheckIn,
                    privacyMode = privacyMode,
                    onSave = { condition, sweat, friction, dryness ->
                        onSaveCareCheckIn(condition, sweat, friction, dryness)
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(careSavedMessage)
                        }
                    },
                )
            }
            item(key = "actionsTitle") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.wellness_today_actions),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(onClick = onOpenPlan) {
                        Text(
                            text = stringResource(R.string.wellness_tab_plan),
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
            if (visibleRoutines.isEmpty()) {
                item(key = "actionsEmpty") {
                    SupportingCard(stringResource(R.string.wellness_today_actions_empty))
                }
            } else {
                items(visibleRoutines, key = { it.id }) { routine ->
                    val isComplete = todayCompletions.any { it.routineId == routine.id }
                    TodayActionCard(
                        routine = routine,
                        isComplete = isComplete,
                        onToggle = {
                            onSetRoutineCompletion(routine, !isComplete, null)
                        },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            item(key = "weeklyProgress") {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.wellness_week_progress_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(
                                R.string.wellness_week_progress_value,
                                completed.toUiNumber(),
                                eligible.toUiNumber(),
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                    }
                }
            }
            if (!privacyMode) {
                item(key = "insight") {
                    SupportingCard(
                        if (insight == null) {
                            stringResource(R.string.wellness_insight_more_data)
                        } else {
                            stringResource(
                                R.string.wellness_insight_sleep_energy,
                                insight.sampleDays.toUiNumber(),
                            )
                        },
                    )
                }
            }
            if (!privacyMode && todayCheckIn?.hasDiscomfort == true) {
                item(key = "care") {
                    CareCard()
                }
            }
        }
    }

    if (showCheckIn) {
        DailyCheckInSheet(
            initial = todayCheckIn,
            onDismiss = { onShowCheckInChange(false) },
            onDelete = todayCheckIn?.let { checkIn ->
                {
                    onDeleteCheckIn(checkIn.localDate)
                    onShowCheckInChange(false)
                }
            },
            onSave = { checkIn ->
                if (onSaveCheckIn(checkIn)) {
                    onShowCheckInChange(false)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = savedMessage,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun CareWeatherSection(
    date: LocalDate,
    checkIn: CareCheckIn?,
    privacyMode: Boolean,
    onSave: (CareCondition, Boolean?, Boolean?, Boolean?) -> Unit,
) {
    var conditionName by rememberSaveable(date.toString(), privacyMode) {
        mutableStateOf(checkIn?.condition?.name.takeUnless { privacyMode })
    }
    var sweat by rememberSaveable(date.toString(), privacyMode) {
        mutableStateOf(checkIn?.sweat?.takeUnless { privacyMode } ?: false)
    }
    var friction by rememberSaveable(date.toString(), privacyMode) {
        mutableStateOf(checkIn?.friction?.takeUnless { privacyMode } ?: false)
    }
    var dryness by rememberSaveable(date.toString(), privacyMode) {
        mutableStateOf(checkIn?.dryness?.takeUnless { privacyMode } ?: false)
    }
    var hasLocalEdits by rememberSaveable(date.toString(), privacyMode) { mutableStateOf(false) }
    val selectedCondition = conditionName?.let { name ->
        CareCondition.entries.firstOrNull { it.name == name }
    }

    LaunchedEffect(checkIn, privacyMode) {
        if (!hasLocalEdits) {
            conditionName = checkIn?.condition?.name.takeUnless { privacyMode }
            sweat = checkIn?.sweat?.takeUnless { privacyMode } ?: false
            friction = checkIn?.friction?.takeUnless { privacyMode } ?: false
            dryness = checkIn?.dryness?.takeUnless { privacyMode } ?: false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SectionTitle(stringResource(R.string.wellness_care_weather_title))
            Text(
                text = stringResource(
                    when (selectedCondition) {
                        null -> R.string.wellness_care_weather_helper
                        CareCondition.COMFORTABLE -> R.string.wellness_care_comfortable_caption
                        CareCondition.AWARE -> R.string.wellness_care_aware_caption
                        CareCondition.NEEDS_ATTENTION -> R.string.wellness_care_needs_attention_caption
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CareCondition.entries.forEach { condition ->
                CareConditionChoice(
                    condition = condition,
                    selected = selectedCondition == condition,
                    onClick = {
                        hasLocalEdits = true
                        conditionName = condition.name
                        onSave(condition, null, null, null)
                    },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(
                    if (selectedCondition == null) R.string.wellness_care_choose_condition
                    else R.string.wellness_care_optional_tags,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CareTagChip(
                    label = stringResource(R.string.wellness_care_tag_sweat),
                    selected = sweat,
                    enabled = selectedCondition != null,
                    onClick = {
                        selectedCondition?.let { condition ->
                            hasLocalEdits = true
                            sweat = !sweat
                            onSave(condition, sweat, null, null)
                        }
                    },
                )
                CareTagChip(
                    label = stringResource(R.string.wellness_care_tag_friction),
                    selected = friction,
                    enabled = selectedCondition != null,
                    onClick = {
                        selectedCondition?.let { condition ->
                            hasLocalEdits = true
                            friction = !friction
                            onSave(condition, null, friction, null)
                        }
                    },
                )
                CareTagChip(
                    label = stringResource(R.string.wellness_care_tag_dryness),
                    selected = dryness,
                    enabled = selectedCondition != null,
                    onClick = {
                        selectedCondition?.let { condition ->
                            hasLocalEdits = true
                            dryness = !dryness
                            onSave(condition, null, null, dryness)
                        }
                    },
                )
            }
        }
    }
}

internal val CareCondition.labelRes: Int
    get() = when (this) {
        CareCondition.COMFORTABLE -> R.string.wellness_care_comfortable
        CareCondition.AWARE -> R.string.wellness_care_aware
        CareCondition.NEEDS_ATTENTION -> R.string.wellness_care_needs_attention
    }

@Composable
private fun CareConditionChoice(
    condition: CareCondition,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val (icon, tint) = when (condition) {
        CareCondition.COMFORTABLE -> R.drawable.ic_sun to colors.secondary
        CareCondition.AWARE -> R.drawable.ic_cloud to colors.primary
        CareCondition.NEEDS_ATTENTION -> R.drawable.ic_rain to colors.tertiary
    }
    val accentColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.outlineVariant,
        animationSpec = tween(220),
        label = "careConditionAccent",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surface,
        animationSpec = tween(220),
        label = "careConditionContainer",
    )
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(if (selected) 2.dp else 1.dp, accentColor, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = tint,
            )
            Text(
                text = stringResource(condition.labelRes),
                style = MaterialTheme.typography.labelLarge.copy(lineBreak = LineBreak.Heading),
                color = if (selected) colors.primary else colors.onSurface,
                textAlign = TextAlign.Center,
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopEnd).padding(7.dp).size(16.dp),
                tint = colors.primary,
            )
        }
    }
}

@Composable
private fun CareTagChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            null
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                },
            )
        },
    )
}

@Composable
private fun CheckInCard(
    date: LocalDate,
    checkIn: DailyCheckIn?,
    privacyMode: Boolean,
    onClick: () -> Unit,
) {
    WellnessSummary {
        AnimatedContent(
            targetState = checkIn,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
            label = "checkInCard",
        ) { current ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                BoxWithConstraints {
                    val fontScale = LocalDensity.current.fontScale
                    val orbSize = when {
                        maxWidth >= 300.dp * fontScale -> if (current == null) 92.dp else 62.dp
                        maxWidth >= 280.dp * fontScale -> 56.dp
                        else -> null
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (orbSize == null) 0.dp else 12.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DateRange,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = WellnessUiFormat.date(date),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = stringResource(
                                    if (current == null) R.string.wellness_checkin_title
                                    else R.string.wellness_checkin_complete,
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (current == null) {
                                Text(
                                    text = stringResource(R.string.wellness_checkin_description),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (orbSize != null) {
                            Image(
                                painter = painterResource(R.drawable.care_weather_orb),
                                contentDescription = null,
                                modifier = Modifier.size(orbSize).clip(CircleShape),
                            )
                        }
                    }
                }
                if (current != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(ConditionMetric.SLEEP, ConditionMetric.STRESS, ConditionMetric.ENERGY).forEach { metric ->
                            ConditionSummary(
                                label = metricLabel(metric),
                                value = current.valueFor(metric),
                                privacyMode = privacyMode,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (current == null) R.string.wellness_checkin_start else R.string.wellness_checkin_edit,
                        ),
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Icon(
                        imageVector = if (current == null) Icons.AutoMirrored.Filled.ArrowForward else Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.padding(start = 10.dp).size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConditionSummary(
    label: String,
    value: Int,
    privacyMode: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = if (privacyMode) {
                stringResource(R.string.wellness_hidden)
            } else {
                value.toUiNumber()
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun TodayActionCard(
    routine: Routine,
    isComplete: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardColor by animateColorAsState(
        targetValue = if (isComplete) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = tween(260),
        label = "todayActionCardColor",
    )
    val actionState = stringResource(
        if (isComplete) R.string.wellness_action_completed else R.string.wellness_action_complete,
    )
    Surface(
        modifier = modifier,
        color = cardColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = isComplete, role = Role.Checkbox) { onToggle() }
                .semantics { stateDescription = actionState }
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoutineHeading(routine = routine, modifier = Modifier.weight(1f))
            CompletionMark(checked = isComplete)
        }
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
internal fun SupportingCard(text: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CareCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.wellness_care_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Text(
                text = stringResource(R.string.wellness_care_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

@Composable
internal fun routineKindLabel(kind: String): String =
    stringResource(
        when (runCatching { com.keelim.nandadiagnosis.wellness.domain.RoutineKind.valueOf(kind) }
            .getOrDefault(com.keelim.nandadiagnosis.wellness.domain.RoutineKind.CUSTOM)) {
            com.keelim.nandadiagnosis.wellness.domain.RoutineKind.SUPPLEMENT ->
                R.string.wellness_plan_category_supplement
            com.keelim.nandadiagnosis.wellness.domain.RoutineKind.RUNNING ->
                R.string.wellness_plan_category_cardio
            com.keelim.nandadiagnosis.wellness.domain.RoutineKind.EXERCISE ->
                R.string.wellness_plan_category_strength
            com.keelim.nandadiagnosis.wellness.domain.RoutineKind.SLEEP ->
                R.string.wellness_plan_category_sleep
            com.keelim.nandadiagnosis.wellness.domain.RoutineKind.STRESS ->
                R.string.wellness_plan_category_stress
            com.keelim.nandadiagnosis.wellness.domain.RoutineKind.ALCOHOL ->
                R.string.wellness_plan_category_alcohol
            com.keelim.nandadiagnosis.wellness.domain.RoutineKind.SMOKING ->
                R.string.wellness_plan_category_smoking
            com.keelim.nandadiagnosis.wellness.domain.RoutineKind.CUSTOM ->
                R.string.wellness_plan_category_custom
        },
    )
