package com.metagridrpt.savmoney.core.data.mapper

import com.metagridrpt.savmoney.core.model.account.Account
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountEntity
import com.metagridrpt.savmoney.core.network.model.entity.client.ClientAccountsEntity

fun ClientAccountsEntity.toAccount(): List<Account> {
    return this.savingsAccounts.toAccount()
}

fun List<SavingAccountEntity>.toAccount(): List<Account> {
    return map {
        Account(
            name = it.productName,
            number = it.accountNo,
            id = it.id,
            balance = it.accountBalance,
            currency = it.currency,
            productId = it.productId,
            status = it.status,
        )
    }
}
