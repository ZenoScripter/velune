package com.velune.app.ui.iconstudio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.velune.app.data.VelunePreferences
import com.velune.app.launcher.LauncherIconSwitcher
import com.velune.app.ui.components.VeluneStudioTheme
import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.i18n.iconStudioCopy
import com.velune.app.ui.splash.FluidPulseLaunch
import com.velune.app.ui.theme.VeluneTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class IconStudioActivity : ComponentActivity() {

    private val viewModel: IconStudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                LauncherIconSwitcher.selection.filterNotNull().collect { icon ->
                    FluidPulseLaunch.syncSystemSplashIcon(this@IconStudioActivity, icon)
                }
            }
        }
        setContent {
            val strings by produceState<VeluneStrings?>(initialValue = null) {
                value = withContext(Dispatchers.IO) {
                    VeluneStrings.forCode(VelunePreferences(applicationContext).languageCode())
                }
            }
            val resolved = strings ?: return@setContent
            VeluneTheme {
                VeluneStudioTheme {
                    CompositionLocalProvider(LocalVeluneStrings provides resolved) {
                        IconStudioScreen(
                            copy = resolved.iconStudioCopy,
                            viewModel = viewModel,
                            onExit = ::finish
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun intent(context: Context): Intent =
            Intent(context, IconStudioActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
