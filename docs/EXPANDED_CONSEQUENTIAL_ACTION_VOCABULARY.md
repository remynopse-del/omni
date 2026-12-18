# Expanded consequential-action vocabulary

## Audit finding
The action guard recognized send/pay/purchase/transfer/confirm/delete controls, but omitted common verbs for transaction approval, authorization, withdrawal, cash-out, redemption and subscription. These can commit or change financial/account state without using the previously listed labels.

## Change
- Add approval/authorization, withdrawal/cash-out, redemption and subscription labels.
- Add money-transfer, bill-payment, transaction-approval and contract-signing phrases.
- Extend localized equivalents across supported languages.
- Add regression tests for the new labels.

## Limitations
This remains label-based and cannot guarantee detection of icon-only/custom controls or every localized phrase. Consequential actions should still require a separate user approval gate before execution.
