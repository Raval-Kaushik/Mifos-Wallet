package com.metagridrpt.savmoney.core.ui.utils

import kotlin.math.log2
import kotlin.math.pow

object PasswordChecker {
    private const val MIN_PASSWORD_LENGTH = 8
    private const val STRONG_PASSWORD_LENGTH = 12
    private const val MIN_ENTROPY_BITS = 60.0
    private const val MAX_PASSWORD_LENGTH = 128

    fun getPasswordStrengthResult(password: String): com.metagridrpt.savmoney.core.ui.utils.PasswordStrengthResult {
        when {
            password.isEmpty() -> return com.metagridrpt.savmoney.core.ui.utils.PasswordStrengthResult.Error(
                "Password cannot be empty."
            )
            password.length > com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.MAX_PASSWORD_LENGTH -> {
                return com.metagridrpt.savmoney.core.ui.utils.PasswordStrengthResult.Error(
                    "Password is too long. Maximum length is ${com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.MAX_PASSWORD_LENGTH} characters.",
                )
            }
        }

        val result =
            com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.getPasswordStrength(password)

        return com.metagridrpt.savmoney.core.ui.utils.PasswordStrengthResult.Success(result)
    }

    fun getPasswordStrength(password: String): com.metagridrpt.savmoney.core.ui.utils.PasswordStrength {
        val length = password.length
        val hasUpperCase = password.any { it.isUpperCase() }
        val hasLowerCase = password.any { it.isLowerCase() }
        val hasNumbers = password.any { it.isDigit() }
        val hasSymbols = password.any { !it.isLetterOrDigit() }

        val numTypesPresent =
            listOf(hasUpperCase, hasLowerCase, hasNumbers, hasSymbols).count { it }
        val entropyBits =
            com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.calculateEntropy(password)

        return when {
            length < com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.MIN_PASSWORD_LENGTH -> com.metagridrpt.savmoney.core.ui.utils.PasswordStrength.LEVEL_0
            numTypesPresent == 1 -> com.metagridrpt.savmoney.core.ui.utils.PasswordStrength.LEVEL_1
            numTypesPresent == 2 -> com.metagridrpt.savmoney.core.ui.utils.PasswordStrength.LEVEL_2
            numTypesPresent == 3 && length >= com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.STRONG_PASSWORD_LENGTH -> com.metagridrpt.savmoney.core.ui.utils.PasswordStrength.LEVEL_4
            numTypesPresent == 4 && length >= com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.STRONG_PASSWORD_LENGTH &&
                entropyBits >= com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.MIN_ENTROPY_BITS -> com.metagridrpt.savmoney.core.ui.utils.PasswordStrength.LEVEL_5

            else -> com.metagridrpt.savmoney.core.ui.utils.PasswordStrength.LEVEL_3
        }
    }

    private fun calculateEntropy(password: String): Double {
        val charPool = 26 + 26 + 10 + 33 // lowercase + uppercase + digits + symbols
        return log2(charPool.toDouble().pow(password.length))
    }

    fun getPasswordFeedback(password: String): List<String> {
        val feedback = mutableListOf<String>()

        if (password.length < com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.MIN_PASSWORD_LENGTH) {
            feedback.add("Password should be at least ${com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.MIN_PASSWORD_LENGTH} characters long.")
        }
        if (!password.any { it.isUpperCase() }) {
            feedback.add("Include at least one uppercase letter.")
        }
        if (!password.any { it.isLowerCase() }) {
            feedback.add("Include at least one lowercase letter.")
        }
        if (!password.any { it.isDigit() }) {
            feedback.add("Include at least one number.")
        }
        if (!password.any { !it.isLetterOrDigit() }) {
            feedback.add("Include at least one special character.")
        }
        if (password.length < com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.MIN_PASSWORD_LENGTH) {
            feedback.add("For a stronger password, use at least ${com.metagridrpt.savmoney.core.ui.utils.PasswordChecker.MIN_PASSWORD_LENGTH} characters.")
        }

        return feedback
    }
}

sealed class PasswordStrengthResult {
    data class Success(val passwordStrength: com.metagridrpt.savmoney.core.ui.utils.PasswordStrength) : com.metagridrpt.savmoney.core.ui.utils.PasswordStrengthResult()

    data class Error(val message: String) : com.metagridrpt.savmoney.core.ui.utils.PasswordStrengthResult()
}
