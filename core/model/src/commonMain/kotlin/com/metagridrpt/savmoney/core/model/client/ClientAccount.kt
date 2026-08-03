package com.metagridrpt.savmoney.core.model.client

import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccount

data class ClientAccount(
    val savingAccounts: List<SavingAccount>,
)
