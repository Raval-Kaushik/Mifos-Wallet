import androidx.compose.ui.window.ComposeUIViewController
import com.metagridrpt.savmoney.shared.MifosPaySharedApp
import com.metagridrpt.savmoney.shared.di.initKoin

@Suppress("ktlint:standard:function-naming")
fun MifosViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    },
) {
    MifosPaySharedApp()
}
