# Android consequential-action label guard

## Implemented on this branch

The AccessibilityService now inspects the label of a tap target (node ID or screen coordinates) and blocks a conservative set of common externally consequential controls before executing the tap. The policy includes common English, Portuguese, German, French, Japanese, and Chinese labels. A block tells the user to complete the action manually after reviewing the target and consequences.

A pure Kotlin policy helper has unit tests for common blocked and allowed labels.

## Limitations — do not treat this as complete enforcement

- Apps may use icons, unlabeled controls, custom canvases, or words not in the phrase list.
- A label may be ambiguous; text matching is a heuristic, not semantic understanding.
- The guard currently applies to Tap actions. Other pathways and future action types must be reviewed.
- It does not show a dedicated in-app approval card, bind consent to a payload/recipient/amount, or authorize a one-time pending action. The current safe behavior is to block recognized commit controls and ask the user to finish manually.
- Android accessibility node trees vary by app and can change between observation and execution. This guard should be tested on physical devices and real target apps.

## Required follow-up

1. Add a typed pending-action model and a confirmation UI showing action, target, content, and amount.
2. Bind one approval to the exact pending action and invalidate it on any target/payload/screen change.
3. Ensure all action execution paths pass through one enforcement boundary.
4. Expand localization and add tests using captured accessibility trees from supported apps.
5. Add instrumentation tests for coordinate taps, node taps, unlabeled controls, stale nodes, and cancellation.

This branch is an incremental safety improvement, not a guarantee against unintended actions.
