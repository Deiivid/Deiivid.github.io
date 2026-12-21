@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

private fun locationHash(): String = js("window.location.hash")

private fun pathWithoutHash(): String = js("window.location.pathname + window.location.search")

private fun absoluteUrl(hash: String): String = js("window.location.origin + window.location.pathname + hash")

private fun pushUrl(url: String): Unit = js("window.history.pushState(null, '', url)")

private fun replaceUrl(url: String): Unit = js("window.history.replaceState(null, '', url)")

private fun historyBack(): Unit = js("window.history.back()")

private fun setDocumentTitle(title: String): Unit = js("document.title = title")

private fun onHistoryChange(callback: () -> Unit): Unit =
    js("(window.addEventListener('popstate', () => callback()), window.addEventListener('hashchange', () => callback()))")

private fun prefersReducedMotion(): Boolean = js("window.matchMedia('(prefers-reduced-motion: reduce)').matches")

private fun onReducedMotionChange(callback: (Boolean) -> Unit): Unit =
    js("window.matchMedia('(prefers-reduced-motion: reduce)').addEventListener('change', (event) => callback(event.matches))")

private fun writeClipboard(text: String, done: (Boolean) -> Unit): Unit =
    js("(navigator.clipboard ? navigator.clipboard.writeText(text).then(() => done(true), () => done(false)) : done(false))")

/** Sincroniza la ruta con el historial del navegador: enlaces directos, Atrás y Adelante. */
class BrowserPortfolioHost : PortfolioHost {
    override var route: PortfolioRoute by mutableStateOf(parsePortfolioRoute(locationHash()))
        private set
    override var reducedMotion: Boolean by mutableStateOf(prefersReducedMotion())
        private set

    // Entradas que esta sesión ha añadido al historial: si hay alguna, «Volver» es un Atrás real.
    private var pushedEntries = 0

    init {
        setDocumentTitle(route.documentTitle())
        onHistoryChange {
            val next = parsePortfolioRoute(locationHash())
            if (next != route) {
                // Atrás desde una ficha consume una entrada; Adelante hacia una ficha la recupera.
                if (next == PortfolioRoute.Home) pushedEntries = (pushedEntries - 1).coerceAtLeast(0)
                else if (route == PortfolioRoute.Home) pushedEntries++
                show(next)
            }
        }
        onReducedMotionChange { reducedMotion = it }
    }

    override fun open(route: PortfolioRoute) {
        if (route == this.route) return
        pushUrl(urlFor(route))
        pushedEntries++
        show(route)
    }

    override fun closeCase() {
        if (pushedEntries > 0) {
            historyBack()
        } else {
            // Llegó por enlace directo: no hay listado detrás en el historial.
            replaceUrl(urlFor(PortfolioRoute.Home))
            show(PortfolioRoute.Home)
        }
    }

    override fun copyLink(route: PortfolioRoute, onResult: (Boolean) -> Unit) {
        writeClipboard(absoluteUrl(route.toHash()), onResult)
    }

    private fun urlFor(route: PortfolioRoute): String = route.toHash().ifEmpty { pathWithoutHash() }

    private fun show(next: PortfolioRoute) {
        route = next
        setDocumentTitle(next.documentTitle())
    }
}
