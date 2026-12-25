package com.ticwatch.w6launcher.ui

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.foundation.rememberActiveFocusRequester
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.ticwatch.w6launcher.R
import com.ticwatch.w6launcher.data.LaunchableApp
import com.ticwatch.w6launcher.theme.W6Palette
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.sqrt

enum class LauncherViewMode(val label: String) {
    BUBBLES("Planeta"),
    GRID("Cuadrícula"),
    LIST("Lista"),
}

private sealed class BubbleEntry(val key: String) {
    data object Gemini : BubbleEntry("bubble_gemini")
    data object Settings : BubbleEntry("bubble_settings")
    data class App(
        val app: LaunchableApp,
        val imageBitmap: ImageBitmap?,
        val materialStyle: MaterialBadgeStyle,
    ) : BubbleEntry("${app.packageName}/${app.activityName}")
}

private data class PlanetNode(
    val entry: BubbleEntry,
    val gridX: Float,
    val gridY: Float,
)

private const val VIEW_PREFS = "ticlauncher_w6_ui"
private const val KEY_VIEW_MODE = "launcher_view_mode"
private const val KEY_USE_MATERIAL_ICONS = "use_material_icons"

private fun loadSavedViewMode(context: Context): LauncherViewMode {
    val raw = context.getSharedPreferences(VIEW_PREFS, Context.MODE_PRIVATE)
        .getString(KEY_VIEW_MODE, LauncherViewMode.BUBBLES.name)
    return LauncherViewMode.entries.firstOrNull { it.name == raw } ?: LauncherViewMode.BUBBLES
}

private fun saveViewMode(context: Context, mode: LauncherViewMode) {
    context.getSharedPreferences(VIEW_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_VIEW_MODE, mode.name)
        .apply()
}

private fun loadUseMaterialIcons(context: Context): Boolean {
    return context.getSharedPreferences(VIEW_PREFS, Context.MODE_PRIVATE)
        .getBoolean(KEY_USE_MATERIAL_ICONS, true)
}

private fun saveUseMaterialIcons(context: Context, enabled: Boolean) {
    context.getSharedPreferences(VIEW_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_USE_MATERIAL_ICONS, enabled)
        .apply()
}

private fun itemOffsetFromCenter(listState: LazyListState, itemKey: Any): Float {
    val layoutInfo = listState.layoutInfo
    val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
    val info = layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey } ?: return 0f
    return (info.offset + info.size / 2f) - viewportCenter
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(
    apps: List<LaunchableApp>,
    isLoading: Boolean,
    hasApiKey: Boolean,
    onAppClick: (LaunchableApp) -> Unit,
    onGeminiClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var viewMode by remember { mutableStateOf(loadSavedViewMode(context)) }
    var useMaterialIcons by remember { mutableStateOf(loadUseMaterialIcons(context)) }
    var showViewPicker by remember { mutableStateOf(false) }

    val entries = remember(apps) {
        buildList {
            add(BubbleEntry.Gemini)
            apps.forEach { app ->
                add(
                    BubbleEntry.App(
                        app = app,
                        imageBitmap = app.icon?.asImageBitmap(),
                        materialStyle = resolveMaterialBadge(app.packageName, app.label),
                    )
                )
            }
            add(BubbleEntry.Settings)
        }
    }

    val openViewPicker = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        showViewPicker = true
    }

    val selectMode: (LauncherViewMode) -> Unit = { mode ->
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewMode = mode
        saveViewMode(context, mode)
        showViewPicker = false
    }

    val toggleMaterialIcons = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        useMaterialIcons = !useMaterialIcons
        saveUseMaterialIcons(context, useMaterialIcons)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(W6Palette.Background)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = openViewPicker,
            ),
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    indicatorColor = W6Palette.Primary,
                    trackColor = W6Palette.SurfaceContainerHigh,
                )
            }
        } else {
            when (viewMode) {
                LauncherViewMode.BUBBLES -> PlanetBubbleCanvas(
                    entries = entries,
                    useMaterialIcons = useMaterialIcons,
                    onAppClick = onAppClick,
                    onGeminiClick = onGeminiClick,
                    onSettingsClick = onSettingsClick,
                    onLongPress = openViewPicker,
                )
                LauncherViewMode.GRID -> StaggeredColumnGridView(
                    entries = entries,
                    useMaterialIcons = useMaterialIcons,
                    onAppClick = onAppClick,
                    onGeminiClick = onGeminiClick,
                    onSettingsClick = onSettingsClick,
                    onLongPress = openViewPicker,
                )
                LauncherViewMode.LIST -> FocusArcListView(
                    entries = entries,
                    useMaterialIcons = useMaterialIcons,
                    hasApiKey = hasApiKey,
                    onAppClick = onAppClick,
                    onGeminiClick = onGeminiClick,
                    onSettingsClick = onSettingsClick,
                    onLongPress = openViewPicker,
                )
            }
        }

        AnimatedVisibility(
            visible = showViewPicker,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            ViewModePickerOverlay(
                currentMode = viewMode,
                useMaterialIcons = useMaterialIcons,
                onSelect = selectMode,
                onToggleIcons = toggleMaterialIcons,
                onDismiss = { showViewPicker = false },
            )
        }
    }
}

/**
 * MODO 1 — PLANETA 4 + 12 (calibrado a Oneplus_figura 1.jpeg):
 * - EXACTAMENTE 16 iconos visibles y 100% opacos en reposo (4 grandes centrales + 12 alrededor).
 * - CERO superposición y CERO doble anillo fantasma: las capas siguientes entran/salen
 *   limpiamente por el borde del bisel al arrastrar en 2D (incluidas diagonales) o girar la corona.
 */
@OptIn(ExperimentalWearFoundationApi::class, ExperimentalFoundationApi::class)
@Composable
private fun PlanetBubbleCanvas(
    entries: List<BubbleEntry>,
    useMaterialIcons: Boolean,
    onAppClick: (LaunchableApp) -> Unit,
    onGeminiClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val focusRequester = rememberActiveFocusRequester()

    val nodes = remember(entries) {
        val side = ceil(sqrt(entries.size.toDouble())).toInt().coerceAtLeast(4)
        val evenSide = if (side % 2 == 0) side else side + 1
        val coords = mutableListOf<Pair<Float, Float>>()
        for (r in 0 until evenSide) {
            for (c in 0 until evenSide) {
                coords.add((c - (evenSide - 1) / 2f) to (r - (evenSide - 1) / 2f))
            }
        }
        coords.sortBy { (gx, gy) -> gx * gx + gy * gy }
        entries.mapIndexed { i, entry ->
            PlanetNode(entry = entry, gridX = coords[i].first, gridY = coords[i].second)
        }
    }

    val maxGridAbs = remember(nodes) {
        nodes.maxOfOrNull { maxOf(abs(it.gridX), abs(it.gridY)) } ?: 1.5f
    }

    val panX = remember { Animatable(0f) }
    val panY = remember { Animatable(0f) }
    val decay = remember { exponentialDecay<Float>(frictionMultiplier = 1.65f) }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(W6Palette.Background)
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                val target = panY.value - event.verticalScrollPixels * 0.9f
                scope.launch {
                    panY.snapTo(target.coerceIn(panY.lowerBound ?: -1000f, panY.upperBound ?: 1000f))
                }
                true
            },
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val radiusPx = (minOf(widthPx, heightPx) / 2f).coerceAtLeast(1f)

        // Malla base: cellStep = 0.54*R -> 4 centrales en d=0.382R, 8 bordes en d=0.854R, 4 esquinas en d=1.146R
        val cellStepPx = radiusPx * 0.54f
        // Diámetro base de los 4 grandes = 0.48*R (~24% del diámetro de la pantalla cada uno)
        val baseBubblePx = radiusPx * 0.48f
        val baseBubbleDp = with(density) { baseBubblePx.toDp() }
        val maxPan = (maxGridAbs - 0.5f).coerceAtLeast(0.5f) * cellStepPx

        LaunchedEffect(maxPan) {
            panX.updateBounds(-maxPan, maxPan)
            panY.updateBounds(-maxPan, maxPan)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(maxPan) {
                    val tracker = VelocityTracker()
                    detectDragGestures(
                        onDragStart = {
                            tracker.resetTracking()
                            scope.launch {
                                panX.stop()
                                panY.stop()
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            tracker.addPosition(change.uptimeMillis, change.position)
                            scope.launch {
                                panX.snapTo((panX.value + dragAmount.x).coerceIn(-maxPan, maxPan))
                                panY.snapTo((panY.value + dragAmount.y).coerceIn(-maxPan, maxPan))
                            }
                        },
                        onDragEnd = {
                            val v = tracker.calculateVelocity()
                            scope.launch { panX.animateDecay(v.x * 0.85f, decay) }
                            scope.launch { panY.animateDecay(v.y * 0.85f, decay) }
                        },
                    )
                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                    onLongClick = onLongPress,
                ),
            contentAlignment = Alignment.Center,
        ) {
            nodes.forEach { node ->
                val interactionSource = remember(node.entry.key) { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val pressScale by animateFloatAsState(
                    targetValue = if (pressed) 0.86f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "planet_press",
                )

                Box(
                    modifier = Modifier
                        .size(baseBubbleDp)
                        .graphicsLayer {
                            val rawX = node.gridX * cellStepPx + panX.value
                            val rawY = node.gridY * cellStepPx + panY.value
                            val rawDist = hypot(rawX, rawY)
                            val d = rawDist / radiusPx

                            // Ocultar completamente cualquier icono más allá del anillo de 16 (d > 1.24)
                            // -> CERO doble anillo fantasma, CERO superposición
                            if (d >= 1.26f) {
                                alpha = 0f
                                scaleX = 0f
                                scaleY = 0f
                                translationX = rawX
                                translationY = rawY
                            } else {
                                // Curva radial exacta:
                                // d=0.38 (4 centrales) -> p=0.37*R, scale=1.00 (diámetro 0.48R)
                                // d=0.85 (8 bordes)    -> p=0.80*R, scale=0.65 (diámetro 0.31R)
                                // d=1.15 (4 esquinas)  -> p=0.84*R, scale=0.49 (diámetro 0.235R)
                                // d=1.26 (siguiente)   -> scale=0, alpha=0 (fuera del bisel)
                                val p = when {
                                    d <= 0.42f -> d * 0.97f
                                    d <= 0.88f -> lerp(0.407f, 0.80f, (d - 0.42f) / (0.88f - 0.42f))
                                    d <= 1.16f -> lerp(0.80f, 0.84f, (d - 0.88f) / (1.16f - 0.88f))
                                    else -> lerp(0.84f, 1.02f, (d - 1.16f) / 0.10f)
                                }
                                val bubbleScale = when {
                                    d <= 0.42f -> 1.00f
                                    d <= 0.88f -> lerp(1.00f, 0.65f, (d - 0.42f) / (0.88f - 0.42f))
                                    d <= 1.16f -> lerp(0.65f, 0.49f, (d - 0.88f) / (1.16f - 0.88f))
                                    else -> lerp(0.49f, 0.0f, (d - 1.16f) / 0.10f)
                                }
                                // Todos los 16 visibles son 100% opacos y nítidos (exacto a OnePlus)
                                val fade = if (d <= 1.16f) 1f else lerp(1f, 0f, (d - 1.16f) / 0.10f)

                                val ratio = if (rawDist > 0.001f) (p * radiusPx) / rawDist else 1f
                                translationX = rawX * ratio
                                translationY = rawY * ratio
                                scaleX = bubbleScale * pressScale
                                scaleY = bubbleScale * pressScale
                                alpha = fade
                            }
                        }
                        .clip(CircleShape)
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                when (node.entry) {
                                    BubbleEntry.Gemini -> onGeminiClick()
                                    BubbleEntry.Settings -> onSettingsClick()
                                    is BubbleEntry.App -> onAppClick(node.entry.app)
                                }
                            },
                            onLongClick = onLongPress,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BubbleArtwork(entry = node.entry, useMaterialIcons = useMaterialIcons)
                }
            }
        }
    }
}

/**
 * MODO 2 — CUADRÍCULA DE 3 COLUMNAS ALTERNADAS (calibrado a Oneplus_figura 2.jpeg):
 * - 3 columnas verticales de iconos GRANDES que llenan toda la pantalla.
 * - La COLUMNA CENTRAL está desplazada verticalmente +½ altura de icono respecto a
 *   las columnas izquierda y derecha (exacto a Oneplus_figura 2.jpeg).
 * - Scroll suave con inercia + corona giratoria a 60 FPS (graphicsLayer ONLY).
 */
@OptIn(ExperimentalWearFoundationApi::class, ExperimentalFoundationApi::class)
@Composable
private fun StaggeredColumnGridView(
    entries: List<BubbleEntry>,
    useMaterialIcons: Boolean,
    onAppClick: (LaunchableApp) -> Unit,
    onGeminiClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val focusRequester = rememberActiveFocusRequester()

    val scrollY = remember { Animatable(0f) }
    val decay = remember { exponentialDecay<Float>(frictionMultiplier = 1.6f) }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(W6Palette.Background)
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                val target = scrollY.value - event.verticalScrollPixels * 1.05f
                scope.launch {
                    scrollY.snapTo(target.coerceIn(scrollY.lowerBound ?: -5000f, 0f))
                }
                true
            },
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val radiusPx = (minOf(widthPx, heightPx) / 2f).coerceAtLeast(1f)

        // Iconos GRANDES (~27.5% del diámetro de la pantalla cada uno)
        val iconPx = radiusPx * 0.55f
        val iconDp = with(density) { iconPx.toDp() }
        val colSpacingPx = radiusPx * 0.62f
        val rowPitchPx = radiusPx * 0.63f
        val numRows = (entries.size + 2) / 3
        val contentHeight = numRows * rowPitchPx
        val maxScroll = (contentHeight - radiusPx * 1.1f).coerceAtLeast(0f)

        LaunchedEffect(maxScroll) {
            scrollY.updateBounds(-maxScroll, 0f)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(maxScroll) {
                    val tracker = VelocityTracker()
                    detectDragGestures(
                        onDragStart = {
                            tracker.resetTracking()
                            scope.launch { scrollY.stop() }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            tracker.addPosition(change.uptimeMillis, change.position)
                            scope.launch {
                                scrollY.snapTo((scrollY.value + dragAmount.y).coerceIn(-maxScroll, 0f))
                            }
                        },
                        onDragEnd = {
                            val vy = tracker.calculateVelocity().y
                            scope.launch { scrollY.animateDecay(vy * 0.9f, decay) }
                        },
                    )
                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                    onLongClick = onLongPress,
                ),
            contentAlignment = Alignment.Center,
        ) {
            entries.forEachIndexed { index, entry ->
                val col = index % 3 // 0 = izq, 1 = centro, 2 = der
                val row = index / 3
                // Columna central desfasada +50% arriba (igual que Oneplus_figura 2.jpeg: Centro arriba, Izq/Der medio paso abajo)
                val baseX = (col - 1) * colSpacingPx
                val baseY = (row * rowPitchPx) + (if (col == 1) -rowPitchPx * 0.48f else 0f) - radiusPx * 0.28f

                Box(
                    modifier = Modifier
                        .size(iconDp)
                        .graphicsLayer {
                            val y = baseY + scrollY.value
                            val dist = hypot(baseX, y)
                            val visible = abs(y) < radiusPx + iconPx * 0.9f
                            if (!visible) {
                                alpha = 0f
                                translationY = y
                                translationX = baseX
                            } else {
                                // Nítidos y opacos, con sutil curva en el borde superior/inferior
                                val dNorm = (dist / radiusPx).coerceIn(0f, 1.4f)
                                val s = if (dNorm > 0.92f) lerp(1f, 0.88f, (dNorm - 0.92f) / 0.45f) else 1f
                                translationX = baseX
                                translationY = y
                                scaleX = s
                                scaleY = s
                                alpha = 1f
                            }
                        }
                        .clip(CircleShape)
                        .combinedClickable(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                when (entry) {
                                    BubbleEntry.Gemini -> onGeminiClick()
                                    BubbleEntry.Settings -> onSettingsClick()
                                    is BubbleEntry.App -> onAppClick(entry.app)
                                }
                            },
                            onLongClick = onLongPress,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BubbleArtwork(entry = entry, useMaterialIcons = useMaterialIcons)
                }
            }
        }
    }
}

/**
 * MODO 3 — LISTA CURVA CENTRADA CON FOCO GRANDE (calibrado a Oneplus_figura 3.jpeg):
 * - TODAS las píldoras están centradas horizontalmente (escala simétrica, CERO recorte derecho).
 * - La app central es grande, nítida y brillante; las vecinas siguen siendo claramente legibles.
 */
@OptIn(ExperimentalWearFoundationApi::class, ExperimentalFoundationApi::class)
@Composable
private fun FocusArcListView(
    entries: List<BubbleEntry>,
    useMaterialIcons: Boolean,
    hasApiKey: Boolean,
    onAppClick: (LaunchableApp) -> Unit,
    onGeminiClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val focusRequester = rememberActiveFocusRequester()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(W6Palette.Background),
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val radiusPx = (minOf(widthPx, heightPx) / 2f).coerceAtLeast(1f)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .rotaryScrollable(
                    behavior = RotaryScrollableDefaults.behavior(scrollableState = listState),
                    focusRequester = focusRequester,
                ),
            state = listState,
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 90.dp,
                bottom = 90.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            itemsIndexed(
                items = entries,
                key = { _, entry -> entry.key },
            ) { _, entry ->
                val isFocused by remember(listState, entry.key, radiusPx) {
                    derivedStateOf {
                        abs(itemOffsetFromCenter(listState, entry.key)) / radiusPx < 0.22f
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val dy = itemOffsetFromCenter(listState, entry.key)
                            val d = (abs(dy) / radiusPx).coerceIn(0f, 1.0f)
                            // Curvatura circular más pronunciada en vista Lista
                            val circleCurve = sqrt((1f - d * d).coerceAtLeast(0f))
                            val s = lerp(0.42f, 1.18f, circleCurve)
                            scaleX = s
                            scaleY = s
                            // Compresión vertical cuadrática más marcada hacia el bisel
                            translationY = -dy * 0.28f * (d * d)
                            alpha = lerp(0.30f, 1.0f, circleCurve)
                        },
                ) {
                    when (entry) {
                        BubbleEntry.Gemini -> Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(28.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            W6Palette.GeminiBlue,
                                            W6Palette.GeminiViolet,
                                            W6Palette.GeminiRose,
                                        )
                                    )
                                )
                                .combinedClickable(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onGeminiClick()
                                    },
                                    onLongClick = onLongPress,
                                )
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Gemini",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.gemini_label),
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = if (hasApiKey) stringResource(R.string.tap_and_speak) else stringResource(R.string.setup_api_key),
                                    color = Color.White.copy(alpha = 0.90f),
                                    fontSize = 9.sp,
                                )
                            }
                        }

                        BubbleEntry.Settings -> Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(28.dp))
                                .background(
                                    if (isFocused) Color(0xFF23272F) else Color(0xFF171A20)
                                )
                                .combinedClickable(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSettingsClick()
                                    },
                                    onLongClick = onLongPress,
                                )
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.size(36.dp).clip(CircleShape)) {
                                SettingsBubbleArt()
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.settings_label),
                                color = if (isFocused) Color.White else Color(0xFFD5D9E0),
                                fontSize = if (isFocused) 15.sp else 13.sp,
                                fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium,
                            )
                        }

                        is BubbleEntry.App -> Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(28.dp))
                                .background(
                                    if (isFocused) Color(0xFF23272F) else Color(0xFF171A20)
                                )
                                .combinedClickable(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onAppClick(entry.app)
                                    },
                                    onLongClick = onLongPress,
                                )
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                BubbleArtwork(entry = entry, useMaterialIcons = useMaterialIcons)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = entry.app.label,
                                color = if (isFocused) Color.White else Color(0xFFD5D9E0),
                                fontSize = if (isFocused) 15.sp else 13.sp,
                                fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            item(key = "bottom_actions") {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    ViewSwitchChip(onClick = onLongPress)
                }
            }
        }
    }
}

@Composable
private fun ViewModePickerOverlay(
    currentMode: LauncherViewMode,
    useMaterialIcons: Boolean,
    onSelect: (LauncherViewMode) -> Unit,
    onToggleIcons: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.90f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.choose_view),
                color = W6Palette.Primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            PickerOption(
                icon = Icons.Rounded.BubbleChart,
                label = stringResource(R.string.view_planet),
                selected = currentMode == LauncherViewMode.BUBBLES,
                onClick = { onSelect(LauncherViewMode.BUBBLES) },
            )
            PickerOption(
                icon = Icons.Rounded.GridView,
                label = stringResource(R.string.view_grid),
                selected = currentMode == LauncherViewMode.GRID,
                onClick = { onSelect(LauncherViewMode.GRID) },
            )
            PickerOption(
                icon = Icons.AutoMirrored.Rounded.ViewList,
                label = stringResource(R.string.view_list),
                selected = currentMode == LauncherViewMode.LIST,
                onClick = { onSelect(LauncherViewMode.LIST) },
            )
            PickerOption(
                icon = Icons.Rounded.Palette,
                label = if (useMaterialIcons) stringResource(R.string.icons_material) else stringResource(R.string.icons_original),
                selected = useMaterialIcons,
                onClick = onToggleIcons,
            )
        }
    }
}

@Composable
private fun PickerOption(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(
                if (selected) W6Palette.PrimaryContainer else W6Palette.SurfaceContainer
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) W6Palette.Primary else W6Palette.TextSecondary,
            modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = if (selected) W6Palette.Primary else W6Palette.TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
private fun ViewSwitchChip(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(W6Palette.SurfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.GridView,
            contentDescription = "Cambiar vista",
            tint = W6Palette.Primary,
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.view_chip),
            color = W6Palette.TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun BubbleArtwork(
    entry: BubbleEntry,
    useMaterialIcons: Boolean,
) {
    when (entry) {
        BubbleEntry.Gemini -> GeminiBubbleArt()
        BubbleEntry.Settings -> SettingsBubbleArt()
        is BubbleEntry.App -> {
            if (useMaterialIcons) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(entry.materialStyle.background),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = entry.materialStyle.icon,
                        contentDescription = entry.app.label,
                        tint = entry.materialStyle.tint,
                        modifier = Modifier.fillMaxSize(0.56f),
                    )
                }
            } else {
                AppOriginalArt(bitmap = entry.imageBitmap, label = entry.app.label)
            }
        }
    }
}

@Composable
private fun GeminiBubbleArt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        W6Palette.GeminiBlue,
                        W6Palette.GeminiViolet,
                        W6Palette.GeminiRose,
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = "Gemini",
            tint = Color.White,
            modifier = Modifier.fillMaxSize(0.56f),
        )
    }
}

@Composable
private fun SettingsBubbleArt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF37474F)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = "Ajustes",
            tint = Color(0xFFB0BEC5),
            modifier = Modifier.fillMaxSize(0.56f),
        )
    }
}

@Composable
private fun AppOriginalArt(
    bitmap: ImageBitmap?,
    label: String,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(W6Palette.SurfaceContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.GridView,
                contentDescription = label,
                tint = W6Palette.Primary,
                modifier = Modifier.fillMaxSize(0.5f),
            )
        }
    }
}
