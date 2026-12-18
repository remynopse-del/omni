# Account and security setting action guard

## Audit finding
The consequential-action guard covered transactions and deletion but missed high-impact account/security controls such as closing accounts, canceling subscriptions, changing/resetting passwords or PINs, revoking access, changing security settings and modifying payment methods.

## Change
- Add account closure, subscription cancellation and security credential change labels.
- Add access revocation, authenticator removal, trusted-device removal and payment-method/card control phrases.
- Add localized equivalents and regression tests.

## Limitations
This remains a label heuristic. Unknown wording, custom controls and icon-only actions may not be detected. Consequential actions still need a real, payload-bound approval gate before execution.
