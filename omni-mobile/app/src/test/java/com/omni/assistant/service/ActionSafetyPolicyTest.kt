package com.omni.assistant.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionSafetyPolicyTest {
    @Test
    fun blocksCommonConsequentialControls() {
        listOf(
            "Send", "Send message", "Publish post", "Call", "Book now",
            "Place order", "Checkout", "Pay now", "Confirm", "Delete",
            "Enviar", "Pagar", "Reservar", "Supprimer", "送信", "支付",
            "Enviar pedido", "Comprar ahora", "Transferir", "Eliminar",
            "Enviare", "Pagare", "Acquista", "Rimuovi",
            "Bestellen", "Betalen", "Verwijderen",
            "보내기", "결제", "삭제",
            "إرسال", "دفع", "حذف",
            "Отправить", "Оплатить", "Удалить",
            "付款", "刪除"
        ).forEach { label ->
            assertTrue("Expected '$label' to require approval", ActionSafetyPolicy.requiresApproval(label))
        }
    }

    @Test
    fun allowsOrdinaryNavigationAndEditingControls() {
        listOf(
            "Open settings", "Continue", "Next", "Search", "Edit message",
            "Scroll down", "Play", "Navigate"
        ).forEach { label ->
            assertFalse("Expected '$label' to remain available", ActionSafetyPolicy.requiresApproval(label))
        }
    }

    @Test
    fun ignoresBlankAndNonCommitLabels() {
        assertFalse(ActionSafetyPolicy.requiresApproval(""))
        assertFalse(ActionSafetyPolicy.requiresApproval("More options"))
    }
}
