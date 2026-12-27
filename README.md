# Kasir Gemilang Buah Native

Native Android successor to the [Kasir Gemilang Buah PWA](https://github.com/JustFazz/kasir-gemilang-buah).

## Goals
- Standalone Android app; no Chrome profile, browser storage, PWA, or WebView dependency.
- Local-first transactions in app-private SQLite via Room.
- Firebase Realtime Database synchronization with a local outbox and stable transaction IDs.
- Import/export bridge for the existing PWA.
- Kotlin UI and native printer integration planned.

## Status
**G0 foundation.** Includes Android/Gradle skeleton, minimal Compose screen, Room schema foundation, architecture/migration notes, and GitHub Actions. Transaction workflows, Firebase auth/sync, import UI, and printing are not implemented yet.

## Build
Requires JDK 17, Android SDK 36, Gradle 8.13.
~~~
gradle assembleDebug
~~~
APK: app/build/outputs/apk/debug/app-debug.apk

## Android target
- Application ID: id.justfazz.kasir
- Minimum SDK: 26 (Android 8.0)
- Compile/target SDK: 36
- ABI: arm64-v8a

## Data isolation
The database will live in this application's private internal storage. Chrome cannot read it. Uninstalling normally removes local app data; implement and test backup/export and Firebase sync before relying on one installation as the only copy.

## Documentation
- [Architecture](docs/ARCHITECTURE.md)
- [Database](docs/DATABASE.md)
- [PWA migration](docs/MIGRATION.md)
- [Firebase sync protocol](docs/SYNC_PROTOCOL.md)

The PWA repository remains separate and unchanged. Migration uses a user-exported JSON backup, not direct access to Chrome's private IndexedDB.
