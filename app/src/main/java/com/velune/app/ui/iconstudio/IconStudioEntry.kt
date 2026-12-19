package com.velune.app.ui.iconstudio

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.velune.app.ui.SettingsButton
import com.velune.app.ui.SettingsStudioEntry
import com.velune.app.ui.i18n.IconStudioText
import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.i18n.iconStudioCopy
import com.velune.app.ui.theme.VeluneBlue

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun iconStudioEntry(context: Context, strings: VeluneStrings): SettingsStudioEntry =
    SettingsStudioEntry(
        id = "icon",
        title = strings.iconStudioCopy[IconStudioText.Title],
        icon = Icons.Rounded.Apps,
        accent = VeluneBlue,
        shape = MaterialShapes.Cookie4Sided
    ) {
        context.startActivity(IconStudioActivity.intent(context))
    }

@Composable
internal fun IconStudioSettingsButton() {
    val context = LocalContext.current
    val copy = LocalVeluneStrings.current.iconStudioCopy
    SettingsButton(icon = Icons.Rounded.Apps, title = copy[IconStudioText.Title], subtitle = copy[IconStudioText.Intro]) {
        context.startActivity(IconStudioActivity.intent(context))
    }
}
