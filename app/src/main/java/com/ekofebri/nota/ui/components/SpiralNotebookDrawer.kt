package com.ekofebri.nota.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ekofebri.nota.models.BusinessProfile
import com.ekofebri.nota.models.Customer
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.models.Product
import com.ekofebri.nota.ui.theme.ProBorder
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.ekofebri.nota.ui.theme.AccentCyanSoft
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.TextMuted
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Seluruh lembar menu di dalam Dark Spiral Notebook.
 * Setiap perpindahan lembar menggunakan efek 3D membalik halaman kertas bertumpu pada spiral kiri.
 */
enum class NotebookPage(val title: String) {
    MAIN_MENU("Daftar Menu"),
    CUSTOMERS("Database Pelanggan"),
    CUSTOMER_EDITOR("Edit Pelanggan"),
    PRODUCTS("Master Produk & Harga"),
    PRODUCT_EDITOR("Edit Produk"),
    SETTINGS_INDEX("Pengaturan Aplikasi"),
    BUSINESS_PROFILE("Profil Bisnis"),
    CATEGORY_RULES("Kategori Nota & Aturan"),
    DISPLAY_STYLE("Tampilan & Gaya"),
    FONT_SELECTOR("Gaya Font Aplikasi"),
    DATA_BACKUP("Data & Cadangan"),
    DEVICE_APP("Perangkat & Aplikasi"),
    ABOUT_APP("Tentang Aplikasi")
}

private val NotebookPaperTop = Color(0xFF0E162B)
private val NotebookPaperBottom = Color(0xFF090F1E)
private val NotebookPaperEdge1 = Color(0xFF15203A)
private val NotebookPaperEdge2 = Color(0xFF10192F)
private val NotebookRuledLine = Color(0xFF283A63)
private val NotebookMarginLine = Color(0xFF4C6FFF)

@OptIn(androidx.compose.animation.core.ExperimentalTransitionApi::class)
@Composable
fun SpiralNotebookDrawer(
    visible: Boolean,
    onDismiss: () -> Unit,
    viewModel: NotaViewModel,
    businessProfile: BusinessProfile,
    quickNotificationEnabled: Boolean,
    onQuickNotificationToggle: () -> Unit
) {
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible

    // Navigation page stack & 3D flip animation state
    var pageStack by remember { mutableStateOf(listOf(NotebookPage.MAIN_MENU)) }
    var flippingFrom by remember { mutableStateOf<NotebookPage?>(null) }
    var flippingTo by remember { mutableStateOf<NotebookPage?>(null) }
    var isForwardFlip by remember { mutableStateOf(true) }
    var editingCustomer by remember { mutableStateOf<Customer?>(null) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var editorSessionKey by remember { mutableStateOf(0) }
    val flipProgress = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    // Reset stack cleanly once drawer completely closes
    LaunchedEffect(visible, transitionState.isIdle) {
        if (!visible && transitionState.isIdle && !transitionState.currentState) {
            pageStack = listOf(NotebookPage.MAIN_MENU)
            flippingFrom = null
            flippingTo = null
            editingCustomer = null
            editingProduct = null
            flipProgress.snapTo(0f)
        }
    }

    if (!transitionState.currentState && !transitionState.targetState && transitionState.isIdle) {
        return
    }

    val currentPage = pageStack.last()

    fun flipToPage(target: NotebookPage) {
        if (target == currentPage && flippingTo == null) return
        val source = flippingTo ?: currentPage
        pageStack = pageStack + target
        flippingFrom = source
        flippingTo = target
        isForwardFlip = true
        coroutineScope.launch {
            flipProgress.snapTo(0f)
            flipProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 520,
                    easing = CubicBezierEasing(0.32f, 0.08f, 0.16f, 1.0f)
                )
            )
            flippingFrom = null
            flippingTo = null
        }
    }

    fun flipBack() {
        if (pageStack.size <= 1) {
            onDismiss()
            return
        }
        val source = flippingTo ?: pageStack.last()
        val newStack = pageStack.dropLast(1)
        val target = newStack.last()
        pageStack = newStack
        flippingFrom = source
        flippingTo = target
        isForwardFlip = false
        coroutineScope.launch {
            flipProgress.snapTo(0f)
            flipProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 480,
                    easing = CubicBezierEasing(0.24f, 0.08f, 0.18f, 1.0f)
                )
            )
            flippingFrom = null
            flippingTo = null
        }
    }

    BackHandler(enabled = visible) {
        if (pageStack.size > 1) {
            flipBack()
        } else {
            onDismiss()
        }
    }

    val transition = rememberTransition(transitionState, label = "SpiralNotebookDrawerTransition")
    val slideProgress by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(
                    durationMillis = 360,
                    easing = CubicBezierEasing(0.18f, 0.90f, 0.24f, 1.0f)
                )
            } else {
                tween(
                    durationMillis = 270,
                    easing = CubicBezierEasing(0.36f, 0.04f, 0.20f, 1.0f)
                )
            }
        },
        label = "NotebookSlideProgress"
    ) { isOpen ->
        if (isOpen) 1f else 0f
    }

    val density = LocalDensity.current
    val currentVersion = viewModel.currentAppVersion
    val updateInfo by viewModel.updateInfo.collectAsState()
    val notas by viewModel.notas.collectAsState()
    val products by viewModel.products.collectAsState()
    val customers by viewModel.customers.collectAsState()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxW = maxWidth
        val maxH = maxHeight
        val notebookWidth = (maxW * 0.90f).coerceIn(308.dp, 440.dp)
        val notebookHeight = (maxH - 72.dp).coerceIn(480.dp, 740.dp)
        val travelPx = with(density) { (notebookWidth + 32.dp).toPx() }

        // Scrim backdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f * slideProgress))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = visible,
                    onClick = onDismiss
                )
        )

        // Floating Dark Spiral Notebook container
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .systemBarsPadding()
                .imePadding()
                .padding(start = 8.dp, top = 10.dp, bottom = 10.dp, end = 10.dp)
                .offset { IntOffset((-travelPx * (1f - slideProgress)).roundToInt(), 0) }
                .graphicsLayer {
                    alpha = (slideProgress * 1.25f).coerceIn(0f, 1f)
                }
                .width(notebookWidth)
                .height(notebookHeight)
                .testTag("spiral_notebook_drawer")
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            val spineOverhang = 12.dp
            val pageRightShape = RoundedCornerShape(
                topStart = 8.dp,
                bottomStart = 8.dp,
                topEnd = 18.dp,
                bottomEnd = 18.dp
            )

            // 1. Back cover & stacked dark paper edges on the right for 3D notebook depth
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = spineOverhang + 4.dp, top = 7.dp, bottom = 3.dp, end = 0.dp),
                shape = pageRightShape,
                color = NotebookPaperEdge2,
                border = BorderStroke(1.dp, ProBorder.copy(alpha = 0.55f)),
                shadowElevation = 18.dp
            ) {}

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = spineOverhang + 2.dp, top = 4.dp, bottom = 5.dp, end = 4.dp),
                shape = pageRightShape,
                color = NotebookPaperEdge1,
                border = BorderStroke(1.dp, ProBorder.copy(alpha = 0.7f)),
                shadowElevation = 6.dp
            ) {}

            // 2. Active notebook pages area with true 3D page-turn animation around the left spiral
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = spineOverhang, end = 8.dp, top = 2.dp, bottom = 7.dp)
            ) {
                val activeFrom = flippingFrom
                val activeTo = flippingTo
                val progress = flipProgress.value

                @Composable
                fun RenderPageContent(page: NotebookPage) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            when (page) {
                                NotebookPage.MAIN_MENU -> NotebookMainMenuPage(
                                    businessProfile = businessProfile,
                                    currentVersion = currentVersion,
                                    notas = notas,
                                    products = products,
                                    customers = customers,
                                    quickNotificationEnabled = quickNotificationEnabled,
                                    onQuickNotificationToggle = onQuickNotificationToggle,
                                    onCustomersClicked = { flipToPage(NotebookPage.CUSTOMERS) },
                                    onProductsClicked = { flipToPage(NotebookPage.PRODUCTS) },
                                    onSettingsClicked = { flipToPage(NotebookPage.SETTINGS_INDEX) },
                                    onClose = onDismiss
                                )
                                NotebookPage.CUSTOMERS -> NotebookCustomersPage(
                                    viewModel = viewModel,
                                    onBack = { flipBack() },
                                    onClose = onDismiss,
                                    onOpenCustomerEditor = { customer ->
                                        editingCustomer = customer
                                        editorSessionKey++
                                        flipToPage(NotebookPage.CUSTOMER_EDITOR)
                                    }
                                )
                                NotebookPage.CUSTOMER_EDITOR -> NotebookCustomerEditorPage(
                                    viewModel = viewModel,
                                    customerToEdit = editingCustomer,
                                    sessionKey = editorSessionKey,
                                    onBack = { flipBack() },
                                    onClose = onDismiss
                                )
                                NotebookPage.PRODUCTS -> NotebookProductsPage(
                                    viewModel = viewModel,
                                    onBack = { flipBack() },
                                    onClose = onDismiss,
                                    onOpenProductEditor = { product ->
                                        editingProduct = product
                                        editorSessionKey++
                                        flipToPage(NotebookPage.PRODUCT_EDITOR)
                                    }
                                )
                                NotebookPage.PRODUCT_EDITOR -> NotebookProductEditorPage(
                                    viewModel = viewModel,
                                    productToEdit = editingProduct,
                                    sessionKey = editorSessionKey,
                                    onBack = { flipBack() },
                                    onClose = onDismiss
                                )
                                NotebookPage.SETTINGS_INDEX -> NotebookSettingsIndexPage(
                                    viewModel = viewModel,
                                    businessProfile = businessProfile,
                                    hasUpdate = updateInfo?.hasUpdate == true,
                                    onBack = { flipBack() },
                                    onClose = onDismiss,
                                    onOpenPage = { next -> flipToPage(next) }
                                )
                                NotebookPage.BUSINESS_PROFILE -> NotebookBusinessProfilePage(
                                    viewModel = viewModel,
                                    onBack = { flipBack() },
                                    onClose = onDismiss
                                )
                                NotebookPage.CATEGORY_RULES -> NotebookCategoryRulesPage(
                                    viewModel = viewModel,
                                    onBack = { flipBack() },
                                    onClose = onDismiss
                                )
                                NotebookPage.DISPLAY_STYLE -> NotebookDisplayStylePage(
                                    viewModel = viewModel,
                                    onBack = { flipBack() },
                                    onClose = onDismiss,
                                    onOpenFontPicker = { flipToPage(NotebookPage.FONT_SELECTOR) }
                                )
                                NotebookPage.FONT_SELECTOR -> NotebookFontSelectorPage(
                                    viewModel = viewModel,
                                    onBack = { flipBack() },
                                    onClose = onDismiss
                                )
                                NotebookPage.DATA_BACKUP -> NotebookBackupRestorePage(
                                    viewModel = viewModel,
                                    onBack = { flipBack() },
                                    onClose = onDismiss
                                )
                                NotebookPage.DEVICE_APP -> NotebookDeviceAppPage(
                                    viewModel = viewModel,
                                    onBack = { flipBack() },
                                    onClose = onDismiss,
                                    onOpenAbout = { flipToPage(NotebookPage.ABOUT_APP) }
                                )
                                NotebookPage.ABOUT_APP -> NotebookAboutPage(
                                    viewModel = viewModel,
                                    onBack = { flipBack() },
                                    onClose = onDismiss
                                )
                            }
                        }
                        NotebookPanelFooter(currentVersion = currentVersion)
                    }
                }

                if (activeFrom != null && activeTo != null) {
                    if (isForwardFlip) {
                        // Underneath layer: NEW page being revealed as top page turns left
                        val underShadowAlpha = (0.58f * (1f - progress)).coerceIn(0f, 0.58f)
                        DarkNotebookPageSheet(
                            shape = pageRightShape,
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    drawContent()
                                    if (underShadowAlpha > 0.01f) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = underShadowAlpha),
                                                    Color.Black.copy(alpha = underShadowAlpha * 0.45f),
                                                    Color.Transparent
                                                ),
                                                startX = 0f,
                                                endX = size.width * (1.15f - progress * 0.7f).coerceAtLeast(0.25f)
                                            )
                                        )
                                    }
                                }
                        ) {
                            RenderPageContent(activeTo)
                        }

                        // Top layer: OLD page flipping 3D around the left spiral spine (0° -> -108°)
                        val turnAngle = -108f * progress
                        val pageAlpha = if (progress < 0.72f) {
                            1f
                        } else {
                            (1f - (progress - 0.72f) / 0.28f).coerceIn(0f, 1f)
                        }
                        val foldSheenAlpha = (kotlin.math.sin(progress * Math.PI).toFloat() * 0.22f).coerceIn(0f, 0.22f)
                        val foldDarkAlpha = (progress * 0.42f).coerceIn(0f, 0.42f)

                        DarkNotebookPageSheet(
                            shape = pageRightShape,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                    cameraDistance = 14f * density.density
                                    rotationY = turnAngle
                                    alpha = pageAlpha
                                }
                                .drawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = foldDarkAlpha * 0.65f),
                                                Color(0xFF9AC5FF).copy(alpha = foldSheenAlpha),
                                                Color.Black.copy(alpha = foldDarkAlpha)
                                            )
                                        )
                                    )
                                }
                        ) {
                            RenderPageContent(activeFrom)
                        }
                    } else {
                        // Backward flip (Kembali): current page stays underneath while previous page turns back from left (-108° -> 0°)
                        val underShadowAlpha = (0.58f * progress).coerceIn(0f, 0.58f)
                        DarkNotebookPageSheet(
                            shape = pageRightShape,
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    drawContent()
                                    if (underShadowAlpha > 0.01f) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = underShadowAlpha),
                                                    Color.Black.copy(alpha = underShadowAlpha * 0.45f),
                                                    Color.Transparent
                                                ),
                                                startX = 0f,
                                                endX = size.width * (0.35f + progress * 0.85f).coerceAtMost(1.15f)
                                            )
                                        )
                                    }
                                }
                        ) {
                            RenderPageContent(activeFrom)
                        }

                        val turnAngle = -108f * (1f - progress)
                        val pageAlpha = if (progress > 0.25f) {
                            1f
                        } else {
                            (progress / 0.25f).coerceIn(0f, 1f)
                        }
                        val foldSheenAlpha = (kotlin.math.sin(progress * Math.PI).toFloat() * 0.22f).coerceIn(0f, 0.22f)
                        val foldDarkAlpha = ((1f - progress) * 0.40f).coerceIn(0f, 0.40f)

                        DarkNotebookPageSheet(
                            shape = pageRightShape,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                    cameraDistance = 14f * density.density
                                    rotationY = turnAngle
                                    alpha = pageAlpha
                                }
                                .drawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = foldDarkAlpha * 0.6f),
                                                Color(0xFF9AC5FF).copy(alpha = foldSheenAlpha),
                                                Color.Black.copy(alpha = foldDarkAlpha)
                                            )
                                        )
                                    )
                                }
                        ) {
                            RenderPageContent(activeTo)
                        }
                    }
                } else {
                    // Resting page
                    DarkNotebookPageSheet(
                        shape = pageRightShape,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        RenderPageContent(currentPage)
                    }
                }
            }

            // 3. Left metallic spiral wire binding drawn OVER the page spine so pages turn through the rings
            LeftSpiralSpineOverlay(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(38.dp)
                    .fillMaxHeight()
                    .padding(top = 6.dp, bottom = 10.dp)
            )
        }
    }
}

/**
 * Modal jendela melayang bergaya Dark Spiral Notebook untuk form edit/tambah
 * saat dibuka di luar panel drawer utama (misalnya dari pemilih produk/pelanggan di Buat Nota).
 */
@OptIn(androidx.compose.animation.core.ExperimentalTransitionApi::class)
@Composable
fun DarkSpiralNotebookModalOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    dismissOnClickOutside: Boolean = false,
    windowTestTag: String? = null,
    content: @Composable () -> Unit
) {
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible
    if (!transitionState.currentState && !transitionState.targetState && transitionState.isIdle) {
        return
    }

    val transition = rememberTransition(transitionState, label = "DarkNotebookModalTransition")
    val animProgress by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(durationMillis = 300, easing = CubicBezierEasing(0.18f, 0.90f, 0.24f, 1.0f))
            } else {
                tween(durationMillis = 200, easing = CubicBezierEasing(0.36f, 0.04f, 0.20f, 1.0f))
            }
        },
        label = "DarkNotebookModalProgress"
    ) { isOpen ->
        if (isOpen) 1f else 0f
    }

    val pageRightShape = RoundedCornerShape(
        topStart = 8.dp,
        bottomStart = 8.dp,
        topEnd = 18.dp,
        bottomEnd = 18.dp
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWindowHeight = (maxHeight - 40.dp).coerceIn(360.dp, 680.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f * animProgress))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = visible,
                    onClick = { if (dismissOnClickOutside) onDismiss() }
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .heightIn(max = maxWindowHeight)
                .graphicsLayer {
                    val scale = 0.92f + 0.08f * animProgress
                    scaleX = scale
                    scaleY = scale
                    alpha = animProgress.coerceIn(0f, 1f)
                }
                .let { if (windowTestTag != null) it.testTag(windowTestTag) else it }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            val spineOverhang = 12.dp

            Surface(
                modifier = Modifier
                    .matchParentSize()
                    .padding(start = spineOverhang + 4.dp, top = 7.dp, bottom = 3.dp, end = 0.dp),
                shape = pageRightShape,
                color = NotebookPaperEdge2,
                border = BorderStroke(1.dp, ProBorder.copy(alpha = 0.55f)),
                shadowElevation = 18.dp
            ) {}

            Surface(
                modifier = Modifier
                    .matchParentSize()
                    .padding(start = spineOverhang + 2.dp, top = 4.dp, bottom = 5.dp, end = 4.dp),
                shape = pageRightShape,
                color = NotebookPaperEdge1,
                border = BorderStroke(1.dp, ProBorder.copy(alpha = 0.7f)),
                shadowElevation = 6.dp
            ) {}

            DarkNotebookPageSheet(
                shape = pageRightShape,
                fillMaxSize = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = spineOverhang, end = 8.dp, top = 2.dp, bottom = 7.dp)
            ) {
                content()
            }

            Box(modifier = Modifier.matchParentSize()) {
                LeftSpiralSpineOverlay(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(38.dp)
                        .fillMaxHeight()
                        .padding(top = 8.dp, bottom = 12.dp)
                )
            }
        }
    }
}

/**
 * Lembar kertas gelap bergaya Dark Notebook dengan garis catatan tipis,
 * garis margin kiri dekat spiral, serta bayangan lipatan jilid.
 */
@Composable
internal fun DarkNotebookPageSheet(
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    fillMaxSize: Boolean = true,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, ProBorder.copy(alpha = 0.85f)),
        shadowElevation = 10.dp
    ) {
        Box(
            modifier = (if (fillMaxSize) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                .clip(shape)
                .drawBehind {
                    // Base dark notebook paper surface gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(NotebookPaperTop, NotebookPaperBottom)
                        )
                    )

                    // Left spine crease shadow for realistic binding depth
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.42f),
                                Color.Black.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            startX = 0f,
                            endX = 34.dp.toPx()
                        )
                    )

                    // Subtle ruled horizontal lines across the dark paper
                    val lineSpacingPx = 30.dp.toPx()
                    var y = 64.dp.toPx()
                    while (y < size.height - 16.dp.toPx()) {
                        drawLine(
                            color = NotebookRuledLine.copy(alpha = 0.24f),
                            start = Offset(26.dp.toPx(), y),
                            end = Offset(size.width - 14.dp.toPx(), y),
                            strokeWidth = 1.dp.toPx()
                        )
                        y += lineSpacingPx
                    }

                    // Subtle vertical notebook margin guide next to spiral holes
                    val marginX = 28.dp.toPx()
                    drawLine(
                        color = NotebookMarginLine.copy(alpha = 0.24f),
                        start = Offset(marginX, 14.dp.toPx()),
                        end = Offset(marginX, size.height - 14.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .padding(start = 26.dp)
        ) {
            content()
        }
    }
}

/**
 * Jilid spiral metalik di sisi kiri notebook lengkap dengan lubang kertas & kawat spiral ganda.
 */
@Composable
internal fun LeftSpiralSpineOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val ringSpacing = 36.dp.toPx()
        val topBottomMargin = 24.dp.toPx()
        val usableHeight = (size.height - topBottomMargin * 2).coerceAtLeast(ringSpacing)
        val ringCount = ((usableHeight / ringSpacing).toInt() + 1).coerceIn(6, 20)
        val actualSpacing = if (ringCount > 1) usableHeight / (ringCount - 1) else 0f

        val holeCenterX = 25.dp.toPx()
        val holeRadius = 4.6.dp.toPx()
        val wireStartX = 2.dp.toPx()
        val wireEndX = holeCenterX + 1.5.dp.toPx()

        for (i in 0 until ringCount) {
            val cy = topBottomMargin + i * actualSpacing

            // 1. Punched binder hole shadow + dark recess + subtle lower rim highlight
            drawCircle(
                color = Color(0xFF03050B),
                radius = holeRadius + 1.dp.toPx(),
                center = Offset(holeCenterX, cy + 0.6.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF050812),
                radius = holeRadius,
                center = Offset(holeCenterX, cy)
            )
            drawCircle(
                color = Color(0xFF3E5280).copy(alpha = 0.45f),
                radius = holeRadius,
                center = Offset(holeCenterX, cy),
                style = Stroke(width = 0.9.dp.toPx())
            )

            // 2. Cast shadow beneath metallic spiral coil on paper
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.48f),
                topLeft = Offset(wireStartX + 1.dp.toPx(), cy - 2.dp.toPx() + 3.dp.toPx()),
                size = Size(wireEndX - wireStartX, 6.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )

            // 3. Double-wire metallic spiral loop (upper & lower curved steel wire)
            val wireBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF475A82),
                    Color(0xFF9CB4E0),
                    Color(0xFFE5EEFF),
                    Color(0xFF8AA4D6),
                    Color(0xFF3E5075)
                ),
                startX = wireStartX,
                endX = wireEndX
            )

            // Upper coil arc
            val upperArc = Path().apply {
                moveTo(wireStartX, cy - 2.2.dp.toPx())
                quadraticBezierTo(
                    (wireStartX + wireEndX) * 0.52f,
                    cy - 7.8.dp.toPx(),
                    wireEndX,
                    cy - 1.4.dp.toPx()
                )
            }
            drawPath(
                path = upperArc,
                brush = wireBrush,
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Specular highlight along top of upper coil
            val highlightArc = Path().apply {
                moveTo(wireStartX + 2.dp.toPx(), cy - 3.dp.toPx())
                quadraticBezierTo(
                    (wireStartX + wireEndX) * 0.50f,
                    cy - 7.8.dp.toPx(),
                    wireEndX - 3.dp.toPx(),
                    cy - 2.4.dp.toPx()
                )
            }
            drawPath(
                path = highlightArc,
                color = Color.White.copy(alpha = 0.65f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
            )

            // Lower companion wire loop for twin-ring spiral realism
            val lowerArc = Path().apply {
                moveTo(wireStartX + 1.dp.toPx(), cy + 2.4.dp.toPx())
                quadraticBezierTo(
                    (wireStartX + wireEndX) * 0.52f,
                    cy - 2.0.dp.toPx(),
                    wireEndX - 0.5.dp.toPx(),
                    cy + 1.8.dp.toPx()
                )
            }
            drawPath(
                path = lowerArc,
                brush = wireBrush,
                style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
