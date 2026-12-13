@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)

package com.keelim.mygrade.ui.screen.grade.notes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import com.keelim.core.designsystem.component.KuiBasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import com.keelim.core.designsystem.theme.KuiTheme
import com.keelim.core.designsystem.component.KuiText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.trace
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.keelim.commonAndroid.model.SealedUiState
import com.keelim.composeutil.component.layout.EmptyView
import com.keelim.composeutil.component.layout.Loading
import com.keelim.composeutil.resource.space12
import com.keelim.composeutil.resource.space8
import com.keelim.core.designsystem.component.KuiButton
import com.keelim.core.designsystem.component.KuiEmptyState
import com.keelim.core.designsystem.theme.KeelimDesignSystemTheme
import com.keelim.core.resource.Res
import com.keelim.core.resource.common_action_retry
import com.keelim.model.Notices
import com.keelim.mygrade.R
import org.jetbrains.compose.resources.stringResource as composeStringResource

@Composable
fun NotesRoute(
    viewModel: NotesViewModel = hiltViewModel(),
) = trace("NotesRoute") {
    val uiState by viewModel.notesUiState.collectAsStateWithLifecycle()
    NotesScreen(
        uiState = uiState,
        onDeleteClick = viewModel::deleteNote,
        onRetry = viewModel::retry,
    )
}

@Composable
fun NotesScreen(
    uiState: SealedUiState<List<Notices>>,
    onDeleteClick: (Notices) -> Unit,
    onRetry: () -> Unit = {},
) = trace("NotesScreen") {
    AnimatedContent(
        targetState = uiState,
        label = "",
    ) { targetState ->
        when (targetState) {
            is SealedUiState.Error -> KuiEmptyState(
                title = stringResource(R.string.mygrade_state_error_title),
                description = stringResource(R.string.mygrade_state_error_description),
                action = {
                    KuiButton(
                        text = composeStringResource(Res.string.common_action_retry),
                        onClick = onRetry,
                    )
                },
                modifier = Modifier.padding(KuiTheme.spacing.cardPadding),
            )
            SealedUiState.Loading -> Loading()
            is SealedUiState.Success -> if (targetState.value.isEmpty()) {
                EmptyView()
            } else {
                NoteSuccessSection(
                    uiState = targetState,
                    onDeleteClick = onDeleteClick,
                )
            }
        }
    }
}

@Composable
fun NoteSuccessSection(
    uiState: SealedUiState.Success<List<Notices>>,
    onDeleteClick: (Notices) -> Unit,
) = trace("NoteSuccessSection") {
    var isMarkedRequireDialog by rememberSaveable {
        mutableStateOf(false)
    }

    if (isMarkedRequireDialog) {
        KuiBasicAlertDialog(
            onDismissRequest = { isMarkedRequireDialog = false },
        ) {
            Column {
                KuiText(
                    text = "노트를 활성화 해야 삭제할 수 있습니다. ",
                    style = KuiTheme.typography.bodyMedium,
                )
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.clickable {
                        isMarkedRequireDialog = false
                    },
                ) {
                    KuiText(
                        text = "확인",
                        style = KuiTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
    LazyColumn {
        items(
            items = uiState.value,
            key = { it.uid },
        ) { item ->
            var isMarked by rememberSaveable {
                mutableStateOf(false)
            }
            NotesItem(
                isMarked = isMarked,
                data = item,
                onClick = {
                    isMarked = !isMarked
                },
                onLongClick = {
                    if (isMarked) {
                        onDeleteClick(item)
                    } else {
                        isMarkedRequireDialog = true
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 480)
@Composable
fun PreviewNotesScreen() {
    KeelimDesignSystemTheme {
        NotesScreen(
            uiState = SealedUiState.Success(
                value = listOf(
                    Notices(
                        uid = 1,
                        title = "hi",
                        note = "note",
                        createdAt = "2026-12-13",
                    ),
                    Notices(
                        uid = 2,
                        title = "hi",
                        note = "notes",
                        createdAt = "2026-12-13",
                    ),
                ),
            ),
            onDeleteClick = {},
        )
    }
}

@Composable
fun NotesItem(
    isMarked: Boolean,
    data: Notices,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) = trace("NotesItem") {
    Box(
        modifier = modifier
            .combinedClickable(
                onClick = { onClick() },
                onLongClick = onLongClick,
            )
            .background(KuiTheme.colorScheme.primary, shape = RoundedCornerShape(space12)),
    ) {
        val boxStartPadding by animateDpAsState(
            targetValue = if (isMarked) space8 else 0.dp,
            label = "",
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = boxStartPadding)
                .background(KuiTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                KuiText(
                    text = data.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold,
                    style = KuiTheme.typography.bodyMedium,
                    color = KuiTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                KuiText(
                    text = data.note,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = KuiTheme.typography.bodySmall,
                    color = KuiTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 1.dp),
                )
                KuiText(
                    text = data.createdAt,
                    maxLines = 1,
                    style = KuiTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                    color = KuiTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
            }
        }
    }
}

@Preview
@Composable
fun PreviewNotesItem() {
    Column {
        NotesItem(
            isMarked = false,
            data = Notices(
                title = "hi",
                note = "note",
            ),
            onClick = {},
            onLongClick = {},
        )
        NotesItem(
            isMarked = true,
            data = Notices(
                title = "hi",
                note = "note",
            ),
            onClick = {},
            onLongClick = {},
        )
        NotesItem(
            isMarked = false,
            data = Notices(
                title = "hi",
                note = "note",
            ),
            onClick = {},
            onLongClick = {},
        )
        NotesItem(
            isMarked = true,
            data = Notices(
                title = "hi",
                note = "note",
            ),
            onClick = {},
            onLongClick = {},
        )
    }
}
