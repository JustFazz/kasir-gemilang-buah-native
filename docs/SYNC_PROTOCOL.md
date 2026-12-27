# Firebase synchronization protocol

Firebase is selected for cross-device synchronization. The local database remains authoritative for immediate transaction entry.

## Planned flow
1. Authenticate the operator using Firebase Authentication.
2. Save the transaction and outbox event in one local Room transaction.
3. A WorkManager worker reads pending events when network constraints are met.
4. Upload under a user/business-scoped path using the stable transaction ID.
5. Apply server acknowledgement locally; retries reuse the same ID.
6. Pull remote changes using a cursor or updated-at query and merge under documented conflict rules.

## Required properties
- At-least-once delivery with idempotent writes.
- Stable IDs generated locally.
- Explicit ownership and authorization in Firebase Security Rules.
- No anonymous public read/write rules.
- No Firebase service-account credentials in the APK or repository.
- Bounded exponential retry backoff.
- Persist sync errors and expose status to the operator.
- Define clock skew, edits, verification updates, and concurrent changes before enabling multi-device writes.

## Configuration
Production Firebase project, UID model, and database URL are not assumed or hardcoded. Configure per environment in a later stage and validate Security Rules before production use.

## Initial sync states
- PENDING: committed locally, not acknowledged remotely.
- SYNCED: server acknowledged stable record ID.
- FAILED: retryable or operator-visible error.
- CONFLICT: remote/local changes require deterministic resolution.
