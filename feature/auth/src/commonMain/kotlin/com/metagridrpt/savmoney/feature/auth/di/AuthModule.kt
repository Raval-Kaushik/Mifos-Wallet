package com.metagridrpt.savmoney.feature.auth.di

import com.metagridrpt.savmoney.feature.auth.forgotpassword.ForgotPasswordOtpViewModel
import com.metagridrpt.savmoney.feature.auth.forgotpassword.ForgotPasswordViewModel
import com.metagridrpt.savmoney.feature.auth.forgotpassword.ResetPasswordViewModel
import com.metagridrpt.savmoney.feature.auth.login.LoginViewModel
import com.metagridrpt.savmoney.feature.auth.mobileVerify.MobileVerificationViewModel
import com.metagridrpt.savmoney.feature.auth.signup.SignupViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val AuthModule = module {
    viewModelOf(::LoginViewModel)
    viewModelOf(::SignupViewModel)
    viewModelOf(::MobileVerificationViewModel)
    viewModelOf(::ForgotPasswordViewModel)
    viewModelOf(::ForgotPasswordOtpViewModel)
    viewModelOf(::ResetPasswordViewModel)
}
