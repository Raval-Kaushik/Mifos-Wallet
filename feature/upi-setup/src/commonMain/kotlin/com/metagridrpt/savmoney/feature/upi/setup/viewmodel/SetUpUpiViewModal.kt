package com.metagridrpt.savmoney.feature.upi.setup.viewmodel

import androidx.lifecycle.ViewModel
import com.metagridrpt.savmoney.core.model.bank.BankAccountDetails

@Suppress("UnusedParameter")
class SetUpUpiViewModal : ViewModel() {

    fun requestOtp(bankAccountDetails: BankAccountDetails?): String {
        val otp = "0000"
        return otp
    }

    fun setupUpiPin(bankAccountDetails: BankAccountDetails?, mSetupUpiPin: String?) {
        // to do setup upi pin api
    }
}
