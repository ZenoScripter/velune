@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.velune.app.ui

import com.velune.app.ui.components.VeluneFocusIndication
import com.velune.app.ui.theme.*
import com.velune.app.domain.playableTrackCount
import com.velune.app.domain.exploreSamplesRequestIndex
import com.velune.app.ui.theme.nocturneMiniSettings
import com.velune.app.ui.theme.nocturneNavSettings
import com.velune.app.ui.components.veluneMarquee
import com.velune.app.ui.components.VeluneBackButton
import com.velune.app.ui.components.veluneShimmerSweep
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import com.velune.app.ui.components.rememberVeluneShimmerProgress
import com.velune.app.ui.components.VelunePlayAllButton
import com.velune.app.ui.components.VelunePlayAllIconButton
import com.velune.app.ui.components.VeluneNowPlayingBadge
import com.velune.app.ui.components.rememberVelunePlayMorphShape
import com.velune.app.ui.components.VeluneLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.graphics.shapes.RoundedPolygon
import com.velune.app.ui.components.veluneCookieLandingShape
import com.velune.app.ui.components.veluneGroupedGridShape
import com.velune.app.ui.components.veluneGroupedListShape
import com.velune.app.ui.components.rememberVeluneAvatarPressShape
import androidx.compose.foundation.text.BasicText
import com.velune.app.ui.components.VeluneFilterPill
import com.velune.app.ui.components.VeluneSectionAction
import com.velune.app.ui.components.VeluneSectionHeader
import com.velune.app.ui.components.VeluneSectionPlayAll
import com.velune.app.ui.components.VeluneSectionShowAll
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontFamily
import com.velune.app.ui.components.veluneExpressiveToggleCorner
import com.velune.app.ui.components.veluneExpressiveCorner
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.CircularWavyProgressIndicator
import com.velune.app.domain.ChartMarketDirectory
import com.velune.app.domain.ExploreCategory
import com.velune.app.domain.SpeedDial
import com.velune.app.domain.RecommendationFeedbackKind
import com.velune.app.domain.isExcludableArtist
import androidx.compose.runtime.key
import com.velune.app.ui.components.VelunePlayPauseGlyph
import com.velune.app.ui.artwork.ArtworkBackdropWash
import com.velune.app.ui.components.VeluneAdaptiveDockSurface
import com.velune.app.ui.components.LocalDockMorph
import com.velune.app.ui.components.dockMorphHeight
import com.velune.app.ui.components.dockMorphPadding
import com.velune.app.ui.components.dockMorphTray
import com.velune.app.domain.dockMorphActive
import com.velune.app.domain.DockScrollEffect
import com.velune.app.domain.effectiveDockScrollEffect
import com.velune.app.domain.supportsDockMorph
import com.velune.app.ui.components.animatedCompaction
import com.velune.app.ui.components.dockClipHeight
import com.velune.app.ui.components.dockFade
import com.velune.app.ui.components.dockFoldHeight
import com.velune.app.ui.components.dockFoldWidth
import com.velune.app.ui.components.dockLerpHeight
import com.velune.app.ui.components.dockLerpSize
import com.velune.app.ui.components.rememberVeluneDockState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import com.velune.app.ui.components.VeluneIonicons
import com.velune.app.ui.support.SupportVeluneSettingsLink
import com.velune.app.ui.components.PlaybackDiagnosticsDialog
import com.velune.app.ui.player.PlayerVideoTransform
import com.velune.app.ui.player.applyPlayerVideoGesture
import com.velune.app.ui.player.playerVideoZoomGestures
import com.velune.app.ui.components.formatSeekbarMillis
import com.velune.app.ui.components.PlayerControlLabels
import com.velune.app.ui.components.PlayerGlassIconButton
import com.velune.app.ui.components.PlayerIcon
import com.velune.app.feature.settings.SettingsSearchIndex
import com.velune.app.feature.settings.SettingsSearchResult
import com.velune.app.feature.cast.CastRouteButton
import com.velune.app.ui.components.PremiumSeekbar
import com.velune.app.ui.selection.trackSelectionActions
import com.velune.app.ui.selection.TrackSelectionBar
import com.velune.app.ui.selection.listBottomPadding
import com.velune.app.ui.selection.LocalTrackSelectionChromeHeight
import com.velune.app.ui.selection.TrackSelectionState
import com.velune.app.ui.selection.resolveSelected
import com.velune.app.ui.selection.rememberTrackSelectionState
import com.velune.app.ui.selection.trackSelectionKey
import com.velune.app.ui.components.SpringIconButton
import com.velune.app.ui.components.playerGlass
import com.velune.app.ui.artwork.ArtworkPreviewOverlay
import com.velune.app.ui.artwork.LivingArtworkColors
import com.velune.app.ui.artwork.livingArtworkColors
import com.velune.app.ui.artwork.SeamlessArtworkImage
import com.velune.app.ui.artwork.rememberArtworkPalette
import com.velune.app.ui.album.AlbumNeutralPaletteEnd
import com.velune.app.ui.album.AlbumNeutralPaletteStart
import com.velune.app.ui.album.AlbumStageColors
import com.velune.app.ui.album.albumContentGutter
import com.velune.app.ui.album.albumStageColors
import com.velune.app.ui.components.VeluneCardCaption
import com.velune.app.ui.components.VeluneDockProgress
import com.velune.app.ui.components.VeluneRowText
import com.velune.app.ui.components.veluneDockSurface
import com.velune.app.ui.media.ImmersiveMediaActionRow
import com.velune.app.ui.media.ImmersiveMediaHero
import com.velune.app.ui.media.ImmersiveMediaPrimaryAction
import com.velune.app.ui.media.ImmersiveMediaQuietAction
import com.velune.app.ui.media.ImmersiveTopBarButtonFill
import com.velune.app.ui.media.ImmersiveTopBarButtonSize
import com.velune.app.ui.media.ImmersiveMediaTopBar
import com.velune.app.ui.media.animatedImmersiveMediaColors
import com.velune.app.ui.media.immersiveHeroHeight
import com.velune.app.ui.theme.VeluneOnAccent
import com.velune.app.ui.lyrics.LYRICS_SHARE_MAX_LINES
import com.velune.app.ui.lyrics.lyricsProviderDisplayName
import com.velune.app.ui.lyrics.lyricsShouldFollowActiveLine
import com.velune.app.ui.lyrics.LyricsShareSheet
import com.velune.app.ui.lyrics.LyricsShareSnapshot
import com.velune.app.ui.lyrics.isLyricsShareSelectable
import com.velune.app.ui.lyrics.lyricsShareSelectedLines
import com.velune.app.ui.lyrics.lyricsShareSnapshot
import com.velune.app.ui.lyrics.toggleLyricsShareSelection
import com.velune.app.ui.lyrics.rememberLyricsAudioOutputRoute
import com.velune.app.ui.lyrics.KARAOKE_VISUAL_LEAD_MS
import com.velune.app.ui.lyrics.LYRICS_INSTRUMENTAL_DOT_COUNT
import com.velune.app.ui.lyrics.LyricsInstrumentalGap
import com.velune.app.ui.lyrics.LyricsPlaybackClock
import com.velune.app.ui.lyrics.TimedLyricText
import com.velune.app.ui.lyrics.activeLyricsInstrumentalGap
import com.velune.app.ui.lyrics.activeLyricIndex
import com.velune.app.ui.lyrics.LyricsSyncQuickBar
import com.velune.app.ui.lyrics.LyricsSyncSheet
import com.velune.app.ui.lyrics.calibratedLyricsTrackOffset
import com.velune.app.ui.lyrics.lyricsOffsetIsolated
import com.velune.app.ui.i18n.lyricsSyncCopy
import com.velune.app.ui.lyrics.adaptiveLyricFontSizeSp
import com.velune.app.ui.i18n.homeVideoShelfTitle
import com.velune.app.ui.i18n.homeStudioCopy
import com.velune.app.ui.lyrics.lyricLineScaleSafeWidthPx
import com.velune.app.ui.lyrics.buildTimedLyricText
import com.velune.app.ui.lyrics.karaokeCharacterProgress
import com.velune.app.ui.lyrics.lyricsOffsetPosition
import com.velune.app.ui.lyrics.lyricsInstrumentalDotIntensity
import com.velune.app.ui.lyrics.lyricsInstrumentalGaps
import com.velune.app.ui.lyrics.lyricsInstrumentalProgress
import com.velune.app.ui.lyrics.LocalLivePlaybackPosition
import com.velune.app.ui.lyrics.LyricsAmbientBackdrop
import com.velune.app.ui.lyrics.rememberLyricsPlaybackClock
import com.velune.app.ui.lyrics.LYRICS_LANDSCAPE_CHROME_HEIGHT_DP
import com.velune.app.ui.lyrics.LYRICS_LANDSCAPE_PANE_GAP_DP
import com.velune.app.ui.lyrics.LyricsImmersiveSystemBars
import com.velune.app.ui.lyrics.LyricsLandscapeArtworkPane
import com.velune.app.ui.lyrics.LyricsLandscapeBackdrop
import com.velune.app.ui.lyrics.LyricsLandscapeChromeScrim
import com.velune.app.ui.lyrics.lyricsLandscapeLayoutActive
import com.velune.app.ui.lyrics.lyricsLandscapeMetrics
import com.velune.app.ui.theme.VelunePlayerDesign
import com.velune.app.ui.theme.VeluneMotion
import com.velune.app.ui.theme.VelunePlayerShapes
import com.velune.app.ui.theme.VeluneHomeDesign
import com.velune.app.ui.player.*
import com.velune.app.domain.PlayerVisualMode
import com.velune.app.domain.PlayerBackgroundMode
import com.velune.app.domain.ReactiveAuraPreset
import com.velune.app.domain.PlayerColorMode
import com.velune.app.domain.PlayerDoubleTapAction
import com.velune.app.domain.PlayerLongPressAction
import com.velune.app.domain.PlayerVerticalSwipeAction
import com.velune.app.domain.ResonanceCommentSnippet
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.Spring
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.velune.app.ui.components.carouselDepthEnabled
import com.velune.app.ui.components.veluneCarouselDepth
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import android.app.Activity
import android.content.ClipData
import android.media.AudioManager
import android.content.Context
import android.content.Intent
import com.velune.app.update.AppUpdateContract
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.provider.DocumentsContract
import android.widget.Toast
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.velune.app.BuildConfig
import com.velune.app.R
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.core.Easing
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material.icons.rounded.Dashboard
import com.velune.app.domain.HomeDensity
import com.velune.app.domain.HomeMotion
import com.velune.app.domain.HomeSectionId
import com.velune.app.domain.HomeSectionLayout
import com.velune.app.domain.HomeStyle
import com.velune.app.domain.VeluneHomeStudioSettings
import com.velune.app.domain.MiniPlayerStyle
import com.velune.app.domain.NavColorSource
import com.velune.app.domain.NavStyle
import com.velune.app.domain.VeluneSkin
import com.velune.app.ui.theme.VeluneIsNocturne
import com.velune.app.ui.theme.Nocturne78Palette
import com.velune.app.ui.theme.Nocturne78Design
import com.velune.app.ui.theme.SkinSelector
import com.velune.app.ui.i18n.NavStudioText
import com.velune.app.ui.i18n.navigationStudioCopy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Groups
import com.velune.app.ui.i18n.settingsHubCopy
import com.velune.app.ui.i18n.SettingsHubText
import androidx.compose.material.icons.rounded.Widgets
import com.velune.app.ui.i18n.WidgetStudioText
import com.velune.app.ui.i18n.widgetStudioCopy
import com.velune.app.widget.studio.WidgetStudioActivity
import com.velune.app.ui.i18n.MiniStudioText
import com.velune.app.ui.i18n.miniPlayerStudioCopy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explicit
import androidx.compose.material.icons.rounded.Explore
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PlaylistRemove
import androidx.compose.material3.IconButtonDefaults
import com.velune.app.ui.components.VeluneExpressiveIconButton
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.MusicVideo
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.StayCurrentPortrait
import androidx.compose.material.icons.rounded.Source
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.NetworkCell
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Recommend
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.automirrored.rounded.Subject
import androidx.compose.material.icons.rounded.ViewCompact
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.draw.scale
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import com.velune.app.feature.audio.rememberVeluneAudioOutputState
import com.velune.app.ui.player.MixChaptersEntry
import com.velune.app.ui.player.MixChaptersSheet
import com.velune.app.ui.smartaudio.LyricsPhraseSearchScreen
import com.velune.app.ui.smartaudio.LyricsSearchEntry
import com.velune.app.ui.smartaudio.LyricsSearchKey
import com.velune.app.ui.smartaudio.NightListeningCard
import com.velune.app.ui.smartaudio.SmartAudioEntryCard
import com.velune.app.ui.smartaudio.SmartAudioProfilesScreen
import com.velune.app.viewmodel.AutoEqCatalogUiState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.ui.semantics.setProgress
import androidx.core.view.WindowCompat
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.Image as CoilImage
import coil3.compose.AsyncImage
import com.velune.app.ui.download.DownloadQualityPickerHost
import coil3.toBitmap
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.bitmapConfig
import coil3.request.crossfade
import com.velune.app.data.ArtworkPalette
import com.velune.app.data.DownloadFolderAccess
import com.velune.app.data.ArtworkPaletteCache
import com.velune.app.data.ArtworkRequestSource
import com.velune.app.data.areAllFavoriteTracks
import com.velune.app.data.HomeLoadingPolicy
import com.velune.app.data.HomeOfflinePolicy
import com.velune.app.data.HomeEditorialEngine
import com.velune.app.data.HomeSectionLayoutPolicy
import com.velune.app.data.HomeSectionPresentation
import com.velune.app.data.VeluneArtworkCache
import com.velune.app.data.VeluneArtworkStartupMetrics
import com.velune.app.data.AppleArtistArtworkRepository
import com.velune.app.data.SpotifyArtistArtworkRepository
import com.velune.app.data.PlaybackSourceIdentity
import com.velune.app.domain.YoutubeMusicVideoType
import com.velune.app.data.buildPersonalizedHomeAlbumShelf
import com.velune.app.data.filterSearchSongsExcludingTopResult
import com.velune.app.data.findVerifiedTopResultArtist
import com.velune.app.data.deduplicateSearchSongs
import com.velune.app.data.selectSearchTopResultTracks
import com.velune.app.player.VelunePipBridge
import com.velune.app.player.NativeAudioIntegration
import com.velune.app.player.PlaybackService
import com.velune.app.domain.ADVANCED_QUEUE_PREFETCH_OFF
import com.velune.app.domain.ADVANCED_QUEUE_PREFETCH_OPTIONS
import com.velune.app.domain.AppUpdateInfo
import com.velune.app.domain.ArtistBiography
import com.velune.app.domain.artistBiographyEditorial
import com.velune.app.domain.ArtistProfile
import com.velune.app.domain.ChartsCatalog
import com.velune.app.domain.AlbumHit
import com.velune.app.data.apple.AppleArtistPage
import com.velune.app.data.apple.AppleArtistShelfStyle
import com.velune.app.data.apple.AppleCatalogTracks
import com.velune.app.domain.ArtistHit
import com.velune.app.domain.ArtistRelease
import com.velune.app.domain.DownloadOwnership
import com.velune.app.domain.DownloadedTrack
import com.velune.app.domain.FollowedArtist
import com.velune.app.domain.PlaylistHit
import com.velune.app.domain.SearchFilter
import com.velune.app.domain.SearchAlbumKind
import com.velune.app.domain.SearchResults
import com.velune.app.domain.availableSearchAlbumKinds
import com.velune.app.ui.youtubemusic.entryFor
import com.velune.app.domain.SmartMusicProfile
import com.velune.app.domain.VeluneCanvasQuality
import com.velune.app.domain.VeluneVisualPerformance
import com.velune.app.domain.VeluneCanvasSource
import com.velune.app.domain.VeluneContentLocales
import com.velune.app.domain.VeluneLanguageCatalog
import com.velune.app.domain.VeluneDownloadDestination
import com.velune.app.domain.VeluneDownloadFolderMode
import com.velune.app.domain.VeluneDownloadPreset
import com.velune.app.domain.VeluneDownloadSettings
import com.velune.app.domain.VeluneSmartOfflineSettings
import com.velune.app.domain.VeluneBackupFrequency
import com.velune.app.domain.VeluneBackupSettings
import com.velune.app.domain.VeluneVaultStatus
import com.velune.app.data.veluneVaultFileName
import com.velune.app.data.VaultPreview
import com.velune.app.domain.VeluneFontPreset
import com.velune.app.domain.OfflineDownloadTask
import com.velune.app.domain.VeluneAudioPresets
import com.velune.app.domain.VeluneAudioSettings
import com.velune.app.domain.VeluneTab
import com.velune.app.domain.VelunePersonalOrbit
import com.velune.app.domain.ListeningPulse
import com.velune.app.ui.pulse.ListeningPulseProCard
import com.velune.app.ui.recap.VeluneListeningRecapOverlay
import com.velune.app.ui.insights.ListeningInsightsScreen
import com.velune.app.ui.rewind.RewindScreen
import com.velune.app.ui.rewind.RewindEntry
import com.velune.app.ui.downloadhealth.DownloadHealthScreen
import com.velune.app.ui.downloadhealth.DownloadHealthEntry
import com.velune.app.ui.experiences.LocalMusicExperiences
import com.velune.app.ui.experiences.MusicExperienceNavigation
import com.velune.app.domain.LyricLine
import com.velune.app.domain.LyricSection
import com.velune.app.domain.LyricSectionType
import com.velune.app.domain.LyricVocalRole
import com.velune.app.domain.LyricsProviderOrdering
import com.velune.app.domain.LyricsTranslationState
import com.velune.app.domain.VideoQualityTarget
import com.velune.app.domain.PulseArtist
import com.velune.app.domain.ExploreCatalog
import com.velune.app.domain.ExploreZone
import com.velune.app.domain.Mood
import com.velune.app.domain.MoodEngine
import com.velune.app.domain.ReleaseRadarEntry
import com.velune.app.domain.Taste
import com.velune.app.domain.HomeCollectionKind
import com.velune.app.domain.HomeEditorialCollection
import com.velune.app.domain.HomeCollectionSource
import com.velune.app.domain.HomeSpotlightCandidate
import com.velune.app.domain.HomeSpotlightKind
import com.velune.app.domain.Track
import com.velune.app.domain.containsAlbum
import com.velune.app.ui.i18n.playlistAlbumCopy
import com.velune.app.domain.YoutubeComment
import com.velune.app.domain.YoutubeCommentsState
import com.velune.app.domain.YoutubeEngagementState
import com.velune.app.VeluneLaunchActions
import com.velune.app.domain.VeluneNetworkSettings
import com.velune.app.domain.VeluneNetworkSettingsError
import com.velune.app.domain.VeluneNetworkTestOutcome
import com.velune.app.feature.recognition.RecognitionState
import com.velune.app.feature.search.buildPersonalizedSearchSnapshot
import com.velune.app.feature.search.buildSearchPlaceholderCycle
import com.velune.app.feature.search.buildSearchTasteHints
import com.velune.app.feature.search.rankPersonalizedSearchArtists
import com.velune.app.ui.jam.VeluneJamOverlay
import com.velune.app.ui.recognition.VeluneRecognitionOverlay
import com.velune.app.ui.settings.NetworkSettingsPanel
import com.velune.app.ui.settings.DeviceIntegrationSettingsPanel
import com.velune.app.ui.settings.SETTINGS_CATEGORY_AUDIO
import com.velune.app.ui.settings.settingsCategoryTitle
import com.velune.app.ui.settings.settingsSearchEntries
import com.velune.app.feature.sharedmedia.BulkLinkCaptureSummary
import com.velune.app.feature.sharedmedia.SharedMediaKind
import com.velune.app.feature.sharedmedia.SharedMediaPreview
import com.velune.app.ui.components.VeluneArtistAvatarSize
import com.velune.app.ui.components.VeluneArtistItemWidth
import com.velune.app.ui.components.VeluneArtistNameSpacing
import com.velune.app.ui.components.VeluneArtistShelfItem
import com.velune.app.ui.components.VeluneArtistShelfSpacing
import com.velune.app.ui.components.VeluneTrackActionSheet
import com.velune.app.ui.components.VeluneConnectedDefaults
import com.velune.app.ui.components.VeluneConnectedPosition
import com.velune.app.ui.components.VeluneConnectedStyle
import com.velune.app.ui.components.VelunePlayingIndicator
import com.velune.app.ui.components.VelunePressScale
import com.velune.app.ui.components.VeluneSkeletonBlock
import com.velune.app.ui.components.veluneConnectedSurface
import com.velune.app.domain.VeluneMixKind
import com.velune.app.ui.components.rememberNowPlayingAccent
import com.velune.app.ui.components.velunePressable
import com.velune.app.ui.components.veluneShimmer
import com.velune.app.ui.components.veluneArtistAccent
import com.velune.app.ui.theme.VeluneBlack
import com.velune.app.ui.theme.VeluneInk
import com.velune.app.ui.theme.VelunePanel
import com.velune.app.ui.theme.VeluneBlue
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VeluneOrange
import com.velune.app.ui.theme.VelunePink
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.theme.VeluneViolet
import com.velune.app.ui.theme.VelunePanelSoft
import com.velune.app.ui.theme.VeluneActivePalette
import com.velune.app.ui.theme.VeluneIsPureBlack
import com.velune.app.ui.theme.VeluneThemeController
import com.velune.app.ui.theme.VeluneHaptics
import com.velune.app.ui.theme.VeluneHapticAction
import com.velune.app.ui.theme.VeluneThemeStudioOverlay
import com.velune.app.ui.lyrics.studio.LyricsStudioOverlay
import com.velune.app.ui.theme.veluneFontFamilyFor
import com.velune.app.domain.VeluneLyricsStudioSettings
import com.velune.app.domain.LyricsActiveColorMode
import com.velune.app.domain.LyricsAlignment
import com.velune.app.domain.LyricsLineSpacing
import com.velune.app.domain.LyricsBackgroundMode
import com.velune.app.domain.LyricsFontWeightPreset
import com.velune.app.domain.LyricsGlowEffect
import com.velune.app.ui.theme.VeluneThemes
import com.velune.app.ui.theme.LocalVeluneHaptics
import com.velune.app.ui.theme.rememberVeluneHaptics
import com.velune.app.ui.theme.LocalVeluneVisualCapabilities
import com.velune.app.ui.theme.rememberVeluneVisualCapabilities
import com.velune.app.ui.i18n.VeluneSpotifySkinStrings
import com.velune.app.ui.i18n.VeluneStrings
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.velune.app.ui.theme.glassmorphism
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.i18n.appleArtistInfoCopy
import com.velune.app.ui.i18n.searchDiscographyCopy
import com.velune.app.ui.i18n.BulkLinkCaptureCopy
import com.velune.app.ui.i18n.bulkLinkCaptureCopy
import com.velune.app.ui.i18n.speedDialCopy
import com.velune.app.ui.i18n.formatLibraryDuration
import com.velune.app.ui.i18n.personalizedSearchCopy
import com.velune.app.ui.i18n.personalizedSearchPromptText
import com.velune.app.ui.i18n.queueSectionCopy
import com.velune.app.feature.radio.isLiveRadio
import com.velune.app.ui.i18n.advancedPrefetchCopy
import com.velune.app.ui.i18n.freshDiscoveryCopy
import com.velune.app.ui.i18n.advancedPrefetchMobileDataCopy
import com.velune.app.ui.i18n.automationCopy
import com.velune.app.ui.i18n.smartOfflineCopy
import com.velune.app.ui.i18n.smartListeningCopy
import com.velune.app.ui.i18n.formatLibraryBytes
import com.velune.app.ui.i18n.localizedAudioPresetLabel
import com.velune.app.ui.ambient.VeluneAmbientOverlay
import com.velune.app.ui.library.AddTracksToPlaylistDialog
import com.velune.app.ui.library.LibrarySelectionAction
import com.velune.app.ui.library.VeluneLibraryScreen
import com.velune.app.ui.library.VelunePlaylistDetailScreen
import com.velune.app.ui.library.PlaylistStudioScreen
import com.velune.app.ui.mixlab.MixLabScreen
import com.velune.app.ui.components.rememberLastNonNull
import com.velune.app.viewmodel.completedScanSongs
import com.velune.app.viewmodel.ExploreViewModel
import com.velune.app.viewmodel.HomeRenderSnapshot
import com.velune.app.viewmodel.buildHomeRenderSnapshot
import com.velune.app.viewmodel.HomeViewModel
import com.velune.app.viewmodel.VeluneScreenViewModelFactory
import com.velune.app.ui.discovery.discoverySection
import com.velune.app.ui.discovery.DiscoveryHomeHost
import com.velune.app.ui.discovery.LocalHomeDiscovery
import com.velune.app.ui.discovery.DiscoveryHomeHandle
import com.velune.app.viewmodel.VeluneUiState
import com.velune.app.viewmodel.VeluneViewModel
import com.velune.app.viewmodel.youtubePlayableTrack
import com.velune.app.ui.artwork.VideoFrameFit
import com.velune.app.ui.artwork.VideoFrameFitCache
import com.velune.app.ui.artwork.detectVideoFrameFit
import com.velune.app.viewmodel.LibraryViewModel
import com.velune.app.viewmodel.PlayerViewModel
import com.velune.app.viewmodel.SearchViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.velune.app.domain.ExcludedArtist
import com.velune.app.domain.VeluneAmbientMode
import com.velune.app.domain.VeluneAmbientSettings
import com.velune.app.domain.VeluneAutomationSettings
import com.velune.app.domain.VeluneInterfaceSettings
import com.velune.app.domain.VeluneImmersiveSettings
import com.velune.app.domain.MusicVideoPlaybackPreference
import com.velune.app.ui.player.PlayerDragEvent
import com.velune.app.ui.player.PlayerGestureZone
import com.velune.app.ui.player.PlayerMorphAnchors
import com.velune.app.ui.player.PlayerMorphLanding
import com.velune.app.ui.player.flowLandingShape
import com.velune.app.ui.player.PlayerExpansionExpanded
import com.velune.app.ui.player.PlayerPrewarmExpansion
import com.velune.app.ui.player.PlayerMorphSlot
import com.velune.app.ui.player.PlayerSwipeResult
import com.velune.app.ui.player.PlayerVerticalResult
import com.velune.app.ui.player.morphCornerRadius
import com.velune.app.ui.player.playerChromeAlpha
import com.velune.app.ui.player.playerExpansionFromDrag
import com.velune.app.ui.player.playerAxisDragGestures
import com.velune.app.ui.player.playerMorphActive
import com.velune.app.ui.player.playerPredictiveBackExpansion
import com.velune.app.ui.player.playerMorphAnchor
import com.velune.app.ui.player.playerMorphContainer
import com.velune.app.ui.player.playerMorphFraction
import com.velune.app.ui.player.playerSeekDeltaMs
import com.velune.app.ui.player.playerSurfaceAlpha
import com.velune.app.ui.player.playerSwipeContentAlpha
import com.velune.app.ui.player.playerTapSide
import com.velune.app.ui.player.rememberPlayerMorphAnchors
import com.velune.app.ui.player.PlayerSwipeMotion
import com.velune.app.ui.player.rememberPlayerSwipeMotion
import com.velune.app.ui.player.rememberTrackStepDirection
import com.velune.app.ui.player.resolveMiniPlayerDismiss
import com.velune.app.ui.player.resolvePlayerExpansionTarget
import com.velune.app.ui.player.playerContainerBounds
import com.velune.app.ui.player.playerContainerCornerPx
import com.velune.app.ui.player.PlayerContainerShape
import java.io.File
import java.time.format.TextStyle as DayTextStyle
import java.util.Locale
import kotlin.math.roundToInt
import com.velune.app.ui.theme.VeluneTypeRhythm
import com.velune.app.ui.theme.VeluneCardDesign
import com.velune.app.ui.theme.VeluneType

@Suppress("ComplexMethod", "CognitiveComplexMethod")
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeEditorialSpotlight(
    candidate: HomeSpotlightCandidate,
    artistArtworkUrl: String,
    soundtrackArtists: List<String>,
    companionArtworkUrls: List<String>,
    isCurrent: Boolean,
    nowPlayingTrack: Track? = null,
    isPlaying: Boolean,
    isResolving: Boolean,
    onPaletteChanged: (Color, Color) -> Unit,
    onOpen: () -> Unit,
    header: (@Composable () -> Unit)? = null,
    backdropBleed: Dp = 0.dp,
    compactDefaultStage: Boolean = false,
    greeting: Pair<String, String>? = null
) {
    val track = candidate.track
    val strings = LocalVeluneStrings.current
    val interaction = remember { MutableInteractionSource() }
    val context = LocalContext.current
    val resolvedArtistArtworkUrl = artistArtworkUrl
    val fallbackPalette = remember(track.accentStart, track.accentEnd) {
        ArtworkPalette(track.accentStart, track.accentEnd)
    }
    val paletteKey = remember(track.id, track.thumbnailUrl, track.largeThumbnailUrl) {
        ArtworkPaletteCache.key(
            trackId = track.id,
            thumbnailUrl = track.thumbnailUrl,
            largeThumbnailUrl = track.largeThumbnailUrl
        )
    }
    val memoryPalette = remember(paletteKey) {
        ArtworkPaletteCache.peek(paletteKey)
    }
    val artworkPaletteState = remember(paletteKey) {
        mutableStateOf(memoryPalette ?: fallbackPalette)
    }
    var cacheLookupComplete by remember(paletteKey) {
        mutableStateOf(memoryPalette != null)
    }
    var paletteExtractionStarted by remember(paletteKey) {
        mutableStateOf(memoryPalette != null)
    }
    var loadedArtworkBitmap by remember(paletteKey) {
        mutableStateOf<android.graphics.Bitmap?>(null)
    }
    LaunchedEffect(paletteKey) {
        if (memoryPalette == null) {
            val persistedPalette = ArtworkPaletteCache.load(context, paletteKey)
            if (persistedPalette != null) {
                artworkPaletteState.value = persistedPalette
                paletteExtractionStarted = true
                loadedArtworkBitmap = null
            }
            cacheLookupComplete = true
        }
    }
    LaunchedEffect(paletteKey, cacheLookupComplete, loadedArtworkBitmap) {
        val sourceBitmap = loadedArtworkBitmap ?: return@LaunchedEffect
        if (!cacheLookupComplete || paletteExtractionStarted) return@LaunchedEffect
        paletteExtractionStarted = true
        val extracted = withContext(Dispatchers.Default) {
            runCatching<ArtworkPalette> {
                val resizedBitmap = if (sourceBitmap.width == 96 && sourceBitmap.height == 96) {
                    sourceBitmap
                } else {
                    android.graphics.Bitmap.createScaledBitmap(sourceBitmap, 96, 96, true)
                }
                val paletteBitmap = if (resizedBitmap.config == android.graphics.Bitmap.Config.ARGB_8888) {
                    resizedBitmap
                } else {
                    resizedBitmap.copy(android.graphics.Bitmap.Config.ARGB_8888, false) ?: resizedBitmap
                }
                try {
                    ArtworkPaletteCache.extract(
                        bitmap = paletteBitmap,
                        fallbackStart = fallbackPalette.start,
                        fallbackEnd = fallbackPalette.end
                    )
                } finally {
                    if (paletteBitmap !== resizedBitmap) paletteBitmap.recycle()
                    if (resizedBitmap !== sourceBitmap) resizedBitmap.recycle()
                }
            }.getOrNull()
        }
        if (extracted != null) {
            artworkPaletteState.value = extracted
            ArtworkPaletteCache.store(context, paletteKey, extracted)
        }
        loadedArtworkBitmap = null
    }
    val accentStart by animateColorAsState(
        targetValue = Color(artworkPaletteState.value.start),
        animationSpec = if (LocalAnimationsEnabled.current) tween(durationMillis = 420, easing = FastOutSlowInEasing) else snap(),
        label = "homeSpotlightAccentStart"
    )
    val accentEnd by animateColorAsState(
        targetValue = Color(artworkPaletteState.value.end),
        animationSpec = if (LocalAnimationsEnabled.current) tween(durationMillis = 420, easing = FastOutSlowInEasing) else snap(),
        label = "homeSpotlightAccentEnd"
    )
    LaunchedEffect(accentStart, accentEnd) {
        onPaletteChanged(accentStart, accentEnd)
    }
    val portraitPalette by rememberArtworkPalette(
        paletteKey = remember(resolvedArtistArtworkUrl) {
            if (resolvedArtistArtworkUrl.isBlank()) {
                ""
            } else {
                ArtworkPaletteCache.key(
                    trackId = "home-hero-portrait",
                    thumbnailUrl = resolvedArtistArtworkUrl,
                    largeThumbnailUrl = resolvedArtistArtworkUrl
                )
            }
        },
        artworkUrl = resolvedArtistArtworkUrl,
        fallback = artworkPaletteState.value
    )
    val heroSeed by animateColorAsState(
        targetValue = homeSoundtrackHeroSeed(
            portrait = if (resolvedArtistArtworkUrl.isBlank()) accentStart else Color(portraitPalette.start),
            fallback = if (VeluneIsDefaultSkin) com.velune.app.ui.components.VeluneUtilitySeed else MaterialTheme.colorScheme.primary
        ),
        animationSpec = if (LocalAnimationsEnabled.current) tween(durationMillis = 420, easing = FastOutSlowInEasing) else snap(),
        label = "homeSpotlightHeroSeed"
    )
    val soundtrackTitle = strings.homeSoundtrackTitle
    val soundtrackLead = remember(strings, soundtrackArtists) { strings.homeSoundtrackLead(soundtrackArtists) }
    val visibleCompanionArtworkUrls = companionArtworkUrls.ifEmpty {
        resolvedArtistArtworkUrl.takeIf(String::isNotBlank)?.let { listOf(it) }.orEmpty()
    }
    val isLight = VeluneIsLight
    val canvasColor = homeCanvasColor(isLight)
    val heroInk = if (isLight) VeluneText else Color.White
    val heroInkSoft = if (isLight) VeluneText.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.90f)
    val staged = header != null
    val heroBodyHeight = veluneCompactLandscapeHeight(
        preferred = if (staged) HOME_HERO_STAGE_BODY_HEIGHT else VeluneHomeDesign.HeroHeight,
        viewportShare = HOME_HERO_LANDSCAPE_VIEWPORT_SHARE,
        minimum = HOME_HERO_LANDSCAPE_MIN_HEIGHT
    )

    val heroBlur = LocalVeluneVisualCapabilities.current.heavyBlur &&
        android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    val heroTones = remember(heroSeed, isLight) { homeSoundtrackHeroTones(heroSeed, isLight) }
    val chipFill = heroTones.chip
    val defaultHeroTone = com.velune.app.ui.components.veluneUtilityColors(com.velune.app.ui.components.VeluneUtilitySeed)
    val playFill = heroTones.action
    val playInk = if (VeluneIsDefaultSkin) defaultHeroTone.onAccent else heroTones.onAction

    if (VeluneIsDefaultSkin) {
        DefaultSoundtrackCard(
            header = header,
            compactStage = compactDefaultStage,
            backdropBleed = backdropBleed,
            artworkUrl = resolvedArtistArtworkUrl,
            overline = if (nowPlayingTrack != null) strings.nowPlaying else greeting?.first ?: strings.homeSoundtrackRadio,
            overlineHighlight = greeting?.second.takeIf { nowPlayingTrack == null },
            title = strings.homeSoundtrackTodayTitle,
            lead = nowPlayingTrack?.let { "${it.title} · ${it.artist}" } ?: soundtrackLead,
            leadEmphasis = nowPlayingTrack?.let { listOf(it.title) } ?: soundtrackArtists,
            companionArtworkUrls = visibleCompanionArtworkUrls,
            playing = isCurrent && isPlaying,
            resolving = isResolving,
            playLabel = if (isCurrent && isPlaying) strings.pause else strings.playNow,
            onOpen = onOpen
        )
        return
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .homeHeroBleed(backdropBleed)
                .homeHeroBottomDissolve()
                .drawBehind {
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(accentStart.copy(alpha = if (isLight) 0.10f else 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.86f, size.height * 0.42f),
                            radius = size.width
                        )
                    )
                }
        ) {
            if (resolvedArtistArtworkUrl.isNotBlank()) {
                if (heroBlur) {
                    StableRemoteArtwork(
                        url = resolvedArtistArtworkUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = if (isLight) 0.56f else 0.58f }
                            .blur(64.dp, BlurredEdgeTreatment.Rectangle),
                        contentScale = ContentScale.Crop
                    )
                }
                StableRemoteArtwork(
                    url = resolvedArtistArtworkUrl,
                    contentDescription = soundtrackTitle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .fillMaxHeight()
                        .fillMaxWidth(if (VeluneIsDefaultSkin) DefaultHeroPortraitShare else HOME_HERO_PORTRAIT_SHARE)
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0f to Color.Transparent,
                                    0.30f to Color.Black.copy(alpha = 0.62f),
                                    0.56f to Color.Black
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        },
                    contentScale = ContentScale.Crop,
                    alignment = BiasAlignment(0f, -0.3f),
                    highRes = true
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .homeHeroBlend(
                        canvas = canvasColor,
                        accent = { accentStart },
                        isLight = isLight,
                        fadeTop = !staged
                    )
            )
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            if (header != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .homeHeroHeaderScrim(canvasColor, isLight, backdropBleed)
                ) {
                    header()
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroBodyHeight)
                    .clickable(
                        interactionSource = interaction,
                        indication = VeluneFocusIndication,
                        onClick = onOpen
                    )
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(if (VeluneIsDefaultSkin) 0.7f else 0.66f)
                        .padding(start = 20.dp, end = 8.dp, bottom = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (VeluneIsDefaultSkin) {
                        DefaultSoundtrackHeroTitle(overline = strings.homeSoundtrackRadio, title = soundtrackTitle, accent = defaultHeroTone.accent, onAccent = defaultHeroTone.onAccent, ink = heroInk)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(chipFill)
                                    .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(homeHeroChipBadgeShape())
                                        .background(heroTones.badge)
                                )
                                Text(
                                    text = strings.homeSoundtrackRadio,
                                    color = heroTones.onChip,
                                    style = VeluneType.overline,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = soundtrackTitle,
                            color = heroInk,
                            style = VeluneType.heroTitle,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (visibleCompanionArtworkUrls.isNotEmpty()) {
                            HomeSoundtrackCompanionStack(
                                artworkUrls = visibleCompanionArtworkUrls,
                                ring = canvasColor,
                                accent = heroTones.badge
                            )
                        }
                        Text(
                            text = soundtrackLead,
                            color = heroInkSoft,
                            fontSize = 15.sp,
                            lineHeight = 20.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (VeluneIsDefaultSkin) {
                        MonoWaveLine(
                            isCurrent && isPlaying,
                            Modifier.padding(top = 4.dp).width(120.dp).height(14.dp),
                            color = defaultHeroTone.accent,
                            cycles = 5f,
                            strokeWidth = 1.5.dp
                        )
                    }
                }

                Surface(
                    color = if (VeluneIsDefaultSkin) defaultHeroTone.accent else playFill,
                    shape = if (VeluneIsDefaultSkin) {
                        com.velune.app.ui.components.rememberVeluneHeroPlayShape(
                            playing = isCurrent && isPlaying,
                            animated = LocalAnimationsEnabled.current,
                            spinWhilePlaying = !isResolving
                        )
                    } else {
                        rememberVelunePlayMorphShape(
                            playing = isCurrent && isPlaying,
                            animated = LocalAnimationsEnabled.current,
                            spinWhilePlaying = !isResolving
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 30.dp)
                        .size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            isResolving -> DiscoveryLoadingIndicator(
                                modifier = Modifier.size(24.dp),
                                color = playInk
                            )
                            isCurrent && isPlaying -> Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = strings.pause,
                                tint = playInk,
                                modifier = Modifier.size(24.dp)
                            )
                            else -> Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = strings.playNow,
                                tint = playInk,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                if (isCurrent && isPlaying) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.48f),
                        shape = CircleShape,
                        border = BorderStroke(Dp.Hairline, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ActiveTrackEqualizer(
                                color = accentStart,
                                isPlaying = true,
                                width = 13.dp,
                                height = 9.dp
                            )
                            Text(
                                text = strings.playing,
                                color = Color.White.copy(alpha = 0.90f),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeDiscoveryHero(
    update: HomeHeroUpdate,
    isFavorite: Boolean,
    isDownloading: Boolean,
    isDownloaded: Boolean,
    onPlay: () -> Unit,
    onSave: () -> Unit
) {
    val strings = LocalVeluneStrings.current
    val track = update.track
    val accentStart = Color(track.accentStart)
    val accentEnd = Color(track.accentEnd)
    val copy = remember(track.id, track.title, track.artist, track.album, update.sourceTitle, update.verifiedRelease, strings.code) {
        buildHomeUpdateCopy(update, strings)
    }
    val availabilityLabel = when {
        isDownloaded -> strings.downloaded
        isDownloading -> strings.localizeDownloadState("DOWNLOADING")
        else -> null
    }
    Surface(
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            accentStart.copy(alpha = 0.30f),
                            Color(0xFF07111F),
                            accentEnd.copy(alpha = 0.26f)
                        )
                    )
                )
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = copy.icon,
                                    contentDescription = null,
                                    tint = VeluneCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = copy.badge,
                                    color = VeluneText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = copy.headline,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = VeluneTypeRhythm.lineHeight(17.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(brush = Brush.horizontalGradient(listOf(VeluneCyan, VeluneViolet)))
                        )
                        Text(
                            text = copy.detail,
                            color = VeluneText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = VeluneTypeRhythm.lineHeight(15.sp)
                        )
                        Text(
                            text = copy.caption,
                            color = VeluneMuted,
                            fontSize = 11.sp,
                            lineHeight = VeluneTypeRhythm.lineHeight(11.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = copy.sourceLabel,
                            color = VeluneCyan.copy(alpha = 0.88f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (availabilityLabel != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = VeluneMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = availabilityLabel,
                                    color = VeluneMuted,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Box(contentAlignment = Alignment.BottomEnd) {
                        CoverImage(
                            track = track,
                            modifier = Modifier
                                .size(86.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            highRes = true
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.42f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier
                                .padding(6.dp)
                                .size(30.dp)
                                .pressable(onClick = onPlay)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = VeluneText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .pressable(onClick = onPlay)
                    ) {
                        Box(
                            modifier = Modifier.background(Brush.horizontalGradient(listOf(VeluneCyan, VeluneViolet))),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = copy.primaryAction,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.045f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                        modifier = Modifier
                            .weight(0.68f)
                            .height(40.dp)
                            .pressable(onClick = onSave)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) VelunePink else VeluneText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isFavorite) LocalVeluneStrings.current.saved else LocalVeluneStrings.current.save,
                                    color = VeluneText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ListeningHistoryRecapCard(
    tracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    isResolving: Boolean,
    onPlay: (Track) -> Unit
) {
    val strings = LocalVeluneStrings.current
    val recentTracks = remember(tracks) {
        tracks
            .distinctBy { track ->
                track.id.ifBlank { "${track.title.lowercase()}|${track.artist.lowercase()}" }
            }
            .take(6)
    }
    val latest = recentTracks.first()
    val visibleArtwork = recentTracks.take(5)
    val uniqueArtists = remember(tracks) {
        tracks.map { it.artist.trim().lowercase() }.filter { it.isNotBlank() }.distinct().size
    }
    val uniqueTracks = remember(tracks) {
        tracks.distinctBy { it.id.ifBlank { "${it.title.lowercase()}|${it.artist.lowercase()}" } }.size
    }
    val primary = remember(latest.accentStart) { Color(latest.accentStart) }
    val secondary = remember(latest.accentEnd) { Color(latest.accentEnd) }
    val stackWidth = ((visibleArtwork.size - 1).coerceAtLeast(0) * 34 + 62).dp
    val latestIsCurrent = latest.id == currentTrackId
    val playingLatest = latestIsCurrent && isPlaying
    val resolvingLatest = latestIsCurrent && isResolving

    Surface(
        color = VelunePanel.copy(alpha = 0.84f),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        modifier = Modifier
            .fillMaxWidth()
            .pressable(pressedScale = 0.985f) { onPlay(latest) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            primary.copy(alpha = 0.18f),
                            VelunePanel.copy(alpha = 0.90f),
                            secondary.copy(alpha = 0.12f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 17.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = strings.trailTitle,
                            color = primary.playerMix(Color.White, 0.62f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.15.sp
                        )
                        Text(
                            text = "${tracks.size} ${strings.trailPlays} · $uniqueArtists ${strings.statArtists}",
                            color = Color.White.copy(alpha = 0.60f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.24f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                    ) {
                        Text(
                            text = "$uniqueTracks ${strings.trailUnique}",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(stackWidth)
                            .height(66.dp)
                    ) {
                        visibleArtwork.forEachIndexed { index, track ->
                            val selected = track.id == currentTrackId
                            AsyncImage(
                                model = track.thumbnailUrl.ifBlank { track.largeThumbnailUrl },
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .offset(x = (index * 34).dp)
                                    .zIndex(index.toFloat())
                                    .size(62.dp)
                                    .shadow(8.dp, RoundedCornerShape(17.dp))
                                    .clip(RoundedCornerShape(17.dp))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) {
                                            primary.playerMix(Color.White, 0.34f)
                                        } else {
                                            Color.White.copy(alpha = 0.16f)
                                        },
                                        shape = RoundedCornerShape(17.dp)
                                    )
                                    .pressable(pressedScale = 0.94f) { onPlay(track) }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.trailLastPlayed,
                            color = Color.White.copy(alpha = 0.48f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = latest.title,
                            color = Color.White,
                            fontSize = 17.sp,
                            lineHeight = VeluneTypeRhythm.lineHeight(17.sp),
                            fontWeight = FontWeight.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = latest.artist,
                            color = Color.White.copy(alpha = 0.58f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(43.dp)
                            .background(
                                brush = Brush.linearGradient(listOf(primary, secondary)),
                                shape = CircleShape
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            resolvingLatest -> CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.4.dp,
                                color = Color.White
                            )
                            playingLatest -> Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                            else -> Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ListeningHistoryMetric(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Headphones,
                        value = tracks.size.toString(),
                        label = strings.statPlays,
                        accent = primary
                    )
                    ListeningHistoryMetric(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Person,
                        value = uniqueArtists.toString(),
                        label = strings.statArtists,
                        accent = secondary
                    )
                    ListeningHistoryMetric(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.MusicNote,
                        value = uniqueTracks.toString(),
                        label = strings.statTracks,
                        accent = primary.playerMix(secondary, 0.5f)
                    )
                }
            }
        }
    }
}

private const val DefaultHeroPortraitShare = 0.86f
