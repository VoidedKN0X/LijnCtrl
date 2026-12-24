package com.vknxworks.lijnctrl.ui.nav
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.only
import com.vknxworks.lijnctrl.ui.theme.islandSource

import com.vknxworks.lijnctrl.ui.theme.pulseBackground
import com.vknxworks.lijnctrl.ui.theme.PulseStatusBar
import com.vknxworks.lijnctrl.ui.theme.pulseGlow
import com.vknxworks.lijnctrl.ui.theme.LocalCtrlColors
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.NavigationRailItemDefaults
import com.vknxworks.lijnctrl.ui.theme.CtrlColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.vknxworks.lijnctrl.R
import com.vknxworks.lijnctrl.container
import com.vknxworks.lijnctrl.ui.components.ConfirmDialog
import com.vknxworks.lijnctrl.ui.components.LocalBottomClearance
import com.vknxworks.lijnctrl.ui.components.MessageView
import com.vknxworks.lijnctrl.ui.lines.LineScreen
import com.vknxworks.lijnctrl.ui.lines.TripScreen
import com.vknxworks.lijnctrl.ui.nearby.NearbyScreen
import com.vknxworks.lijnctrl.ui.plan.JourneyScreen
import com.vknxworks.lijnctrl.ui.plan.PickPlaceScreen
import com.vknxworks.lijnctrl.ui.plan.PlanScreen
import com.vknxworks.lijnctrl.ui.search.PlaceScreen
import com.vknxworks.lijnctrl.ui.search.TownScreen
import com.vknxworks.lijnctrl.ui.stops.TimetableScreen
import com.vknxworks.lijnctrl.ui.search.SearchScreen
import com.vknxworks.lijnctrl.ui.settings.SettingsScreen
import com.vknxworks.lijnctrl.ui.settings.YouScreen
import com.vknxworks.lijnctrl.ui.setup.ApiKeyScreen
import com.vknxworks.lijnctrl.ui.stops.StopScreen
import com.vknxworks.lijnctrl.ui.stops.StopsScreen

@Composable
fun AppRoot() {
    val c = LocalContext.current.container
    val hasKey by c.apiKey.hasKey.collectAsStateWithLifecycle()
    val key by c.apiKey.key.collectAsStateWithLifecycle()
    val keyLoaded by c.apiKey.loaded.collectAsStateWithLifecycle()
    val savedReady by c.saved.ready.collectAsStateWithLifecycle()
    val savedUnreadable by c.saved.unreadable.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize().pulseBackground(), color = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground) {
        when {
            // The saved key is still being read from the phone's secure storage (a moment, right after start).
            !keyLoaded -> Unit
            // No key yet (or the saved one can't be read any more): set it up first.
            !hasKey || key == null -> ApiKeyScreen(firstRun = true, unreadable = hasKey && key == null, onDone = {}, onCancel = null)
            // The saved stops and routes are still being read and decrypted (a moment, right after start): no
            // empty Stops tab in the meantime.
            !savedReady -> Unit
            savedUnreadable -> UnreadableSaved()
            else -> MainScaffold()
        }
    }
}

/**
 * The saved stops, lines and routes are encrypted and can't be opened (the key in the phone's secure storage is
 * gone or changed). Nothing was deleted or changed: say so, offer to try again, and only start empty when asked
 * to, keeping the unreadable file aside.
 */
@Composable
private fun UnreadableSaved() {
    val saved = LocalContext.current.container.saved
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf(false) }
    val mayStartEmpty by saved.mayStartEmpty.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        MessageView(
            Icons.Outlined.Lock,
            stringResource(R.string.unreadable_title),
            stringResource(R.string.unreadable_body),
            actionLabel = stringResource(R.string.unreadable_retry),
            onAction = { saved.retry() },
        )
        // Not while the secure storage is only busy: then trying again may be all it takes.
        if (mayStartEmpty) TextButton(onClick = { confirm = true }, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)) {
            Text(stringResource(R.string.unreadable_start_empty), color = CtrlColors.Muted)
        }
    }
    if (confirm) {
        ConfirmDialog(
            title = stringResource(R.string.unreadable_start_empty_title),
            body = stringResource(R.string.unreadable_start_empty_body),
            confirm = stringResource(R.string.unreadable_start_empty),
            onDismiss = { confirm = false },
        ) {
            confirm = false
            scope.launch { saved.startEmpty() }
        }
    }
}

private data class TopDest(val route: Any, val item: TabItem)

private val topDestinations = listOf(
    TopDest(StopsRoute, TabItem(R.string.tab_stops, Icons.Outlined.StarBorder, Icons.Outlined.StarBorder)),
    TopDest(NearbyRoute, TabItem(R.string.tab_nearby, Icons.Outlined.NearMe, Icons.Outlined.NearMe)),
    TopDest(PlanRoute, TabItem(R.string.tab_plan, Icons.Outlined.Directions, Icons.Outlined.Directions)),
    TopDest(SearchRoute, TabItem(R.string.tab_search, Icons.Outlined.Search, Icons.Outlined.Search)),
)

@Composable
private fun MainScaffold() {
    val navController = rememberNavController()
    val navigator = remember(navController) { Navigator(navController) }
    val backStack by navController.currentBackStackEntryAsState()
    val dest = backStack?.destination
    val selectedIndex = topDestinations.indexOfFirst { top -> dest?.hierarchy?.any { it.hasRoute(top.route::class) } == true }

    fun selectTab(i: Int) {
        // The tab you're already on: its page goes back to the top (see TabReselect).
        if (i == selectedIndex) {
            TabReselect.fire(topDestinations[i].route)
            return
        }
        navController.navigate(topDestinations[i].route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Launcher shortcuts: handled here, once the app is unlocked and has its key.
    val context = LocalContext.current
    /** Back to the first page, but a key or password being typed stays under what opens. */
    fun toStart() {
        val typing = listOf<Any>(ApiKeyRoute, GtfsKeyRoute, ExportKeysRoute, ImportKeysRoute).any { runCatching { navController.getBackStackEntry(it) }.isSuccess }
        if (!typing) navController.popBackStack(navController.graph.findStartDestination().id, inclusive = false)
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        // The screens' graph has to be set up before anything can be opened.
        LaunchRequests.pending.handEach(ready = { navController.currentBackStackEntryFlow.first() }) { target ->
            val places = context.container.places
            when (target) {
                is LaunchTarget.Go -> {
                    val place = places.get(target.slot);
                    {
                        com.vknxworks.lijnctrl.ui.plan.Shortcuts.reportUsed(context, target.slot)
                        toStart()
                        if (place == null) {
                            // Not saved yet: pick the place first (it's then saved for next time).
                            navController.navigate(PlanRoute) { launchSingleTop = true }
                            navController.navigate(PickPlaceRoute(forFrom = false, saveAs = target.slot.name, thenPlan = true)) { launchSingleTop = true }
                        } else {
                            com.vknxworks.lijnctrl.ui.plan.PlanState.goTo(place.toPoint(), plan = true)
                            navController.navigate(PlanRoute) { launchSingleTop = true }
                        }
                    }
                }
                is LaunchTarget.Commute -> {
                    val home = places.get(com.vknxworks.lijnctrl.data.plan.SavedPlacesRepository.Slot.HOME)
                    val work = places.get(com.vknxworks.lijnctrl.data.plan.SavedPlacesRepository.Slot.WORK);
                    {
                        toStart()
                        if (home != null && work != null) {
                            com.vknxworks.lijnctrl.ui.plan.PlanState.between(
                                (if (target.toWork) home else work).toPoint(),
                                (if (target.toWork) work else home).toPoint(),
                                plan = true,
                            )
                        }
                        navController.navigate(PlanRoute) { launchSingleTop = true }
                    }
                }
            }
        }
    }

    // What is being typed stays while a page opened from outside lies on top.
    val shelf = remember(navController) { EditorShelf() }
    CompositionLocalProvider(LocalNavigator provides navigator, LocalEditorShelf provides shelf) {
        // One navigation host for both layouts: turning the phone keeps the page you were on and what you typed.
        val host = remember(navController) { androidx.compose.runtime.movableContentOf { AppNavHost(navController) } }
        BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).pulseGlow(LocalCtrlColors.current.isDark).windowInsetsPadding(sideInsets())) {
            if (maxWidth >= 600.dp) {
                // Tablets and unfolded foldables: a side rail.
                Row(Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxHeight().statusBarsPadding(),
                    ) {
                        Spacer(Modifier.weight(1f))
                        topDestinations.forEachIndexed { i, top ->
                            val selected = i == selectedIndex
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectTab(i) },
                                icon = { Icon(if (selected) top.item.selectedIcon else top.item.icon, contentDescription = stringResource(top.item.label)) },
                                label = { Text(stringResource(top.item.label)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CtrlColors.OnAccent,
                                    selectedTextColor = CtrlColors.AccentText,
                                    indicatorColor = CtrlColors.Accent,
                                    unselectedIconColor = CtrlColors.Muted,
                                    unselectedTextColor = CtrlColors.Muted,
                                ),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                    Box(Modifier.weight(1f).fillMaxHeight().navigationBarsPadding()) { host() }
                }
            } else {
                PhoneLayout(host, showTabs = selectedIndex >= 0, selectedIndex = selectedIndex, onSelect = ::selectTab)
            }
            PulseStatusBar(LocalCtrlColors.current.isDark)
        }
    }
}

/**
 * Phones: content runs edge to edge and scrolls under the floating Ctrl tab bar.
 * The bar shows on the main tabs; pushed screens get the full height.
 */
@Composable
private fun PhoneLayout(host: @Composable () -> Unit, showTabs: Boolean, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val density = LocalDensity.current
    var overlayHeight by remember { mutableStateOf(0.dp) }

    CompositionLocalProvider(LocalBottomClearance provides if (showTabs) overlayHeight else 0.dp) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (showTabs) Modifier else Modifier.navigationBarsPadding()),
            ) {
                host()
            }
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { overlayHeight = with(density) { it.height.toDp() } }
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedVisibility(
                    visible = showTabs,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                ) {
                    CtrlBottomBar(
                        items = topDestinations.map { it.item },
                        selectedIndex = selectedIndex,
                        onSelect = onSelect,
                    )
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(navController: NavHostController) {
    NavHost(navController, startDestination = StopsRoute, modifier = Modifier.islandSource()) {
        composable<StopsRoute> { StopsScreen() }
        composable<NearbyRoute> { NearbyScreen() }
        composable<SearchRoute> { SearchScreen() }
        composable<PlanRoute> { PlanScreen() }
        composable<PickPlaceRoute> { it.toRoute<PickPlaceRoute>().let { r -> PickPlaceScreen(r.forFrom, r.saveAs, r.thenPlan) } }
        composable<JourneyRoute> { JourneyScreen(it.toRoute<JourneyRoute>().index) }
        composable<LeaveRemindersRoute> { com.vknxworks.lijnctrl.ui.plan.LeaveRemindersScreen() }
        composable<GtfsKeyRoute> { com.vknxworks.lijnctrl.ui.live.GtfsKeyScreen() }
        composable<ExportKeysRoute> { com.vknxworks.lijnctrl.ui.settings.ExportKeysScreen() }
        composable<ImportKeysRoute> { com.vknxworks.lijnctrl.ui.settings.ImportKeysScreen() }
        composable<RouteMapRoute> { com.vknxworks.lijnctrl.ui.plan.RouteMapScreen(it.toRoute<RouteMapRoute>().index) }

        composable<StopRoute> { val r = it.toRoute<StopRoute>(); StopScreen(r.entity, r.number, r.name) }
        composable<TimetableRoute> { val r = it.toRoute<TimetableRoute>(); TimetableScreen(r.entity, r.number, r.name) }
        composable<LineRoute> { val r = it.toRoute<LineRoute>(); LineScreen(r.entity, r.line, r.direction) }
        composable<TripRoute> { val r = it.toRoute<TripRoute>(); TripScreen(r.entity, r.line, r.direction, r.trip, r.date, r.fromStop) }
        composable<TownRoute> { val r = it.toRoute<TownRoute>(); TownScreen(r.number, r.name) }
        composable<OtherStopRoute> { val r = it.toRoute<OtherStopRoute>(); com.vknxworks.lijnctrl.ui.stops.OtherStopScreen(r.stopId, r.name) }
        composable<PlaceRoute> { val r = it.toRoute<PlaceRoute>(); PlaceScreen(r.latitude, r.longitude, r.name, r.detail) }
        composable<YouRoute> { YouScreen() }
        composable<SettingsRoute> { SettingsScreen() }
        composable<ApiKeyRoute> {
            val navigator = LocalNavigator.current
            ApiKeyScreen(firstRun = false, unreadable = false, onDone = navigator::back, onCancel = navigator::back)
        }
    }
}

/**
 * Sideways, the navigation buttons and the camera cutout sit at the left or right edge: the screens keep clear of
 * them (the background still runs edge to edge).
 */
@Composable
private fun sideInsets(): androidx.compose.foundation.layout.WindowInsets =
    androidx.compose.foundation.layout.WindowInsets.navigationBars.union(androidx.compose.foundation.layout.WindowInsets.displayCutout)
        .only(androidx.compose.foundation.layout.WindowInsetsSides.Horizontal)
