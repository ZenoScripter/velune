package com.velune.app.data.apple

import android.content.Context
import com.velune.app.BuildConfig
import com.velune.app.data.network.VeluneHttpClientFactory

@Volatile
private var tokenProviderInstance: AppleDeveloperTokenProvider? = null

@Volatile
private var editorialRepositoryInstance: AppleMusicEditorialRepository? = null

fun AppleDeveloperTokenProvider.Companion.get(context: Context): AppleDeveloperTokenProvider =
    tokenProviderInstance ?: synchronized(AppleDeveloperTokenProvider) {
        tokenProviderInstance ?: AppleDeveloperTokenProvider(VeluneHttpClientFactory.general(context.applicationContext))
            .also { tokenProviderInstance = it }
    }

fun AppleMusicEditorialRepository.Companion.get(context: Context): AppleMusicEditorialRepository =
    editorialRepositoryInstance ?: synchronized(AppleMusicEditorialRepository) {
        val appContext = context.applicationContext
        editorialRepositoryInstance ?: AppleMusicEditorialRepository(
            baseClient = VeluneHttpClientFactory.feeds(appContext),
            cacheRoot = appContext.cacheDir,
            tokenProvider = AppleDeveloperTokenProvider.get(appContext),
            userAgent = "Velune/${BuildConfig.VERSION_NAME} Android"
        ).also { editorialRepositoryInstance = it }
    }
