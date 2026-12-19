package com.velune.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.velune.app.ui.components.veluneCalmHome
import com.velune.app.ui.i18n.HomeSubtitle
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.i18n.homeSectionSubtitles
import com.velune.app.ui.theme.VeluneHomeDesign

private val ExploreLegacyLead = 14.dp
private val ExploreLegacyHeaderGap = 10.dp

@Composable
internal fun exploreSectionLead(): Dp = if (veluneCalmHome) VeluneHomeDesign.sectionLead(false) else ExploreLegacyLead

@Composable
internal fun exploreHeaderGap(): Dp = if (veluneCalmHome) VeluneHomeDesign.SectionGap else ExploreLegacyHeaderGap

@Composable
internal fun exploreOverline(subtitle: HomeSubtitle, fallback: String? = null): String? {
    if (!veluneCalmHome) return fallback
    val code = LocalVeluneStrings.current.code
    return remember(code, subtitle) { homeSectionSubtitles(code)[subtitle] }
}
