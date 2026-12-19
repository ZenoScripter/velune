package com.velune.app.viewmodel

import com.velune.app.data.local.DEFAULT_QUEUE_SPACE_ID
import com.velune.app.data.locallibrary.LocalLibraryCatalog
import com.velune.app.player.queue.QueueSpaceSummary
import android.net.Uri
import androidx.compose.runtime.Immutable
import com.velune.app.data.VaultPreview
import com.velune.app.domain.ArtistExclusions
import com.velune.app.domain.ArtistHit
import com.velune.app.domain.ArtistProfile
import com.velune.app.domain.ExcludedArtist
import com.velune.app.domain.ExploreCategory
import com.velune.app.domain.RecommendationFeedback
import com.velune.app.domain.VeluneAmbientSettings
import com.velune.app.domain.PlaylistHitPreview
import com.velune.app.domain.PlaylistTag
import com.velune.app.domain.AlbumHit
import com.velune.app.domain.AlbumDetail
import com.velune.app.domain.CacheReport
import com.velune.app.domain.AppUpdateInfo
import com.velune.app.domain.ChartRegion
import com.velune.app.domain.DownloadedTrack
import com.velune.app.domain.FollowedArtist
import com.velune.app.domain.HighQualityAudioMode
import com.velune.app.domain.VeluneAudioQuality
import com.velune.app.domain.HomeSection
import com.velune.app.domain.VeluneTab
import com.velune.app.domain.VeluneAudioSettings
import com.velune.app.domain.VeluneDownloadSettings
import com.velune.app.domain.VeluneSmartOfflineSettings
import com.velune.app.domain.VeluneInterfaceSettings
import com.velune.app.domain.VeluneHomeStudioSettings
import com.velune.app.domain.VeluneLyricsStudioSettings
import com.velune.app.domain.GentleWakeReliabilityStatus
import com.velune.app.domain.GentleWakeRuntimeState
import com.velune.app.domain.GentleWakeSettings
import com.velune.app.domain.VeluneAutomationSettings
import com.velune.app.domain.MorningResumeSnapshot
import com.velune.app.domain.MotionControlSettings
import com.velune.app.domain.MotionSensorCapability
import com.velune.app.domain.PlaybackSleepTimerMode
import com.velune.app.domain.SleepWithMusicSettings
import com.velune.app.domain.VeluneBackupSettings
import com.velune.app.domain.PlaylistImportFailureKind
import com.velune.app.domain.VeluneVaultStatus
import com.velune.app.domain.VeluneIntelligenceSummary
import com.velune.app.domain.BatchDownload
import com.velune.app.domain.OfflineDownloadTask
import com.velune.app.domain.ListeningDna
import com.velune.app.domain.ListeningDnaPeriod
import com.velune.app.domain.recap.ListeningRecapPeriod
import com.velune.app.domain.recap.ListeningRecapSummary
import com.velune.app.domain.VeluneMixDefaults
import com.velune.app.domain.VeluneMixSummary
import com.velune.app.domain.VideoQualityRung
import com.velune.app.domain.VideoQualityTarget
import com.velune.app.domain.LyricsProviderOrdering
import com.velune.app.domain.ListeningPulse
import com.velune.app.domain.LyricLine
import com.velune.app.domain.LyricSection
import com.velune.app.domain.LyricsTranslationState
import com.velune.app.domain.Mood
import com.velune.app.domain.ReleaseRadarEntry
import com.velune.app.domain.RepeatMode
import com.velune.app.domain.SearchFilter
import com.velune.app.domain.SearchResults
import com.velune.app.domain.SmartMusicProfile
import com.velune.app.domain.Taste
import com.velune.app.domain.Track
import com.velune.app.domain.ResonanceCommentSnippet
import com.velune.app.domain.YoutubeEngagementState
import com.velune.app.data.LyricsRepository
import com.velune.app.data.LyricsLatencyProfiles
import com.velune.app.domain.VeluneNetworkSettings
import com.velune.app.domain.VeluneNetworkSettingsError
import com.velune.app.domain.VeluneNetworkTestOutcome
import com.velune.app.feature.jam.JamUiState
import com.velune.app.feature.motion.MotionArtwork
import com.velune.app.feature.recognition.RecognitionHistoryEntry
import com.velune.app.feature.sharedmedia.SharedMediaPreview
import com.velune.app.feature.radio.RadioStation
import com.velune.app.ui.theme.VeluneThemes

enum class DetailReturnTarget {
    None,
    Album,
    Artist
}

@Immutable
data class LocalLibraryUiState(
    val permissionGranted: Boolean = false,
    val scanning: Boolean = false,
    val enriching: Boolean = false,
    val lastScanAt: Long = 0L,
    val message: String = "",
    val excludedFolders: Set<String> = emptySet(),
    val catalog: LocalLibraryCatalog = LocalLibraryCatalog()
)

@Immutable
data class VideoQualityUiState(
    val ladder: List<VideoQualityRung> = emptyList(),
    val activeLabel: String? = null,
    val switching: Boolean = false
) {
    val available: Boolean
        get() = ladder.isNotEmpty()
}

@Immutable
data class VideoSourceOption(
    val videoId: String,
    val title: String,
    val channel: String,
    val durationMs: Long,
    val thumbnailUrl: String,
    val official: Boolean
)

@Immutable
data class VideoSourceUiState(
    val trackKey: String = "",
    val options: List<VideoSourceOption> = emptyList(),
    val activeVideoId: String = "",
    val loading: Boolean = false
)

@Immutable
data class QueuePlaylistDraft(
    val sourceSpaceId: String,
    val tracks: List<Track>
)

data class VeluneUiState(
    val selectedTab: VeluneTab = VeluneTab.Home,
    val moods: List<Mood> = emptyList(),
    val tastes: List<Taste> = emptyList(),
    val quickPickSeeds: List<Track> = emptyList(),
    val showOnboarding: Boolean = false,
    val youtubeMusicIntroPending: Boolean = false,
    val isVideoMode: Boolean = false,
    val pendingVideoMode: Boolean? = null,
    val selectedVideoSubtitleId: String? = null,
    val videoQuality: VideoQualityUiState = VideoQualityUiState(),
    val videoQualityTarget: VideoQualityTarget = VideoQualityTarget.AUTO,
    val isSamplesOpen: Boolean = false,
    val showSettings: Boolean = false,
    val animationsEnabled: Boolean = true,
    val motionArtworkEnabled: Boolean = true,
    val recognitionAvailable: Boolean = true,
    val lastFmAccount: String? = null,
    val lastFmAuthorizationPending: Boolean = false,
    val listenBrainzConfigured: Boolean = false,
    val audDConfigured: Boolean = false,
    val recognitionState: com.velune.app.feature.recognition.RecognitionState =
        com.velune.app.feature.recognition.RecognitionState.Idle,
    val showRecognition: Boolean = false,
    val recognitionHistory: List<RecognitionHistoryEntry> = emptyList(),
    val recognitionMatch: Track? = null,
    val recognitionMatching: Boolean = false,
    val recognitionDeviceCaptureSupported: Boolean = false,
    val jam: JamUiState = JamUiState(),
    val jamDisplayName: String = "",
    val showJam: Boolean = false,
    val networkSettings: VeluneNetworkSettings = VeluneNetworkSettings(),
    val networkProxyPasswordSet: Boolean = false,
    val networkTesting: Boolean = false,
    val networkTestOutcome: VeluneNetworkTestOutcome? = null,
    val networkErrors: List<VeluneNetworkSettingsError> = emptyList(),
    val dynamicColor: Boolean = true,
    val userName: String = "",
    val profilePhotoPath: String = "",
    val profilePhotoVersion: Long = 0L,
    val languageCode: String = "en",
    val selectedMood: Mood? = null,
    val tracks: List<Track> = emptyList(),
    val queue: List<Track> = emptyList(),
    val queueCurrentIndex: Int = -1,
    val queueSpaces: List<QueueSpaceSummary> = emptyList(),
    val activeQueueSpaceId: String = DEFAULT_QUEUE_SPACE_ID,
    val queuePlaylistLoadingSpaceId: String? = null,
    val queuePlaylistDraft: QueuePlaylistDraft? = null,
    val pendingQueueAddTracks: List<Track> = emptyList(),
    val queueSwitching: Boolean = false,
    val queueUnavailableUris: Set<String> = emptySet(),
    val localLibrary: LocalLibraryUiState = LocalLibraryUiState(),
    val queueUndoAvailable: Boolean = false,
    val queueHistoryCount: Int = 0,
    val radioEnabled: Boolean = true,
    val searchResults: List<Track> = emptyList(),
    val recentSearches: List<Track> = emptyList(),
    val personalOrbitTracks: List<Track> = emptyList(),
    val searchSuggestions: List<String> = emptyList(),
    val charts: List<Track> = emptyList(),
    val chartRegions: List<ChartRegion> = emptyList(),
    val selectedChartId: String = "it",
    val isLoadingCharts: Boolean = false,
    val homeSections: List<HomeSection> = emptyList(),
    val homeAlbums: List<AlbumHit> = emptyList(),
    val homeArtists: List<ArtistHit> = emptyList(),
    val homeResonanceTracks: List<Track> = emptyList(),
    val homeResonanceUpdatedAt: Long = 0L,
    val homeResonanceComments: Map<String, ResonanceCommentSnippet> = emptyMap(),
    val homeArtistsLoading: Boolean = false,
    val homeAlbumsLoading: Boolean = false,
    val isLoadingHome: Boolean = false,
    val homeError: String? = null,
    val isDeviceOffline: Boolean = false,
    val showAlbum: Boolean = false,
    val albumLoading: Boolean = false,
    val albumError: String? = null,
    val albumDetail: AlbumDetail? = null,
    val albumMotionArtwork: MotionArtwork? = null,
    val detailReturnTarget: DetailReturnTarget = DetailReturnTarget.None,
    val favorites: List<Track> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val favoriteTimestamps: Map<String, Long> = emptyMap(),
    val forgottenFavorites: List<Track> = emptyList(),
    val playlists: List<com.velune.app.domain.Playlist> = emptyList(),
    val playlistTags: List<PlaylistTag> = emptyList(),
    val openPlaylist: com.velune.app.domain.Playlist? = null,
    val currentTrack: Track? = null,
    val liveRadioStation: RadioStation? = null,
    val liveRadioNowPlaying: String = "",
    val liveRadioReconnectAttempt: Int = 0,
    val motionArtwork: MotionArtwork? = null,
    val motionArtworkLoading: Boolean = false,
    val youtubeEngagement: YoutubeEngagementState = YoutubeEngagementState(),
    val similarSongs: List<Track> = emptyList(),
    val similarSongsLoading: Boolean = false,
    val lyrics: List<LyricLine> = emptyList(),
    val lyricsSections: List<LyricSection> = emptyList(),
    val activeLyric: LyricLine? = null,
    val showLyrics: Boolean = false,
    val lyricsLoading: Boolean = false,
    val lyricsSynced: Boolean = false,
    val lyricsProvider: String = "",
    val lyricsConfidence: Int = 0,
    val lyricsCached: Boolean = false,
    val lyricsVersions: List<LyricsRepository.LyricsVersion> = emptyList(),
    val lyricsVersionsLoading: Boolean = false,
    val lyricsManualSelection: Boolean = false,
    val lyricsTranslationEnabled: Boolean = false,
    val lyricsTranslationState: LyricsTranslationState = LyricsTranslationState.DISABLED,
    val lyricsProviderOrdering: LyricsProviderOrdering = LyricsProviderOrdering(),
    val lyricsLatencyProfiles: LyricsLatencyProfiles = LyricsLatencyProfiles(),
    val lyricsStudioSettings: VeluneLyricsStudioSettings = VeluneLyricsStudioSettings(),
    val showLyricsStudio: Boolean = false,
    val homeStudioSettings: VeluneHomeStudioSettings = VeluneHomeStudioSettings(),
    val showHomeStudio: Boolean = false,
    val smartProfile: SmartMusicProfile = SmartMusicProfile(),
    val cacheReport: CacheReport = CacheReport(0, 0, 0, 0),
    val query: String = "",
    val isPlaying: Boolean = false,
    val isSearching: Boolean = false,
    val searchPending: Boolean = false,
    val isResolving: Boolean = false,
    val searchError: String? = null,
    val playerError: String? = null,
    val positionMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val smartScore: Int = 94,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val shuffleEnabled: Boolean = false,
    val playbackSpeed: Float = 1f,
    val audioQuality: String = VeluneAudioQuality.DEFAULT,
    val highQualityAudioMode: HighQualityAudioMode = HighQualityAudioMode.DEFAULT,
    val showAudioQualityPanel: Boolean = false,
    val audioNormalization: Boolean = false,
    val audioSettings: VeluneAudioSettings = VeluneAudioSettings(),
    val sleepTimerMinutes: Int = 0,
    val sleepTimerEndOfTrack: Boolean = false,
    val sleepTimerDeadlineElapsedRealtimeMs: Long = 0L,
    val sleepTimerTotalMs: Long = 0L,
    val sleepTimerFadeMs: Long = 0L,
    val showSleepTimer: Boolean = false,
    val sponsorBlockEnabled: Boolean = true,
    val skipSilence: Boolean = false,
    val showQueue: Boolean = false,
    val isOfflineExporting: Boolean = false,
    val offlineExportMessage: String? = null,
    val embeddedMetadataWriterReady: Boolean = false,
    val updateInfo: AppUpdateInfo? = null,
    val isCheckingUpdates: Boolean = false,
    val updateMessage: String? = null,
    val showUpdatePrompt: Boolean = false,
    val downloads: List<DownloadedTrack> = emptyList(),
    val downloadStorageBytes: Long = 0L,
    val exploreZoneId: String? = null,
    val exploreOpenRequest: String? = null,
    val exploreCategoryParams: String? = null,
    val exploreCategories: List<ExploreCategory> = emptyList(),
    val exploreCategoryArtwork: Map<String, String> = emptyMap(),
    val exploreTracks: List<Track> = emptyList(),
    val exploreFreshTracks: List<Track> = emptyList(),
    val exploreWorldFreshTracks: List<Track> = emptyList(),
    val exploreNewReleases: List<AlbumHit> = emptyList(),
    val exploreVideos: List<Track> = emptyList(),
    val exploreSamples: List<Track> = emptyList(),
    val isFreshCurrentsLoading: Boolean = false,
    val isNewReleasesLoading: Boolean = false,
    val newReleasesLoadFailed: Boolean = false,
    val isSamplesLoading: Boolean = false,
    val samplesLoadFailed: Boolean = false,
    val isExploreLoading: Boolean = false,
    val isExploreCategoriesLoading: Boolean = false,
    val downloadingTrackIds: Set<String> = emptySet(),
    val downloadedTrackIds: Set<String> = emptySet(),
    val downloadProgressByTrackId: Map<String, Int> = emptyMap(),
    val downloadTitleByTrackId: Map<String, String> = emptyMap(),
    val offlineQueueSize: Int = 0,
    val downloadQueue: List<OfflineDownloadTask> = emptyList(),
    val downloadBatches: List<BatchDownload> = emptyList(),
    val showArtist: Boolean = false,
    val artistLoading: Boolean = false,
    val artistError: String? = null,
    val artistProfile: ArtistProfile? = null,
    val artistMotionArtwork: MotionArtwork? = null,
    val artistListStateKey: String = "",
    val artistRequestName: String = "",
    val searchData: SearchResults = SearchResults(),
    val searchFilter: SearchFilter = SearchFilter.All,
    val searchSectionContinuations: Map<SearchFilter, String> = emptyMap(),
    val searchSectionLoading: Set<SearchFilter> = emptySet(),
    val themePreset: String = VeluneThemes.COSMIC,
    val themeAccent: Int = 0,
    val showThemeStudio: Boolean = false,
    val interfaceSettings: VeluneInterfaceSettings = VeluneInterfaceSettings(),
    val downloadSettings: VeluneDownloadSettings = VeluneDownloadSettings(),
    val smartOfflineSettings: VeluneSmartOfflineSettings = VeluneSmartOfflineSettings(),
    val backupSettings: VeluneBackupSettings = VeluneBackupSettings(),
    val automationSettings: VeluneAutomationSettings = VeluneAutomationSettings(),
    val vaultStatus: VeluneVaultStatus = VeluneVaultStatus.Idle,
    val backupPreview: VaultPreview? = null,
    val pendingRestoreUri: Uri? = null,
    val lastBackupAtMs: Long = 0L,
    val backupLocationUri: String? = null,
    val preUpdateBackupFailed: Boolean = false,
    val sharedMediaPreview: SharedMediaPreview? = null,
    val playlistHitPreview: PlaylistHitPreview? = null,
    val intelligenceSummary: VeluneIntelligenceSummary = VeluneIntelligenceSummary(),
    val backupMessage: String? = null,
    val playbackDiagnostics: String = "",
    val listeningPulse: ListeningPulse = ListeningPulse(),
    val recentListens: List<Track> = emptyList(),
    val mostPlayedTracks: List<Track> = emptyList(),
    val followedArtists: List<FollowedArtist> = emptyList(),
    val followedArtistKeys: Set<String> = emptySet(),
    val speedDialPins: List<com.velune.app.domain.SpeedDialPin> = emptyList(),
    val excludedArtists: List<ExcludedArtist> = emptyList(),
    val artistExclusions: ArtistExclusions = ArtistExclusions.Empty,
    val recommendationFeedback: RecommendationFeedback = RecommendationFeedback.Empty,
    val showAmbient: Boolean = false,
    val ambientSettings: VeluneAmbientSettings = VeluneAmbientSettings(),
    val releaseRadar: List<ReleaseRadarEntry> = emptyList(),
    val similarArtists: List<ArtistHit> = emptyList(),
    val mixFamiliarity: Float = VeluneMixDefaults.Familiarity,
    val mixLoading: Boolean = false,
    val activeMix: VeluneMixSummary? = null,
    val mixMessage: String? = null,
    val showYourSound: Boolean = false,
    val listeningDnaPeriod: ListeningDnaPeriod = ListeningDnaPeriod.Month,
    val listeningDna: ListeningDna = ListeningDna(),
    val listeningDnaLoading: Boolean = false,
    val showListeningInsights: Boolean = false,
    val showListeningRecap: Boolean = false,
    val listeningRecapPeriod: ListeningRecapPeriod = ListeningRecapPeriod.Days30,
    val listeningRecap: ListeningRecapSummary = ListeningRecapSummary(period = ListeningRecapPeriod.Days30),
    val listeningRecapLoading: Boolean = false
)

data class MiniPlayerStudioState(
    val settings: com.velune.app.domain.VeluneMiniPlayerStudioSettings = com.velune.app.domain.VeluneMiniPlayerStudioSettings(),
    val visible: Boolean = false
)

data class NavigationStudioState(
    val settings: com.velune.app.domain.VeluneNavigationStudioSettings = com.velune.app.domain.VeluneNavigationStudioSettings(),
    val visible: Boolean = false
)

@Immutable
data class SmartListeningUiState(
    val sleepTimerMode: PlaybackSleepTimerMode = PlaybackSleepTimerMode.CLASSIC,
    val sleepTimerTimbreSoftening: Boolean = false,
    val motionControlSettings: MotionControlSettings = MotionControlSettings(),
    val motionSensorCapability: MotionSensorCapability = MotionSensorCapability(),
    val gentleWakeSettings: GentleWakeSettings = GentleWakeSettings(),
    val gentleWakeReliability: GentleWakeReliabilityStatus = GentleWakeReliabilityStatus(),
    val gentleWakeRuntimeState: GentleWakeRuntimeState = GentleWakeRuntimeState(),
    val sleepWithMusicSettings: SleepWithMusicSettings = SleepWithMusicSettings(),
    val morningResumeSnapshot: MorningResumeSnapshot? = null,
    val availableRadioStations: List<RadioStation> = emptyList()
)

data class LastFmPlaylistsState(
    val loading: Boolean = false,
    val playlists: List<com.velune.app.feature.scrobbling.LastFmPlaylist> = emptyList(),
    val importingId: String? = null
)

data class ListenBrainzPlaylistsState(
    val loading: Boolean = false,
    val playlists: List<com.velune.app.feature.scrobbling.ListenBrainzPlaylist> = emptyList(),
    val importingId: String? = null
)

@Immutable
data class CustomLyricsDraft(
    val track: Track,
    val source: String,
    val existing: Boolean,
    val session: Long = 0L,
    val saving: Boolean = false,
    val failed: Boolean = false
)
