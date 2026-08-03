package com.metagridrpt.savmoney.core.analytics.di

import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase
import com.metagridrpt.savmoney.core.analytics.AnalyticsHelper
import org.koin.dsl.module

val AnalyticsModule = module {

    single {
        Firebase.analytics
    }
    single<AnalyticsHelper> {
        FirebaseAnalyticsHelper(firebaseAnalytics = get())
    }
}
