# Approval awaiter API compatibility

## Audit finding
Adding the prompt-publication callback as the last defaulted function parameter changed Kotlin trailing-lambda binding. Existing calls of the form awaitDecision(prompt) { elapsedRealtime() } would bind the lambda to the new onReady parameter and fail to provide the required clock provider.

## Change
Keep the original two-argument overload and delegate it to the new three-argument overload with an empty onReady callback. The controller uses named arguments for the new callback-aware overload.

## Validation required
- Run the Android unit-test task, including ActionApprovalAwaiterTest.
- Compile all call sites to confirm the legacy trailing-lambda form and the new callback-aware form both resolve.
