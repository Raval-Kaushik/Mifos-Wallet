package com.metagridrpt.savmoney.shared.di

import com.metagridrpt.savmoney.core.common.di.DispatchersModule
import com.metagridrpt.savmoney.core.data.di.RepositoryModule
import com.metagridrpt.savmoney.core.datastore.di.PreferencesModule
import com.metagridrpt.savmoney.core.domain.di.DomainModule
import com.metagridrpt.savmoney.core.network.di.LocalModule
import com.metagridrpt.savmoney.core.network.di.NetworkModule
import com.metagridrpt.savmoney.feature.accounts.di.AccountsModule
import com.metagridrpt.savmoney.feature.auth.di.AuthModule
import com.metagridrpt.savmoney.feature.editpassword.di.EditPasswordModule
import com.metagridrpt.savmoney.feature.faq.di.FaqModule
import com.metagridrpt.savmoney.feature.history.di.HistoryModule
import com.metagridrpt.savmoney.feature.home.di.HomeModule
import com.metagridrpt.savmoney.feature.invoices.di.InvoicesModule
import com.metagridrpt.savmoney.feature.kyc.di.KYCModule
import com.metagridrpt.savmoney.feature.make.transfer.di.MakeTransferModule
import com.metagridrpt.savmoney.feature.merchants.di.MerchantsModule
import com.metagridrpt.savmoney.feature.notification.di.NotificationModule
import com.metagridrpt.savmoney.feature.payments.di.PaymentsModule
import com.metagridrpt.savmoney.feature.profile.di.ProfileModule
import com.metagridrpt.savmoney.feature.qr.di.QrModule
import com.metagridrpt.savmoney.feature.receipt.di.ReceiptModule
import com.metagridrpt.savmoney.feature.request.money.di.RequestMoneyModule
import com.metagridrpt.savmoney.feature.savedcards.di.SavedCardsModule
import com.metagridrpt.savmoney.feature.send.money.di.SendMoneyModule
import com.metagridrpt.savmoney.feature.settings.di.SettingsModule
import com.metagridrpt.savmoney.feature.standing.instruction.di.StandingInstructionModule
import com.metagridrpt.savmoney.feature.upi.setup.di.UpiSetupModule
import com.metagridrpt.savmoney.library.passcode.di.PasscodeModule
import com.metagridrpt.savmoney.shared.MifosPayViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.koinApplication
import org.koin.dsl.module

object KoinModules {
    private val commonModules = module {
        includes(DispatchersModule)
    }
    private val dataModules = module {
        includes(RepositoryModule)
    }
    private val domainModules = module {
        includes(DomainModule)
    }
    private val coreDataStoreModules = module {
        includes(PreferencesModule)
    }
    private val networkModules = module {
        includes(LocalModule, NetworkModule)
    }
    private val sharedModule = module {
        viewModelOf(::MifosPayViewModel)
    }
    private val featureModules = module {
        includes(
            AuthModule,
            HomeModule,
            SettingsModule,
            FaqModule,
            EditPasswordModule,
            ProfileModule,
            HistoryModule,
            PaymentsModule,
            AccountsModule,
            InvoicesModule,
            KYCModule,
            NotificationModule,
            SavedCardsModule,
            ReceiptModule,
            StandingInstructionModule,
            RequestMoneyModule,
            SendMoneyModule,
            MakeTransferModule,
            QrModule,
            MerchantsModule,
            UpiSetupModule,
        )
    }
    private val LibraryModule = module {
        includes(PasscodeModule)
    }

    val allModules = listOf(
        commonModules,
        dataModules,
        domainModules,
        coreDataStoreModules,
        networkModules,
        featureModules,
        sharedModule,
        LibraryModule,
    )
}

fun koinConfiguration() = koinApplication {
    modules(KoinModules.allModules)
}

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(KoinModules.allModules)
    }
}
