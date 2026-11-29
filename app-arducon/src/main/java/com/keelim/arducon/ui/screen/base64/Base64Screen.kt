package com.keelim.arducon.ui.screen.base64

import android.content.ClipData
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import com.keelim.core.designsystem.component.KuiButton
import com.keelim.core.designsystem.component.KuiCard
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import com.keelim.core.designsystem.component.KuiIcon
import com.keelim.core.designsystem.component.KuiIconButton
import com.keelim.core.designsystem.theme.KuiTheme
import com.keelim.core.designsystem.component.KuiOutlinedTextField
import com.keelim.core.designsystem.component.KuiScaffold
import com.keelim.core.designsystem.component.KuiSegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import com.keelim.core.designsystem.component.KuiSingleChoiceSegmentedButtonRow
import com.keelim.core.designsystem.component.KuiSnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.keelim.core.designsystem.component.KuiText
import com.keelim.core.designsystem.component.KuiTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.keelim.core.designsystem.component.KuiButton
import com.keelim.composeutil.resource.space16
import com.keelim.composeutil.resource.space8
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Base64Screen(
    onNavigateBack: () -> Unit,
    viewModel: Base64ViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val options = listOf("Encode", "Decode")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current

    KuiScaffold(
        topBar = {
            KuiTopAppBar(
                title = {
                    KuiText(
                        text = "Base64 Tool",
                        style = KuiTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    )
                },
                navigationIcon = {
                    KuiIconButton(onClick = onNavigateBack) {
                        KuiIcon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "back")
                    }
                },
            )
        },
        snackbarHost = { KuiSnackbarHost(snackbarHostState) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = space16),
            verticalArrangement = Arrangement.spacedBy(space16),
        ) {
            item {
                KuiSingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    options.forEachIndexed { index, label ->
                        KuiSegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                            onClick = { viewModel.updateSelectedIndex(index) },
                            selected = index == uiState.selectedIndex,
                        ) {
                            KuiText(label)
                        }
                    }
                }
            }

            item {
                KuiOutlinedTextField(
                    value = uiState.inputText,
                    onValueChange = viewModel::updateInputText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    label = { KuiText(if (uiState.selectedIndex == 0) "Text to Encode" else "Base64 to Decode") },
                    placeholder = { KuiText("Enter text here...") },
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(space8),
                ) {
                KuiButton(
                    text = if (uiState.selectedIndex == 0) "Encode" else "Decode",
                    onClick = viewModel::processBase64,
                    modifier = Modifier.weight(1f),
                )
                    KuiButton(
                        onClick = viewModel::clear,
                        modifier = Modifier.weight(1f),
                    ) {
                        KuiIcon(imageVector = Icons.Default.Clear, contentDescription = null)
                        Spacer(modifier = Modifier.padding(start = space8))
                        KuiText("Clear")
                    }
                }
            }

            if (uiState.errorMessage != null) {
                item {
                    KuiCard(padded = false,
                        colors = CardDefaults.cardColors(containerColor = KuiTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        KuiText(
                            text = "Error: ${uiState.errorMessage}",
                            color = KuiTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(space16),
                            style = KuiTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            if (uiState.outputText.isNotEmpty()) {
                item {
                    KuiCard(padded = false,
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    ) {
                        Column(modifier = Modifier.padding(space16)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                KuiText(
                                    text = "Result",
                                    style = KuiTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                KuiIconButton(
                                    onClick = {
                                        val clip = ClipEntry(ClipData.newPlainText("plain text", uiState.outputText))
                                        scope.launch {
                                            clipboard.setClipEntry(clip)
                                            snackbarHostState.showSnackbar("Copied to clipboard")
                                        }
                                    },
                                ) {
                                    KuiIcon(imageVector = Icons.Default.Check, contentDescription = "Copy")
                                }
                            }
                            Spacer(modifier = Modifier.height(space8))
                            KuiText(
                                text = uiState.outputText,
                                style = KuiTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            if (history.isNotEmpty()) {
                item {
                    KuiText(
                        text = "History",
                        style = KuiTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = space16),
                    )
                }
                items(
                    items = history,
                    key = { it.uid },
                ) { item ->
                    KuiCard(padded = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(),
                        colors = CardDefaults.cardColors(containerColor = KuiTheme.colorScheme.surfaceVariant),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(space16),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                KuiText(
                                    text = if (item.isEncoded) "Encoded" else "Decoded",
                                    style = KuiTheme.typography.labelSmall,
                                    color = KuiTheme.colorScheme.onSurfaceVariant,
                                )
                                KuiText(
                                    text = item.text,
                                    style = KuiTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            KuiIconButton(onClick = { viewModel.deleteHistory(item) }) {
                                KuiIcon(imageVector = Icons.Default.Clear, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}
