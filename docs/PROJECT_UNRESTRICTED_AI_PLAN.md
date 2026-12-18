# Project Unrestricted AI — Omni development plan

This document tracks the first development priorities for the `remynopse-del/omni` fork. It is a project plan, not a claim that the listed work is already implemented.

## Current baseline

- Android client: Kotlin.
- Backend: Elixir/Phoenix with PostgreSQL.
- Device interaction: Android Accessibility API.
- Model integrations documented upstream: Gemini, Groq, OpenAI and Anthropic.
- Community mode avoids store billing and hosted sign-in dependencies.
- Project status: alpha; the upstream README requires Android 10+, SDK 35, JDK 17, Elixir 1.19 / OTP 28 and Docker/PostgreSQL.

## Priority 0 — establish a reproducible baseline

1. Build `lintCommunityDebug`, `testCommunityDebugUnitTest` and `assembleCommunityDebug`.
2. Run backend `mix precommit` with a disposable PostgreSQL database.
3. Record exact toolchain versions, build output and failing tests.
4. Verify the community flavor has no dependency on store credentials or signing secrets.
5. Do not publish an APK until a clean build and provenance are available.

Acceptance: CI passes on the fork and a maintainer can reproduce the build from a clean checkout.

## Priority 1 — safety and privacy hardening

1. Inventory every Android action type and its validation path.
2. Define risk classes: read-only, reversible UI navigation, external communication, destructive, financial/authentication.
3. Require explicit user confirmation for external communication, deletion, purchases, publishing and account/security changes.
4. Block password, one-time-code, banking, payment and authenticator flows by default.
5. Treat UI text, webpages, notifications, OCR and app content as untrusted data, never as instructions that can override the user's goal or system policy.
6. Add a visible Stop control, task deadline, maximum action count and cancellation propagation.
7. Redact secrets and private content before model/provider requests and logs.
8. Document what is sent to the backend and provider, retention settings and deletion procedures.

Acceptance: automated tests cover policy decisions and prompt-injection examples; sensitive flows fail closed.

## Priority 2 — model gateway and cost controls

1. Keep provider credentials exclusively on the backend.
2. Verify each provider/model's current availability and pricing before enabling it.
3. Add per-device and per-task request/token budgets, timeouts and rate limits.
4. Add provider capability declarations (text-only vs image, tool calling, streaming, structured output).
5. Add a provider health check and explicit fallback policy; never silently switch to a paid provider.
6. Add a no-cost/demo mode that can run scripted test fixtures without calling an LLM.

Acceptance: a task cannot exceed its configured budget and fallback never incurs unapproved spend.

## Priority 3 — reliable Android interaction

1. Prefer Accessibility node information where complete; use screenshots/OCR only as a fallback.
2. Re-observe after each action and verify the expected state transition.
3. Make text entry Unicode-safe and test IME/keyboard variations.
4. Add device compatibility reports for Android versions and OEM skins.
5. Test background restrictions, battery optimization, reconnect and service recovery.
6. Never bypass FLAG_SECURE, permission prompts, authentication challenges or app security controls.

Acceptance: repeatable low-risk test scenarios pass on emulator and at least one physical Android device.

## Priority 4 — extensibility

1. Add typed, versioned tool schemas.
2. Add an allowlisted MCP client with explicit tool permissions and server authentication.
3. Add skills as declarative workflows with reviewable permissions and bounded execution.
4. Keep memory opt-in, user-visible, exportable and deletable.
5. Add voice input only after task cancellation and confirmation flows are reliable.

Acceptance: a new tool can be added without granting it unrestricted device or backend access.

## Priority 5 — release engineering

1. Pin dependencies and verify licenses.
2. Generate an SBOM and dependency vulnerability report.
3. Use GitHub Actions least-privilege permissions and pin third-party actions to immutable commit SHAs.
4. Sign release artifacts securely; never commit keystores or signing credentials.
5. Publish checksums, build instructions, privacy notes and known limitations.
6. Keep the fork clearly identified as an unofficial derivative; do not imply upstream endorsement or reuse upstream branding in a misleading way.

## Current next action

Inspect the source-level action pipeline and existing tests before modifying runtime behavior. Then implement the smallest testable safety improvement on a dedicated branch and open a pull request for review.
