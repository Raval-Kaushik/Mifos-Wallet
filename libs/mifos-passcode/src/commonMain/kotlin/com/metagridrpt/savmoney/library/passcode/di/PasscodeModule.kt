package com.metagridrpt.savmoney.library.passcode.di

import com.metagridrpt.savmoney.library.passcode.viewmodels.PasscodeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import proto.org.mifos.library.passcode.di.PasscodePreferenceModule

val PasscodeModule = module {
    includes(PasscodePreferenceModule)

    viewModelOf(::PasscodeViewModel)
}
