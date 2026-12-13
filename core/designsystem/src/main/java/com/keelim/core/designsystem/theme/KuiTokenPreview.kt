package com.keelim.core.designsystem.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private data class ColorTokenSwatch(
    val label: String,
    val containerColor: Color,
    val contentColor: Color,
)

@Preview(name = "Tokens · Colors (Finance)", showBackground = true, widthDp = 412)
@Composable
private fun FinanceColorTokensPreview() {
    ColorTokensPreviewContent(
        themeId = KuiThemeId.Finance,
        title = "Colors · Finance",
    )
}

@Preview(name = "Tokens · Colors (Finance Dark)", showBackground = true, widthDp = 412)
@Composable
private fun FinanceDarkColorTokensPreview() {
    ColorTokensPreviewContent(
        themeId = KuiThemeId.FinanceDark,
        title = "Colors · Finance Dark",
    )
}

@Preview(name = "Tokens · Colors (Admin BW)", showBackground = true, widthDp = 412)
@Composable
private fun AdminBwColorTokensPreview() {
    ColorTokensPreviewContent(
        themeId = KuiThemeId.AdminBw,
        title = "Colors · Admin BW",
    )
}

@Preview(name = "Tokens · Typography", showBackground = true, widthDp = 412)
@Composable
private fun KuiTypographyTokensPreview() {
    KeelimDesignSystemTheme(themeId = KuiThemeId.Finance) {
        Surface(color = KuiTheme.colorScheme.background) {
            val spacing = KuiTheme.spacing
            val colorScheme = KuiTheme.colorScheme
            val typography = KuiTheme.typography
            val type = KuiTheme.type

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.space4),
                verticalArrangement = Arrangement.spacedBy(spacing.space2),
            ) {
                Text(
                    text = "M3 TYPOGRAPHY",
                    style = type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                TypographySampleRow("displaySmall", "32sp Bold", typography.displaySmall)
                TypographySampleRow("headlineLarge", "24sp SemiBold", typography.headlineLarge)
                TypographySampleRow("headlineSmall", "16sp SemiBold", typography.headlineSmall)
                TypographySampleRow("titleLarge", "20sp SemiBold", typography.titleLarge)
                TypographySampleRow("titleMedium", "13sp Medium", typography.titleMedium)
                TypographySampleRow("bodyLarge", "17sp Normal", typography.bodyLarge)
                TypographySampleRow("bodyMedium", "15sp Normal", typography.bodyMedium)
                TypographySampleRow("bodySmall", "14sp Normal", typography.bodySmall)
                TypographySampleRow("labelLarge", "13sp Medium", typography.labelLarge)
                TypographySampleRow("labelSmall", "11sp Medium", typography.labelSmall)

                Text(
                    text = "EXTENDED KUI TYPE",
                    style = type.overline,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = spacing.space2),
                )
                TypographySampleRow("ticker", "74,200 KRW", type.ticker)
                TypographySampleRow("numeric", "1,234,567.89", type.numeric)
                TypographySampleRow("overline", "SECTION HEADER", type.overline)
                TypographySampleRow("code", "KuiTheme.colors.up", type.code)
            }
        }
    }
}

@Preview(name = "Tokens · Shapes, Spacing & Elevation", showBackground = true, widthDp = 412)
@Composable
private fun KuiShapeSpacingElevationPreview() {
    KeelimDesignSystemTheme(themeId = KuiThemeId.Finance) {
        Surface(color = KuiTheme.colorScheme.background) {
            val spacing = KuiTheme.spacing
            val colorScheme = KuiTheme.colorScheme
            val shapes = KuiTheme.shapes
            val elevation = KuiTheme.elevation

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.space4),
                verticalArrangement = Arrangement.spacedBy(spacing.space3),
            ) {
                Text(
                    text = "SHAPES",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.space2),
                ) {
                    ShapeSample("extraSmall", shapes.extraSmall, Modifier.weight(1f))
                    ShapeSample("small", shapes.small, Modifier.weight(1f))
                    ShapeSample("medium", shapes.medium, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.space2),
                ) {
                    ShapeSample("large", shapes.large, Modifier.weight(1f))
                    ShapeSample("extraLarge", shapes.extraLarge, Modifier.weight(1f))
                }

                Text(
                    text = "SPACING SCALE",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(spacing.space1)) {
                    SpacingSample("space1 (4dp)", spacing.space1)
                    SpacingSample("space2 (8dp)", spacing.space2)
                    SpacingSample("space3 (12dp)", spacing.space3)
                    SpacingSample("space4 (16dp)", spacing.space4)
                    SpacingSample("space6 (24dp)", spacing.space6)
                    SpacingSample("space8 (32dp)", spacing.space8)
                }

                Text(
                    text = "ELEVATION SCALE",
                    style = KuiTheme.type.overline,
                    color = colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.space2),
                ) {
                    ElevationSample("none", elevation.none, Modifier.weight(1f))
                    ElevationSample("card", elevation.card, Modifier.weight(1f))
                    ElevationSample("soft", elevation.soft, Modifier.weight(1f))
                    ElevationSample("panel", elevation.panel, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ColorTokensPreviewContent(
    themeId: KuiThemeId,
    title: String,
) {
    KeelimDesignSystemTheme(themeId = themeId) {
        Surface(color = KuiTheme.colorScheme.background) {
            val scheme = KuiTheme.colorScheme
            val colors = KuiTheme.colors
            val spacing = KuiTheme.spacing

            val schemeSwatches = listOf(
                ColorTokenSwatch("primary", scheme.primary, scheme.onPrimary),
                ColorTokenSwatch("secondary", scheme.secondary, scheme.onSecondary),
                ColorTokenSwatch("surface", scheme.surface, scheme.onSurface),
                ColorTokenSwatch("surfaceVariant", scheme.surfaceVariant, scheme.onSurfaceVariant),
                ColorTokenSwatch("error", scheme.error, scheme.onError),
                ColorTokenSwatch("errorContainer", scheme.errorContainer, scheme.onErrorContainer),
            )
            val extendedSwatches = listOf(
                ColorTokenSwatch("surfaceSoft", colors.surfaceSoft, scheme.onSurface),
                ColorTokenSwatch("surfaceStrong", colors.surfaceStrong, scheme.onSurface),
                ColorTokenSwatch("success", colors.success, colors.onSuccess),
                ColorTokenSwatch("successContainer", colors.successContainer, colors.onSuccessContainer),
                ColorTokenSwatch("warning", colors.warning, colors.onWarning),
                ColorTokenSwatch("warningContainer", colors.warningContainer, colors.onWarningContainer),
                ColorTokenSwatch("info", colors.info, colors.onInfo),
                ColorTokenSwatch("infoContainer", colors.infoContainer, colors.onInfoContainer),
            )
            val marketSwatches = listOf(
                ColorTokenSwatch("up", colors.up, scheme.onPrimary),
                ColorTokenSwatch("upSoft", colors.upSoft, colors.up),
                ColorTokenSwatch("down", colors.down, scheme.onPrimary),
                ColorTokenSwatch("downSoft", colors.downSoft, colors.down),
                ColorTokenSwatch("flat", colors.flat, scheme.onPrimary),
                ColorTokenSwatch("flatSoft", colors.flatSoft, colors.flat),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.space4),
                verticalArrangement = Arrangement.spacedBy(spacing.space3),
            ) {
                Text(
                    text = title,
                    style = KuiTheme.typography.titleLarge,
                    color = scheme.onBackground,
                )
                SwatchSection(label = "M3 COLOR SCHEME", swatches = schemeSwatches)
                SwatchSection(label = "KUI SEMANTIC COLORS", swatches = extendedSwatches)
                SwatchSection(label = "KOREAN MARKET TOKENS", swatches = marketSwatches)
            }
        }
    }
}

@Composable
private fun SwatchSection(
    label: String,
    swatches: List<ColorTokenSwatch>,
) {
    val spacing = KuiTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.space2)) {
        Text(
            text = label,
            style = KuiTheme.type.overline,
            color = KuiTheme.colorScheme.onSurfaceVariant,
        )
        swatches.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.space2),
            ) {
                pair.forEach { swatch ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = KuiTheme.shapes.small,
                        color = swatch.containerColor,
                        border = BorderStroke(1.dp, KuiTheme.colorScheme.outline),
                    ) {
                        Text(
                            text = swatch.label,
                            modifier = Modifier.padding(
                                horizontal = spacing.space3,
                                vertical = spacing.space2,
                            ),
                            style = KuiTheme.typography.labelMedium,
                            color = swatch.contentColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TypographySampleRow(
    tokenName: String,
    sample: String,
    textStyle: TextStyle,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = tokenName,
            style = KuiTheme.type.code,
            color = KuiTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = sample,
            style = textStyle,
            color = KuiTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ShapeSample(
    label: String,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(48.dp),
        shape = shape,
        color = KuiTheme.colors.surfaceSoft,
        border = BorderStroke(1.dp, KuiTheme.colorScheme.outline),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = KuiTheme.typography.labelSmall,
                color = KuiTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun SpacingSample(
    label: String,
    size: Dp,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KuiTheme.spacing.space2),
    ) {
        Text(
            text = label,
            modifier = Modifier.width(108.dp),
            style = KuiTheme.type.code,
            color = KuiTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .width(size)
                .height(10.dp)
                .background(
                    color = KuiTheme.colorScheme.primary,
                    shape = KuiTheme.shapes.extraSmall,
                ),
        )
    }
}

@Composable
private fun ElevationSample(
    label: String,
    shadowElevation: Dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(48.dp),
        shape = KuiTheme.shapes.small,
        color = KuiTheme.colorScheme.surface,
        shadowElevation = shadowElevation,
        border = BorderStroke(1.dp, KuiTheme.colorScheme.outline),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = KuiTheme.typography.labelSmall,
                color = KuiTheme.colorScheme.onSurface,
            )
        }
    }
}
