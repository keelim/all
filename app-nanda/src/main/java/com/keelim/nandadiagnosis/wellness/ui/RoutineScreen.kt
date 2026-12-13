package com.keelim.nandadiagnosis.wellness.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.trace
import com.keelim.common.extensions.toUiNumber
import com.keelim.model.wellness.Routine
import com.keelim.nandadiagnosis.R
import com.keelim.nandadiagnosis.wellness.WellnessUiState
import com.keelim.nandadiagnosis.wellness.WellnessValidationError
import com.keelim.nandadiagnosis.wellness.domain.RoutineKind
import java.time.LocalDate

private const val WEEKLY_COMPLETIONS_PER_ROUTINE = 3

@Composable
internal fun PlanScreen(
    uiState: WellnessUiState,
    onAddRoutine: (String, RoutineKind) -> Boolean,
    onSetRoutineCompletion: (Routine, Boolean, Int?) -> Unit,
    onDeleteRoutine: (Routine) -> Unit,
    suggestion: WeeklyReviewAction?,
    onDismissSuggestion: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) = trace("PlanScreen") {
    val today = remember { LocalDate.now() }
    val todayIso = today.toString()
    val weekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)
    val weekCompletions = uiState.completions.count {
        runCatching { LocalDate.parse(it.localDate) }.getOrNull() in weekStart..today
    }
    val weeklyTarget = uiState.routines.size * WEEKLY_COMPLETIONS_PER_ROUTINE
    val weeklyProgress by animateFloatAsState(
        targetValue = if (weeklyTarget == 0) 0f else (weekCompletions.toFloat() / weeklyTarget).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "planWeeklyProgress",
    )
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val pendingDelete = pendingDeleteId?.let { id ->
        uiState.routines.firstOrNull { it.id == id }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (uiState.routines.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAddSheet = true },
                    modifier = Modifier.padding(bottom = contentPadding.calculateBottomPadding()),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = {
                        Text(
                            text = stringResource(R.string.wellness_plan_add),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    },
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().consumeWindowInsets(padding),
            contentPadding = contentPadding.plus(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "planHeader") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.wellness_plan_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(
                            R.string.wellness_plan_week_range,
                            WellnessUiFormat.date(weekStart),
                            WellnessUiFormat.date(weekStart.plusDays(6)),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (uiState.routines.isEmpty()) {
                item(key = "planEmpty") {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.wellness_plan_empty),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(onClick = { showAddSheet = true }) {
                                Text(
                                    text = stringResource(R.string.wellness_plan_first_action),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            } else {
                item(key = "planProgress") {
                    WellnessSummary {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.wellness_plan_weekly_progress,
                                        weekCompletions.toUiNumber(),
                                        weeklyTarget.toUiNumber(),
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(
                                        R.string.wellness_plan_target_description,
                                        WEEKLY_COMPLETIONS_PER_ROUTINE.toUiNumber(),
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    progress = { weeklyProgress },
                                    modifier = Modifier.size(56.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                )
                                Icon(
                                    imageVector = if (weekCompletions >= weeklyTarget) Icons.Filled.Check
                                    else Icons.Filled.DateRange,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
                item(key = "routineTitle") {
                    SectionTitle(stringResource(R.string.wellness_routine_list_title))
                }
                items(uiState.routines, key = { it.id }) { routine ->
                    val completedThisWeek = uiState.completions.count { completion ->
                        completion.routineId == routine.id &&
                            runCatching { LocalDate.parse(completion.localDate) }
                                .getOrNull() in weekStart..today
                    }
                    val completedToday = uiState.completions.any {
                        it.routineId == routine.id && it.localDate == todayIso
                    }
                    PlanCard(
                        routine = routine,
                        completedThisWeek = completedThisWeek,
                        completedToday = completedToday,
                        onToggle = {
                            onSetRoutineCompletion(routine, !completedToday, null)
                        },
                        onDelete = { pendingDeleteId = routine.id },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    if (showAddSheet || suggestion != null) {
        val closeAddSheet: () -> Unit = {
            showAddSheet = false
            onDismissSuggestion()
        }
        AddPlanSheet(
            hasNameError = WellnessValidationError.ROUTINE_NAME in uiState.validationErrors,
            suggestion = suggestion,
            onDismiss = closeAddSheet,
            onAdd = { name, kind ->
                if (onAddRoutine(name, kind)) closeAddSheet()
            },
        )
    }

    pendingDelete?.let { routine ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = {
                Text(
                    text = stringResource(R.string.wellness_routine_delete_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.wellness_routine_delete_message,
                        routine.name,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteRoutine(routine)
                    pendingDeleteId = null
                }) {
                    Text(
                        text = stringResource(R.string.wellness_confirm_delete),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text(
                        text = stringResource(R.string.wellness_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        )
    }
}

@Composable
private fun PlanCard(
    routine: Routine,
    completedThisWeek: Int,
    completedToday: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RoutineHeading(routine = routine, modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.wellness_routine_delete_description, routine.name),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(WEEKLY_COMPLETIONS_PER_ROUTINE) { index ->
                    val segmentColor by animateColorAsState(
                        targetValue = if (index < completedThisWeek) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        animationSpec = tween(260),
                        label = "weeklyCompletion",
                    )
                    Box(Modifier.weight(1f).height(7.dp).background(segmentColor, CircleShape))
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                val progressDescription = stringResource(
                    R.string.wellness_plan_item_progress,
                    completedThisWeek.toUiNumber(),
                    WEEKLY_COMPLETIONS_PER_ROUTINE.toUiNumber(),
                )
                val completionDescription = stringResource(
                    if (completedToday) R.string.wellness_action_completed else R.string.wellness_action_complete,
                )
                Text(
                    text = progressDescription,
                    modifier = Modifier.padding(end = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .toggleable(value = completedToday, role = Role.Checkbox) { onToggle() }
                        .semantics {
                            contentDescription = routine.name
                            stateDescription = completionDescription
                        }
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompletionMark(checked = completedToday)
                    Text(
                        text = completionDescription,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (completedToday) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPlanSheet(
    hasNameError: Boolean,
    suggestion: WeeklyReviewAction?,
    onDismiss: () -> Unit,
    onAdd: (String, RoutineKind) -> Unit,
) {
    val suggestedName = suggestion?.let { stringResource(it.labelRes) }.orEmpty()
    var name by rememberSaveable(suggestion) { mutableStateOf(suggestedName) }
    var kind by rememberSaveable(suggestion) { mutableStateOf(suggestion?.kind ?: RoutineKind.RUNNING) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = stringResource(R.string.wellness_plan_add),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RoutineKind.entries.forEach { option ->
                    FilterChip(
                        selected = kind == option,
                        onClick = { kind = option },
                        label = {
                            Text(
                                text = routineKindLabel(option.name),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        },
                    )
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        text = stringResource(R.string.wellness_plan_action_name),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                isError = hasNameError,
                supportingText = if (hasNameError) {
                    {
                        Text(
                            text = stringResource(R.string.wellness_routine_name_error),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                } else {
                    null
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
            )
            Button(
                onClick = { onAdd(name, kind) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            ) {
                Text(
                    text = stringResource(R.string.wellness_plan_add_action),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}
