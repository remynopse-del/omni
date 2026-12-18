# Consequential-action approval requirements

## Policy

The agent may navigate, search, prepare drafts, and assemble a cart when those steps match the user's request. It must stop before an action that sends information to another person or service, spends or transfers money, places an order, books a reservation, starts a call, publishes content, deletes data, grants a permission, or changes account/security settings.

A request to prepare an action is not approval to commit it. A request that names an outcome (for example, "send this message") is also not a separate confirmation of the final submit action. Before commitment, the user must be shown the exact target and relevant content, amount, or consequence, then explicitly approve that pending action.

## Current implementation boundary

This branch strengthens the backend-owned model prompt and removes app-profile instructions that told the model to press Send or payment/checkout controls immediately. It is defense in depth only. A model prompt cannot guarantee enforcement: the Android action executor currently accepts generic taps and does not yet provide a typed pending-action approval gate. Until that client-side gate exists and is tested, users should not rely on the agent for external submissions, payments, purchases, calls, publishing, deletion, or account/security changes.

## Required next implementation

1. Classify actions using app-independent action metadata and current screen context.
2. Present the exact recipient/target, composed content, amount, and action type in a confirmation UI.
3. Bind approval to one pending action and one target; invalidate it if the screen, target, or payload changes.
4. Reject execution if approval is absent, stale, reused, or mismatched.
5. Add unit and instrumentation tests for send, purchase, transfer, booking, delete, permissions, account changes, cancellation, and target changes.
6. Keep sensitive-app protection and safe-stop behavior independent of this approval flow.

## Validation

Backend ExUnit tests cover the prompt requirements and profile regressions. Android enforcement and end-to-end UI tests remain outstanding; prompt wording is not a substitute for them.
