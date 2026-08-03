package com.metagridrpt.savmoney.core.data.di

import com.metagridrpt.savmoney.core.common.MifosDispatchers
import com.metagridrpt.savmoney.core.data.repository.AccountRepository
import com.metagridrpt.savmoney.core.data.repository.AuthenticationRepository
import com.metagridrpt.savmoney.core.data.repository.BeneficiaryRepository
import com.metagridrpt.savmoney.core.data.repository.ClientRepository
import com.metagridrpt.savmoney.core.data.repository.DocumentRepository
import com.metagridrpt.savmoney.core.data.repository.InvoiceRepository
import com.metagridrpt.savmoney.core.data.repository.KycLevelRepository
import com.metagridrpt.savmoney.core.data.repository.LocalAssetRepository
import com.metagridrpt.savmoney.core.data.repository.NotificationRepository
import com.metagridrpt.savmoney.core.data.repository.RegistrationRepository
import com.metagridrpt.savmoney.core.data.repository.RunReportRepository
import com.metagridrpt.savmoney.core.data.repository.SavedCardRepository
import com.metagridrpt.savmoney.core.data.repository.SavingsAccountRepository
import com.metagridrpt.savmoney.core.data.repository.SearchRepository
import com.metagridrpt.savmoney.core.data.repository.SelfServiceRepository
import com.metagridrpt.savmoney.core.data.repository.StandingInstructionRepository
import com.metagridrpt.savmoney.core.data.repository.ThirdPartyTransferRepository
import com.metagridrpt.savmoney.core.data.repository.TwoFactorAuthRepository
import com.metagridrpt.savmoney.core.data.repository.UserRepository
import com.metagridrpt.savmoney.core.data.repositoryImp.AccountRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.AuthenticationRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.BeneficiaryRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.ClientRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.DocumentRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.InvoiceRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.KycLevelRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.LocalAssetRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.NotificationRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.RegistrationRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.RunReportRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.SavedCardRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.SavingsAccountRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.SearchRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.SelfServiceRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.StandingInstructionRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.ThirdPartyTransferRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.TwoFactorAuthRepositoryImpl
import com.metagridrpt.savmoney.core.data.repositoryImp.UserRepositoryImpl
import com.metagridrpt.savmoney.core.data.util.NetworkMonitor
import com.metagridrpt.savmoney.core.data.util.TimeZoneMonitor
import kotlinx.serialization.json.Json
import org.koin.core.qualifier.named
import org.koin.dsl.module

private val ioDispatcher = named(MifosDispatchers.IO.name)
private val unconfined = named(MifosDispatchers.Unconfined.name)

val RepositoryModule = module {
    single<Json> { Json { ignoreUnknownKeys = true } }

    single<AccountRepository> { AccountRepositoryImpl(get(), get(ioDispatcher)) }
    single<AuthenticationRepository> {
        AuthenticationRepositoryImpl(get(), get(ioDispatcher))
    }
    single<BeneficiaryRepository> { BeneficiaryRepositoryImpl(get(), get(ioDispatcher)) }
    single<ClientRepository> {
        ClientRepositoryImpl(
            apiManager = get(),
            fineractApiManager = get(),
            ioDispatcher = get(ioDispatcher),
        )
    }
    single<DocumentRepository> { DocumentRepositoryImpl(get(), get(ioDispatcher)) }
    single<InvoiceRepository> { InvoiceRepositoryImpl(get(), get(ioDispatcher)) }
    single<KycLevelRepository> { KycLevelRepositoryImpl(get(), get(ioDispatcher)) }
    single<NotificationRepository> { NotificationRepositoryImpl(get(), get(ioDispatcher)) }
    single<RegistrationRepository> { RegistrationRepositoryImpl(get(), get(ioDispatcher)) }
    single<RunReportRepository> { RunReportRepositoryImpl(get(), get(ioDispatcher)) }
    single<SavedCardRepository> { SavedCardRepositoryImpl(get(), get(ioDispatcher)) }
    single<SavingsAccountRepository> { SavingsAccountRepositoryImpl(get(), get(ioDispatcher)) }
    single<SearchRepository> { SearchRepositoryImpl(get(), get(ioDispatcher)) }
    single<SelfServiceRepository> { SelfServiceRepositoryImpl(get(), get(ioDispatcher)) }
    single<StandingInstructionRepository> {
        StandingInstructionRepositoryImpl(get(), get(ioDispatcher))
    }
    single<ThirdPartyTransferRepository> {
        ThirdPartyTransferRepositoryImpl(get(), get(ioDispatcher))
    }
    single<TwoFactorAuthRepository> { TwoFactorAuthRepositoryImpl(get(), get(ioDispatcher)) }
    single<UserRepository> { UserRepositoryImpl(get(), get(ioDispatcher)) }

    includes(platformModule)
    single<PlatformDependentDataModule> { getPlatformDataModule }
    single<NetworkMonitor> { getPlatformDataModule.networkMonitor }
    single<TimeZoneMonitor> { getPlatformDataModule.timeZoneMonitor }
    single<LocalAssetRepository> {
        LocalAssetRepositoryImpl(
            ioDispatcher = get(qualifier = ioDispatcher),
            unconfinedDispatcher = get(unconfined),
            networkJson = get(),
        )
    }
}
