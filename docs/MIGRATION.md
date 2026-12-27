# PWA to native migration

Source: [JustFazz/kasir-gemilang-buah](https://github.com/JustFazz/kasir-gemilang-buah).

The PWA changelog documents IndexedDB database CatatanTransaksiDB, CSV partial import/export, and full JSON backup/restore. Native migration uses explicit export/import. Android sandboxing intentionally prevents the native app from reading Chrome's private IndexedDB directly.

## Migration flow
1. In the PWA, export a full JSON backup using its existing backup feature.
2. Copy the JSON file to the Android device.
3. In the native app, select it through Android Storage Access Framework.
4. Parse and validate the entire file before writing.
5. Preview record count, date range, payment categories, duplicates, and validation errors.
6. Import transactionally. A failed import rolls back; existing native records are not deleted.
7. Preserve source IDs where possible and record import provenance for repeat-import safety.
8. Compare totals and counts before declaring migration complete.

CSV remains useful for partial exchange. JSON is preferred for full migration because it can preserve fields CSV may omit.

## Mapping
| PWA concept | Native concept |
|---|---|
| IndexedDB transaction | Room transaction entity |
| Cash | CASH |
| Transfer / QRIS | QRIS_1, QRIS_2, or BANK after source inspection |
| Out | OUT |
| Transfer verification | isVerified |
| PWA record ID | stable native ID or retained source ID |
| PWA timestamp | epoch milliseconds after format validation |

Do not assume JSON field names or date encoding from the changelog. Before implementing the parser, inspect the PWA export implementation and a representative backup. Never infer QRIS channel or mixed-payment allocations silently.

## Safety
- Preview before commit.
- Idempotent repeated import.
- No destructive replace by default.
- Report skipped, invalid, and duplicate records.
- Preserve source backup unchanged.
- Export a native backup before any future destructive migration.
