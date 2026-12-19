package com.velune.app.ui.tv

import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.LocalRippleThemeConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.RippleDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.velune.app.domain.VeluneTvMode
import com.velune.app.isTelevision
import com.velune.app.ui.components.VeluneTouchAndFocusIndication
import com.velune.app.ui.theme.VeluneBlack
import com.velune.app.ui.theme.VeluneText

internal val LocalVeluneTvMode = staticCompositionLocalOf { false }

@Composable
internal fun VeluneTvModeProvider(mode: VeluneTvMode, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val active = remember(mode, context) { mode.activeOn(context.isTelevision()) }
    val focus = remember(active, view) { if (active) VeluneTvFocusStack(view) else null }
    CompositionLocalProvider(
        LocalVeluneTvMode provides active,
        LocalVeluneTvFocusStack provides focus,
        LocalIndication provides if (active) VeluneTouchAndFocusIndication else LocalIndication.current,
        LocalRippleThemeConfiguration provides
            if (active) RippleDefaults.InsetFocusRingThemeConfiguration else LocalRippleThemeConfiguration.current,
        LocalRippleConfiguration provides if (active) rememberFocusRingRipple() else LocalRippleConfiguration.current,
        content = content
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun rememberFocusRingRipple(): RippleConfiguration {
    val outer = VeluneText
    val inner = VeluneBlack
    return remember(outer, inner) {
        RippleConfiguration(focus = RippleConfiguration.Focus.InsetRing(outerStrokeColor = outer, innerStrokeColor = inner))
    }
}
