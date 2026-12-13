package com.keelim.nandadiagnosis.wellness.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.trace
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.keelim.common.platform.privacy.PrivacySettings
import com.keelim.model.wellness.Measurement
import com.keelim.nandadiagnosis.R
import com.keelim.nandadiagnosis.wellness.WellnessUiState
import com.keelim.nandadiagnosis.wellness.domain.MeasurementState
import com.keelim.nandadiagnosis.wellness.morning.MorningSignalUiState
import com.keelim.nandadiagnosis.wellness.morning.MorningSignalViewModel
import java.time.Duration
import java.time.LocalDate

@Composable
internal fun ToolsScreen(
    uiState: WellnessUiState,
    privacyMode: Boolean,
    onPrivacyModeChange: (Boolean) -> Unit,
    onSaveMeasurement: (String, String, MeasurementState) -> Boolean,
    onOpenCheckIn: () -> Unit,
    privacyOptionsRequired: Boolean = false,
    onOpenAdPrivacyOptions: () -> Unit = {},
    privacySettings: PrivacySettings = PrivacySettings(
        appLockEnabled = false,
        obscureRecentApps = true,
        blockScreenshots = true,
        autoLockTimeout = Duration.ofMinutes(5),
    ),
    onUpdatePrivacySettings: (PrivacySettings) -> Unit = {},
    onNavigateToTab: (WellnessDestination) -> Unit = {},
    morningSignalViewModel: MorningSignalViewModel? = null,
    initialPreviewDestination: ToolsPreviewDestination? = null,
    morningSignalPreviewState: MorningSignalUiState? = null,
    contentPadding: PaddingValues = PaddingValues(),
) = trace("ToolsScreen") {
    var showMeasurements by rememberSaveable {
        mutableStateOf(initialPreviewDestination == ToolsPreviewDestination.MEASUREMENTS)
    }
    var showMorningSignal by rememberSaveable {
        mutableStateOf(initialPreviewDestination == ToolsPreviewDestination.MORNING_SIGNAL)
    }

    BackHandler(enabled = showMeasurements || showMorningSignal) {
        when {
            showMeasurements -> showMeasurements = false
            showMorningSignal -> showMorningSignal = false
        }
    }

    if (showMeasurements) {
        MeasurementToolScreen(
            measurements = uiState.measurements,
            privacyMode = privacyMode,
            hasValidationError = com.keelim.nandadiagnosis.wellness.WellnessValidationError.MEASUREMENT in
                uiState.validationErrors,
            onBack = { showMeasurements = false },
            onSaveMeasurement = onSaveMeasurement,
            contentPadding = contentPadding,
        )
        return@trace
    }
    if (showMorningSignal) {
        if (morningSignalPreviewState != null) {
            MorningSignalScreen(
                uiState = morningSignalPreviewState,
                onBack = { showMorningSignal = false },
                onEnabledChange = {},
                onTimeChange = { _, _ -> },
                contentPadding = contentPadding,
            )
        } else {
            MorningSignalRoute(
                onBack = { showMorningSignal = false },
                viewModel = morningSignalViewModel ?: hiltViewModel(),
                contentPadding = contentPadding,
            )
        }
        return@trace
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding.plus(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(key = "toolsHeader") {
            Text(
                text = stringResource(R.string.wellness_tools_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item(key = "healthTools") {
            ToolSection(title = stringResource(R.string.wellness_tools_health)) {
                ToolButton(
                    title = stringResource(R.string.wellness_tools_measurement),
                    icon = Icons.Outlined.Person,
                    onClick = { showMeasurements = true },
                )
                ToolDivider()
                ToolButton(
                    title = stringResource(R.string.wellness_tools_plan),
                    icon = Icons.Outlined.DateRange,
                    tint = MaterialTheme.colorScheme.tertiary,
                    onClick = { onNavigateToTab(WellnessDestination.PLAN) },
                )
                ToolDivider()
                ToolButton(
                    title = stringResource(R.string.wellness_tools_self_check),
                    icon = Icons.Outlined.FavoriteBorder,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenCheckIn,
                )
                ToolDivider()
                ToolButton(
                    title = stringResource(R.string.wellness_recent_records_title),
                    icon = Icons.AutoMirrored.Outlined.List,
                    onClick = { onNavigateToTab(WellnessDestination.INSIGHTS) },
                )
                ToolDivider()
                ToolButton(
                    title = stringResource(R.string.morning_signal_title),
                    icon = Icons.Outlined.Notifications,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = { showMorningSignal = true },
                )
            }
        }
        item(key = "privacyTools") {
            ToolSection(title = stringResource(R.string.wellness_tools_privacy), leadingIcon = Icons.Outlined.Lock) {
                WellnessSwitchRow(
                    title = stringResource(R.string.wellness_privacy_mode),
                    checked = privacyMode,
                    onCheckedChange = onPrivacyModeChange,
                    description = stringResource(R.string.wellness_tools_privacy_hint),
                )
                ToolDivider()
                WellnessSwitchRow(
                    title = stringResource(R.string.wellness_tools_app_lock),
                    checked = privacySettings.appLockEnabled,
                    onCheckedChange = { enabled ->
                        onUpdatePrivacySettings(privacySettings.copy(appLockEnabled = enabled))
                    },
                    description = stringResource(R.string.wellness_tools_lock_hint),
                )
                ToolDivider()
                WellnessSwitchRow(
                    title = stringResource(R.string.wellness_tools_recent_blur),
                    checked = privacySettings.obscureRecentApps,
                    onCheckedChange = { enabled ->
                        onUpdatePrivacySettings(privacySettings.copy(obscureRecentApps = enabled))
                    },
                )
                ToolDivider()
                WellnessSwitchRow(
                    title = stringResource(R.string.wellness_tools_capture),
                    checked = privacySettings.blockScreenshots,
                    onCheckedChange = { enabled ->
                        onUpdatePrivacySettings(privacySettings.copy(blockScreenshots = enabled))
                    },
                )
                if (privacyOptionsRequired) {
                    ToolDivider()
                    ToolButton(
                        title = stringResource(R.string.wellness_tools_ad_privacy_options),
                        icon = Icons.Outlined.Lock,
                        onClick = onOpenAdPrivacyOptions,
                    )
                }
            }
        }
        item(key = "dataTools") {
            ToolNote(stringResource(R.string.wellness_tools_data), stringResource(R.string.wellness_tools_storage))
        }
        item(key = "appInfo") {
            ToolNote(stringResource(R.string.wellness_tools_app_info), stringResource(R.string.wellness_medical_disclaimer))
        }
    }
}

@Composable
private fun ToolDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        thickness = 1.dp,
    )
}

internal enum class ToolsPreviewDestination { MEASUREMENTS, MORNING_SIGNAL }

@Composable
private fun ToolSection(
    title: String,
    leadingIcon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (leadingIcon == null) {
            SectionTitle(title)
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(leadingIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                SectionTitle(title)
            }
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun ToolButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 54.dp)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint)
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ToolNote(title: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MeasurementToolScreen(
    measurements: List<Measurement>,
    privacyMode: Boolean,
    hasValidationError: Boolean,
    onBack: () -> Unit,
    onSaveMeasurement: (String, String, MeasurementState) -> Boolean,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var showRuler by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding.plus(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(key = "measurementHeader") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolHeader(
                    title = stringResource(R.string.wellness_tools_measurement),
                    description = stringResource(R.string.wellness_measurement_guidance),
                    onBack = onBack,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showAddSheet = true }) {
                        Text(
                            text = stringResource(R.string.wellness_measurement_add),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    OutlinedButton(onClick = { showRuler = !showRuler }) {
                        Text(
                            text = stringResource(R.string.wellness_ruler_mode),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
        if (showRuler) {
            item(key = "ruler") { RulerCard() }
        }
        if (measurements.isEmpty()) {
            item(key = "measurementEmpty") {
                SupportingCard(stringResource(R.string.wellness_measurement_empty))
            }
        } else {
            items(measurements.sortedByDescending { it.localDate }, key = { it.localDate }) {
                measurement ->
                MeasurementCard(measurement, privacyMode, Modifier.animateItem())
            }
        }
    }

    if (showAddSheet) {
        MeasurementSheet(
            hasValidationError = hasValidationError,
            onDismiss = { showAddSheet = false },
            onSave = { length, circumference, state ->
                if (onSaveMeasurement(length, circumference, state)) {
                    showAddSheet = false
                }
            },
        )
    }
}

@Composable
private fun RulerCard() {
    val tickColor = MaterialTheme.colorScheme.primary
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.wellness_ruler_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Canvas(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                val spacing = size.height / 10f
                repeat(11) { index ->
                    val y = spacing * index
                    drawLine(
                        color = tickColor,
                        start = Offset(0f, y),
                        end = Offset(if (index % 5 == 0) size.width * .35f else size.width * .2f, y),
                        strokeWidth = 3f,
                    )
                }
            }
        }
    }
}

@Composable
private fun MeasurementCard(
    measurement: Measurement,
    privacyMode: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = remember(measurement.localDate) {
                    runCatching { WellnessUiFormat.date(LocalDate.parse(measurement.localDate)) }
                        .getOrDefault(measurement.localDate)
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (privacyMode) {
                    stringResource(R.string.wellness_hidden)
                } else {
                    stringResource(
                        R.string.wellness_measurement_pair,
                        measurement.lengthCm,
                        measurement.circumferenceCm,
                    )
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MeasurementSheet(
    hasValidationError: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, MeasurementState) -> Unit,
) {
    var length by rememberSaveable { mutableStateOf("") }
    var circumference by rememberSaveable { mutableStateOf("") }
    var state by rememberSaveable { mutableStateOf(MeasurementState.RELAXED) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.wellness_measurement_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = length,
                onValueChange = { length = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        text = stringResource(R.string.wellness_length_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                isError = hasValidationError,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
            )
            OutlinedTextField(
                value = circumference,
                onValueChange = { circumference = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        text = stringResource(R.string.wellness_circumference_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                isError = hasValidationError,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MeasurementState.entries.forEach { option ->
                    FilterChip(
                        selected = state == option,
                        onClick = { state = option },
                        label = {
                            Text(
                                text = measurementStateLabel(option),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        },
                    )
                }
            }
            if (hasValidationError) {
                Text(
                    text = stringResource(
                        R.string.wellness_measurement_error,
                        1,
                        40,
                        1,
                        25,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Button(
                onClick = { onSave(length, circumference, state) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            ) {
                Text(
                    text = stringResource(R.string.wellness_measurement_save),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun measurementStateLabel(state: MeasurementState): String =
    stringResource(
        when (state) {
            MeasurementState.RELAXED -> R.string.wellness_measurement_state_relaxed
            MeasurementState.STRETCHED -> R.string.wellness_measurement_state_stretched
            MeasurementState.MAXIMUM -> R.string.wellness_measurement_state_maximum
        },
    )
