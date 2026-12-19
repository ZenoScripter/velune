package com.velune.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import com.velune.app.ui.LocalAnimationsEnabled
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.velune.app.ui.theme.VeluneActivePalette
import com.velune.app.ui.theme.VeluneCardDesign
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VelunePanel
import com.velune.app.ui.theme.VelunePink
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.theme.VeluneType
import com.velune.app.ui.theme.VeluneTypeRhythm

@Composable
internal fun Modifier.veluneMarquee(enabled: Boolean = true, iterations: Int = VeluneMarqueeSpec.ListIterations): Modifier =
    if (enabled && LocalAnimationsEnabled.current) {
        decorativeFrameRate().basicMarquee(
            iterations = iterations,
            repeatDelayMillis = VeluneMarqueeSpec.ListDelayMillis,
            initialDelayMillis = VeluneMarqueeSpec.ListDelayMillis,
            velocity = VeluneMarqueeSpec.Velocity
        )
    } else this

@Composable
internal fun Modifier.veluneDockSurface(): Modifier {
    val fill = VelunePanel.copy(alpha = 0.98f)
    val shadowColor = Color.Black.copy(alpha = if (VeluneActivePalette.isLight) 0.18f else 0.55f)
    return this
        .shadow(
            elevation = 18.dp,
            shape = CircleShape,
            clip = false,
            ambientColor = shadowColor,
            spotColor = shadowColor
        )
        .clip(CircleShape)
        .background(fill)
}

@Composable
internal fun VeluneDockProgress(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 28.dp, end = 28.dp, bottom = 4.dp)
            .height(3.dp)
            .clip(CircleShape)
            .background(VeluneText.copy(alpha = 0.08f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(VeluneCyan, VelunePink)))
        )
    }
}

@Composable
internal fun VeluneCardCaption(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    titleColor: Color = VeluneText,
    subtitleColor: Color = VeluneMuted,
    titleLines: Int = 2,
    reserveTitleLines: Boolean = true,
    marqueeTitle: Boolean = true,
    explicit: Boolean = false
) {
    val effectiveLines = if (marqueeTitle) 1 else titleLines
    val titleStyle = VeluneType.cardTitle
    val subtitleStyle = VeluneType.caption
    val minHeight = if (reserveTitleLines) {
        veluneCaptionHeight(effectiveLines)
    } else {
        0.dp
    }
    Column(
        modifier = modifier.heightIn(min = minHeight),
        verticalArrangement = Arrangement.spacedBy(VeluneCardDesign.CaptionLineGap)
    ) {
        VeluneMediaTitle(
            text = title,
            explicit = explicit,
            color = titleColor,
            style = titleStyle,
            maxLines = effectiveLines,
            overflow = TextOverflow.Ellipsis,
            marqueeEnabled = marqueeTitle
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                color = subtitleColor,
                style = subtitleStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun veluneCaptionHeight(titleLines: Int): Dp {
    val density = LocalDensity.current
    return with(density) {
        VeluneTypeRhythm.lineHeight(VeluneCardDesign.CardTitleSize).toDp() * titleLines +
            VeluneTypeRhythm.lineHeight(VeluneCardDesign.CardSubtitleSize).toDp() +
            VeluneCardDesign.CaptionLineGap
    }
}

@Composable
internal fun VeluneRowText(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    titleColor: Color = VeluneText,
    subtitleColor: Color = VeluneMuted,
    downloaded: Boolean = false,
    favorite: Boolean = false,
    statusTint: Color = VeluneCyan,
    downloadedLabel: String? = null,
    favoriteLabel: String? = null,
    explicit: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(VeluneCardDesign.RowLineGap)
    ) {
        VeluneMediaTitle(
            text = title,
            explicit = explicit,
            color = titleColor,
            style = VeluneType.contentTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (subtitle.isNotBlank() || downloaded || favorite) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (favorite) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = favoriteLabel,
                        tint = VelunePink,
                        modifier = Modifier.size(VeluneCardDesign.StatusGlyph)
                    )
                }
                if (downloaded) {
                    Icon(
                        imageVector = Icons.Rounded.DownloadDone,
                        contentDescription = downloadedLabel,
                        tint = statusTint,
                        modifier = Modifier.size(VeluneCardDesign.StatusGlyph)
                    )
                }
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        color = subtitleColor,
                        style = VeluneType.metadata,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
