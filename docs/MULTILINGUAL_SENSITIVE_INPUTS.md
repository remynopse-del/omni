# Multilingual sensitive input detection

## Audit finding
The first sensitive-input policy normalized labels using ASCII-only characters. That removed Japanese, Chinese, Korean, Arabic and Cyrillic labels before matching, leaving those fields undetected even though the agent supports multilingual interfaces.

## Change
- Normalize using Unicode letter/number categories instead of ASCII-only characters.
- Add credential, payment and identity-field terms in Portuguese, Spanish, French, German, Japanese, Simplified/Traditional Chinese, Korean, Arabic and Russian.
- Add regression tests across those writing systems.

## Validation required
- Run Android unit tests and lint.
- Test password/PIN/OTP/payment fields in localized native apps and WebViews.
- Verify ordinary labels and incidental substrings remain allowed.
