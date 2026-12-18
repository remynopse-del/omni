package com.omni.assistant.service

internal object SensitiveInputPolicy {
    private val sensitiveWords = setOf(
        "password", "passcode", "pin", "otp", "cvv", "cvc", "ssn",
        "senha", "contraseña", "contrasena", "passwort", "пароль",
        "비밀번호", "암호", "clave", "passport"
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
        "driver license",
        "palavra passe",
        "código de verificação",
        "codigo de verificacao",
        "código de segurança",
        "codigo de seguranca",
        "número do cartão",
        "numero do cartao",
        "cartão de crédito",
        "cartao de credito",
        "código de verificación",
        "codigo de verificacion",
        "código de seguridad",
        "codigo de seguridad",
        "número de tarjeta",
        "numero de tarjeta",
        "tarjeta de crédito",
        "tarjeta de credito",
        "mot de passe",
        "code de vérification",
        "code de verification",
        "code de sécurité",
        "code de securite",
        "numéro de carte",
        "numero de carte",
        "carte bancaire",
        "sicherheitscode",
        "bestätigungscode",
        "bestatigungscode",
        "kartennummer",
        "kreditkarte",
        "パスワード",
        "暗証番号",
        "認証コード",
        "確認コード",
        "セキュリティコード",
        "カード番号",
        "密码",
        "密碼",
        "验证码",
        "驗證碼",
        "安全码",
        "安全碼",
        "卡号",
        "卡號",
        "信用卡号",
        "信用卡號",
        "인증번호",
        "인증 코드",
        "보안코드",
        "카드번호",
        "كلمة المرور",
        "رمز التحقق",
        "رقم البطاقة",
        "الرقم السري",
        "код подтверждения",
        "номер карты",
        "пин код"
    )

    fun isSensitive(value: String): Boolean {
        val normalized = value.lowercase()
            .replace(Regex("[^\\\\p{L}\\\\p{N}]+"), " ")
            .trim()
        if (normalized.isBlank()) return false
        val words = normalized.split(Regex("\\s+")).toSet()
        return words.any { it in sensitiveWords } ||
            sensitivePhrases.any { normalized.contains(it) }
    }
}
