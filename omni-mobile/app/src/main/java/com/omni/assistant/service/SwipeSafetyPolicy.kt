package com.omni.assistant.service

internal object SwipeSafetyPolicy {
    private val consequentialSwipePhrases = listOf(
        "slide to send", "swipe to send", "drag to send",
        "slide to confirm", "swipe to confirm", "drag to confirm",
        "slide to pay", "swipe to pay", "drag to pay",
        "slide to delete", "swipe to delete", "drag to delete",
        "slide to transfer", "swipe to transfer", "drag to transfer",
        "slide to purchase", "swipe to purchase", "slide to order",
        "deslize para enviar", "arraste para confirmar", "deslize para pagar",
        "desliza para enviar", "desliza para confirmar", "desliza para pagar",
        "arrastra para confirmar", "deslizar para eliminar",
        "glisser pour envoyer", "glisser pour confirmer", "glisser pour payer",
        "glisser pour supprimer",
        "zum senden wischen", "zum bestätigen wischen", "zum bezahlen wischen",
        "zum löschen wischen",
        "スライドして送信", "スワイプして送信", "スライドして確認", "スライドして支払",
        "滑动以发送", "滑动确认", "滑动支付", "滑动删除",
        "밀어서 보내기", "밀어서 확인", "밀어서 결제", "밀어서 삭제",
        "اسحب للإرسال", "اسحب للتأكيد", "اسحب للدفع",
        "проведите для отправки", "проведите для подтверждения",
        "проведите для оплаты", "проведите для удаления"
    )

    fun requiresManualReview(screenDescription: String): Boolean {
        val normalized = screenDescription.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
        return normalized.isNotBlank() &&
            consequentialSwipePhrases.any { normalized.contains(it) }
    }
}
