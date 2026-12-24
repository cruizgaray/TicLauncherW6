package com.ticwatch.w6launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.ticwatch.w6launcher.data.AppRepository
import com.ticwatch.w6launcher.data.LaunchableApp
import com.ticwatch.w6launcher.gemini.GeminiClient
import com.ticwatch.w6launcher.gemini.GeminiConfigStore
import com.ticwatch.w6launcher.theme.Wear6Theme
import com.ticwatch.w6launcher.ui.GeminiScreen
import com.ticwatch.w6launcher.ui.LauncherScreen
import com.ticwatch.w6launcher.ui.SettingsScreen

class MainActivity : ComponentActivity() {

    private lateinit var configStore: GeminiConfigStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configStore = GeminiConfigStore(this)
        applyConfigFromIntent(intent)

        val appRepository = AppRepository(this)
        val geminiClient = GeminiClient(configStore)

        setContent {
            Wear6Theme {
                val navController = rememberSwipeDismissableNavController()
                var apps by remember { mutableStateOf<List<LaunchableApp>>(emptyList()) }
                var isLoading by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    apps = appRepository.loadApps()
                    isLoading = false
                }

                SwipeDismissableNavHost(
                    navController = navController,
                    startDestination = "launcher",
                ) {
                    composable("launcher") {
                        LauncherScreen(
                            apps = apps,
                            isLoading = isLoading,
                            hasApiKey = configStore.hasApiKey(),
                            onAppClick = { appRepository.launch(it) },
                            onGeminiClick = { navController.navigate("gemini") },
                            onSettingsClick = { navController.navigate("settings") },
                        )
                    }
                    composable("gemini") {
                        GeminiScreen(
                            configStore = configStore,
                            geminiClient = geminiClient,
                            onOpenSettings = { navController.navigate("settings") },
                        )
                    }
                    composable("settings") {
                        SettingsScreen(configStore = configStore)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        applyConfigFromIntent(intent)
    }

    /**
     * Permite configurar la API Key desde PC por ADB sin escribirla en la pantalla del reloj:
     * adb shell am start -n com.ticwatch.w6launcher/.MainActivity --es gemini_api_key "TU_CLAVE"
     */
    private fun applyConfigFromIntent(intent: Intent?) {
        val key = intent?.getStringExtra(EXTRA_GEMINI_API_KEY)?.trim().orEmpty()
        if (key.isNotEmpty()) {
            configStore.apiKey = key
        }
        val model = intent?.getStringExtra(EXTRA_GEMINI_MODEL)?.trim().orEmpty()
        if (model.isNotEmpty()) {
            configStore.model = model
        }
    }

    companion object {
        const val EXTRA_GEMINI_API_KEY = "gemini_api_key"
        const val EXTRA_GEMINI_MODEL = "gemini_model"
    }
}
