package com.velune.app.ui

import com.velune.app.ui.components.VeluneTabLabel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.velune.app.ui.components.LocalDockMorph
import com.velune.app.ui.components.dockMorphTray
import com.velune.app.domain.VeluneTab
import com.velune.app.domain.NavTuning
import com.velune.app.ui.theme.*

@Composable
internal fun PrismBottomTabs(tuning: NavTuning, selected: VeluneTab, onSelect: (VeluneTab) -> Unit, applySystemInset: Boolean) {
    val entries = rememberVeluneBarEntries(tuning.visibleOrder())
    val haptics = LocalVeluneHaptics.current
    val measuredHeight = LocalNocturneNavigationHeight.current
    val density = LocalDensity.current
    val torque = VeluneIsTorque
    val skinModifier = Modifier.onSizeChanged { size -> measuredHeight?.value = with(density) { size.height.toDp() } }
    val skinSelect: (VeluneTabEntry, Boolean) -> Unit = { entry, active ->
        if (!active && tuning.haptics) haptics.perform(VeluneHapticAction.SeekSnap)
        onSelect(entry.tab)
    }
    if (SkinBottomTabs(entries, selected, applySystemInset, skinModifier, skinSelect)) return
    Column(Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth().onSizeChanged { size ->
                measuredHeight?.value = with(density) { size.height.toDp() }
            },
            shape = if (torque) RectangleShape else RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), color = prismGlassColor(),
            border = if (VeluneActivePalette.isLight) BorderStroke(PrismDesign.hairline, PrismAccent.Hairline) else null
        ) {
            Column {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup().padding(horizontal = 6.dp, vertical = 4.dp).dockMorphTray(LocalDockMorph.current, entries.size, entries.indexOfFirst { it.tab == selected }, leading = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                entries.forEach { entry ->
                    val active = entry.tab == selected
                    PrismNavigationTab(entry, active) {
                        if (!active && tuning.haptics) haptics.perform(VeluneHapticAction.SeekSnap)
                        onSelect(entry.tab)
                    }
                }
            }
            if (applySystemInset) Spacer(Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun SkinBottomTabs(
    entries: List<VeluneTabEntry>, selected: VeluneTab, applySystemInset: Boolean, modifier: Modifier,
    onSelect: (VeluneTabEntry, Boolean) -> Unit
): Boolean {
    when {
        VeluneIsSpotify -> SpotifyBottomTabs(entries, selected, applySystemInset, modifier, onSelect)
        VeluneIsAppleMusic -> AppleMusicBottomTabs(entries, selected, applySystemInset, modifier, onSelect)
        VeluneIsYouTubeMusic -> YouTubeMusicBottomTabs(entries, selected, applySystemInset, modifier, onSelect)
        VeluneIsQobuz -> QobuzBottomTabs(entries, selected, applySystemInset, modifier, onSelect)
        VeluneIsAtelier -> AtelierBottomTabs(entries, selected, applySystemInset, modifier, onSelect)
        VeluneIsMono -> MonoBottomTabs(entries, selected, applySystemInset, modifier, onSelect)
        VeluneIsIvory -> IvoryBottomTabs(entries, selected, applySystemInset, modifier, onSelect)
        else -> return false
    }
    return true
}

@Composable
private fun RowScope.PrismNavigationTab(entry: VeluneTabEntry, active: Boolean, onClick: () -> Unit) {
    val torque = VeluneIsTorque
    val tint = if (active) VeluneCyan else VeluneMuted
    Column(
        Modifier.weight(1f).fillMaxHeight().heightIn(min = 60.dp).clip(RoundedCornerShape(PrismDesign.controlCorner))
            .selectable(active, role = Role.Tab, onClick = onClick).padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.width(52.dp).height(30.dp).clip(RoundedCornerShape(if (torque) 2.dp else 15.dp))
                .background(if (active && !torque) PrismAccent.Tint else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(if (active) entry.selectedIcon else entry.unselectedIcon, null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        VeluneTabLabel(entry.label, MaterialTheme.typography.labelSmall.copy(color = if (active) VeluneText else VeluneMuted))
        if (torque) Box(Modifier.padding(top = 4.dp).width(20.dp).height(3.dp).background(if (active) VeluneActivePalette.blue else Color.Transparent))
    }
}

@Composable
private fun IvoryBottomTabs(
    entries: List<VeluneTabEntry>, selected: VeluneTab, applySystemInset: Boolean, modifier: Modifier,
    onSelect: (VeluneTabEntry, Boolean) -> Unit
) {
    Column(modifier.fillMaxWidth().background(VeluneActivePalette.ink)) {
        Box(Modifier.fillMaxWidth().height(PrismDesign.hairline).background(VeluneActivePalette.outline))
        Row(Modifier.fillMaxWidth().height(66.dp).selectableGroup().padding(horizontal = 4.dp).dockMorphTray(LocalDockMorph.current, entries.size, entries.indexOfFirst { it.tab == selected }, leading = 4.dp), verticalAlignment = Alignment.Bottom) {
            entries.forEach { entry ->
                val active = entry.tab == selected
                Box(
                    Modifier.weight(1f).fillMaxHeight().selectable(active, role = Role.Tab, onClick = { onSelect(entry, active) }),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (active) Box(Modifier.fillMaxWidth().fillMaxHeight(0.92f).clip(IvoryNotchShape).background(IvoryDesign.ink))
                    Column(
                        Modifier.fillMaxSize().padding(top = 10.dp, bottom = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            if (active) entry.selectedIcon else entry.unselectedIcon, null,
                            tint = if (active) IvoryDesign.onInk else VeluneText, modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(3.dp))
                        VeluneTabLabel(
                            entry.label, MaterialTheme.typography.labelSmall.copy(color = if (active) IvoryDesign.onInk else VeluneMuted),
                            Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }
            }
        }
        if (applySystemInset) Spacer(Modifier.navigationBarsPadding())
    }
}
