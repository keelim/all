package com.keelim.composeutil.component.datepicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Surface
import com.keelim.core.designsystem.component.KuiButton
import com.keelim.core.designsystem.component.KuiDatePicker
import com.keelim.core.designsystem.component.KuiDatePickerDialog
import com.keelim.core.designsystem.component.KuiIcon
import com.keelim.core.designsystem.component.KuiIconButton
import com.keelim.core.designsystem.component.KuiOutlinedTextField
import com.keelim.core.designsystem.component.KuiText
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.keelim.core.designsystem.theme.KeelimDesignSystemTheme
import com.keelim.core.designsystem.theme.KuiTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun CustomDatePicker() {
    val (date, setDate) = remember { mutableStateOf(LocalDate.now()) }
    val (isOpen, setOpen) = remember { mutableStateOf(false) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        KuiOutlinedTextField(
            readOnly = true,
            value = date.format(DateTimeFormatter.ISO_DATE),
            label = { KuiText("Date") },
            onValueChange = {},
        )

        KuiIconButton(
            onClick = { setOpen(true) }, // show de dialog
        ) {
            KuiIcon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "null",
            )
        }
    }

    if (isOpen) {
        CustomDatePickerDialog(
            onAccept = {
                setOpen(false)
                if (it != null) { // Set the date
                    setDate(Instant.ofEpochMilli(it).atZone(ZoneId.of("UTC")).toLocalDate())
                }
            },
            onCancel = {
                setOpen(false)
            },
        )
    }
}

@Composable
fun CustomDatePickerDialog(onAccept: (Long?) -> Unit, onCancel: () -> Unit) {
    val state = rememberDatePickerState()

    KuiDatePickerDialog(
        onDismissRequest = {},
        confirmButton = {
            KuiButton(onClick = { onAccept(state.selectedDateMillis) }) { KuiText("Accept") }
        },
        dismissButton = { KuiButton(onClick = onCancel) { KuiText("Cancel") } },
    ) {
        KuiDatePicker(state = state)
    }
}

@Preview
@Composable
fun PreviewCustomDatePicker() {
    CustomDatePicker()
}

@Preview(showBackground = true, widthDp = 412)
@Composable
fun PreviewCustomDatePickerDialog() {
    KeelimDesignSystemTheme {
        val state = rememberDatePickerState()
        Surface(
            shape = KuiTheme.shapes.extraLarge,
            color = KuiTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.padding(KuiTheme.spacing.space4)) {
                KuiDatePicker(state = state)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KuiTheme.spacing.space2, Alignment.End),
                ) {
                    KuiButton(onClick = {}) {
                        KuiText(
                            text = "Cancel",
                            style = KuiTheme.typography.labelLarge,
                            color = KuiTheme.colorScheme.onPrimary,
                        )
                    }
                    KuiButton(onClick = {}) {
                        KuiText(
                            text = "Accept",
                            style = KuiTheme.typography.labelLarge,
                            color = KuiTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    }
}
