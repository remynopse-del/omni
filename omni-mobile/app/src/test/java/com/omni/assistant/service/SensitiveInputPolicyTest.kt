package com.omni.assistant.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitiveInputPolicyTest {
    @Test
    fun blocksPasswordAndCredentialFields() {
        assertTrue(SensitiveInputPolicy.isSensitive("Password"))
        assertTrue(SensitiveInputPolicy.isSensitive("login_passcode"))
        assertTrue(SensitiveInputPolicy.isSensitive("com.example:id/password_input"))
        assertTrue(SensitiveInputPolicy.isSensitive("Enter your secret key"))
    }

    @Test
    fun blocksPinOtpAndPaymentCardFields() {
        assertTrue(SensitiveInputPolicy.isSensitive("PIN"))
        assertTrue(SensitiveInputPolicy.isSensitive("OTP code"))
        assertTrue(SensitiveInputPolicy.isSensitive("Verification code"))
        assertTrue(SensitiveInputPolicy.isSensitive("Credit card number"))
        assertTrue(SensitiveInputPolicy.isSensitive("CVV"))
    }

    @Test
    fun doesNotBlockOrdinaryTextFieldsOrIncidentalSubstrings() {
        assertFalse(SensitiveInputPolicy.isSensitive("Search"))
        assertFalse(SensitiveInputPolicy.isSensitive("Email address"))
        assertFalse(SensitiveInputPolicy.isSensitive("Shipping destination"))
        assertFalse(SensitiveInputPolicy.isSensitive("Promo code"))
        assertFalse(SensitiveInputPolicy.isSensitive(""))
    }
}
