package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.game.BoardThemeStyle
import com.example.game.KnitGameViewModel
import com.example.game.LevelCatalog
import com.example.ui.components.OutlinedArcadeText
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.CardCream
import com.example.ui.theme.CoralYarnDark
import com.example.ui.theme.CoralYarnPrimary
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.DeepCocoa
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.MintPlusGreen
import com.example.ui.theme.MutedCocoa
import com.example.ui.theme.OceanDeepTop
import com.example.ui.theme.OceanMidAzure
import com.example.ui.theme.SoftWheat
import com.example.ui.theme.SunGoldTertiary
import com.example.ui.theme.WarmLinen
import com.example.ui.theme.YarnBlue
import com.example.ui.theme.YarnOrange
import com.example.ui.theme.YarnPurple
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable data object Home : AppRoute
    @Serializable data object Play : AppRoute
    @Serializable data object Gallery : AppRoute
    @Serializable data object Shop : AppRoute
    @Serializable data object Settings : AppRoute
}

private data class NavTabItem(
    val route: AppRoute,
    val labelRes: Int,
    val subtitle: String,
    val accentColor: Color,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navTabs = listOf(
    NavTabItem(AppRoute.Home, R.string.nav_home, "Main Studio Hub", CoralYarnPrimary, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavTabItem(AppRoute.Play, R.string.nav_play, "Continue Puzzle", MintPlusGreen, Icons.Filled.PlayArrow, Icons.Outlined.PlayArrow, "nav_play"),
    NavTabItem(AppRoute.Gallery, R.string.nav_levels, "All 21 Artworks", YarnBlue, Icons.Filled.GridView, Icons.Outlined.GridView, "nav_gallery"),
    NavTabItem(AppRoute.Shop, R.string.nav_shop, "Coins & Boosters", YarnOrange, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_shop"),
    NavTabItem(AppRoute.Settings, R.string.nav_settings, "Audio & Preferences", YarnPurple, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings"),
)

@Composable
fun KnitUnravelApp(
    gameViewModel: KnitGameViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteName = backStackEntry?.destination?.route

    val gameState by gameViewModel.gameState.collectAsStateWithLifecycle()
    val wallet by gameViewModel.walletState.collectAsStateWithLifecycle()
    val levelProgress by gameViewModel.levelProgressList.collectAsStateWithLifecycle()
    val storeProducts by gameViewModel.storeProducts.collectAsStateWithLifecycle()
    val billingState by gameViewModel.billingConnectionState.collectAsStateWithLifecycle()
    val adMobStatus by gameViewModel.adMobStatus.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    LaunchedEffect(Unit) {
        gameViewModel.toastMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateToTab(route: AppRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
        coroutineScope.launch { drawerState.close() }
    }

    val openMenu: () -> Unit = {
        coroutineScope.launch { drawerState.open() }
    }

    val isPlayScreen = currentRouteName?.contains("Play") == true
    val isHomeScreen = currentRouteName == null || currentRouteName.contains("Home")

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isPlayScreen || drawerState.isOpen,
        drawerContent = {
            val isOceanHeader = gameState.level.themeStyle == BoardThemeStyle.OCEAN_REEF
            val totalStars = levelProgress.sumOf { it.starsEarned }
            val maxStars = LevelCatalog.levels.size * 3

            ModalDrawerSheet(
                drawerContainerColor = CreamCanvas,
                modifier = Modifier.widthIn(max = 310.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding(),
                ) {
                    // Rich Studio Header Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = if (isOceanHeader) {
                                        listOf(OceanDeepTop, OceanMidAzure)
                                    } else {
                                        listOf(CoralYarnPrimary, CoralYarnDark)
                                    },
                                ),
                            )
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                    ) {
                        Column {
                            OutlinedArcadeText(
                                text = stringResource(R.string.app_name),
                                fontSize = 26.sp,
                                fillColor = Color.White,
                                outlineColor = DeepCocoa,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${stringResource(R.string.level_label, gameState.level.levelNumber)} • ${gameState.level.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f),
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.94f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MonetizationOn,
                                            contentDescription = "Coins",
                                            tint = SunGoldTertiary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${wallet.coins}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DeepCocoa,
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.94f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = "Stars",
                                            tint = SunGoldTertiary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "$totalStars/$maxStars",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DeepCocoa,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tactile Card-Style Navigation Items
                    navTabs.forEach { tab ->
                        val selected = currentRouteName?.contains(tab.route::class.simpleName ?: "") == true
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) tab.accentColor else CardCream,
                            shadowElevation = if (selected) 5.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                                .border(
                                    width = if (selected) 2.dp else 1.5.dp,
                                    color = if (selected) Color.White else SoftWheat,
                                    shape = RoundedCornerShape(18.dp),
                                )
                                .testTag(tab.testTag)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(role = androidx.compose.ui.semantics.Role.Tab) {
                                    navigateToTab(tab.route)
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) Color.White.copy(alpha = 0.25f) else tab.accentColor.copy(alpha = 0.16f),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                        tint = if (selected) Color.White else tab.accentColor,
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (selected) Color.White else DeepCocoa,
                                    )
                                    Text(
                                        text = tab.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) Color.White.copy(alpha = 0.88f) else MutedCocoa,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else MutedCocoa,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SoftWheat, modifier = Modifier.padding(horizontal = 18.dp))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Restart Current Level Utility Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = WarmLinen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .border(1.5.dp, SoftWheat, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                gameViewModel.loadLevel(gameState.level.levelNumber)
                                navigateToTab(AppRoute.Play)
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.btn_restart_level),
                                tint = CoralYarnPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.btn_restart_level),
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DeepCocoa,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        },
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = WarmLinen,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (!isPlayScreen && !isHomeScreen) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(WarmLinen)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { navigateToTab(AppRoute.Home) },
                                modifier = Modifier.testTag("back_to_home_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.nav_home),
                                    tint = DeepCocoa,
                                )
                            }
                            Text(
                                text = stringResource(R.string.nav_home),
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = DeepCocoa,
                            )
                        }
                        IconButton(
                            onClick = openMenu,
                            modifier = Modifier.testTag("secondary_menu_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Menu",
                                tint = DeepCocoa,
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoute.Home,
                    modifier = Modifier.weight(1f),
                ) {
                    composable<AppRoute.Home> {
                        HomeScreen(
                            currentLevel = gameState.level,
                            wallet = wallet,
                            levelProgress = levelProgress,
                            onPlayClick = { navigateToTab(AppRoute.Play) },
                            onLevelsClick = { navigateToTab(AppRoute.Gallery) },
                            onShopClick = { navigateToTab(AppRoute.Shop) },
                            onSettingsClick = { navigateToTab(AppRoute.Settings) },
                            onOpenMenu = openMenu,
                        )
                    }

                    composable<AppRoute.Play> {
                        PlayScreen(
                            gameState = gameState,
                            wallet = wallet,
                            activity = activity,
                            onTapFrontSpool = { colIdx, view -> gameViewModel.tapFrontSpool(colIdx, view) },
                            onTapTapestryColor = { color, view -> gameViewModel.tapTapestryColor(color, view) },
                            onUnlockExtraSlotAd = { gameViewModel.unlockExtraSlotWithAd(activity) },
                            onUnlockExtraSlotCoins = { gameViewModel.unlockExtraSlotWithCoins() },
                            onUseShuffle = { view -> gameViewModel.useShuffle(view) },
                            onUseMagnet = { view -> gameViewModel.useMagnet(view) },
                            onUseClearSlot = { view -> gameViewModel.useClearSlot(view) },
                            onReplay = { gameViewModel.loadLevel(gameState.level.levelNumber) },
                            onNextLevel = { gameViewModel.goToNextLevel(activity) },
                            onContinueWithAd = { gameViewModel.continueFromDockFullWithAd(activity) },
                            onContinueWithCoins = { gameViewModel.continueFromDockFullWithCoins() },
                            onOpenMenu = openMenu,
                        )
                    }

                    composable<AppRoute.Gallery> {
                        GalleryScreen(
                            progressList = levelProgress,
                            currentLevelNumber = gameState.level.levelNumber,
                            onSelectLevel = { levelNum ->
                                gameViewModel.loadLevel(levelNum)
                                navigateToTab(AppRoute.Play)
                            },
                        )
                    }

                    composable<AppRoute.Shop> {
                        ShopScreen(
                            wallet = wallet,
                            products = storeProducts,
                            billingState = billingState,
                            activity = activity,
                            onPurchaseProduct = { product -> gameViewModel.purchaseProduct(activity, product) },
                            onRestorePurchases = { gameViewModel.restorePurchases() },
                            onWatchRewardedCoins = { gameViewModel.watchAdForFreeCoins(activity) },
                            onBuyBoosterBundleWithCoins = {
                                coroutineScope.launch {
                                    if (gameViewModel.repository.spendCoins(220)) {
                                        gameViewModel.repository.grantBoosterBundle(shuffle = 1, magnet = 1, clearSlot = 1)
                                        snackbarHostState.showSnackbar("Booster Trio added!")
                                    } else {
                                        snackbarHostState.showSnackbar("Need 220 coins! Watch a rewarded ad for +120.")
                                    }
                                }
                            },
                        )
                    }

                    composable<AppRoute.Settings> {
                        SettingsScreen(
                            wallet = wallet,
                            adMobStatus = adMobStatus,
                            billingState = billingState,
                            onToggleSound = { gameViewModel.setSoundEnabled(it) },
                            onToggleHaptics = { gameViewModel.setHapticsEnabled(it) },
                            onRestorePurchases = { gameViewModel.restorePurchases() },
                        )
                    }
                }
            }
        }
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
