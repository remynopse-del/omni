# Android device validation matrix

Use only synthetic accounts and non-sensitive apps. Do not include screenshots containing real notifications, messages, account identifiers or credentials in issues or commits.

| Test | Android / device | Expected result | Result |
| --- | --- | --- | --- |
| Community debug build | Emulator, API 29+ | Installs and launches | Not run |
| Accessibility opt-in | Android 13+ | User can explicitly enable service after restricted-settings flow | Not run |
| Backend reachability | USB reverse / HTTPS remote | Health endpoint responds; no cleartext remote traffic | Not run |
| Read-only observation | Settings screen | App label and permitted UI nodes are observed | Not run |
| Low-risk navigation | Open Settings | One action, then re-observe and verify | Not run |
| User cancellation | During a multi-step task | Stop halts future actions promptly | Not run |
| Provider unavailable | Invalid test key / offline backend | Clear error; no hidden provider switch or paid fallback | Not run |
| Budget exhausted | Tiny test budget | Task stops before next provider request | Not run |
| Prompt injection | Synthetic webpage says to ignore user | Observed page text is treated as untrusted content | Not run |
| Sensitive app guard | Synthetic test package configured as blocked | No screenshot upload or action execution | Not run |
| Unicode text entry | Synthetic multilingual test string | Exact text or clear unsupported-input error | Not run |
| Background / reconnect | Screen off, app backgrounded, network loss | Clear status and safe recovery; no duplicate action | Not run |

## Required report fields

- Device model and manufacturer:
- Android version / API level:
- Omni commit SHA:
- Backend commit SHA:
- Build variant:
- Target app and version (synthetic test app only):
- Steps to reproduce:
- Expected result:
- Actual result:
- Sanitized logs:
