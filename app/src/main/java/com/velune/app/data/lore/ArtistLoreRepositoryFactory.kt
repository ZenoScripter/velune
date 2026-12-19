package com.velune.app.data.lore

import android.content.Context
import com.velune.app.BuildConfig
import com.velune.app.data.local.VeluneDatabase
import com.velune.app.data.network.VeluneHttpClientFactory

fun ArtistLoreRepository(context: Context?): ArtistLoreRepository {
    val appContext = context?.applicationContext
    return ArtistLoreRepository(
        dao = appContext?.let { VeluneDatabase.get(it).artistLoreDao() },
        baseClient = VeluneHttpClientFactory.media(appContext),
        userAgent = "Velune/${BuildConfig.VERSION_NAME} (https://github.com/ZenoScripter/velune) Android"
    )
}
