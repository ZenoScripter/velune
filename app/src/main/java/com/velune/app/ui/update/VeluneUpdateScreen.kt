package com.velune.app.ui.update

import com.velune.app.ui.components.veluneLogoTint
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.velune.app.R
import com.velune.app.domain.AppUpdateInfo
import com.velune.app.ui.LocalAnimationsEnabled
import com.velune.app.ui.components.VeluneBackButton
import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.updateReleaseCopy
import com.velune.app.ui.i18n.updateReleaseHighlights
import com.velune.app.ui.theme.VeluneBlack
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneGlassBorder
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VeluneOnAccent
import com.velune.app.ui.theme.VelunePanel
import com.velune.app.ui.theme.VeluneText

@Composable
fun VeluneUpdateScreen(
    update: AppUpdateInfo,
    strings: VeluneStrings,
    languageCode: String,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notes = remember(strings.code, update.latestVersionName, update.releaseHighlights) {
        strings.updateReleaseHighlights(update.latestVersionName, update.releaseHighlights).take(5)
    }
    val meta = remember(update.publishedAtEpochMs, update.assetSizeBytes, languageCode) {
        updateMetaLine(update.publishedAtEpochMs, update.assetSizeBytes, languageCode)
    }

    VeluneReleaseContent(
        version = update.latestVersionName,
        notes = notes,
        meta = meta,
        strings = strings,
        animated = LocalAnimationsEnabled.current,
        palette = ReleasePalette(VeluneBlack, VeluneCyan, VeluneOnAccent, VeluneText, VeluneMuted, VelunePanel, VeluneGlassBorder),
        protectionDetail = strings.updateReleaseCopy().releaseProtectionDetail,
        onUpdate = onUpdate,
        onLater = onLater,
        brandArt = { artModifier ->
            AsyncImage(
                model = R.drawable.onboarding_velune_brand,
                contentDescription = "Velune Deepsound",
                contentScale = ContentScale.Fit,
                modifier = artModifier.veluneLogoTint(darkSurface = true)
            )
        },
        backButton = { VeluneBackButton(onClick = onLater, contentDescription = strings.later, modifier = it) },
        updateIcon = { Icon(Icons.Rounded.SystemUpdateAlt, contentDescription = null, modifier = it) },
        protectionIcon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = VeluneCyan, modifier = it) },
        modifier = modifier,
        bannerInsets = Modifier.statusBarsPadding(),
        contentInsets = Modifier.navigationBarsPadding()
    )
}
