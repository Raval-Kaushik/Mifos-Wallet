package com.metagridrpt.savmoney.core.data.mapper

import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccount
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountDetail
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingsWithAssociationsEntity

fun SavingAccountEntity.toModel(): SavingAccount {
    return SavingAccount(
        id = id,
        accountNo = accountNo,
        productId = productId,
        productName = productName,
        shortProductName = shortProductName,
        status = status,
        currency = currency,
        accountBalance = accountBalance,
        accountType = accountType,
        timeline = timeline,
        subStatus = subStatus,
        lastActiveTransactionDate = lastActiveTransactionDate,
        depositType = depositType,
        externalId = externalId,
    )
}

fun SavingsWithAssociationsEntity.toSavingDetail(): SavingAccountDetail {
    return SavingAccountDetail(
        id = id,
        accountNo = accountNo,
        depositType = depositType,
        clientId = clientId,
        clientName = clientName,
        savingsProductId = savingsProductId,
        savingsProductName = savingsProductName,
        fieldOfficerId = fieldOfficerId,
        status = status,
        timeline = timeline,
        currency = currency,
        nominalAnnualInterestRate = nominalAnnualInterestRate,
        withdrawalFeeForTransfers = withdrawalFeeForTransfers,
        allowOverdraft = allowOverdraft,
        enforceMinRequiredBalance = enforceMinRequiredBalance,
        lienAllowed = lienAllowed,
        withHoldTax = withHoldTax,
        lastActiveTransactionDate = lastActiveTransactionDate,
        isDormancyTrackingActive = isDormancyTrackingActive,
        summary = summary,
        transactions = transactions.map { it.toModel() },
    )
}
