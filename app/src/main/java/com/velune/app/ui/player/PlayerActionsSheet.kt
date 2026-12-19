package com.velune.app.ui.player

import com.velune.app.ui.components.VeluneMediaTitle
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.layout.RowScope
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import com.velune.app.ui.components.veluneGroupedGridShape
import androidx.compose.material3.toShape
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.velune.app.domain.Track
import com.velune.app.ui.InstantArtworkPlaceholder
import com.velune.app.ui.PlayerDarkSurface
import com.velune.app.ui.artwork.SeamlessArtworkImage
import com.velune.app.ui.components.PlayerIcon
import com.velune.app.ui.components.velunePointerOnly
import com.velune.app.ui.playerMix
import com.velune.app.ui.theme.VelunePlayerDesign
import com.velune.app.ui.theme.VeluneSegment
import com.velune.app.ui.theme.VeluneTypeRhythm
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Immutable
internal data class PlayerSheetAction(
    val key: String,
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
    val value: String? = null,
    val active: Boolean = false,
    val toggle: Boolean = false,
    val busy: Boolean = false,
    val enabled: Boolean = true,
    val keepsSheetOpen: Boolean = false
)

private const val SheetEnterMs = 280
private const val SheetExitMs = 200
private const val SheetColumns = 3
private const val SheetSurfaceTint = 0.93f
private val SheetShape = RoundedCornerShape(
    topStart = VelunePlayerDesign.DockTrayCorner,
    topEnd = VelunePlayerDesign.DockTrayCorner
)
private val SheetDismissDistance = 104.dp
private val SheetTileHeight = 88.dp
private val SheetArtwork = 56.dp
private val SheetTileGap = 3.dp
private val SheetIconContainer = 42.dp
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val SheetIconShapes = listOf(
    MaterialShapes.Cookie4Sided,
    MaterialShapes.Sunny,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Cookie6Sided,
    MaterialShapes.Pill,
    MaterialShapes.SoftBurst
)

@Composable
internal fun PlayerActionsSheet(
    track: Track,
    artworkUrl: String,
    surfaces: PlayerSurfaceTokens,
    animated: Boolean,
    actions: List<PlayerSheetAction>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    engagementContent: (@Composable () -> Unit)? = null,
    discoverContent: (@Composable () -> Unit)? = null,
    castContent: (@Composable () -> Unit)? = null
) {
    PlayerSheetFrame(
        surfaces = surfaces,
        animated = animated,
        onDismiss = onDismiss,
        modifier = modifier
    ) { dismiss ->
        PlayerSheetScrollBody(
            track = track,
            artworkUrl = artworkUrl,
            surfaces = surfaces,
            animated = animated,
            actions = actions,
            engagementContent = engagementContent,
            discoverContent = discoverContent,
            castContent = castContent,
            onAction = { action ->
                action.onClick()
                if (!action.keepsSheetOpen) dismiss()
            }
        )
    }
}

@Composable
internal fun PlayerSheetFrame(
    surfaces: PlayerSurfaceTokens,
    animated: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (dismiss: () -> Unit) -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var dragY by remember { mutableFloatStateOf(0f) }
    val settleAnim = remember { Animatable(0f) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    var isDragging by remember { mutableStateOf(false) }
    val dismissDistancePx = with(density) { SheetDismissDistance.toPx() }
    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(Unit) { visible = true }
    LaunchedEffect(closing) {
        if (closing) {
            if (animated) delay(SheetExitMs.toLong())
            currentOnDismiss()
        }
    }
    val dismiss: () -> Unit = {
        if (!closing) {
            visible = false
            closing = true
        }
    }
    BackHandler(enabled = !closing, onBack = dismiss)
    val settleBack: (Float) -> Unit = { currentOffset ->
        settleJob?.cancel()
        settleJob = scope.launch {
            settleAnim.snapTo(currentOffset)
            isDragging = false
            if (animated) {
                settleAnim.animateTo(0f, VelunePlayerDesign.smoothSpring())
            } else {
                settleAnim.snapTo(0f)
            }
            dragY = 0f
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(80f)
    ) {
        PlayerSheetScrim(visible = visible, animated = animated, onClick = dismiss)
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding(),
            enter = sheetBodyEnter(animated),
            exit = sheetBodyExit(animated)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .offset { IntOffset(0, (if (isDragging) dragY else settleAnim.value).roundToInt()) }
                    .clip(SheetShape)
                    .background(playerSheetColor(surfaces, PlayerAppleMusicStyle))
                    .border(VelunePlayerDesign.Hairline, playerSheetOutline(surfaces), SheetShape)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .navigationBarsPadding()
            ) {
                PlayerSheetDragHandle(
                    onDragStart = {
                        settleJob?.cancel()
                        settleJob = null
                        isDragging = true
                        dragY = settleAnim.value
                    },
                    onDragDelta = { delta ->
                        dragY = (dragY + delta).coerceAtLeast(0f)
                    },
                    onDragFinish = {
                        val currentOffset = dragY
                        if (shouldDismissSheetOnDragEnd(currentOffset, dismissDistancePx)) {
                            settleJob?.cancel()
                            settleJob = scope.launch {
                                settleAnim.snapTo(currentOffset)
                                isDragging = false
                                dismiss()
                            }
                        } else {
                            settleBack(currentOffset)
                        }
                    },
                    onDragCancel = { settleBack(dragY) },
                    surfaces = surfaces
                )
                content(dismiss)
            }
        }
    }
}

@Composable
private fun PlayerSheetScrim(
    visible: Boolean,
    animated: Boolean,
    onClick: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = sheetScrimEnter(animated),
        exit = sheetScrimExit(animated)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .velunePointerOnly()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
        )
    }
}

private fun sheetScrimEnter(animated: Boolean): EnterTransition =
    if (animated) fadeIn(VelunePlayerDesign.standardTween(SheetEnterMs)) else EnterTransition.None

private fun sheetScrimExit(animated: Boolean): ExitTransition =
    if (animated) fadeOut(VelunePlayerDesign.standardTween(SheetExitMs)) else ExitTransition.None

private fun sheetBodyEnter(animated: Boolean): EnterTransition =
    if (animated) {
        slideInVertically(VelunePlayerDesign.expandSpring()) { it } +
            fadeIn(VelunePlayerDesign.standardTween(SheetEnterMs))
    } else {
        EnterTransition.None
    }

private fun sheetBodyExit(animated: Boolean): ExitTransition =
    if (animated) {
        slideOutVertically(VelunePlayerDesign.emphasizedTween(SheetExitMs)) { it } +
            fadeOut(VelunePlayerDesign.standardTween(SheetExitMs))
    } else {
        ExitTransition.None
    }

internal fun playerSheetColor(
    surfaces: PlayerSurfaceTokens,
    appleMusic: Boolean = com.velune.app.ui.theme.VeluneIsAppleMusic
): Color =
    if (com.velune.app.ui.theme.VeluneIsAtelier) {
        com.velune.app.ui.theme.AtelierDesign.cabinet
    } else if (com.velune.app.ui.theme.VeluneIsQobuz) {
        com.velune.app.ui.theme.QobuzDesign.surfacePrimary
    } else if (appleMusic) {
        Color(0xFF2C2C2E)
    } else if (com.velune.app.ui.theme.VeluneIsPrism) {
        com.velune.app.ui.theme.VelunePanel
    } else if (surfaces.amoled) {
        Color.Black
    } else {
        surfaces.glow.playerMix(PlayerDarkSurface, SheetSurfaceTint)
    }

@Composable
@ReadOnlyComposable
private fun playerSheetOutline(surfaces: PlayerSurfaceTokens): Color =
    if (PlayerPrismStyle || surfaces.amoled) surfaces.outline else Color.White.copy(alpha = 0.08f)

internal fun shouldDismissSheetOnDragEnd(
    dragOffsetPx: Float,
    dismissThresholdPx: Float
): Boolean = dragOffsetPx > dismissThresholdPx

@Composable
private fun PlayerSheetDragHandle(
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragFinish: () -> Unit,
    onDragCancel: () -> Unit,
    surfaces: PlayerSurfaceTokens
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { onDragStart() },
                    onDragEnd = { onDragFinish() },
                    onDragCancel = { onDragCancel() }
                ) { change, delta ->
                    change.consume()
                    onDragDelta(delta)
                }
            }
            .padding(top = VelunePlayerDesign.SpaceMd, bottom = VelunePlayerDesign.SpaceSm),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(surfaces.contentFaint)
        )
    }
}

@Composable
private fun PlayerSheetScrollBody(
    track: Track,
    artworkUrl: String,
    surfaces: PlayerSurfaceTokens,
    animated: Boolean,
    actions: List<PlayerSheetAction>,
    engagementContent: (@Composable () -> Unit)?,
    discoverContent: (@Composable () -> Unit)?,
    castContent: (@Composable () -> Unit)?,
    onAction: (PlayerSheetAction) -> Unit
) {
    if (com.velune.app.ui.theme.VeluneIsAtelier || com.velune.app.ui.theme.VeluneIsQobuz) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (castContent != null) {
                Box(Modifier.padding(horizontal = VelunePlayerDesign.Gutter, vertical = VelunePlayerDesign.SpaceSm)) { castContent() }
            }
            if (com.velune.app.ui.theme.VeluneIsAtelier) {
                AtelierPlayerActions(track, artworkUrl, actions, engagementContent, discoverContent, onAction)
            } else {
                QobuzPlayerActions(track, artworkUrl, actions, discoverContent, onAction)
            }
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 640.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VelunePlayerDesign.Gutter)
            .padding(bottom = VelunePlayerDesign.SpaceXl),
        verticalArrangement = Arrangement.spacedBy(VelunePlayerDesign.SpaceLg)
    ) {
        PlayerSheetHeader(track = track, artworkUrl = artworkUrl, surfaces = surfaces)
        castContent?.invoke()
        engagementContent?.invoke()
        PlayerSheetGrid(
            actions = actions,
            surfaces = surfaces,
            animated = animated,
            onPerform = onAction
        )
        discoverContent?.invoke()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlayerSheetHeader(
    track: Track,
    artworkUrl: String,
    surfaces: PlayerSurfaceTokens
) {
    val artworkShape = if (com.velune.app.ui.theme.VeluneIsIvory) com.velune.app.ui.theme.IvoryDesign.coverShape else MaterialShapes.Cookie9Sided.toShape()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VelunePlayerDesign.SpaceMd)
    ) {
        SeamlessArtworkImage(
            url = artworkUrl,
            modifier = Modifier
                .size(SheetArtwork)
                .clip(artworkShape)
        ) {
            InstantArtworkPlaceholder(modifier = Modifier.fillMaxSize())
        }
        Column(modifier = Modifier.weight(1f)) {
            VeluneMediaTitle(
                text = track.title, explicit = track.explicit,
                color = surfaces.content,
                fontSize = 17.sp,
                lineHeight = VeluneTypeRhythm.lineHeight(17.sp),
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = track.artist,
                color = surfaces.contentMuted,
                fontSize = 14.sp,
                lineHeight = VeluneTypeRhythm.lineHeight(14.sp),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RowScope.PlayerSheetTile(
    action: PlayerSheetAction,
    shape: Shape,
    iconShape: Shape,
    surfaces: PlayerSurfaceTokens,
    outline: Color,
    animated: Boolean,
    onPerform: (PlayerSheetAction) -> Unit
) {
    val tint by animateColorAsState(
        targetValue = if (action.active) surfaces.activeContent else surfaces.content,
        animationSpec = VelunePlayerDesign.motion(animated, VelunePlayerDesign.standardTween(200)),
        label = "player-sheet-tint"
    )
    PlayerSegmentButton(
        position = VeluneSegment.Middle,
        weight = 1f,
        container = if (action.active) surfaces.active else surfaces.controlQuiet,
        innerCorner = VelunePlayerDesign.CornerMd,
        contentDescription = listOfNotNull(action.label, action.value).joinToString(", "),
        animated = animated,
        enabled = action.enabled,
        toggleState = if (action.toggle) ToggleableState(action.active) else null,
        outline = outline,
        shapeOverride = shape,
        modifier = Modifier.heightIn(min = SheetTileHeight),
        onClick = { if (!action.busy) onPerform(action) }
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = VelunePlayerDesign.SpaceSm,
                vertical = VelunePlayerDesign.SpaceMd
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PlayerSheetTileIcon(action = action, shape = iconShape, surfaces = surfaces)
            Spacer(modifier = Modifier.height(VelunePlayerDesign.SpaceSm))
            Text(
                text = action.label,
                color = tint,
                fontSize = 12.sp,
                lineHeight = VeluneTypeRhythm.lineHeight(12.sp),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            action.value?.let { value ->
                Text(
                    text = value,
                    color = if (action.active) tint else surfaces.contentFaint,
                    fontSize = 11.sp,
                    lineHeight = VeluneTypeRhythm.lineHeight(11.sp),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PlayerSheetTileIcon(action: PlayerSheetAction, shape: Shape, surfaces: PlayerSurfaceTokens) {
    val iconTint = if (action.active) surfaces.heroContent else surfaces.content
    Box(
        modifier = Modifier
            .size(SheetIconContainer)
            .clip(shape)
            .background(if (action.active) surfaces.hero else surfaces.tonal),
        contentAlignment = Alignment.Center
    ) {
        if (action.busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = iconTint
            )
        } else {
            PlayerIcon(action.icon, iconTint, Modifier.size(VelunePlayerDesign.DockGlyph))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlayerSheetGrid(
    actions: List<PlayerSheetAction>,
    surfaces: PlayerSurfaceTokens,
    animated: Boolean,
    onPerform: (PlayerSheetAction) -> Unit
) {
    if (PlayerAppleMusicStyle) {
        AppleMusicPlayerMenu(actions, onPerform)
        return
    }
    if (com.velune.app.ui.theme.VeluneIsIvory) {
        IvorySheetGrid(actions, animated, onPerform)
        return
    }
    val outline = if (surfaces.amoled) surfaces.outline else Color.Transparent
    val rows = remember(actions) { actions.chunked(SheetColumns) }
    Column(verticalArrangement = Arrangement.spacedBy(SheetTileGap)) {
        rows.forEachIndexed { rowIndex, rowActions ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(SheetTileGap)
            ) {
                rowActions.forEachIndexed { columnIndex, action ->
                    key(action.key) {
                        PlayerSheetTile(
                            action = action,
                            shape = veluneGroupedGridShape(rowIndex, columnIndex, rows.size, rowActions.size),
                            iconShape = SheetIconShapes[(rowIndex * SheetColumns + columnIndex) % SheetIconShapes.size].toShape(),
                            surfaces = surfaces,
                            outline = outline,
                            animated = animated,
                            onPerform = onPerform
                        )
                    }
                }
                repeat(SheetColumns - rowActions.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
