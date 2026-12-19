package com.keelim.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.keelim.core.designsystem.theme.KeelimDesignSystemTheme
import com.keelim.core.designsystem.theme.KuiTheme
import com.keelim.core.designsystem.theme.KuiThemeId

@Preview(name = "Primitives · Buttons & Badges (Finance)", showBackground = true, widthDp = 412)
@Composable
private fun KuiButtonsAndBadgesFinancePreview() {
    ButtonsAndBadgesPreviewContent(themeId = KuiThemeId.Finance)
}

@Preview(name = "Primitives · Buttons & Badges (Finance Dark)", showBackground = true, widthDp = 412)
@Composable
private fun KuiButtonsAndBadgesFinanceDarkPreview() {
    ButtonsAndBadgesPreviewContent(themeId = KuiThemeId.FinanceDark)
}

@Preview(name = "Primitives · Containers & Feedback (Finance)", showBackground = true, widthDp = 412)
@Composable
private fun KuiContainersAndFeedbackFinancePreview() {
    ContainersAndFeedbackPreviewContent(themeId = KuiThemeId.Finance)
}

@Preview(name = "Primitives · Containers & Feedback (Admin BW)", showBackground = true, widthDp = 412)
@Composable
private fun KuiContainersAndFeedbackAdminBwPreview() {
    ContainersAndFeedbackPreviewContent(themeId = KuiThemeId.AdminBw)
}

@Composable
private fun ButtonsAndBadgesPreviewContent(themeId: KuiThemeId) {
    KeelimDesignSystemTheme(themeId = themeId) {
        Surface(color = KuiTheme.colorScheme.background) {
            val spacing = KuiTheme.spacing
            val colorScheme = KuiTheme.colorScheme

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.space4),
                verticalArrangement = Arrangement.spacedBy(spacing.space3),
            ) {
                Text(
                    text = "KUI BUTTON VARIANTS",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.space2),
                ) {
                    KuiButton(text = "Primary", onClick = {}, variant = KuiButtonVariant.Primary)
                    KuiButton(text = "Secondary", onClick = {}, variant = KuiButtonVariant.Secondary)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.space2),
                ) {
                    KuiButton(text = "Ghost", onClick = {}, variant = KuiButtonVariant.Ghost)
                    KuiButton(text = "Danger", onClick = {}, variant = KuiButtonVariant.Danger)
                }

                Text(
                    text = "KUI BUTTON SIZES & DISABLED",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.space2),
                ) {
                    KuiButton(text = "Sm", onClick = {}, size = KuiButtonSize.Sm)
                    KuiButton(text = "Md", onClick = {}, size = KuiButtonSize.Md)
                    KuiButton(text = "Lg", onClick = {}, size = KuiButtonSize.Lg)
                    KuiButton(text = "Off", onClick = {}, enabled = false)
                }

                Text(
                    text = "KUI BADGE TONES",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.space2)) {
                    KuiBadge(text = "Default", tone = KuiBadgeTone.Default)
                    KuiBadge(text = "Muted", tone = KuiBadgeTone.Muted)
                    KuiBadge(text = "Accent", tone = KuiBadgeTone.Accent)
                    KuiBadge(text = "Success", tone = KuiBadgeTone.Success)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.space2)) {
                    KuiBadge(text = "Warning", tone = KuiBadgeTone.Warning)
                    KuiBadge(text = "Info", tone = KuiBadgeTone.Info)
                    KuiBadge(text = "Danger", tone = KuiBadgeTone.Danger)
                }
            }
        }
    }
}

@Composable
private fun ContainersAndFeedbackPreviewContent(themeId: KuiThemeId) {
    KeelimDesignSystemTheme(themeId = themeId) {
        Surface(color = KuiTheme.colorScheme.background) {
            val spacing = KuiTheme.spacing
            val colorScheme = KuiTheme.colorScheme

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.space4),
                verticalArrangement = Arrangement.spacedBy(spacing.space3),
            ) {
                Text(
                    text = "KUI PANELS",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.space2),
                ) {
                    KuiPanel(modifier = Modifier.weight(1f), variant = KuiPanelVariant.Default) {
                        Text(
                            text = "Default",
                            style = KuiTheme.typography.labelMedium,
                            color = colorScheme.onSurface,
                        )
                    }
                    KuiPanel(modifier = Modifier.weight(1f), variant = KuiPanelVariant.Elevated) {
                        Text(
                            text = "Elevated",
                            style = KuiTheme.typography.labelMedium,
                            color = colorScheme.onSurface,
                        )
                    }
                    KuiPanel(modifier = Modifier.weight(1f), variant = KuiPanelVariant.Soft) {
                        Text(
                            text = "Soft",
                            style = KuiTheme.typography.labelMedium,
                            color = colorScheme.onSurface,
                        )
                    }
                }

                Text(
                    text = "KUI TEXT FIELD",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                KuiTextField(
                    value = "74,200",
                    onValueChange = {},
                    label = "Target Price",
                    placeholder = "Enter price",
                )
                KuiTextField(
                    value = "",
                    onValueChange = {},
                    label = "Validation",
                    placeholder = "Required value",
                    isError = true,
                )

                Text(
                    text = "KUI LOADING STATUS",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                KuiLoadingStatus(variant = KuiLoadingVariant.Inline)
                KuiLoadingStatus(
                    variant = KuiLoadingVariant.Panel,
                    label = "Syncing portfolio",
                    steps = listOf("Fetch", "Verify", "Done"),
                    activeStep = 1,
                )

                Text(
                    text = "KUI TOAST",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                KuiToast(
                    title = "Saved",
                    message = "Design tokens verified.",
                    tone = KuiToastTone.Success,
                    actionLabel = "Undo",
                    onAction = {},
                )
                KuiToast(
                    message = "Network latency detected.",
                    tone = KuiToastTone.Warning,
                )
                KuiToast(
                    message = "Failed to sync.",
                    tone = KuiToastTone.Danger,
                )

                Text(
                    text = "KUI ACCORDION",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                KuiAccordion(
                    items = listOf(
                        KuiAccordionItemState(
                            value = "tokens",
                            title = "Color & Typography Tokens",
                            description = "Finance and Admin BW themes",
                        ),
                        KuiAccordionItemState(
                            value = "primitives",
                            title = "Primitive Components",
                        ),
                    ),
                    expandedValues = setOf("tokens"),
                    onExpandedValuesChange = {},
                ) { item ->
                    Text(
                        text = item.description ?: item.title,
                        style = KuiTheme.typography.bodySmall,
                        color = colorScheme.onSurface,
                    )
                }

                Text(
                    text = "KUI EMPTY STATE",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                KuiEmptyState(
                    title = "No records yet",
                    description = "Add an entry to see summary metrics.",
                    action = {
                        KuiButton(
                            text = "Add entry",
                            onClick = {},
                            size = KuiButtonSize.Sm,
                        )
                    },
                )
            }
        }
    }
}
