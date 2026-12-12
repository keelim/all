package com.keelim.nandadiagnosis.wellness.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keelim.common.extensions.toUiNumber
import com.keelim.model.wellness.CareCheckIn
import com.keelim.model.wellness.DailyCheckIn
import com.keelim.model.wellness.MorningCondition
import com.keelim.nandadiagnosis.R
import java.time.LocalDate

@Composable
internal fun WellnessRecordHistory(
    today: LocalDate,
    checkInsByDate: Map<String, DailyCheckIn>,
    careCheckIns: List<CareCheckIn>,
    privacyMode: Boolean,
) {
    val careCheckInsByDate = remember(careCheckIns) { careCheckIns.associateBy { it.localDate } }
    val dates = remember(today) { List(7) { today.minusDays((6 - it).toLong()) } }
    var expandedDate by rememberSaveable(privacyMode, today) { mutableStateOf<String?>(null) }
    val recordedDates = dates.filter { date ->
        date.toString() in checkInsByDate || date.toString() in careCheckInsByDate
    }
    val showDetails = stringResource(R.string.wellness_record_details)
    val hideDetails = stringResource(R.string.wellness_hide_record_details)
    val recorded = stringResource(R.string.wellness_record_present)
    val missing = stringResource(R.string.wellness_record_missing)

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val cellWidth = maxOf(maxWidth / dates.size, 48.dp, with(LocalDensity.current) { 32.sp.toDp() })
        Row(Modifier.horizontalScroll(rememberScrollState(), reverseScrolling = true)) {
            dates.forEach { date ->
                val key = date.toString()
                val hasRecord = date in recordedDates
                val expanded = !privacyMode && hasRecord && expandedDate == key
                val description = WellnessUiFormat.date(date)
                val action = if (!privacyMode && hasRecord) {
                    Modifier.clickable(
                        role = Role.Button,
                        onClickLabel = if (expanded) hideDetails else showDetails,
                    ) { expandedDate = if (expanded) null else key }
                } else Modifier
                Column(
                    modifier = Modifier
                        .width(cellWidth)
                        .clip(RoundedCornerShape(16.dp))
                        .then(if (expanded) Modifier.background(MaterialTheme.colorScheme.primaryContainer) else Modifier)
                        .then(action)
                        .semantics(mergeDescendants = true) {
                            contentDescription = description
                            stateDescription = if (hasRecord) recorded else missing
                            if (hasRecord && !privacyMode) selected = expanded
                        }
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = WellnessUiFormat.weekday(date),
                        modifier = Modifier.clearAndSetSemantics {},
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = date.dayOfMonth.toUiNumber(),
                        modifier = Modifier.clearAndSetSemantics {},
                        style = MaterialTheme.typography.titleMedium,
                        color = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                    Box(
                        modifier = Modifier.size(8.dp).then(
                            if (hasRecord) Modifier.background(MaterialTheme.colorScheme.primary, CircleShape)
                            else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                        ),
                    )
                }
            }
        }
    }

    if (privacyMode || recordedDates.isEmpty()) {
        Text(
            text = stringResource(R.string.wellness_review_recorded_days, recordedDates.size.toUiNumber()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val date = recordedDates.firstOrNull { it.toString() == expandedDate }
    if (date == null) {
        Text(
            text = stringResource(R.string.wellness_record_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val checkIn = checkInsByDate[date.toString()]
    val careCheckIn = careCheckInsByDate[date.toString()]
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = WellnessUiFormat.date(date),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        if (careCheckIn != null) {
            WellnessRecordValue(
                label = stringResource(R.string.wellness_care_weather_title),
                value = stringResource(careCheckIn.condition.labelRes),
            )
            val tags = listOfNotNull(
                R.string.wellness_care_tag_sweat.takeIf { careCheckIn.sweat },
                R.string.wellness_care_tag_friction.takeIf { careCheckIn.friction },
                R.string.wellness_care_tag_dryness.takeIf { careCheckIn.dryness },
            )
            if (tags.isNotEmpty()) {
                WellnessRecordValue(
                    label = stringResource(R.string.wellness_record_care_tags),
                    value = tags.map { stringResource(it) }.joinToString(),
                )
            }
        }
        if (checkIn != null) {
            ConditionMetric.entries.forEach { metric ->
                WellnessRecordValue(metricLabel(metric), checkIn.valueFor(metric).toUiNumber())
            }
            WellnessRecordValue(
                label = stringResource(R.string.wellness_morning_condition),
                value = stringResource(
                    when (checkIn.morningCondition) {
                        MorningCondition.YES -> R.string.wellness_yes
                        MorningCondition.NO -> R.string.wellness_no
                        MorningCondition.NOT_CHECKED -> R.string.wellness_not_checked
                    },
                ),
            )
            val observations = listOfNotNull(
                R.string.wellness_alcohol_record.takeIf { checkIn.drankAlcohol },
                R.string.wellness_cardio_record.takeIf { checkIn.didCardio },
                R.string.wellness_discomfort_record.takeIf { checkIn.hasDiscomfort },
            )
            if (observations.isNotEmpty()) {
                WellnessRecordValue(
                    label = stringResource(R.string.wellness_record_observations),
                    value = observations.map { stringResource(it) }.joinToString(),
                )
            }
            if (checkIn.note.isNotBlank()) {
                WellnessRecordValue(stringResource(R.string.wellness_record_note), checkIn.note)
            }
        }
    }
}

@Composable
internal fun WellnessRecordValue(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
