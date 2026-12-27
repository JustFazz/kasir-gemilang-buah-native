# Local database

Room database filename will be assigned by the database provider in G1.

## Initial transaction schema

| Field | Type | Meaning |
|---|---|---|
| id | TEXT / UUID | Stable globally unique transaction ID |
| amountRupiah | INTEGER | Amount in whole rupiah |
| paymentMethod | TEXT | CASH, QRIS_1, QRIS_2, BANK, OUT, or MIXED |
| note | TEXT nullable | Description, especially for OUT |
| isVerified | INTEGER | Transfer verification state |
| occurredAtEpochMillis | INTEGER | Business event timestamp |
| updatedAtEpochMillis | INTEGER | Last local mutation timestamp |
| syncState | TEXT | PENDING, SYNCED, FAILED, or CONFLICT |

This is a foundation schema, not the final production schema. Mixed payments require normalized payment allocations, not multiple amounts encoded in one string. Future changes require explicit Room migrations and exported schema snapshots.

## Rules
- Use integer arithmetic for currency.
- Store timestamps as UTC epoch milliseconds; format for display with device locale/time zone.
- Preserve valid imported IDs; otherwise create deterministic migration IDs and retain source IDs in import metadata.
- Never clear the local database implicitly during import.
