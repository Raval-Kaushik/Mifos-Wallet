package com.metagridrpt.savmoney.feature.savedcards.di

import com.metagridrpt.savmoney.feature.savedcards.CardsScreenViewModel
import com.metagridrpt.savmoney.feature.savedcards.createOrUpdate.AddEditCardViewModel
import com.metagridrpt.savmoney.feature.savedcards.details.CardDetailViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val SavedCardsModule = module {
    viewModelOf(::CardsScreenViewModel)
    viewModelOf(::CardDetailViewModel)
    viewModelOf(::AddEditCardViewModel)
}
