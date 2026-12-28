package com.example

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ads.AdMobConsentManager
import com.example.ads.AdMobSdkState
import com.example.ads.InterstitialAdManager
import com.example.ads.RewardedAdManager
import com.example.ads.findActivity
import com.example.data.AppDatabase
import com.example.data.GameRepository
import com.example.data.UiState
import com.example.game.GameMode
import com.example.ui.GameViewModel
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorldMapScreen
import com.example.ui.theme.RunForLifeTheme

private const val ROUTE_SPLASH = "splash"
private const val ROUTE_WORLD_MAP = "world_map"
private const val ROUTE_STAGE = "stage/{stageNumber}"
private const val ROUTE_ENDLESS = "endless"
private const val ROUTE_RECORDS = "records"
private const val ROUTE_PRIVACY_POLICY = "privacy_policy"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge()
        setContent {
            RunForLifeTheme {
                RunForLifeApp()
            }
        }
    }
}

@Composable
fun RunForLifeApp() {
    val viewModel: GameViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = AppDatabase.getInstance(app)
                GameViewModel(
                    repository = GameRepository(db.gameDao()),
                    appContext = app.applicationContext
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val stagesState by viewModel.stagesState.collectAsStateWithLifecycle()
    val mutationError by viewModel.mutationError.collectAsStateWithLifecycle()

    val bestEndlessScore = (profileState as? UiState.Success)?.data?.bestEndlessScore ?: 0L
    val navController = rememberNavController()
    val appContext = LocalContext.current.applicationContext
    val rewardedAdManager = remember(appContext) { RewardedAdManager(appContext) }
    val interstitialAdManager = remember(appContext) { InterstitialAdManager(appContext) }

    val privacyOptionsRequired by AdMobConsentManager.privacyOptionsRequired.collectAsStateWithLifecycle()
    val hostActivity = LocalContext.current.findActivity()

    LaunchedEffect(rewardedAdManager, interstitialAdManager) {
        val initAds: () -> Unit = {
            AdMobSdkState.ensureInitialized(appContext)
            rewardedAdManager.initializeAndPreload()
            interstitialAdManager.initializeAndPreload()
        }
        if (hostActivity != null) {
            AdMobConsentManager.gatherConsent(hostActivity) { canRequestAds ->
                if (canRequestAds) initAds()
            }
        } else {
            initAds()
        }
    }

    DisposableEffect(rewardedAdManager, interstitialAdManager) {
        onDispose {
            rewardedAdManager.release()
            interstitialAdManager.release()
        }
    }

    NavHost(
        navController = navController,
        startDestination = ROUTE_SPLASH
    ) {
        composable(ROUTE_SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(ROUTE_WORLD_MAP) {
                        popUpTo(ROUTE_SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(ROUTE_WORLD_MAP) {
            WorldMapScreen(
                profileState = profileState,
                stagesState = stagesState,
                mutationError = mutationError,
                rewardedAdManager = rewardedAdManager,
                privacyOptionsRequired = privacyOptionsRequired,
                onDismissError = viewModel::dismissError,
                onPlayStage = { stage -> navController.navigate("stage/$stage") },
                onPlayEndless = { navController.navigate(ROUTE_ENDLESS) },
                onUnlockStageViaAd = viewModel::unlockStageViaAd,
                onOpenRecords = { navController.navigate(ROUTE_RECORDS) },
                onOpenPrivacyPolicy = { navController.navigate(ROUTE_PRIVACY_POLICY) },
                onOpenAdPrivacyOptions = {
                    hostActivity?.let { AdMobConsentManager.showPrivacyOptionsForm(it) }
                },
                onToggleSound = viewModel::toggleSound,
                onUpdateDisplayName = viewModel::updateDisplayName
            )
        }

        composable(
            route = ROUTE_STAGE,
            arguments = listOf(navArgument("stageNumber") { type = NavType.IntType })
        ) { backStackEntry ->
            val stageNum = backStackEntry.arguments?.getInt("stageNumber") ?: 1
            GamePlayScreen(
                mode = GameMode.STAGE,
                initialStageNumber = stageNum,
                bestEndlessScore = bestEndlessScore,
                soundEngine = viewModel.soundEngine,
                rewardedAdManager = rewardedAdManager,
                interstitialAdManager = interstitialAdManager,
                onEndlessRunFinished = viewModel::recordEndlessRun,
                onStageOutcome = viewModel::recordStageOutcome,
                onExitToMap = { navController.popBackStack() }
            )
        }

        composable(ROUTE_ENDLESS) {
            GamePlayScreen(
                mode = GameMode.ENDLESS,
                initialStageNumber = 0,
                bestEndlessScore = bestEndlessScore,
                soundEngine = viewModel.soundEngine,
                rewardedAdManager = rewardedAdManager,
                interstitialAdManager = interstitialAdManager,
                onEndlessRunFinished = viewModel::recordEndlessRun,
                onStageOutcome = viewModel::recordStageOutcome,
                onExitToMap = { navController.popBackStack() }
            )
        }

        composable(ROUTE_RECORDS) {
            RecordsScreen(
                profileState = profileState,
                stagesState = stagesState,
                onBack = { navController.popBackStack() }
            )
        }

        composable(ROUTE_PRIVACY_POLICY) {
            PrivacyPolicyScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
