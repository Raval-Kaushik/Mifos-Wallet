package com.metagridrpt.savmoney.core.model.account

import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction

data class AccountsWithTransactions(
    val accounts: List<Account>,
    val transactions: List<Transaction>,
)
