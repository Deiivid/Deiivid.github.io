import androidx.compose.foundation.border
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

internal const val CasePathPrefix = "#/proyectos/"

sealed interface PortfolioRoute {
    data object Home : PortfolioRoute
    data class Case(val slug: String) : PortfolioRoute
}

/** Traduce el hash del navegador a una ruta. Un proyecto desconocido vuelve a la portada. */
fun parsePortfolioRoute(hash: String): PortfolioRoute {
    val slug = hash.removePrefix(CasePathPrefix).takeIf { hash.startsWith(CasePathPrefix) }
    return if (slug != null && findCase(slug) != null) PortfolioRoute.Case(slug) else PortfolioRoute.Home
}

fun PortfolioRoute.toHash(): String = when (this) {
    PortfolioRoute.Home -> ""
    is PortfolioRoute.Case -> CasePathPrefix + slug
}

fun PortfolioRoute.documentTitle(): String = when (this) {
    PortfolioRoute.Home -> "David Navarro · Android, arquitectura e IA aplicada"
    is PortfolioRoute.Case -> "${findCase(slug)?.name ?: "Proyecto"} · David Navarro"
}

/** Lo que la app necesita del navegador. La implementación vive en wasmJsMain. */
interface PortfolioHost {
    val route: PortfolioRoute
    val reducedMotion: Boolean
    fun open(route: PortfolioRoute)
    fun closeCase()
    fun copyLink(route: PortfolioRoute, onResult: (Boolean) -> Unit)
}

/** Para vistas previas y pruebas: sin navegador, todo en memoria. */
class InMemoryPortfolioHost(initial: PortfolioRoute = PortfolioRoute.Home) : PortfolioHost {
    override var route: PortfolioRoute by mutableStateOf(initial)
        private set
    override val reducedMotion: Boolean = false
    override fun open(route: PortfolioRoute) {
        this.route = route
    }
    override fun closeCase() {
        route = PortfolioRoute.Home
    }
    override fun copyLink(route: PortfolioRoute, onResult: (Boolean) -> Unit) = onResult(false)
}

internal val LocalReducedMotion = staticCompositionLocalOf { false }

/** Anillo de foco visible para teclado. Va antes de `clickable` en la cadena de modificadores. */
internal fun Modifier.focusRing(shape: Shape, color: Color = Color(0xFF62D5FF)): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    this
        .onFocusChanged { focused = it.isFocused }
        .then(if (focused) Modifier.border(2.dp, color, shape) else Modifier)
}
