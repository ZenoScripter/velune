package com.velune.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

enum class VeluneHapticAction {
    Favorite,
    SeekSnap,
    TrackSwipe,
    Reorder,
    Confirm,
    Transport
}

@Immutable
class VeluneHaptics(
    private val feedback: HapticFeedback?,
    private val enabled: Boolean
) {
    fun perform(action: VeluneHapticAction) {
        if (!enabled) return
        val target = feedback ?: return
        target.performHapticFeedback(typeFor(action))
    }

    private fun typeFor(action: VeluneHapticAction): HapticFeedbackType = when (action) {
        VeluneHapticAction.SeekSnap, VeluneHapticAction.Reorder -> HapticFeedbackType.TextHandleMove
        VeluneHapticAction.Favorite, VeluneHapticAction.TrackSwipe, VeluneHapticAction.Confirm ->
            HapticFeedbackType.LongPress
        VeluneHapticAction.Transport -> HapticFeedbackType.ContextClick
    }

    companion object {
        val Disabled = VeluneHaptics(feedback = null, enabled = false)
    }
}

val LocalVeluneHaptics = staticCompositionLocalOf { VeluneHaptics.Disabled }

@Composable
fun rememberVeluneHaptics(enabled: Boolean): VeluneHaptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback, enabled) { VeluneHaptics(feedback, enabled) }
}
