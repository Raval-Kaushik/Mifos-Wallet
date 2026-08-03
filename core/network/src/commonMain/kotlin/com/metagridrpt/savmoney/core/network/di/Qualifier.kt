package com.metagridrpt.savmoney.core.network.di

import org.koin.core.qualifier.named

val SelfClient = named("SelfClient")
val BaseClient = named("BaseClient")
val KtorClient = named("KtorClient")
val KtorBaseClient = named("KtorBaseClient")
