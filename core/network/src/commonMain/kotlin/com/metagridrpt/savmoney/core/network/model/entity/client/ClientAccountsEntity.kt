package com.metagridrpt.savmoney.core.network.model.entity.client

import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountEntity
import kotlinx.serialization.Serializable

@Serializable
data class ClientAccountsEntity(
    var savingsAccounts: List<SavingAccountEntity> = emptyList(),
    val groupLoanIndividualMonitoringAccounts: List<String?> = emptyList(),
    val guarantorAccounts: List<Long> = emptyList(),
) {

    fun withSavingsAccounts(savingsAccounts: List<SavingAccountEntity>): ClientAccountsEntity {
        this.savingsAccounts = savingsAccounts
        return this
    }

    val recurringSavingsAccounts: List<SavingAccountEntity?>
        get() = getSavingsAccounts(true)
    val nonRecurringSavingsAccounts: List<SavingAccountEntity?>
        get() = getSavingsAccounts(false)

    private fun getSavingsAccounts(wantRecurring: Boolean): List<SavingAccountEntity?> {
        val result: MutableList<SavingAccountEntity?> = ArrayList()
        for (account in savingsAccounts) {
            if (account.depositType?.isRecurring == wantRecurring) {
                result.add(account)
            }
        }
        return result
    }
}
