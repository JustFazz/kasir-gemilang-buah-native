# Architecture

## Runtime boundaries
The native application is an independent Android package. It does not load the PWA, use a WebView, register a Service Worker, or access Chrome IndexedDB/localStorage.

- Presentation: Jetpack Compose.
- Local persistence: Room over SQLite in app-private internal storage.
- Domain: transaction rules and validation (G1/G2).
- Synchronization: Firebase Authentication + Realtime Database via a local outbox (G4).
- Background work: WorkManager (planned).
- Hardware: Android Bluetooth/USB APIs for supported thermal printers (G5).

## Data ownership
A transaction is committed locally first. Network availability must not be required to record a sale. A later worker uploads pending records and records acknowledgement. UI code must not write directly to Firebase.

The local database is the operational source of truth for the device. Firebase is the shared synchronization layer for authorized users/devices, not a replacement for local persistence.

## Invariants
1. Amounts use integer rupiah (Long), never Float/Double.
2. Every transaction has a stable UUID generated before network requests.
3. Local write must succeed before the UI reports a transaction saved.
4. Upload retries are idempotent (same ID, same logical record).
5. Edits/deletes require explicit audit and conflict semantics.
6. No credentials, service-account keys, or production secrets in Git.

## Isolation and backup
App-private files are inaccessible to ordinary apps such as Chrome. Android automatic backup is disabled until a deliberate policy exists. Implement and test export/restore and cloud sync before treating one installation as the only data copy.

## Target
- Application ID: id.justfazz.kasir
- Minimum SDK: 26
- Compile/target SDK: 36
- Initial ABI: arm64-v8a
- Kotlin/JVM target: 17
