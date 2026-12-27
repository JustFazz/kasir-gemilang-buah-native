# Local database

Room database filename: `kasir-gemilang-buah.db`, stored in application-private internal storage. The singleton provider always uses the application context. No WebView, browser profile, or Chrome IndexedDB is involved.

## Transaction schema

| Field | Type | Meaning |
|---|---|---|
| id | TEXT / UUID | Stable globally unique transaction ID |
| amountRupiah | INTEGER / Long | Amount in whole rupiah |
| paymentMethod | TEXT | CASH, QRIS_1, QRIS_2, BANK, OUT, or MIXED |
| note | TEXT nullable | Description, especially for OUT |
| isVerified | INTEGER | Transfer verification state |
| occurredAtEpochMillis | INTEGER | Business event timestamp |
| updatedAtEpochMillis | INTEGER | Last local mutation timestamp |
| syncState | TEXT | PENDING, SYNCED, FAILED, or CONFLICT |

The initial Room schema also includes `sync_outbox`, a durable queue containing aggregate type/ID, operation, creation time, retry count, and last error. A unique index prevents duplicate queued operations for the same aggregate and operation.

## Write invariants

- Currency uses integer rupiah (`Long`); never use Float or Double.
- Transaction creation and outbox enqueue execute inside one Room transaction. Either both commit or neither commits.
- A transaction is considered locally saved before any network request.
- The outbox row must remain until the remote operation is acknowledged.
- Remote retries must be idempotent and use the stable transaction ID.
- Database creation uses app-private storage. Do not add destructive migration fallback.
- Timestamps are UTC epoch milliseconds; format using device locale/time zone.
- Preserve valid imported IDs; otherwise create deterministic migration IDs and retain source IDs in import metadata.
- Never clear the local database implicitly during import.

## Mixed payments

`MIXED` is reserved as a transaction-level method. The next schema stage must add normalized payment allocation rows (one row per tender/payment channel) and enforce that allocation totals equal the transaction total. Do not encode multiple tender amounts in a delimited string.

## Schema evolution

Room schema export is configured under `app/schemas`. Commit every generated schema snapshot. Every released schema change requires an explicit migration and migration tests; never use destructive migration as a shortcut.
