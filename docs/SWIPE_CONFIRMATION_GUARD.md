# Swipe-to-confirm guard

## Audit finding
Consequential-action protection was applied to Tap labels, but Swipe actions bypassed it. Some apps use swipe/drag sliders for sending, paying, transferring, deleting or confirming.

## Change
- Add a Unicode-aware policy for common swipe-to-commit phrases.
- Inspect the current compact screen description before executing an agent Swipe.
- Block the gesture and ask the user to complete it manually when a consequential swipe control is visible.
- Add multilingual regression tests and preserve ordinary swipe/scroll behavior.

## Limitations
The guard is label-based. Unlabeled sliders, custom graphics and unsupported wording may not be detected. It is defense in depth and does not replace protected-app restrictions or user review.
