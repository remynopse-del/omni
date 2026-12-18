package com.omni.assistant.service

internal object SensitiveInputPolicy {
    private val sensitiveWords = setOf(
        "password", "passcode", "pin", "otp", "cvv", "cvc", "ssn"
    )
    private val sensitivePhrases = listOf(
        "verification code",
        "security code",
        "one time code",
        "one time password",
        "card number",
        "credit card",
        "debit card",
        "bank account",
        "account number",
        "social security",
        "national id",
        "passport number",
        "recovery code",
        "authentication code",
        "secret key",
        "private key",
        "routing number",
        "iban",
        "swift code",
        "tax id",
        "tax number",
        "driver license"
    )

    fun isSensitive(value: String): Boolean {
        val normalized = value.lowercase()
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
        if (normalized.isBlank()) return false
        val words = normalized.split(Regex("\\s+")).toSet()
        return words.any { it in sensitiveWords } ||
            sensitivePhrases.any { normalized.contains(it) }
    }
}
