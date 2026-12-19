import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val host = BrowserPortfolioHost()
    ComposeViewport(document.getElementById("root")!!) {
        App(host)
    }
}
