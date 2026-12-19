package com.keelim.composeutil.component.row

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.keelim.core.designsystem.theme.KeelimDesignSystemTheme
import com.keelim.core.designsystem.theme.KuiTheme

@Preview(showBackground = true)
@Composable
fun PreviewOverlappingRow() {
    KeelimDesignSystemTheme {
        val scheme = KuiTheme.colorScheme
        val colors = KuiTheme.colors
        val avatars = listOf(
            Triple("A", scheme.primary, scheme.onPrimary),
            Triple("B", scheme.secondary, scheme.onSecondary),
            Triple("C", colors.success, colors.onSuccess),
            Triple("D", colors.info, colors.onInfo),
        )
        Box(modifier = Modifier.padding(KuiTheme.spacing.space4)) {
            OverlappingRow(
                content = {
                    avatars.forEach { (label, bg, fg) ->
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = CircleShape,
                            color = bg,
                            border = BorderStroke(1.dp, scheme.surface),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = KuiTheme.typography.labelMedium,
                                    color = fg,
                                )
                            }
                        }
                    }
                },
            )
        }
    }
}
