# Local database

Room database filename: `kasir-gemilang-buah.db`, stored in application-private internal storage. The singleton provider uses the application context. No WebView, browser profile, or Chrome IndexedDB is involved.

## Tables

### transactions

| Field | Type | Meaning |
|---|---|---|
| id | TEXT / UUID | Stable globally unique transaction ID |
| amountRupiah | INTEGER / Long | Positive amount in whole rupiah |
| paymentMethod | TEXT | CASH, QRIS_1, QRIS_2, BANK, OUT, or MIXED |
| note | TEXT nullable | Description, especially for OUT |
| isVerified | INTEGER | Transfer verification state |
| occurredAtEpochMillis | INTEGER | Business event timestamp |
| updatedAtEpochMillis | INTEGER | Last local mutation timestamp |
| syncState | TEXT | PENDING, SYNCED, FAILED, or CONFLICT |

### payment_allocations

One row represents one tender component. It has a foreign key to `transactions.id` with cascade delete. The allocation method must be a concrete tender (CASH, QRIS_1, QRIS_2, or BANK); MIXED and OUT are transaction-level classifications, not tender methods.

For non-OUT transactions, allocation amounts must be positive and their exact sum must equal the transaction amount. MIXED requires at least two distinct tender methods. OUT transactions must have no tender allocations.

### sync_outbox

Durable queue containing aggregate type/ID, operation, creation time, retry count, and last error. A unique index prevents duplicate queued operations for the same aggregate and operation.

## Write invariants

- Currency uses integer rupiah (`Long`); never use Float or Double.
- Payment validation happens before writing.
- Transaction, payment allocations, and outbox record commit inside one Room transaction. Either all commit or none do.
- A transaction is considered locally saved before any network request.
- The outbox row remains until the remote operation is acknowledged.
- Remote retries must be idempotent and use the stable transaction ID.
- Timestamps are UTC epoch milliseconds; format using device locale/time zone.
- Preserve valid imported IDs; otherwise create deterministic migration IDs and retain source IDs in import metadata.
- Never clear the local database implicitly during import.

## Schema version

The current development schema remains version 1 because this foundation has not been released to users with persistent production data. The normalized allocation table is being added before the first distributable database version. Once a version is released, every schema change must include an explicit Room migration and migration tests. Never use destructive migration as a shortcut.

Room schema export is configured under `app/schemas`; generated snapshots must be committed as soon as the first baseline schema is produced.
