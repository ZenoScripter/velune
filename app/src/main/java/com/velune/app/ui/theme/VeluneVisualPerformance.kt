package com.velune.app.ui.theme

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.velune.app.domain.VeluneVisualPerformance
import com.velune.app.isMemoryConstrainedDevice

@Immutable
data class VeluneVisualCapabilities(
    val decorativeMotion: Boolean,
    val depthTransitions: Boolean,
    val microMotion: Boolean,
    val heavyBlur: Boolean
) {
    companion object {
        val Full = VeluneVisualCapabilities(
            decorativeMotion = true,
            depthTransitions = true,
            microMotion = true,
            heavyBlur = true
        )
    }
}

val LocalVeluneVisualCapabilities = staticCompositionLocalOf { VeluneVisualCapabilities.Full }

fun resolveVisualPerformance(
    selected: VeluneVisualPerformance,
    lowRamDevice: Boolean,
    powerSaveMode: Boolean
): VeluneVisualPerformance = when (selected) {
    VeluneVisualPerformance.Full -> VeluneVisualPerformance.Full
    VeluneVisualPerformance.Smooth -> VeluneVisualPerformance.Smooth
    VeluneVisualPerformance.Auto -> if (lowRamDevice || powerSaveMode) {
        VeluneVisualPerformance.Smooth
    } else {
        VeluneVisualPerformance.Full
    }
}

fun resolveVisualCapabilities(
    selected: VeluneVisualPerformance,
    animationsEnabled: Boolean,
    lowRamDevice: Boolean,
    powerSaveMode: Boolean
): VeluneVisualCapabilities {
    val full = resolveVisualPerformance(selected, lowRamDevice, powerSaveMode) == VeluneVisualPerformance.Full
    val motion = animationsEnabled && full
    return VeluneVisualCapabilities(
        decorativeMotion = motion,
        depthTransitions = motion,
        microMotion = motion,
        heavyBlur = full
    )
}

@Composable
fun rememberVeluneVisualCapabilities(
    selected: VeluneVisualPerformance,
    animationsEnabled: Boolean
): VeluneVisualCapabilities {
    val context = LocalContext.current.applicationContext
    val lowRamDevice = remember(context) { context.isMemoryConstrainedDevice() }
    val powerSaveMode = rememberPowerSaveMode()
    return remember(selected, animationsEnabled, lowRamDevice, powerSaveMode) {
        resolveVisualCapabilities(selected, animationsEnabled, lowRamDevice, powerSaveMode)
    }
}

@Composable
fun rememberPowerSaveMode(): Boolean {
    val context = LocalContext.current.applicationContext
    val powerManager = remember(context) { context.getSystemService(PowerManager::class.java) }
    var powerSave by remember(powerManager) { mutableStateOf(powerManager?.isPowerSaveMode == true) }
    DisposableEffect(context, powerManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                powerSave = powerManager?.isPowerSaveMode == true
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        powerSave = powerManager?.isPowerSaveMode == true
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    return powerSave
}
