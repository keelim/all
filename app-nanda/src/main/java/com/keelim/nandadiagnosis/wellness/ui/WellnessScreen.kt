package com.keelim.nandadiagnosis.wellness.ui

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.trace
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.keelim.common.platform.privacy.PrivacySettings
import com.keelim.core.navigation.AppRoute
import com.keelim.core.navigation.NandaRoute
import com.keelim.model.wellness.CareCondition
import com.keelim.model.wellness.DailyCheckIn
import com.keelim.model.wellness.Routine
import com.keelim.nandadiagnosis.R
import com.keelim.nandadiagnosis.wellness.WellnessUiState
import com.keelim.nandadiagnosis.wellness.WellnessValidationError
import com.keelim.nandadiagnosis.wellness.ads.RoutineAdBanner
import com.keelim.nandadiagnosis.wellness.domain.MeasurementState
import com.keelim.nandadiagnosis.wellness.domain.RoutineKind
import com.keelim.nandadiagnosis.wellness.morning.MorningSignalUiState
import com.keelim.nandadiagnosis.wellness.morning.MorningSignalViewModel
import com.keelim.nandadiagnosis.wellness.summarizePreviousWeek
import java.time.Duration
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WellnessScreen(
    uiState: WellnessUiState,
    onSaveCheckIn: (DailyCheckIn) -> Boolean,
    onSaveCareCheckIn: (CareCondition, Boolean?, Boolean?, Boolean?) -> Unit,
    onDeleteCheckIn: (String) -> Unit,
    onSaveMeasurement: (String, String, MeasurementState) -> Boolean,
    onAddRoutine: (String, RoutineKind) -> Boolean,
    onSetRoutineCompletion: (Routine, Boolean, Int?) -> Unit,
    onDeleteRoutine: (Routine) -> Unit,
    canLoadAd: Boolean = false,
    privacyOptionsRequired: Boolean = false,
    onOpenAdPrivacyOptions: () -> Unit = {},
    privacySettings: PrivacySettings = PrivacySettings(
        appLockEnabled = false,
        obscureRecentApps = true,
        blockScreenshots = true,
        autoLockTimeout = Duration.ofMinutes(5),
    ),
    onUpdatePrivacySettings: (PrivacySettings) -> Unit = {},
    morningSignalViewModel: MorningSignalViewModel? = null,
    initialTab: WellnessDestination = WellnessDestination.TODAY,
    initialPrivacyMode: Boolean = true,
    initialToolsPreviewDestination: ToolsPreviewDestination? = null,
    morningSignalPreviewState: MorningSignalUiState? = null,
    todayListState: LazyListState? = null,
) = trace("WellnessScreen") {
    val initialToolsSubRoute = when (initialToolsPreviewDestination) {
        ToolsPreviewDestination.MEASUREMENTS -> NandaRoute.Measurements
        ToolsPreviewDestination.MORNING_SIGNAL -> NandaRoute.MorningSignal
        null -> null
    }
    val navigationState = rememberNandaNavigationState(
        startRoute = NandaRoute.Today,
        initialTopLevelRoute = initialTab.route,
        initialToolsSubRoute = initialToolsSubRoute,
    )
    val navigator = remember(navigationState) { NandaNavigator(navigationState) }
    var privacyMode by rememberSaveable { mutableStateOf(initialPrivacyMode) }
    var showCheckIn by rememberSaveable { mutableStateOf(false) }
    var planSuggestion by rememberSaveable { mutableStateOf<WeeklyReviewAction?>(null) }

    LaunchedEffect(privacyMode) {
        if (privacyMode) {
            navigator.popSubRoute(NandaRoute.Insights, NandaRoute.WeeklyReview)
        }
    }

    val openTodayCheckIn: () -> Unit = {
        navigator.navigate(NandaRoute.Today)
        showCheckIn = true
    }
    val updatePrivacyMode: (Boolean) -> Unit = { next ->
        privacyMode = next
        onUpdatePrivacySettings(
            privacySettings.copy(
                blockScreenshots = next,
                obscureRecentApps = next,
            ),
        )
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val navigationSuiteColors = NavigationSuiteDefaults.colors(
        navigationBarContainerColor = MaterialTheme.colorScheme.surface,
        navigationRailContainerColor = MaterialTheme.colorScheme.surface,
        navigationDrawerContainerColor = MaterialTheme.colorScheme.surface,
    )
    val itemColors = NavigationSuiteDefaults.itemColors(
        navigationBarItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        navigationRailItemColors = NavigationRailItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        navigationDrawerItemColors = NavigationDrawerItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )

    NavigationSuiteScaffold(
        navigationSuiteColors = navigationSuiteColors,
        navigationSuiteItems = {
            WellnessDestination.entries.forEach { destination ->
                val selected = navigationState.topLevelRoute == destination.route
                item(
                    selected = selected,
                    onClick = { navigator.navigate(destination.route) },
                    icon = {
                        Icon(
                            painter = painterResource(destination.iconRes),
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(destination.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = itemColors,
                )
            }
        },
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                WellnessTopBar(
                    privacyMode = privacyMode,
                    onPrivacyModeChange = { updatePrivacyMode(!privacyMode) },
                    scrollBehavior = scrollBehavior,
                )
            },
            bottomBar = {
                RoutineAdBanner(
                    canLoadAd = canLoadAd,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
        ) { contentPadding ->
            val entries = entryProvider<AppRoute> {
                entry<NandaRoute.Today> {
                    TodayScreen(
                        uiState = uiState,
                        privacyMode = privacyMode,
                        onSaveCheckIn = onSaveCheckIn,
                        onSaveCareCheckIn = onSaveCareCheckIn,
                        onDeleteCheckIn = onDeleteCheckIn,
                        onSetRoutineCompletion = onSetRoutineCompletion,
                        showCheckIn = showCheckIn && navigationState.currentRoute == NandaRoute.Today,
                        onShowCheckInChange = { showCheckIn = it },
                        onOpenPlan = { navigator.navigate(NandaRoute.Plan) },
                        contentPadding = contentPadding,
                        listState = todayListState,
                    )
                }
                entry<NandaRoute.Plan> {
                    PlanScreen(
                        uiState = uiState,
                        onAddRoutine = onAddRoutine,
                        onSetRoutineCompletion = onSetRoutineCompletion,
                        onDeleteRoutine = onDeleteRoutine,
                        suggestion = planSuggestion,
                        onDismissSuggestion = { planSuggestion = null },
                        contentPadding = contentPadding,
                    )
                }
                entry<NandaRoute.Insights> {
                    InsightsScreen(
                        uiState = uiState,
                        privacyMode = privacyMode,
                        onOpenWeeklyReview = { navigator.navigate(NandaRoute.WeeklyReview) },
                        contentPadding = contentPadding,
                    )
                }
                entry<NandaRoute.WeeklyReview> {
                    val today = LocalDate.now()
                    val review = if (privacyMode || uiState.isLoading) {
                        null
                    } else {
                        remember(today, uiState.checkIns, uiState.careCheckIns, uiState.routines, uiState.completions) {
                            summarizePreviousWeek(
                                today = today,
                                checkIns = uiState.checkIns,
                                careCheckIns = uiState.careCheckIns,
                                routines = uiState.routines,
                                completions = uiState.completions,
                            )
                        }
                    }
                    if (!privacyMode && review != null) {
                        WeeklyReviewDetails(
                            review = review,
                            onBack = { navigator.goBack() },
                            onOpenCheckIn = {
                                navigator.popSubRoute(NandaRoute.Insights, NandaRoute.WeeklyReview)
                                openTodayCheckIn()
                            },
                            onChooseAction = { action ->
                                navigator.popSubRoute(NandaRoute.Insights, NandaRoute.WeeklyReview)
                                planSuggestion = action
                                navigator.navigate(NandaRoute.Plan)
                            },
                            contentPadding = contentPadding,
                        )
                    }
                }
                entry<NandaRoute.Tools> {
                    ToolsScreen(
                        uiState = uiState,
                        privacyMode = privacyMode,
                        onPrivacyModeChange = updatePrivacyMode,
                        privacyOptionsRequired = privacyOptionsRequired,
                        onOpenAdPrivacyOptions = onOpenAdPrivacyOptions,
                        privacySettings = privacySettings,
                        onUpdatePrivacySettings = onUpdatePrivacySettings,
                        onNavigateToTab = { navigator.navigate(it.route) },
                        onOpenCheckIn = openTodayCheckIn,
                        onSaveMeasurement = onSaveMeasurement,
                        onOpenMeasurements = { navigator.navigate(NandaRoute.Measurements) },
                        onOpenMorningSignal = { navigator.navigate(NandaRoute.MorningSignal) },
                        contentPadding = contentPadding,
                    )
                }
                entry<NandaRoute.Measurements> {
                    MeasurementToolScreen(
                        measurements = uiState.measurements,
                        privacyMode = privacyMode,
                        hasValidationError = WellnessValidationError.MEASUREMENT in uiState.validationErrors,
                        onBack = { navigator.goBack() },
                        onSaveMeasurement = onSaveMeasurement,
                        contentPadding = contentPadding,
                    )
                }
                entry<NandaRoute.MorningSignal> {
                    if (morningSignalPreviewState != null) {
                        MorningSignalScreen(
                            uiState = morningSignalPreviewState,
                            onBack = { navigator.goBack() },
                            onEnabledChange = {},
                            onTimeChange = { _, _ -> },
                            contentPadding = contentPadding,
                        )
                    } else {
                        MorningSignalRoute(
                            onBack = { navigator.goBack() },
                            viewModel = morningSignalViewModel ?: hiltViewModel(),
                            contentPadding = contentPadding,
                        )
                    }
                }
            }
            NavDisplay(
                entries = navigationState.toDecoratedEntries(entries),
                onBack = { navigator.goBack() },
                modifier = Modifier.fillMaxSize().consumeWindowInsets(contentPadding),
                transitionSpec = {
                    ContentTransform(
                        slideInHorizontally(tween(220)) { width -> width / 8 } + fadeIn(tween(180)),
                        slideOutHorizontally(tween(180)) { width -> -width / 10 } + fadeOut(tween(140)),
                    )
                },
                popTransitionSpec = {
                    ContentTransform(
                        slideInHorizontally(tween(220)) { width -> -width / 8 } + fadeIn(tween(180)),
                        slideOutHorizontally(tween(180)) { width -> width / 10 } + fadeOut(tween(140)),
                    )
                },
                predictivePopTransitionSpec = {
                    ContentTransform(
                        slideInHorizontally(tween(220)) { width -> -width / 8 } + fadeIn(tween(180)),
                        slideOutHorizontally(tween(180)) { width -> width / 10 } + fadeOut(tween(140)),
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WellnessTopBar(
    privacyMode: Boolean,
    onPrivacyModeChange: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val privacyState = stringResource(
        if (privacyMode) R.string.wellness_privacy_on else R.string.wellness_privacy_off,
    )
    val privacyTint by animateColorAsState(
        targetValue = if (privacyMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220),
        label = "privacyTint",
    )
    TopAppBar(
        title = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_waves),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        actions = {
            val compact = LocalConfiguration.current.screenWidthDp / LocalDensity.current.fontScale < 320
            Row(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = privacyMode,
                        role = Role.Switch,
                        onValueChange = { onPrivacyModeChange() },
                    )
                    .semantics { stateDescription = privacyState },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .background(privacyTint.copy(alpha = 0.12f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = if (privacyMode) rememberVectorPainter(Icons.Outlined.Lock)
                        else painterResource(R.drawable.ic_unlocked),
                        contentDescription = stringResource(R.string.wellness_privacy_mode),
                        modifier = Modifier.size(20.dp),
                        tint = privacyTint,
                    )
                    if (!compact) {
                        Text(
                            text = privacyState,
                            modifier = Modifier.clearAndSetSemantics {},
                            style = MaterialTheme.typography.labelMedium,
                            color = privacyTint,
                        )
                    }
                }
            }
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
internal fun PaddingValues.plus(
    start: Dp = 0.dp,
    top: Dp = 0.dp,
    end: Dp = 0.dp,
    bottom: Dp = 0.dp,
): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(layoutDirection) + start,
        top = calculateTopPadding() + top,
        end = calculateEndPadding(layoutDirection) + end,
        bottom = calculateBottomPadding() + bottom,
    )
}

internal object WellnessUiFormat {
    fun date(date: LocalDate): String = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(Locale.getDefault())
        .format(date)

    fun weekday(date: LocalDate): String =
        date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())
}
