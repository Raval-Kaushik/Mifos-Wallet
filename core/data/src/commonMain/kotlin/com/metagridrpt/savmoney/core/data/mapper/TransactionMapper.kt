package com.metagridrpt.savmoney.core.data.mapper

import com.metagridrpt.savmoney.core.common.DateHelper
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingsWithAssociationsEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.model.savingsaccount.TransactionType
import com.metagridrpt.savmoney.core.model.savingsaccount.TransactionsEntity

fun SavingsWithAssociationsEntity.toTransactionList(): List<Transaction> {
    return this.transactions.map { it.toModel() }.sortByDateDescending()
}

fun TransactionsEntity.toModel(): Transaction {
    return Transaction(
        transactionId = this.id,
        amount = this.amount,
        date = DateHelper.getDateAsString(this.submittedOnDate),
        currency = this.currency,
        transactionType = when {
            this.transactionType.deposit -> TransactionType.CREDIT
            this.transactionType.withdrawal -> TransactionType.DEBIT
            else -> TransactionType.OTHER
        },
        transferId = this.transfer?.id,
        accountId = this.accountId,
        accountNo = this.accountNo,
        originalTransactionId = this.originalTransactionId,
        paymentDetailId = this.paymentDetailData?.id,
    )
}

/**
 * Extension function to sort transactions by date in descending order (newest first)
 */
fun List<Transaction>.sortByDateDescending(): List<Transaction> {
    return sortedByDescending { transaction ->
        // Parse "dd MMM yyyy" (e.g., "23 Apr 2025") into a sortable value
        val parts = transaction.date.split(" ")
        val day = parts[0].toInt()
        val month = when (parts[1]) {
            "Jan" -> 1
            "Feb" -> 2
            "Mar" -> 3
            "Apr" -> 4
            "May" -> 5
            "Jun" -> 6
            "Jul" -> 7
            "Aug" -> 8
            "Sep" -> 9
            "Oct" -> 10
            "Nov" -> 11
            "Dec" -> 12
            else -> 1
        }
        val year = parts[2].toInt()

        // Create sortable value (year * 10000 + month * 100 + day)
        year * 10000 + month * 100 + day
    }
}
