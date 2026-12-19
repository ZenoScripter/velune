package com.velune.app.ui

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.velune.app.domain.SearchFilter
import com.velune.app.ui.components.VelunePastelAmber
import com.velune.app.ui.components.VelunePastelLavender
import com.velune.app.ui.components.VelunePastelPeriwinkle
import com.velune.app.ui.components.VelunePastelRose
import com.velune.app.ui.components.VeluneSectionHeader
import com.velune.app.ui.components.VeluneSectionShowAll
import com.velune.app.ui.components.VeluneUtilitySeed

@Composable
internal fun DefaultSearchSectionHeader(
    title: String,
    section: SearchFilter,
    showAll: Boolean,
    onShowAll: () -> Unit
) {
    val (icon, seed) = when (section) {
        SearchFilter.Artists -> Icons.Rounded.Person to VelunePastelRose
        SearchFilter.Albums -> Icons.Rounded.Album to VelunePastelLavender
        SearchFilter.Playlists -> Icons.AutoMirrored.Rounded.QueueMusic to VelunePastelPeriwinkle
        SearchFilter.Songs -> Icons.Rounded.MusicNote to VelunePastelAmber
        SearchFilter.Videos -> Icons.Rounded.SmartDisplay to VeluneUtilitySeed
        SearchFilter.All -> Icons.Rounded.Search to VeluneUtilitySeed
    }
    VeluneSectionHeader(
        title = title,
        leadingIcon = icon,
        leadingSeed = seed,
        modifier = Modifier.heightIn(min = 48.dp),
        actions = { if (showAll) VeluneSectionShowAll(onClick = onShowAll) }
    )
}
