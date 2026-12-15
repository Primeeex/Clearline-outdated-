package me.preonic.clearline

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import me.preonic.clearline.security.BiometricLockHelper
import me.preonic.clearline.ui.navigation.ClearlineAppShell
import me.preonic.clearline.ui.theme.ClearlineTheme
import me.preonic.clearline.ui.viewmodel.ClearlineViewModel

class MainActivity : FragmentActivity() {

    private var deepLinkSos by mutableStateOf(false)
    private var isUnlocked by mutableStateOf(true)
    private var lockEnabledSnapshot = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLinkIntent(intent)

        val app = application as ClearlineApplication

        setContent {
            val viewModel: ClearlineViewModel = viewModel(
                factory = ClearlineViewModel.Factory(app.container.repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lockEnabled = uiState.preferences.biometricLockEnabled

            LaunchedEffect(lockEnabled) {
                if (lockEnabled && !lockEnabledSnapshot) {
                    isUnlocked = true
                }
                lockEnabledSnapshot = lockEnabled
            }

            ClearlineTheme(
                themeMode = uiState.preferences.themeMode,
                dynamicColor = uiState.preferences.dynamicColor
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (lockEnabled && !isUnlocked) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "App locked",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("Clearline is Locked", style = MaterialTheme.typography.headlineMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Authenticate to view your private smoke-free journal.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(24.dp))
                            Button(onClick = { promptBiometricUnlock() }) {
                                Text("Unlock with Biometrics or PIN")
                            }
                        }
                    } else {
                        ClearlineAppShell(
                            viewModel = viewModel,
                            uiState = uiState,
                            openSosDirectly = deepLinkSos,
                            onConsumedSosDeepLink = { deepLinkSos = false }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLinkIntent(intent)
    }

    override fun onStop() {
        super.onStop()
        if (lockEnabledSnapshot) {
            isUnlocked = false
        }
    }

    override fun onResume() {
        super.onResume()
        if (lockEnabledSnapshot && !isUnlocked) {
            promptBiometricUnlock()
        }
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        val data = intent?.data
        if (data?.scheme == "clearline" && data.host == "sos") {
            deepLinkSos = true
        }
    }

    private fun promptBiometricUnlock() {
        if (!BiometricLockHelper.canAuthenticate(this)) {
            isUnlocked = true
            return
        }
        BiometricLockHelper.authenticate(
            activity = this,
            onSuccess = { isUnlocked = true },
            onError = { /* User stays on lock screen and can retry */ }
        )
    }
}
