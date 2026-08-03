package proto.org.mifos.library.passcode.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import proto.org.mifos.library.passcode.model.PasscodePreferencesProto

class PasscodeManager(
    private val source: PasscodePreferencesDataSource,
    dispatcher: CoroutineDispatcher,
) {
    private val coroutineScope = CoroutineScope(dispatcher)

    val getPasscode = source.passcode.stateIn(
        scope = coroutineScope,
        started = SharingStarted.Eagerly,
        initialValue = "",
    )

    val hasPasscode = source.hasPasscode.stateIn(
        scope = coroutineScope,
        started = SharingStarted.Eagerly,
        initialValue = false,
    )

    suspend fun savePasscode(passcode: String) {
        source.updatePasscodeSettings(
            PasscodePreferencesProto(
                passcode = passcode,
                hasPasscode = passcode.isNotEmpty(),
            ),
        )
    }

    suspend fun clearPasscode() {
        source.clearInfo()
    }
}
