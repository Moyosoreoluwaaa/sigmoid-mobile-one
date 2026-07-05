package com.example.presentation.ui

import androidx.activity.compose.BackHandler
import com.example.ui.theme.LocalThemeIsDark
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.presentation.SigmoidViewModel
import com.example.presentation.Tab
import com.example.presentation.ui.components.CastVoteDialog
import com.example.presentation.ui.components.CreateMarketWizardDialog
import com.example.presentation.ui.components.FiltersDialog
import com.example.presentation.ui.screens.*
import com.example.presentation.util.parseTailwindColor
import com.example.presentation.navigation.*
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SigmoidApp(viewModel: SigmoidViewModel) {
    val isInitialized by viewModel.isInitialized.collectAsStateWithLifecycle()
    if (!isInitialized) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedMarketId by viewModel.selectedMarketId.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val markets by viewModel.markets.collectAsStateWithLifecycle()
    val userSession by viewModel.userSession.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var showCreateWizard by remember { mutableStateOf(false) }
    var showVoteDialogMarketId by remember { mutableStateOf<Int?>(null) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var showNetworkController by remember { mutableStateOf(false) }

    // Bidirectional Navigation Synchronization:
    // 1. Sync from current backstack destination to ViewModel
    LaunchedEffect(currentDestination) {
        currentDestination?.let { dest ->
            when {
                dest.hasRoute<HomeRoute>() -> {
                    viewModel.navigateTo(Tab.Home)
                }
                dest.hasRoute<ExploreRoute>() -> {
                    viewModel.navigateTo(Tab.Explore)
                }
                dest.hasRoute<ProfileRoute>() -> {
                    viewModel.navigateTo(Tab.Profile)
                }
                dest.hasRoute<SubmissionStatusRoute>() -> {
                    viewModel.navigateTo(Tab.SubmissionStatus)
                }
                dest.hasRoute<AllPredictionsRoute>() -> {
                    viewModel.navigateTo(Tab.AllPredictions)
                }
                dest.hasRoute<MarketDetailRoute>() -> {
                    val route = navBackStackEntry?.toRoute<MarketDetailRoute>()
                    if (route != null) {
                        viewModel.selectMarket(route.marketId)
                    }
                }
            }
        }
    }

    // 2. Sync from ViewModel state changes to NavController (e.g. from submissions/wizard)
    LaunchedEffect(activeTab) {
        if (activeTab == Tab.SubmissionStatus && currentDestination?.hasRoute<SubmissionStatusRoute>() == false) {
            navController.navigate(SubmissionStatusRoute) {
                popUpTo(HomeRoute) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else if (activeTab == Tab.Home && currentDestination?.hasRoute<HomeRoute>() == false) {
            navController.navigate(HomeRoute) {
                popUpTo(HomeRoute) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else if (activeTab == Tab.Explore && currentDestination?.hasRoute<ExploreRoute>() == false) {
            navController.navigate(ExploreRoute) {
                popUpTo(HomeRoute) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else if (activeTab == Tab.Profile && currentDestination?.hasRoute<ProfileRoute>() == false) {
            navController.navigate(ProfileRoute) {
                popUpTo(HomeRoute) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else if (activeTab == Tab.AllPredictions && currentDestination?.hasRoute<AllPredictionsRoute>() == false) {
            navController.navigate(AllPredictionsRoute)
        }
    }

    LaunchedEffect(selectedMarketId) {
        val mId = selectedMarketId
        if (mId != null && currentDestination?.hasRoute<MarketDetailRoute>() == false) {
            navController.navigate(MarketDetailRoute(mId))
        } else if (mId == null && currentDestination?.hasRoute<MarketDetailRoute>() == true) {
            navController.popBackStack()
        }
    }

    // Display a dynamic floating toast notification when trigger states fire
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(3000)
            viewModel.clearToast()
        }
    }

    val isMarketDetail = currentDestination?.hasRoute<MarketDetailRoute>() == true
    val isHome = currentDestination?.hasRoute<HomeRoute>() == true
    val isExplore = currentDestination?.hasRoute<ExploreRoute>() == true
    val isProfile = currentDestination?.hasRoute<ProfileRoute>() == true
    val isSubmissionStatus = currentDestination?.hasRoute<SubmissionStatusRoute>() == true
    val isAllPredictions = currentDestination?.hasRoute<AllPredictionsRoute>() == true
    val isAuth = currentDestination?.hasRoute<AuthRoute>() == true

    if (isExplore || isProfile || isSubmissionStatus || isAuth) {
        BackHandler {
            viewModel.navigateTo(Tab.Home)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (!isAuth) {
                if (isMarketDetail) {
                val currentMarketId = navBackStackEntry?.toRoute<MarketDetailRoute>()?.marketId
                val market = currentMarketId?.let { id -> markets.find { it.id == id } }
                TopAppBar(
                    title = {
                        Text(
                            text = market?.title ?: "Market Details",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Directory"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    scrollBehavior = scrollBehavior
                )
            } else {
                when {
                    isHome -> {
                        CenterAlignedTopAppBar(
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(Color(0xFF2563EB), Color(0xFF4F46E5))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "S",
                                            color = Color.White,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            fontStyle = FontStyle.Italic
                                        )
                                    }
                                    Text(
                                        text = "SIGMOID",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            },
                            actions = {
                                val isDark = LocalThemeIsDark.current
                                IconButton(onClick = { viewModel.toggleTheme(isDark) }) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle theme",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!userSession.isLoggedIn) {
                                    IconButton(
                                        onClick = { navController.navigate(AuthRoute) },
                                        modifier = Modifier.testTag("nav_to_auth_btn_home")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Login,
                                            contentDescription = "Sign In",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            .clickable { viewModel.navigateTo(Tab.Profile) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = userSession.name.take(1).uppercase(),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            scrollBehavior = scrollBehavior
                        )
                    }
                    isExplore -> {
                        TopAppBar(
                            title = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Explore",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Discover collective intelligence models on events across critical sectors.",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            actions = {
                                val isDark = LocalThemeIsDark.current
                                IconButton(onClick = { viewModel.toggleTheme(isDark) }) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle theme",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { showNetworkController = true },
                                    modifier = Modifier.testTag("network_emulator_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudSync,
                                        contentDescription = "Sync & Network Settings",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (!userSession.isLoggedIn) {
                                    IconButton(
                                        onClick = { navController.navigate(AuthRoute) },
                                        modifier = Modifier.testTag("nav_to_auth_btn_explore")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Login,
                                            contentDescription = "Sign In",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            .clickable { viewModel.navigateTo(Tab.Profile) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = userSession.name.take(1).uppercase(),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            scrollBehavior = scrollBehavior
                        )
                    }
                    isProfile -> {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "My Profile",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            },
                            actions = {
                                val isDark = LocalThemeIsDark.current
                                IconButton(onClick = { viewModel.toggleTheme(isDark) }) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle theme",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            scrollBehavior = scrollBehavior
                        )
                    }
                    isSubmissionStatus -> {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Submission Tracker",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            scrollBehavior = scrollBehavior
                        )
                    }
                    isAllPredictions -> {
                        TopAppBar(
                            title = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "All Predictions",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Full historic logs of your continuous forecast indices.",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back to Profile"
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                                navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            scrollBehavior = scrollBehavior
                        )
                    }
                }
              }
            }
        },
        bottomBar = {
            if (!isMarketDetail && !isAllPredictions && !isAuth) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = isHome,
                        onClick = {
                            viewModel.navigateTo(Tab.Home)
                        },
                        icon = {
                            Icon(
                                imageVector = if (isHome) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Home tab"
                            )
                        },
                        label = { Text("Home", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_home")
                    )
                    NavigationBarItem(
                        selected = isExplore,
                        onClick = {
                            viewModel.navigateTo(Tab.Explore)
                        },
                        icon = {
                            Icon(
                                imageVector = if (isExplore) Icons.Filled.Explore else Icons.Outlined.Explore,
                                contentDescription = "Explore tab"
                            )
                        },
                        label = { Text("Explore", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_explore")
                    )
                    NavigationBarItem(
                        selected = isProfile || isAllPredictions,
                        onClick = {
                            viewModel.navigateTo(Tab.Profile)
                        },
                        icon = {
                            Icon(
                                imageVector = if (isProfile) Icons.Filled.Person else Icons.Outlined.Person,
                                contentDescription = "Profile tab"
                            )
                        },
                        label = { Text("Profile", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_profile")
                    )
                }
            }
        },
        floatingActionButton = {
            if (!isMarketDetail && !isAuth) {
                FloatingActionButton(
                    onClick = {
                        viewModel.startWizard()
                        showCreateWizard = true
                    },
                    containerColor = Color(0xFF2563EB),
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("create_market_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create new market",
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = HomeRoute,
                modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    )
                }
            ) {
                composable<HomeRoute> {
                    HomeScreen(
                        viewModel = viewModel,
                        onMarketClick = { marketId -> navController.navigate(MarketDetailRoute(marketId)) },
                        onVoteClick = { showVoteDialogMarketId = it },
                        onNavigateToExplore = { navController.navigate(ExploreRoute) },
                        onNavigateToSubmissionStatus = { navController.navigate(SubmissionStatusRoute) }
                    )
                }
                composable<ExploreRoute> {
                    ExploreScreen(
                        viewModel = viewModel,
                        onMarketClick = { marketId -> navController.navigate(MarketDetailRoute(marketId)) },
                        onVoteClick = { showVoteDialogMarketId = it },
                        onFilterClick = { showFilterDialog = true }
                    )
                }
                composable<ProfileRoute> {
                    ProfileScreen(
                        viewModel = viewModel,
                        onMarketClick = { marketId -> navController.navigate(MarketDetailRoute(marketId)) },
                        onNavigateToSubmissionStatus = { navController.navigate(SubmissionStatusRoute) },
                        onNavigateToAllPredictions = { navController.navigate(AllPredictionsRoute) },
                        onNavigateToAuth = { navController.navigate(AuthRoute) }
                    )
                }
                composable<SubmissionStatusRoute> {
                    SubmissionStatusScreen(
                        viewModel = viewModel,
                        onEditClick = {
                            viewModel.startWizard()
                            showCreateWizard = true
                        },
                        onNavigateToProfile = { navController.navigate(ProfileRoute) }
                    )
                }
                composable<AllPredictionsRoute> {
                    AllPredictionsScreen(
                        viewModel = viewModel,
                        onMarketClick = { marketId -> navController.navigate(MarketDetailRoute(marketId)) }
                    )
                }
                composable<MarketDetailRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<MarketDetailRoute>()
                    MarketDetailScreen(
                        marketId = route.marketId,
                        viewModel = viewModel,
                        onVoteClick = { showVoteDialogMarketId = it }
                    )
                }
                composable<AuthRoute> {
                    AuthScreen(
                        viewModel = viewModel,
                        onBackToGuest = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            // Elegant Animated Toast Notification Overlay
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -50 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -50 }),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
                    .zIndex(100f)
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .widthIn(max = 400.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Success",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = toastMessage ?: "",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Overlays / Overarching Sheets Dialogs
    if (showCreateWizard) {
        CreateMarketWizardDialog(
            viewModel = viewModel,
            onDismiss = { showCreateWizard = false }
        )
    }

    if (showVoteDialogMarketId != null) {
        CastVoteDialog(
            marketId = showVoteDialogMarketId!!,
            viewModel = viewModel,
            onDismiss = { showVoteDialogMarketId = null }
        )
    }

    if (showFilterDialog) {
        FiltersDialog(
            viewModel = viewModel,
            onDismiss = { showFilterDialog = false }
        )
    }

    if (showNetworkController) {
        AlertDialog(
            onDismissRequest = { showNetworkController = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        tint = Color(0xFF2563EB)
                    )
                    Text("Infra & Network Emulator", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Simulate offline sync, latency, and edge cases to test our local-first Room DB (SSOT) architecture.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Option 1: Real Network Sync (Shimmer -> Success)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showNetworkController = false
                                viewModel.refreshMarkets(forceError = false, forceEmpty = false, latencyMs = 1500)
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = Color(0xFF2563EB)
                            )
                            Column {
                                Text("Simulate Network Sync", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1E3A8A))
                                Text("Fetch from API with 1.5s latency, write to Room, and display.", fontSize = 10.sp, color = Color(0xFF3B82F6))
                            }
                        }
                    }

                    // Option 2: Connection / Network Error (Shimmer -> Error)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showNetworkController = false
                                viewModel.refreshMarkets(forceError = true, forceEmpty = false, latencyMs = 1500)
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = null,
                                tint = Color(0xFFDC2626)
                            )
                            Column {
                                Text("Simulate Connection Error", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF7F1D1D))
                                Text("Throws IOException to trigger 'Something went wrong' UI.", fontSize = 10.sp, color = Color(0xFFEF4444))
                            }
                        }
                    }

                    // Option 3: Empty Cache (No markets yet)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showNetworkController = false
                                viewModel.clearMarkets()
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column {
                                Text("Clear Room Cache (Empty State)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF334155))
                                Text("Empties markets to show 'No markets yet' view.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Option 4: Reset & Seed Cache
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showNetworkController = false
                                viewModel.resetMarkets()
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudQueue,
                                contentDescription = null,
                                tint = Color(0xFF16A34A)
                            )
                            Column {
                                Text("Reset Cache & Seeding", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF14532D))
                                Text("Re-seeds SQLite database with standard mock data.", fontSize = 10.sp, color = Color(0xFF22C55E))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNetworkController = false }) {
                    Text("Close", color = Color(0xFF2563EB), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
