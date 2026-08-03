package com.metagridrpt.savmoney.core.domain.di

import com.metagridrpt.savmoney.core.common.MifosDispatchers
import com.metagridrpt.savmoney.core.domain.LoginUseCase
import org.koin.core.qualifier.named
import org.koin.dsl.module

val DomainModule = module {
    single {
        LoginUseCase(
            repository = get(),
            clientRepository = get(),
            userPreferencesRepository = get(),
            ioDispatcher = get(named(MifosDispatchers.IO.name)),
        )
    }
}
