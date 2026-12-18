# Multilingual consequential-action labels

## Audit finding
The Android Tap guard recognized consequential controls in English, Portuguese, German, French, Japanese and Simplified Chinese, but many other localized apps could label send/pay/delete/permission actions in Spanish, Italian, Dutch, Korean, Arabic, Russian or Traditional Chinese.

## Change
- Add common consequential-action labels for those languages.
- Preserve Unicode-aware normalization and token-boundary matching.
- Add regression cases for multiple languages.

## Limitations
This remains a conservative label heuristic. Custom icons, unlabeled controls, unusual wording and unsupported locales may not be detected; it does not replace explicit user approval or protected-app restrictions.
