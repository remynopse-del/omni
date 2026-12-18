# API credential and wallet recovery field guard

## Audit finding
The sensitive-input guard covered common passwords, PINs, OTPs and payment details but did not recognize API credentials, bearer/access/refresh tokens, client secrets or cryptocurrency recovery phrases.

## Change
- Add API key/token, access token, refresh token, bearer token, client secret and auth-token labels.
- Add seed phrase, wallet seed/recovery phrase and mnemonic labels.
- Add regression tests for these credential types.

## Validation required
- Run Android unit tests and lint.
- Test API settings screens, OAuth setup, wallet recovery forms and ordinary non-secret fields.
