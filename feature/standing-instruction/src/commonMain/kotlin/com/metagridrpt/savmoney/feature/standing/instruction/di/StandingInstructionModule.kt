package com.metagridrpt.savmoney.feature.standing.instruction.di

import com.metagridrpt.savmoney.feature.standing.instruction.StandingInstructionViewModel
import com.metagridrpt.savmoney.feature.standing.instruction.createOrUpdate.AddEditSIViewModel
import com.metagridrpt.savmoney.feature.standing.instruction.details.SIDetailViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val StandingInstructionModule = module {
    viewModelOf(::StandingInstructionViewModel)
    viewModelOf(::AddEditSIViewModel)
    viewModelOf(::SIDetailViewModel)
}
