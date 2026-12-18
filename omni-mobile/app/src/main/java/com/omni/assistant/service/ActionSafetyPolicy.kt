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
        "enviar", "publicar", "compartir", "llamar", "unirse", "reservar", "pedir",
        "hacer pedido", "pagar", "comprar", "transferir", "confirmar", "presentar",
        "eliminar", "borrar", "quitar", "conceder permiso", "permitir",
        "invia", "pubblica", "condividi", "chiama", "partecipa", "prenota",
        "ordina", "paga", "acquista", "trasferisci", "conferma", "invia",
        "elimina", "rimuovi", "consenti", "autorizza",
        "verzenden", "plaatsen", "publiceren", "delen", "bellen", "deelnemen",
        "boeken", "reserveren", "bestellen", "afrekenen", "betalen", "kopen",
        "overmaken", "bevestigen", "indienen", "verwijderen", "wissen", "toestaan",
        "보내기", "게시", "공유", "전화", "참여", "예약", "주문", "결제",
        "구매", "송금", "확인", "제출", "삭제", "제거", "허용", "권한 부여",
        "إرسال", "نشر", "مشاركة", "اتصال", "انضمام", "حجز", "طلب", "دفع",
        "شراء", "تحويل", "تأكيد", "حذف", "إزالة", "سماح", "منح إذن",
        "отправить", "опубликовать", "поделиться", "позвонить", "присоединиться",
        "забронировать", "заказать", "оплатить", "купить", "перевести",
        "подтвердить", "удалить", "убрать", "разрешить", "предоставить доступ",
        "发送", "發布", "分享", "呼叫", "加入", "預訂", "訂購", "下單",
        "結帳", "付款", "購買", "轉帳", "確認", "提交", "刪除", "移除", "允許", "授權",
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
