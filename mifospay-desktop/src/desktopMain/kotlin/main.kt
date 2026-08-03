
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.metagridrpt.savmoney.shared.MifosPaySharedApp
import com.metagridrpt.savmoney.shared.di.initKoin

fun main() {
    application {
        initKoin()
        val windowState = rememberWindowState()
        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "MifosWallet",
        ) {
            MifosPaySharedApp()
        }
    }
}
