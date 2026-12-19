package com.velune.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.velune.app.feature.radio.RadioCategory
import com.velune.app.ui.components.VelunePastelAmber
import com.velune.app.ui.components.VelunePastelLavender
import com.velune.app.ui.components.VelunePastelPeriwinkle
import com.velune.app.ui.components.VelunePastelRose
import com.velune.app.ui.components.VelunePressScale
import com.velune.app.ui.components.VeluneUtilitySeed
import com.velune.app.ui.components.veluneExpressiveCorner
import com.velune.app.ui.components.velunePressable
import com.velune.app.ui.components.veluneUtilityColors

@Composable
internal fun DefaultRadioCategoryChips(
    selected: RadioCategory,
    label: (RadioCategory) -> String,
    contentPadding: PaddingValues,
    onSelect: (RadioCategory) -> Unit
) {
    LazyRow(contentPadding = contentPadding, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(RadioCategory.entries, key = { it.name }, contentType = { "default-radio-category-chip" }) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(label(category), maxLines = 1) },
                leadingIcon = { Icon(radioCategoryIcon(category), contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
            )
        }
    }
}

internal fun defaultRadioSegmentShape(first: Boolean, last: Boolean): RoundedCornerShape {
    val outer = 24.dp
    val inner = 6.dp
    return RoundedCornerShape(
        topStart = if (first) outer else inner,
        topEnd = if (first) outer else inner,
        bottomStart = if (last) outer else inner,
        bottomEnd = if (last) outer else inner
    )
}
