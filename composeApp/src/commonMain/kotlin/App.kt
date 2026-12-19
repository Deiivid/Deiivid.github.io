import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import davidweb_kmp.composeapp.generated.resources.Res
import davidweb_kmp.composeapp.generated.resources.dm_mono_medium
import davidweb_kmp.composeapp.generated.resources.dm_mono_regular
import davidweb_kmp.composeapp.generated.resources.image_david
import davidweb_kmp.composeapp.generated.resources.space_grotesk
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

private val Night = Color(0xFF070A10)
private val DeepBlue = Color(0xFF0A111B)
private val Panel = Color(0xF2111822)
private val PanelSoft = Color(0xD9141D29)
private val Cyan = Color(0xFF62D5FF)
private val Amber = Color(0xFFF2B879)
private val White = Color(0xFFF4F7FB)
private val Slate = Color(0xFF9AA7B8)
private val Green = Color(0xFF72E6AE)

@Composable
internal fun portfolioSans() = FontFamily(Font(Res.font.space_grotesk))

@Composable
internal fun portfolioMono() = FontFamily(
    Font(Res.font.dm_mono_regular, FontWeight.Normal),
    Font(Res.font.dm_mono_medium, FontWeight.Medium)
)


@Composable
fun App(host: PortfolioHost = remember { InMemoryPortfolioHost() }) {
    val sans = portfolioSans()
    MaterialTheme {
        Surface(
            color = Night,
            modifier = Modifier.fillMaxSize()
        ) {
            CompositionLocalProvider(LocalReducedMotion provides host.reducedMotion) {
                ProvideTextStyle(TextStyle(fontFamily = sans)) {
                    PortfolioDashboard(host)
                }
            }
        }
    }
}

/** Acciones comunes a las tres disposiciones. La lógica de navegación vive en [PortfolioHost]. */
internal class PortfolioActions(
    val openCase: (ProjectCase) -> Unit,
    val openUrl: (String) -> Unit,
    val contact: () -> Unit,
    val cv: () -> Unit,
    val github: () -> Unit,
    val medium: () -> Unit
)

@Composable
private fun PortfolioDashboard(host: PortfolioHost) {
    val uriHandler = LocalUriHandler.current
    // La posición del listado vive aquí: sobrevive al abrir una ficha y volver.
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var projectsOffsetPx by remember { mutableIntStateOf(0) }
    val actions = remember(host, uriHandler) {
        PortfolioActions(
            openCase = { host.open(PortfolioRoute.Case(it.slug)) },
            openUrl = { uriHandler.openUri(it) },
            contact = { uriHandler.openUri(ContactMailto) },
            cv = { uriHandler.openUri(CvUrl) },
            github = { uriHandler.openUri(GitHubUrl) },
            medium = { uriHandler.openUri(MediumUrl) }
        )
    }

    val route = host.route
    if (route is PortfolioRoute.Case) {
        val case = findCase(route.slug)
        if (case != null) {
            CaseDetailScreen(
                case = case,
                onBack = host::closeCase,
                onCopyLink = { done -> host.copyLink(route, done) },
                onLink = actions.openUrl,
                onContact = actions.contact,
                onOpenCase = actions.openCase
            )
            return
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Night, DeepBlue, Night),
                    start = Offset.Zero,
                    end = Offset(1500f, 1000f)
                )
            )
    ) {
        if (maxWidth >= 1100.dp && maxHeight >= 760.dp) {
            TargetDesktopPortfolio(scrollState = scrollState, actions = actions)
            return@BoxWithConstraints
        }

        if (maxWidth < 520.dp) {
            TargetMobilePortfolio(scrollState = scrollState, actions = actions)
            return@BoxWithConstraints
        }

        val compact = maxWidth < 1100.dp
        val narrow = maxWidth < 520.dp
        val short = maxHeight < 780.dp
        val singleColumn = maxWidth < 860.dp
        val horizontalPadding = when {
            narrow -> 18.dp
            compact -> 28.dp
            else -> 42.dp
        }

        CircuitBackdrop(modifier = Modifier.fillMaxSize())
        Starfield(Modifier.fillMaxSize(), scroll = { scrollState.value })

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1440.dp)
            ) {
                PortfolioHeader(
                    compact = compact,
                    narrow = narrow,
                    onContact = actions.contact
                )

                HeroSection(
                    compact = compact,
                    narrow = narrow,
                    short = short,
                    onProjects = {
                        coroutineScope.launch {
                            scrollState.animateScrollTo(projectsOffsetPx)
                        }
                    },
                    onContact = actions.contact
                )

                FeaturedCase(
                    case = neverachefCase,
                    scale = 1f,
                    stacked = singleColumn,
                    onOpen = { actions.openCase(neverachefCase) },
                    onLink = actions.openUrl,
                    modifier = Modifier.onGloballyPositioned { coordinates ->
                        projectsOffsetPx = coordinates.positionInParent().y.roundToInt()
                    }
                )

                ProjectCasesSection(
                    scale = 1f,
                    columns = if (singleColumn) 1 else 2,
                    onOpen = actions.openCase,
                    onGitHub = actions.github,
                    modifier = Modifier.padding(top = 56.dp)
                )

                HowIWorkSection(
                    scale = 1f,
                    stacked = singleColumn,
                    modifier = Modifier.padding(top = 56.dp)
                )

                ExpertiseSection(compact = compact, modifier = Modifier.padding(top = 56.dp))

                PortfolioFooter(
                    compact = compact,
                    onEmail = actions.contact,
                    onCv = actions.cv,
                    onGitHub = actions.github,
                    onMedium = actions.medium
                )
            }
        }
    }
}

@Composable
private fun PortfolioHeader(
    compact: Boolean,
    narrow: Boolean,
    onContact: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 68.dp else 84.dp)
            .padding(top = if (compact) 10.dp else 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "DAVID NAVARRO",
                color = White,
                fontWeight = FontWeight.Black,
                fontSize = if (compact) 13.sp else 16.sp,
                letterSpacing = 0.5.sp
            )
            Text(
                text = if (narrow) {
                    "SENIOR ANDROID · KMP · AI"
                } else {
                    "SENIOR ANDROID DEVELOPER · KMP · AI ENGINEER"
                },
                color = Cyan,
                fontFamily = portfolioMono(),
                fontWeight = FontWeight.SemiBold,
                fontSize = if (compact) 7.sp else 9.sp,
                letterSpacing = if (narrow) 0.7.sp else 1.1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Row(
                modifier = Modifier
                    .height(if (compact) 40.dp else 44.dp)
                    .focusRing(RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Cyan.copy(alpha = 0.07f))
                    .border(1.dp, Cyan.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onContact)
                    .padding(horizontal = if (compact) 14.dp else 18.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hablemos",
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 11.sp else 12.sp
                )
                HeaderArrowIcon(compact = compact)
            }
        }
    }
}

@Composable
private fun HeaderArrowIcon(compact: Boolean) {
    Canvas(
        modifier = Modifier.size(
            width = if (compact) 16.dp else 18.dp,
            height = if (compact) 11.dp else 12.dp
        )
    ) {
        val stroke = 1.5.dp.toPx()
        val midY = size.height / 2f
        val endX = size.width - 1.dp.toPx()
        drawLine(Cyan, Offset(0f, midY), Offset(endX, midY), stroke)
        drawLine(
            Cyan,
            Offset(endX - 5.dp.toPx(), midY - 4.dp.toPx()),
            Offset(endX, midY),
            stroke
        )
        drawLine(
            Cyan,
            Offset(endX - 5.dp.toPx(), midY + 4.dp.toPx()),
            Offset(endX, midY),
            stroke
        )
    }
}

@Composable
private fun HeaderLink(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(
            text = text,
            color = White.copy(alpha = 0.76f),
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun HeroSection(
    compact: Boolean,
    narrow: Boolean,
    short: Boolean,
    onProjects: () -> Unit,
    onContact: () -> Unit
) {
    val verticalPadding = if (short) 22.dp else if (compact) 30.dp else 42.dp

    if (compact) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = verticalPadding),
            verticalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            HeroCopy(
                compact = true,
                narrow = narrow,
                onProjects = onProjects,
                onContact = onContact
            )
            IdentitySystemVisual(compact = true, narrow = narrow)
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = verticalPadding),
            horizontalArrangement = Arrangement.spacedBy(44.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1.35f)) {
                HeroCopy(
                    compact = false,
                    narrow = false,
                    onProjects = onProjects,
                    onContact = onContact
                )
            }
            Box(
                modifier = Modifier
                    .weight(0.85f)
                    .widthIn(max = 470.dp)
            ) {
                IdentitySystemVisual(compact = false, narrow = false)
            }
        }
    }
}

@Composable
private fun HeroCopy(
    compact: Boolean,
    narrow: Boolean,
    onProjects: () -> Unit,
    onContact: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(if (compact) 16.dp else 20.dp)
    ) {
        Text(
            text = "Creo apps móviles que resuelven problemas reales.",
            color = White,
            fontWeight = FontWeight.Black,
            fontSize = when {
                narrow -> 36.sp
                compact -> 44.sp
                else -> 58.sp
            },
            lineHeight = when {
                narrow -> 39.sp
                compact -> 47.sp
                else -> 61.sp
            },
            letterSpacing = (-1.1).sp,
            modifier = Modifier.widthIn(max = 780.dp)
        )

        Text(
            text = "Android, Kotlin Multiplatform e IA aplicada. Arquitectura, producto y entrega de principio a fin.",
            color = Slate,
            fontSize = if (compact) 15.sp else 18.sp,
            lineHeight = if (compact) 22.sp else 27.sp,
            modifier = Modifier.widthIn(max = 660.dp)
        )

        if (narrow) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PortfolioPrimaryButton("Ver proyectos", onProjects, Modifier.fillMaxWidth())
                PortfolioSecondaryButton("Hablemos", onContact, Modifier.fillMaxWidth())
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PortfolioPrimaryButton("Ver proyectos", onProjects)
                PortfolioSecondaryButton("Hablemos", onContact)
            }
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun IdentitySystemVisual(compact: Boolean, narrow: Boolean) {
    val photoWidth = when {
        narrow -> 108.dp
        compact -> 126.dp
        else -> 174.dp
    }
    val photoHeight = when {
        narrow -> 132.dp
        compact -> 154.dp
        else -> 218.dp
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (compact) 24.dp else 30.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Cyan.copy(alpha = 0.08f),
                        Panel,
                        Amber.copy(alpha = 0.07f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Cyan.copy(alpha = 0.48f), Color.White.copy(alpha = 0.08f), Amber.copy(alpha = 0.28f))
                ),
                RoundedCornerShape(if (compact) 24.dp else 30.dp)
            )
            .padding(if (narrow) 14.dp else if (compact) 18.dp else 22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (narrow) 12.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(photoWidth)
                    .height(photoHeight)
                    .shadow(24.dp, RoundedCornerShape(24.dp), spotColor = Cyan.copy(alpha = 0.22f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(DeepBlue)
                    .border(1.dp, Cyan.copy(alpha = 0.42f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(Res.drawable.image_david),
                    contentDescription = "David Navarro",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Night.copy(alpha = 0.9f))
                            )
                        )
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (narrow) 8.dp else 11.dp)
            ) {
                SystemNode("ANDROID", "Compose", Cyan, narrow)
                SystemConnector(Cyan)
                SystemNode("SHARED KMP", "Código común", White, narrow)
                SystemConnector(Amber)
                SystemNode("IA", "Producto asistido", Amber, narrow)
            }
        }
    }
}

@Composable
private fun SystemNode(label: String, detail: String, color: Color, narrow: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.22f))
            .border(1.dp, color.copy(alpha = 0.34f), RoundedCornerShape(14.dp))
            .padding(horizontal = if (narrow) 10.dp else 13.dp, vertical = if (narrow) 8.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (narrow) 25.dp else 31.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(color.copy(alpha = 0.12f))
                .border(1.dp, color.copy(alpha = 0.56f), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (label == "IA") "AI" else "<> ",
                color = color,
                fontFamily = portfolioMono(),
                fontWeight = FontWeight.Black,
                fontSize = if (narrow) 7.sp else 8.sp
            )
        }
        Column {
            Text(
                text = label,
                color = White,
                fontWeight = FontWeight.Black,
                fontSize = if (narrow) 9.sp else 11.sp,
                maxLines = 1
            )
            if (!narrow) {
                Text(
                    text = detail,
                    color = Slate,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SystemConnector(color: Color) {
    Box(
        modifier = Modifier
            .padding(start = 25.dp)
            .width(1.dp)
            .height(5.dp)
            .background(color.copy(alpha = 0.4f))
    )
}

@Composable
private fun ExpertiseSection(compact: Boolean, modifier: Modifier = Modifier) {
    val items = listOf(
        Triple("01", "ANDROID", "Jetpack Compose · Coroutines · Flow"),
        Triple("02", "KMP", "Lógica compartida · UI multiplataforma"),
        Triple("03", "IA APLICADA", "Integración útil dentro del producto")
    )

    if (compact) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items.forEachIndexed { index, item ->
                ExpertiseCard(
                    number = item.first,
                    title = item.second,
                    description = item.third,
                    color = if (index == 2) Amber else Cyan,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items.forEachIndexed { index, item ->
                ExpertiseCard(
                    number = item.first,
                    title = item.second,
                    description = item.third,
                    color = if (index == 2) Amber else Cyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ExpertiseCard(
    number: String,
    title: String,
    description: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 86.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(PanelSoft)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(19.dp))
            .padding(horizontal = 18.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = number,
            color = color,
            fontFamily = portfolioMono(),
            fontWeight = FontWeight.Black,
            fontSize = 10.sp
        )
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = title,
                color = White,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                letterSpacing = 0.6.sp
            )
            Text(
                text = description,
                color = Slate,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun PortfolioFooter(
    compact: Boolean,
    onEmail: () -> Unit,
    onCv: () -> Unit,
    onGitHub: () -> Unit,
    onMedium: () -> Unit
) {
    if (compact) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 34.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FooterIdentity()
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                HeaderLink("Email", onEmail)
                HeaderLink("CV", onCv)
                HeaderLink("GitHub", onGitHub)
                HeaderLink("Medium", onMedium)
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 38.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FooterIdentity()
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                HeaderLink("Email", onEmail)
                HeaderLink("CV", onCv)
                HeaderLink("GitHub", onGitHub)
                HeaderLink("Medium", onMedium)
            }
        }
    }
}

@Composable
private fun FooterIdentity() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Green)
                .shadow(8.dp, CircleShape, spotColor = Green)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Actualmente · Hiberus",
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
            Text(
                text = "Android Developer · Jetpack Compose",
                color = Slate,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun CircuitBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawCircle(
            color = Cyan.copy(alpha = 0.045f),
            radius = size.minDimension * 0.42f,
            center = Offset(size.width * 0.92f, size.height * 0.12f)
        )
        drawCircle(
            color = Amber.copy(alpha = 0.035f),
            radius = size.minDimension * 0.32f,
            center = Offset(size.width * 0.58f, size.height * 0.5f)
        )

        val circuitColor = Cyan.copy(alpha = 0.13f)
        val stroke = 1.dp.toPx()
        val leftY = size.height * 0.18f
        drawLine(circuitColor, Offset(0f, leftY), Offset(size.width * 0.08f, leftY), stroke)
        drawLine(circuitColor, Offset(size.width * 0.08f, leftY), Offset(size.width * 0.12f, leftY + 36.dp.toPx()), stroke)
        drawLine(circuitColor, Offset(size.width * 0.12f, leftY + 36.dp.toPx()), Offset(size.width * 0.2f, leftY + 36.dp.toPx()), stroke)

        val rightY = size.height * 0.7f
        drawLine(circuitColor, Offset(size.width, rightY), Offset(size.width * 0.91f, rightY), stroke)
        drawLine(circuitColor, Offset(size.width * 0.91f, rightY), Offset(size.width * 0.87f, rightY - 42.dp.toPx()), stroke)
        drawLine(circuitColor, Offset(size.width * 0.87f, rightY - 42.dp.toPx()), Offset(size.width * 0.8f, rightY - 42.dp.toPx()), stroke)

        listOf(
            Offset(size.width * 0.08f, leftY),
            Offset(size.width * 0.2f, leftY + 36.dp.toPx()),
            Offset(size.width * 0.91f, rightY),
            Offset(size.width * 0.8f, rightY - 42.dp.toPx())
        ).forEach { point ->
            drawCircle(Cyan.copy(alpha = 0.5f), radius = 2.dp.toPx(), center = point)
        }
    }
}
