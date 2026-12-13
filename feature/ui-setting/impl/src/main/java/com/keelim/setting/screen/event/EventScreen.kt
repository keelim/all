package com.keelim.setting.screen.event

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.keelim.core.designsystem.component.KuiEmptyState
import com.keelim.core.designsystem.theme.KeelimDesignSystemTheme
import com.keelim.core.designsystem.theme.KuiTheme

@Composable
fun EventRoute(
    viewModel: EventViewModel = hiltViewModel(),
) {
    val eventResult by viewModel.data.collectAsStateWithLifecycle()
    EventScreen(eventId = eventResult.eventId)
}

@Composable
fun EventScreen(
    eventId: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = KuiTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(KuiTheme.spacing.cardPadding),
            contentAlignment = Alignment.Center,
        ) {
            KuiEmptyState(
                title = "Event #$eventId",
                description = "No additional event details are available.",
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 480)
@Composable
fun PreviewEventScreen() {
    KeelimDesignSystemTheme {
        EventScreen(eventId = 7)
    }
}
