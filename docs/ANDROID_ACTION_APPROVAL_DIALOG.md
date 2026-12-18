# Android Consequential Action Review Dialog

Adds a reusable Material 3 `ActionApprovalDialog` that presents the app package, action title, target, and exact consequence text from `ActionApprovalPrompt`.

## Interaction contract
- Approve and cancel callbacks carry the prompt ticket ID, not a Boolean-only global flag.
- Back/outside dismissal is treated as cancellation.
- The dialog does not retain, persist, log, or transmit prompt content.
- The dialog is presentation only. It does not call Accessibility APIs and cannot authorize an action.

## Required caller behavior
The future HomeScreen/AgentController integration must:
1. Publish only the active coordinator prompt.
2. On either button, resolve only that exact ticket ID.
3. On approval, reacquire the active Accessibility window and target.
4. Rebuild the full action descriptor and screen signature.
5. Consume the one-shot gate ticket and proceed only on `APPROVED`.
6. Cancel on timeout, screen/app change, sensitive-app suspension, service disconnect, or agent reset.

This PR intentionally does not wire the dialog to the agent loop. A visible approval UI without a fresh-state execution gate would be unsafe.