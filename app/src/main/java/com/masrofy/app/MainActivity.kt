package com.masrofy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.masrofy.app.ui.navigation.MasrofyNavHost
import com.masrofy.app.ui.screens.OnboardingScreen
import com.masrofy.app.ui.state.MasrofyUiState
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.state.MasrofyViewModelFactory
import com.masrofy.app.ui.theme.MasrofyTheme
import com.masrofy.app.ui.i18n.AppLanguageManager
import com.masrofy.app.ui.i18n.AppStrings
import com.masrofy.app.ui.i18n.LocalAppLanguage
import com.masrofy.app.ui.i18n.LocalAppLanguageManager
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.i18n.isRtl
import com.masrofy.app.ui.screens.AppErrorState
import com.masrofy.app.ui.screens.AppLoadingState
import com.masrofy.app.ui.theme.AppSpacing

class MainActivity : ComponentActivity() {

    private val languageManager by lazy { AppLanguageManager(applicationContext) }

    /**
     * ViewModel مُنشأ عبر Factory نظيفة تستقبل AppComponent.
     *
     * AppComponent يعيش في Application (Singleton)، وهو المصدر الوحيد لـ:
     * - Repository (Singleton)
     * - UseCases (جديدة لكل ViewModel = ViewModelScoped)
     */
    private val viewModel: MasrofyViewModel by viewModels {
        MasrofyViewModelFactory(
            appComponent = (application as MasrofyApplication).appComponent,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        splashScreen.setKeepOnScreenCondition {
            when (viewModel.uiState.value) {
                MasrofyUiState.Loading -> true
                is MasrofyUiState.Ready, is MasrofyUiState.Error -> false
            }
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val theme = (uiState as? MasrofyUiState.Ready)?.data?.settings?.activeTheme
                ?: com.masrofy.core.model.ThemeKey.BLUE

            val language by languageManager.language.collectAsStateWithLifecycle()
            CompositionLocalProvider(
                LocalAppLanguage provides language,
                LocalAppLanguageManager provides languageManager,
                LocalAppStrings provides AppStrings(language),
                LocalLayoutDirection provides if (language.isRtl()) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                MasrofyTheme(theme = theme) {
                    when (val state = uiState) {
                        MasrofyUiState.Loading -> LoadingScreen()
                        is MasrofyUiState.Error -> ErrorScreen(state.message, viewModel::retry)
                        is MasrofyUiState.Ready -> {
                            if (state.data.settings.onboardingCompleted) {
                                MasrofyNavHost(state.data, viewModel)
                            } else {
                                OnboardingScreen(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
    }
}

@Composable
private fun LoadingScreen() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(200L) // Principle 36: Delayed state (200ms) to prevent flicker
        visible = true
    }

    if (!visible) return

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppSpacing.dialogPadding),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.widthIn(max = 360.dp)) {
                AppLoadingState(
                    message = LocalAppStrings.current.text("loading"),
                )
            }
        }
    }
}

@Composable
private fun ErrorScreen(message: String, retry: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppSpacing.dialogPadding),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.widthIn(max = 460.dp)) {
                AppErrorState(
                    title = LocalAppStrings.current.text("error_title"),
                    message = message,
                    onRetry = retry,
                    retryLabel = LocalAppStrings.current.text("retry"),
                )
            }
        }
    }
}
