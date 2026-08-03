package com.metagridrpt.savmoney.feature.upi.setup.di

import com.metagridrpt.savmoney.feature.upi.setup.viewmodel.DebitCardViewModel
import com.metagridrpt.savmoney.feature.upi.setup.viewmodel.SetUpUpiViewModal
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val UpiSetupModule = module {
    viewModelOf(::DebitCardViewModel)
    viewModelOf(::SetUpUpiViewModal)
}
