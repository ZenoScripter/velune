package com.velune.app.ui.automix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.velune.app.ui.AtelierSettingsDetailHeader
import com.velune.app.ui.DefaultSettingsDetailHeader
import com.velune.app.ui.PrismPageHeader
import com.velune.app.ui.components.VeluneBackButton
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.theme.VeluneIsAtelier
import com.velune.app.ui.theme.VeluneIsDefaultSkin
import com.velune.app.ui.theme.VeluneIsPrism
import com.velune.app.ui.theme.PrismDesign
import com.velune.app.ui.theme.SkinChrome
import java.util.Locale

internal class AutoMixStudioLook(
    val expressive: Boolean,
    val card: Shape,
    val tile: Shape,
    val lane: Shape,
    val pill: Shape,
    val badge: Shape,
    val artwork: Shape
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun autoMixStudioLook(): AutoMixStudioLook {
    if (VeluneIsDefaultSkin) {
        return AutoMixStudioLook(
            expressive = true,
            card = RoundedCornerShape(28.dp),
            tile = RoundedCornerShape(16.dp),
            lane = RoundedCornerShape(20.dp),
            pill = CircleShape,
            badge = MaterialShapes.Cookie9Sided.toShape(),
            artwork = RoundedCornerShape(18.dp)
        )
    }
    val inner = RoundedCornerShape(SkinChrome.innerCorner)
    return AutoMixStudioLook(
        expressive = false,
        card = if (VeluneIsPrism) PrismDesign.cut(PrismDesign.surfaceCorner) else RoundedCornerShape(SkinChrome.outerCorner),
        tile = inner,
        lane = inner,
        pill = SkinChrome.chipShape,
        badge = SkinChrome.chipShape,
        artwork = inner
    )
}

@Composable
internal fun AutoMixStudioHeader(title: String, summary: String, backLabel: String, onBack: () -> Unit) {
    when {
        VeluneIsAtelier -> AtelierSettingsDetailHeader(title, summary, onBack)
        VeluneIsDefaultSkin -> DefaultSettingsDetailHeader(title, summary, backLabel, onBack)
        else -> Column {
            VeluneBackButton(onClick = onBack, contentDescription = backLabel)
            PrismPageHeader(title, summary)
        }
    }
}

@Composable
internal fun AutoMixStudioTag(text: String, accent: Color, shape: Shape) {
    Surface(color = accent.copy(alpha = 0.14f), shape = shape) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
internal fun AutoMixStudioTile(
    label: String,
    value: String,
    shape: Shape,
    modifier: Modifier = Modifier,
    detail: String = "",
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val scheme = MaterialTheme.colorScheme
    Surface(color = scheme.surfaceContainerHigh, shape = shape, modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = valueColor)
            if (detail.isNotBlank()) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun rememberStudioLocale(): Locale {
    val code = LocalVeluneStrings.current.code
    return remember(code) { Locale.forLanguageTag(code) }
}
