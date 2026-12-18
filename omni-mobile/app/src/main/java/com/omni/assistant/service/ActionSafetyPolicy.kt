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
        "approve", "authorize", "withdraw", "cash out", "redeem", "subscribe",
        "send money", "transfer money", "pay bill", "approve transaction",
        "authorize payment", "complete purchase", "sign contract", "sign document",
        "close account", "cancel subscription", "unsubscribe", "cancel plan",
        "change password", "reset password", "change pin", "reset pin",
        "revoke access", "change security settings", "disable two factor",
        "disable 2fa", "remove authenticator", "remove trusted device",
        "add payment method", "remove payment method", "freeze card", "unfreeze card",
        "enviar", "publicar", "compartilhar", "ligar", "reservar", "pedir",
        "finalizar compra", "pagar", "comprar", "transferir", "confirmar",
        "aprovar", "autorizar", "sacar", "enviar dinheiro", "transferir dinheiro",
        "pagar conta", "assinar contrato", "resgatar", "inscrever se",
        "encerrar conta", "cancelar assinatura", "cancelar plano", "alterar senha",
        "redefinir senha", "revogar acesso", "desativar autenticacao",
        "encomendar", "excluir", "apagar", "remover", "permitir",
        "bestellen", "bezahlen", "kaufen", "senden", "veröffentlichen",
        "anrufen", "buchen", "löschen", "entfernen", "bestätigen",
        "genehmigen", "autorisieren", "abheben", "geld senden", "geld überweisen",
        "rechnung bezahlen", "abonnieren", "einlösen", "vertrag unterschreiben",
        "konto schließen", "konto schliessen", "abonnement kündigen", "abonnement kuendigen",
        "passwort ändern", "passwort aendern", "passwort zurücksetzen", "passwort zuruecksetzen",
        "zugriff widerrufen", "sicherheitseinstellungen ändern",
        "envoyer", "publier", "appeler", "réserver", "commander", "payer",
        "acheter", "confirmer", "supprimer", "autoriser",
        "approuver", "retirer", "envoyer de l argent", "transférer de l argent",
        "payer la facture", "s abonner", "encaisser", "signer le contrat",
        "fermer le compte", "annuler l abonnement", "changer le mot de passe",
        "réinitialiser le mot de passe", "révoquer l accès", "modifier les paramètres de sécurité",
        "送信", "投稿", "公開", "電話", "予約", "注文", "購入", "支払", "削除", "許可",
        "发送", "发布", "分享", "拨打", "预订", "下单", "支付", "购买", "删除", "允许",
        "enviar", "publicar", "compartir", "llamar", "unirse", "reservar", "pedir",
        "aprobar", "autorizar", "retirar", "enviar dinero", "transferir dinero",
        "pagar factura", "suscribirse", "canjear", "cerrar cuenta",
        "cancelar suscripción", "cancelar suscripcion", "cambiar contraseña",
        "cambiar contrasena", "restablecer contraseña", "restablecer contrasena",
        "revocar acceso", "desactivar autenticación", "desactivar autenticacion",
        "hacer pedido", "pagar", "comprar", "transferir", "confirmar", "presentar",
        "eliminar", "borrar", "quitar", "conceder permiso", "permitir",
        "invia", "pubblica", "condividi", "chiama", "partecipa", "prenota",
        "approvare", "autorizzare", "prelevare", "inviare denaro",
        "trasferire denaro", "pagare la bolletta", "abbonarsi", "riscattare",
        "chiudere il conto", "annullare abbonamento", "cambiare password",
        "reimpostare password", "revocare accesso",
        "ordina", "paga", "acquista", "trasferisci", "conferma", "invia",
        "elimina", "rimuovi", "consenti", "autorizza",
        "verzenden", "plaatsen", "publiceren", "delen", "bellen", "deelnemen",
        "boeken", "reserveren", "bestellen", "afrekenen", "betalen", "kopen",
        "goedkeuren", "machtigen", "opnemen", "geld verzenden", "geld overmaken",
        "rekening betalen", "abonneren", "inwisselen", "rekening sluiten",
        "abonnement opzeggen", "wachtwoord wijzigen", "wachtwoord resetten",
        "toegang intrekken",
        "overmaken", "bevestigen", "indienen", "verwijderen", "wissen", "toestaan",
        "보내기", "게시", "공유", "전화", "참여", "예약", "주문", "결제",
        "구매", "송금", "확인", "제출", "삭제", "제거", "허용", "권한 부여",
        "승인", "결제 승인", "출금", "구독", "환전", "거래 승인",
        "계정 해지", "구독 취소", "비밀번호 변경", "비밀번호 재설정",
        "접근 권한 취소", "보안 설정 변경", "인증 수단 제거",
        "إرسال", "نشر", "مشاركة", "اتصال", "انضمام", "حجز", "طلب", "دفع",
        "شراء", "تحويل", "تأكيد", "حذف", "إزالة", "سماح", "منح إذن",
        "موافقة", "تفويض", "سحب", "إرسال الأموال", "تحويل الأموال",
        "دفع الفاتورة", "اشتراك", "استرداد", "إغلاق الحساب", "إلغاء الاشتراك",
        "تغيير كلمة المرور", "إعادة تعيين كلمة المرور", "إلغاء الوصول",
        "отправить", "опубликовать", "поделиться", "позвонить", "присоединиться",
        "забронировать", "заказать", "оплатить", "купить", "перевести",
        "подтвердить", "удалить", "убрать", "разрешить", "предоставить доступ",
        "одобрить", "авторизовать", "снять", "отправить деньги", "перевести деньги",
        "оплатить счет", "подписаться", "обналичить", "закрыть счет",
        "отменить подписку", "сменить пароль", "сбросить пароль", "отозвать доступ",
        "发送", "發布", "分享", "呼叫", "加入", "預訂", "訂購", "下單",
        "結帳", "付款", "購買", "轉帳", "確認", "提交", "刪除", "移除", "允許", "授權",
        "批准", "提现", "提現", "取款", "汇款", "轉賬", "支付账单", "訂閱", "订阅",
        "兑换", "簽署合同", "关闭账户", "關閉帳戶", "取消订阅", "取消訂閱",
        "修改密码", "修改密碼", "重置密码", "重設密碼", "撤销访问", "撤銷存取權限",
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
