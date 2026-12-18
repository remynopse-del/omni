package com.omni.assistant.service

/**
 * Conservative label-based guard for externally consequential UI controls.
 *
 * This is defense in depth: labels are incomplete and localized apps may use
 * icons or custom controls. Unknown/unlabelled targets are not classified here.
 */
internal object ActionSafetyPolicy {
    private val blockedLabels = listOf(
        "send", "post", "publish", "share", "call", "join", "book", "reserve",
        "order", "checkout", "pay", "purchase", "buy", "transfer", "confirm",
        "submit", "delete", "remove", "grant", "allow", "enable permission",
        "enviar", "publicar", "compartilhar", "ligar", "reservar", "pedir",
        "finalizar compra", "pagar", "comprar", "transferir", "confirmar",
        "encomendar", "excluir", "apagar", "remover", "permitir",
        "bestellen", "bezahlen", "kaufen", "senden", "veröffentlichen",
        "anrufen", "buchen", "löschen", "entfernen", "bestätigen",
        "envoyer", "publier", "appeler", "réserver", "commander", "payer",
        "acheter", "confirmer", "supprimer", "autoriser",
        "送信", "投稿", "公開", "電話", "予約", "注文", "購入", "支払", "削除", "許可",
        "发送", "发布", "分享", "拨打", "预订", "下单", "支付", "购买", "删除", "允许",
    )

    fun requiresApproval(label: String): Boolean {
        val normalized = label.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
        if (normalized.isBlank()) return false
        return blockedLabels.any { word ->
            val term = word.lowercase()
            normalized == term || normalized.startsWith("$term ") ||
                normalized.endsWith(" $term") || normalized.contains(" $term ")
        }
    }
}
