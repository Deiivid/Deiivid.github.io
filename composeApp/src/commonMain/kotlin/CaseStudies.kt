import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource

internal val InkNight = Color(0xFF000306)
internal val InkPanel = Color(0xF003080D)
internal val InkRaised = Color(0xFF07101A)
internal val InkCyan = Color(0xFF62D5FF)
internal val InkAmber = Color(0xFFF2AD56)
internal val InkWhite = Color(0xFFF4F7FB)
internal val InkSlate = Color(0xFF95A5B8)
internal val InkGreen = Color(0xFF46E88B)
internal val InkLine = Color.White.copy(alpha = 0.09f)

// ---------- Acciones ----------

@Composable
internal fun PortfolioPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    scale: Float = 1f
) {
    val shape = RoundedCornerShape(12.dp * scale)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp * scale)
            .focusRing(shape, InkWhite)
            .clip(shape)
            .background(InkCyan)
            .clickable(onClick = onClick)
            .padding(horizontal = 26.dp * scale, vertical = 12.dp * scale),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = InkNight, fontWeight = FontWeight.Bold, fontSize = (17f * scale).sp)
    }
}

@Composable
internal fun PortfolioSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    accent: Color = InkAmber
) {
    val shape = RoundedCornerShape(12.dp * scale)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp * scale)
            .focusRing(shape)
            .clip(shape)
            .background(InkNight.copy(alpha = 0.7f))
            .border(1.dp, accent.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp * scale, vertical = 12.dp * scale),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = accent, fontWeight = FontWeight.Bold, fontSize = (17f * scale).sp)
    }
}

@Composable
internal fun PortfolioTextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    color: Color = InkCyan
) {
    val shape = RoundedCornerShape(8.dp * scale)
    Row(
        modifier = modifier
            .focusRing(shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp * scale, vertical = 8.dp * scale),
        horizontalArrangement = Arrangement.spacedBy(8.dp * scale),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = (15f * scale).sp)
        ArrowGlyph(color = color, modifier = Modifier.size(width = 16.dp * scale, height = 11.dp * scale))
    }
}

@Composable
private fun ArrowGlyph(color: Color, modifier: Modifier = Modifier, pointsLeft: Boolean = false) {
    Canvas(modifier = modifier) {
        val stroke = 1.6.dp.toPx()
        val midY = size.height / 2f
        val tip = if (pointsLeft) 1.dp.toPx() else size.width - 1.dp.toPx()
        val tail = if (pointsLeft) size.width else 0f
        val back = if (pointsLeft) tip + 5.dp.toPx() else tip - 5.dp.toPx()
        drawLine(color, Offset(tail, midY), Offset(tip, midY), stroke)
        drawLine(color, Offset(back, midY - 4.dp.toPx()), Offset(tip, midY), stroke)
        drawLine(color, Offset(back, midY + 4.dp.toPx()), Offset(tip, midY), stroke)
    }
}

// ---------- Proyecto destacado ----------

/** NeveraChef antes del listado: problema, decisión y acceso directo a la ficha y a la web. */
@OptIn(ExperimentalResourceApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun FeaturedCase(
    case: ProjectCase,
    scale: Float,
    stacked: Boolean,
    onOpen: () -> Unit,
    onLink: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp * scale)
    val panel = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(
            Brush.linearGradient(
                listOf(InkCyan.copy(alpha = 0.10f), InkPanel, InkAmber.copy(alpha = 0.06f)),
                start = Offset.Zero,
                end = Offset(1600f, 400f)
            )
        )
        .border(1.dp, InkCyan.copy(alpha = 0.34f), shape)

    val copy: @Composable (Modifier) -> Unit = { copyModifier ->
        Column(
            modifier = copyModifier,
            verticalArrangement = Arrangement.spacedBy(10.dp * scale)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp * scale),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = case.name,
                    color = InkWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (34f * scale).sp
                )
                StatusDot(scale)
            }
            Text(
                text = case.status,
                color = InkGreen.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium,
                fontSize = (14f * scale).sp
            )
            Text(
                text = case.summary,
                color = InkSlate,
                fontSize = (17f * scale).sp,
                lineHeight = (25f * scale).sp,
                modifier = Modifier.widthIn(max = 640.dp * scale)
            )
            Text(
                text = case.decision.choice,
                color = InkWhite.copy(alpha = 0.86f),
                fontSize = (15f * scale).sp,
                lineHeight = (22f * scale).sp,
                maxLines = if (stacked) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 640.dp * scale)
            )
            Spacer(Modifier.height(2.dp * scale))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp * scale),
                verticalArrangement = Arrangement.spacedBy(10.dp * scale)
            ) {
                PortfolioPrimaryButton("Ver el caso", onOpen, scale = scale)
                case.links.firstOrNull()?.let { link ->
                    PortfolioSecondaryButton(link.label, { onLink(link.url) }, scale = scale, accent = InkCyan)
                }
            }
        }
    }

    if (stacked) {
        Column(modifier = panel.padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            case.preview?.let { CasePreviewImage(it, Modifier.widthIn(max = 520.dp).fillMaxWidth().aspectRatio(499f / 254f)) }
            copy(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = panel.padding(18.dp * scale),
            horizontalArrangement = Arrangement.spacedBy(34.dp * scale),
            verticalAlignment = Alignment.CenterVertically
        ) {
            case.preview?.let {
                CasePreviewImage(it, Modifier.width(430.dp * scale).aspectRatio(499f / 254f))
            }
            copy(Modifier.weight(1f).padding(end = 18.dp * scale))
        }
    }
}

@Composable
private fun StatusDot(scale: Float) {
    Box(
        modifier = Modifier
            .size(9.dp * scale)
            .clip(CircleShape)
            .background(InkGreen)
    )
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun CasePreviewImage(preview: ProjectPreview, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Image(
        painter = painterResource(preview.image),
        contentDescription = preview.description,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(shape)
            .background(InkRaised)
            .border(1.dp, InkLine, shape)
    )
}

// ---------- Listado de proyectos ----------

@Composable
internal fun SectionHeading(title: String, intro: String, scale: Float, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp * scale)) {
        Text(
            text = title,
            color = InkWhite,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (32f * scale).coerceAtLeast(24f).sp,
            lineHeight = (38f * scale).coerceAtLeast(29f).sp
        )
        Text(
            text = intro,
            color = InkSlate,
            fontSize = (17f * scale).coerceAtLeast(15f).sp,
            lineHeight = (25f * scale).coerceAtLeast(22f).sp,
            modifier = Modifier.widthIn(max = 680.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProjectCasesSection(
    scale: Float,
    columns: Int,
    onOpen: (ProjectCase) -> Unit,
    onGitHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(22.dp * scale)) {
        SectionHeading(
            title = "Proyectos",
            intro = "Qué resolví, la decisión técnica que lo sostiene y cómo comprobar el resultado.",
            scale = scale
        )
        projectCases.chunked(columns).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(16.dp * scale)
            ) {
                row.forEach { case ->
                    CaseCard(
                        case = case,
                        scale = scale,
                        onClick = { onOpen(case) },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        PortfolioTextLink("Más código en GitHub", onGitHub, scale = scale.coerceAtLeast(0.9f))
    }
}

@Composable
private fun CaseCard(
    case: ProjectCase,
    scale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp * scale)
    val s = scale.coerceAtLeast(0.9f)
    Column(
        modifier = modifier
            .focusRing(shape)
            .clip(shape)
            .background(InkPanel)
            .border(1.dp, InkLine, shape)
            .clickable(onClick = onClick)
            .padding(22.dp * s),
        verticalArrangement = Arrangement.spacedBy(10.dp * s)
    ) {
        Text(case.name, color = InkWhite, fontWeight = FontWeight.ExtraBold, fontSize = (21f * s).sp)
        Text(case.kind, color = InkAmber, fontSize = (13f * s).sp, lineHeight = (18f * s).sp)
        Text(
            text = case.summary,
            color = InkSlate,
            fontSize = (15f * s).sp,
            lineHeight = (22f * s).sp
        )
        Spacer(Modifier.weight(1f))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp * s),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ver el caso", color = InkCyan, fontWeight = FontWeight.Bold, fontSize = (14f * s).sp)
            ArrowGlyph(InkCyan, Modifier.size(width = 15.dp * s, height = 10.dp * s))
        }
    }
}

// ---------- Cómo trabajo ----------

@Composable
internal fun HowIWorkSection(scale: Float, stacked: Boolean, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(22.dp * scale)) {
        SectionHeading(
            title = "Cómo trabajo",
            intro = "Un ejemplo real, este mismo portfolio: una decisión de diseño, cómo la implementé y la prueba que la valida.",
            scale = scale
        )
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                workflowSteps.forEach { WorkStepCard(it, scale, Modifier.fillMaxWidth()) }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(16.dp * scale)
            ) {
                workflowSteps.forEach { WorkStepCard(it, scale, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
        IterationCompare(scale = scale, stacked = stacked)
    }
}

@Composable
private fun WorkStepCard(step: WorkStep, scale: Float, modifier: Modifier = Modifier) {
    val s = scale.coerceAtLeast(0.9f)
    val shape = RoundedCornerShape(16.dp * s)
    Column(
        modifier = modifier
            .clip(shape)
            .background(InkPanel)
            .border(1.dp, InkLine, shape)
            .padding(20.dp * s),
        verticalArrangement = Arrangement.spacedBy(8.dp * s)
    ) {
        Text(step.title, color = InkWhite, fontWeight = FontWeight.ExtraBold, fontSize = (19f * s).sp)
        Text(step.body, color = InkSlate, fontSize = (15f * s).sp, lineHeight = (22f * s).sp)
        step.code?.let {
            Text(
                text = it,
                color = InkCyan,
                fontFamily = portfolioMono(),
                fontSize = (14f * s).sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(InkCyan.copy(alpha = 0.08f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

/** Comparador de dos iteraciones. Con teclado: Tab llega a las pestañas, flechas o Intro cambian. */
@Composable
private fun IterationCompare(scale: Float, stacked: Boolean) {
    val s = scale.coerceAtLeast(0.9f)
    var selected by remember { mutableIntStateOf(1) }
    val shape = RoundedCornerShape(18.dp * s)
    val current = workflowIterations[selected]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(InkRaised.copy(alpha = 0.9f))
            .border(1.dp, InkAmber.copy(alpha = 0.28f), shape)
            .padding(20.dp * s),
        verticalArrangement = Arrangement.spacedBy(16.dp * s)
    ) {
        Row(
            modifier = Modifier.onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionLeft -> { selected = 0; true }
                    Key.DirectionRight -> { selected = 1; true }
                    else -> false
                }
            },
            horizontalArrangement = Arrangement.spacedBy(8.dp * s)
        ) {
            workflowIterations.forEachIndexed { index, iteration ->
                IterationTab(
                    label = iteration.label,
                    selected = index == selected,
                    scale = s,
                    onClick = { selected = index }
                )
            }
        }

        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                IterationSketch(selected, Modifier.fillMaxWidth().height(150.dp))
                IterationText(current, s)
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp * s),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IterationSketch(selected, Modifier.width(360.dp * s).height(170.dp * s))
                IterationText(current, s, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun IterationTab(label: String, selected: Boolean, scale: Float, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp * scale)
    Box(
        modifier = Modifier
            .focusRing(shape, InkWhite)
            .clip(shape)
            .background(if (selected) InkAmber else Color.Transparent)
            .border(1.dp, InkAmber.copy(alpha = if (selected) 1f else 0.45f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp * scale, vertical = 10.dp * scale)
    ) {
        Text(
            text = label,
            color = if (selected) InkNight else InkAmber,
            fontWeight = FontWeight.Bold,
            fontSize = (14f * scale).sp
        )
    }
}

@Composable
private fun IterationText(iteration: Iteration, scale: Float, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp * scale)) {
        Text(iteration.title, color = InkWhite, fontWeight = FontWeight.ExtraBold, fontSize = (20f * scale).sp)
        iteration.points.forEach { point ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp * scale)) {
                Box(
                    Modifier
                        .padding(top = 8.dp * scale)
                        .size(5.dp * scale)
                        .clip(CircleShape)
                        .background(InkAmber)
                )
                Text(point, color = InkSlate, fontSize = (15f * scale).sp, lineHeight = (22f * scale).sp)
            }
        }
    }
}

/** Boceto de las dos iteraciones: imágenes opacas frente a fichas de texto. */
@Composable
private fun IterationSketch(selected: Int, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(InkNight)
            .border(1.dp, InkLine, RoundedCornerShape(12.dp))
    ) {
        val pad = 14.dp.toPx()
        val gap = 10.dp.toPx()
        val radius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
        // Portada: titular y acciones.
        drawRoundRect(InkWhite.copy(alpha = 0.75f), Offset(pad, pad), androidx.compose.ui.geometry.Size(size.width * 0.42f, 7.dp.toPx()), radius)
        drawRoundRect(InkWhite.copy(alpha = 0.4f), Offset(pad, pad + 12.dp.toPx()), androidx.compose.ui.geometry.Size(size.width * 0.3f, 5.dp.toPx()), radius)
        val actionsY = pad + 24.dp.toPx()
        val actionSize = androidx.compose.ui.geometry.Size(size.width * 0.16f, 12.dp.toPx())
        if (selected == 0) {
            drawRoundRect(InkAmber.copy(alpha = 0.7f), Offset(pad, actionsY), actionSize, radius)
        } else {
            drawRoundRect(InkCyan, Offset(pad, actionsY), actionSize, radius)
            drawRoundRect(InkAmber.copy(alpha = 0.7f), Offset(pad + actionSize.width + 6.dp.toPx(), actionsY), actionSize, radius)
        }

        val cardsTop = actionsY + actionSize.height + gap + 4.dp.toPx()
        val cardHeight = size.height - cardsTop - pad
        val count = if (selected == 0) 3 else 4
        val cardWidth = (size.width - pad * 2 - gap * (count - 1)) / count
        repeat(count) { index ->
            val left = pad + index * (cardWidth + gap)
            val topLeft = Offset(left, cardsTop)
            val cardSize = androidx.compose.ui.geometry.Size(cardWidth, cardHeight)
            if (selected == 0) {
                drawRoundRect(InkSlate.copy(alpha = 0.22f), topLeft, cardSize, radius)
            } else {
                drawRoundRect(InkPanel, topLeft, cardSize, radius)
                drawRoundRect(InkCyan.copy(alpha = 0.45f), topLeft, cardSize, radius, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                val lineX = left + 7.dp.toPx()
                val lineWidth = cardWidth - 14.dp.toPx()
                drawRoundRect(InkWhite.copy(alpha = 0.8f), Offset(lineX, cardsTop + 8.dp.toPx()), androidx.compose.ui.geometry.Size(lineWidth * 0.7f, 5.dp.toPx()), radius)
                repeat(3) { line ->
                    drawRoundRect(
                        InkSlate.copy(alpha = 0.5f),
                        Offset(lineX, cardsTop + (18 + line * 8).dp.toPx()),
                        androidx.compose.ui.geometry.Size(lineWidth * (0.95f - line * 0.15f), 3.dp.toPx()),
                        radius
                    )
                }
            }
        }
    }
}

// ---------- Ficha de un proyecto ----------

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CaseDetailScreen(
    case: ProjectCase,
    onBack: () -> Unit,
    onCopyLink: ((Boolean) -> Unit) -> Unit,
    onLink: (String) -> Unit,
    onContact: () -> Unit,
    onOpenCase: (ProjectCase) -> Unit
) {
    val scrollState = remember(case.slug) { ScrollState(0) }
    val backFocus = remember { FocusRequester() }
    var copyMessage by remember(case.slug) { mutableStateOf<String?>(null) }

    LaunchedEffect(case.slug) {
        scrollState.scrollTo(0)
        runCatching { backFocus.requestFocus() }
    }
    LaunchedEffect(copyMessage) {
        if (copyMessage != null) {
            delay(2_500)
            copyMessage = null
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNight)
    ) {
        val compact = maxWidth < 720.dp
        val side = if (compact) 18.dp else 40.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = side, vertical = if (compact) 14.dp else 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 920.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 22.dp else 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackLink(onBack, Modifier.focusRequester(backFocus))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        copyMessage?.let {
                            Text(it, color = InkGreen, fontSize = 13.sp, modifier = Modifier.focusable())
                        }
                        PortfolioSecondaryButton(
                            text = "Copiar enlace",
                            onClick = {
                                onCopyLink { copied ->
                                    copyMessage = if (copied) "Enlace copiado" else "Copia la dirección de la barra"
                                }
                            },
                            accent = InkCyan,
                            scale = if (compact) 0.85f else 0.9f
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = case.name,
                        color = InkWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (compact) 38.sp else 52.sp,
                        lineHeight = if (compact) 42.sp else 58.sp
                    )
                    Text(case.kind, color = InkAmber, fontSize = if (compact) 15.sp else 17.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusDot(1f)
                        Text(case.status, color = InkGreen.copy(alpha = 0.92f), fontSize = 15.sp, lineHeight = 21.sp)
                    }
                }

                case.preview?.let {
                    CasePreviewImage(
                        it,
                        Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .aspectRatio(499f / 254f)
                    )
                }

                DetailBlock("El problema", case.problem)
                DetailBlock("Mi aportación", case.contribution)
                DecisionBlock(case.decision, compact)
                DetailBlock("Resultado comprobable", case.result)
                ToolsBlock(case.tools)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    case.links.forEachIndexed { index, link ->
                        if (index == 0) {
                            PortfolioPrimaryButton(link.label, { onLink(link.url) })
                        } else {
                            PortfolioSecondaryButton(link.label, { onLink(link.url) }, accent = InkCyan)
                        }
                    }
                    PortfolioSecondaryButton("Hablemos de este proyecto", onContact)
                }

                OtherCases(case, onOpenCase)
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun BackLink(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .focusRing(shape)
            .clip(shape)
            .clickable(onClick = onBack)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArrowGlyph(InkCyan, Modifier.size(width = 16.dp, height = 11.dp), pointsLeft = true)
        Text("Volver a proyectos", color = InkCyan, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
private fun DetailBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.widthIn(max = 720.dp)) {
        Text(title, color = InkWhite, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        Text(body, color = InkSlate, fontSize = 17.sp, lineHeight = 26.sp)
    }
}

@Composable
private fun DecisionBlock(decision: Decision, compact: Boolean) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(InkPanel)
            .border(1.dp, InkCyan.copy(alpha = 0.3f), shape)
            .padding(if (compact) 18.dp else 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("La decisión", color = InkWhite, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        Text(
            decision.choice,
            color = InkWhite.copy(alpha = 0.92f),
            fontSize = 18.sp,
            lineHeight = 26.sp,
            modifier = Modifier.widthIn(max = 720.dp)
        )
        Text(decision.why, color = InkSlate, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.widthIn(max = 720.dp))
        Text(
            "Alternativas que descarté",
            color = InkAmber,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
        decision.alternatives.forEach { alternative ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .padding(top = 9.dp)
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(InkAmber)
                )
                Text(alternative, color = InkSlate, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.widthIn(max = 700.dp))
            }
        }
    }
}

@Composable
private fun ToolsBlock(tools: List<ToolUse>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.widthIn(max = 760.dp)) {
        Text("Herramientas, en contexto", color = InkWhite, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        tools.forEach { use ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = use.tool,
                    color = InkCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.width(150.dp)
                )
                Text(use.task, color = InkSlate, fontSize = 15.sp, lineHeight = 22.sp, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun OtherCases(current: ProjectCase, onOpenCase: (ProjectCase) -> Unit) {
    val others = projectCases.filter { it.slug != current.slug }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(InkLine))
        Spacer(Modifier.height(10.dp))
        Text("Otros proyectos", color = InkWhite, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        others.forEach { other ->
            PortfolioTextLink(other.name, { onOpenCase(other) })
        }
    }
}
