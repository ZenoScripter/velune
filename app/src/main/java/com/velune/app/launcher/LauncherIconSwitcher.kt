package com.velune.app.launcher

import android.app.Activity
import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.DrawableRes
import com.velune.app.R
import com.velune.app.domain.VeluneAppIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal object LauncherIconSwitcher {

    private const val NAMESPACE = "com.velune.app"
    private val lock = Mutex()
    private val selectionState = MutableStateFlow<VeluneAppIcon?>(null)

    val selection: StateFlow<VeluneAppIcon?> = selectionState.asStateFlow()

    fun aliasClassName(icon: VeluneAppIcon): String =
        if (icon.isDefault) "$NAMESPACE.diagnostics.VeluneLauncherActivity" else "$NAMESPACE.launcher.LauncherIcon${icon.name}"

    @DrawableRes
    fun iconRes(icon: VeluneAppIcon): Int = when (icon) {
        VeluneAppIcon.Aurora -> R.mipmap.ic_launcher
        VeluneAppIcon.Midnight -> R.mipmap.ic_launcher_midnight
        VeluneAppIcon.Daylight -> R.mipmap.ic_launcher_daylight
        VeluneAppIcon.Onyx -> R.mipmap.ic_launcher_onyx
        VeluneAppIcon.Porcelain -> R.mipmap.ic_launcher_porcelain
        VeluneAppIcon.Graphite -> R.mipmap.ic_launcher_graphite
        VeluneAppIcon.Ocean -> R.mipmap.ic_launcher_ocean
        VeluneAppIcon.Forest -> R.mipmap.ic_launcher_forest
        VeluneAppIcon.Ember -> R.mipmap.ic_launcher_ember
        VeluneAppIcon.Rose -> R.mipmap.ic_launcher_rose
        VeluneAppIcon.Violet -> R.mipmap.ic_launcher_violet
        VeluneAppIcon.Gold -> R.mipmap.ic_launcher_gold
    }

    fun applyTaskIcon(activity: Activity, icon: VeluneAppIcon) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val description = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityManager.TaskDescription.Builder().setIcon(iconRes(icon)).build()
        } else {
            @Suppress("DEPRECATION")
            ActivityManager.TaskDescription(null, iconRes(icon))
        }
        activity.setTaskDescription(description)
    }

    suspend fun current(context: Context): VeluneAppIcon = withContext(Dispatchers.IO) {
        lock.withLock { selectedIcon(readStates(context)).also { selectionState.value = it } }
    }

    suspend fun select(context: Context, icon: VeluneAppIcon): VeluneAppIcon = withContext(Dispatchers.IO + NonCancellable) {
        lock.withLock {
            if (!isApplied(readStates(context), icon)) apply(context, icon)
            selectionState.value = icon
            icon
        }
    }

    suspend fun reconcile(context: Context): VeluneAppIcon = withContext(Dispatchers.IO + NonCancellable) {
        lock.withLock {
            val states = readStates(context)
            val selected = selectedIcon(states)
            if (!isApplied(states, selected)) apply(context, selected)
            selectionState.value = selected
            selected
        }
    }

    internal fun selectedIcon(states: Map<VeluneAppIcon, Int>): VeluneAppIcon =
        VeluneAppIcon.entries.firstOrNull { icon ->
            !icon.isDefault && states[icon] == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } ?: VeluneAppIcon.Default

    internal fun isApplied(states: Map<VeluneAppIcon, Int>, target: VeluneAppIcon): Boolean =
        VeluneAppIcon.entries.all { icon -> isEffectivelyEnabled(icon, states[icon]) == (icon == target) }

    internal fun plan(target: VeluneAppIcon): List<Pair<VeluneAppIcon, Int>> =
        VeluneAppIcon.entries
            .map { icon ->
                icon to when {
                    icon == target && icon.isDefault -> PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                    icon == target -> PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    icon.isDefault -> PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    else -> PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                }
            }
            .sortedBy { (icon, _) -> if (icon == target) 0 else 1 }

    private fun isEffectivelyEnabled(icon: VeluneAppIcon, state: Int?): Boolean = when (state) {
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, null -> icon.isDefault
        else -> false
    }

    private fun component(context: Context, icon: VeluneAppIcon) = ComponentName(context.packageName, aliasClassName(icon))

    private fun readStates(context: Context): Map<VeluneAppIcon, Int> {
        val packageManager = context.packageManager
        return VeluneAppIcon.entries.associateWith { icon ->
            packageManager.getComponentEnabledSetting(component(context, icon))
        }
    }

    private fun apply(context: Context, target: VeluneAppIcon) {
        val packageManager = context.packageManager
        val steps = plan(target)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.setComponentEnabledSettings(
                steps.map { (icon, state) ->
                    PackageManager.ComponentEnabledSetting(component(context, icon), state, PackageManager.DONT_KILL_APP)
                }
            )
        } else {
            steps.forEach { (icon, state) ->
                packageManager.setComponentEnabledSetting(component(context, icon), state, PackageManager.DONT_KILL_APP)
            }
        }
        check(isApplied(readStates(context), target)) { "Launcher icon ${target.id} was not applied" }
    }
}
