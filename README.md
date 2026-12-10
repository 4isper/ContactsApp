# ContactsApp

[![CI](https://github.com/4isper/ContactsApp/actions/workflows/ci.yml/badge.svg)](https://github.com/4isper/ContactsApp/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

A contacts app for Android that keeps everything on the phone: the manifest has **no `INTERNET` permission**, so contacts cannot leave the device even in principle. No account, no ads, no analytics, no sync service. Kotlin and Jetpack Compose, one codebase for phones, foldables and tablets, 249 languages (English plus 248 translations).

**Download:** [RuStore](https://www.rustore.ru/catalog/app/com.m4isper.contactsapp) · [APKPure](https://apkpure.com/p/com.m4isper.contactsapp) — Android 8.0 (API 26) or newer.

[Why](#why-this-app) · [Features](#features) · [Architecture](#architecture) · [Stack](#stack) · [Permissions](#permissions) · [Build & verify](#build--verify) · [Coverage](#coverage) · [License](#license)

| Fold, dark theme | Phone, light theme, details |
|---|---|
| ![Fold dark](docs/screenshots/fold-dark.png) | ![Phone light details](docs/screenshots/phone-light-details.png) |

## Why this app

- **No network capability.** `INTERNET` is absent from the manifest — not a promise to behave, a permission the app does not hold. There is nothing to opt out of.
- **Contacts stay in the system address book.** Everything is read and written through `ContactsContract`, never copied into an app-private database: contacts survive reinstalling the app and remain available to the dialer and to any other app you allow.
- **No account, no first-run wizard, no telemetry.** Nothing to sign up for.
- **Open source.** Apache 2.0 — read it, build it, fork it.

## Features

**List** — search across names (including phonetic variants of given, family, middle, prefix and suffix), phones, emails, companies, addresses, notes and labels; alphabetical sections with a tappable letter index; favorites, group and account filters; pull to refresh; multi-select for batch delete with undo, vCard sharing and adding to a group.

**Details** — every field the provider stores: phones, emails, instant messengers, structured addresses, websites, company, note, birthday, nickname, relations, events, account and labels; call (with confirmation), SMS, email, map and copy actions; add to calendar; share as vCard, text or QR code.

**Editor** — structured names with phonetics, a typed row for every field with drag handles and custom labels, a photo from the gallery or the camera with cropping, a group picker limited to the contact's account with inline group creation, validation and normalization of values, an unsaved-changes guard and a warning about a likely duplicate.

**Groups and duplicates** — create, rename, merge and delete labels, with member counts and account ownership; duplicate detection by normalized phone, email or name, merging into a chosen primary contact and reversible afterwards.

**Import, export, QR** — `.vcf` import with a preview of duplicates and invalid entries, export of the selected contacts, and QR codes in both directions: show a contact, or scan one into the same preview.

**Recents** — the contacts you last called or messaged, taken from the device's call and message log.

**Widgets and reminders** — five Glance widgets (favorites, a single contact, a group, quick dial, upcoming birthdays) and a daily notification for birthdays and events, restored after a reboot.

**Privacy and app lock** — PIN lock (PBKDF2-HMAC-SHA256 with a random salt, attempt budget), optional biometric unlock, `FLAG_SECURE` to hide the app in the recents list.

**Adaptive layout** — a navigation rail from medium width, list-detail panes on tablets and foldables, forms capped to a readable column, Material You dynamic color, light and dark themes.

**Settings** — theme, dynamic color, contact photos, app language, sorting, name format, list density, favorites first, default account, reminders, app lock, reset, and an About section with the developer address, the privacy policy, the source code and the licences.

## Architecture

Multi-module Clean Architecture with a build-enforced dependency rule — `:domain` (pure JVM) ← `:data` (android-library) ← `:app`:

```
ContactsApp/
├── domain/   # pure models, repository interfaces, use cases, ports (+ fast JVM tests)
├── data/     # ContactsContract sources (datasource/read/, datasource/write/), repositories, vCard codec
└── app/      # presentation/, di/, ui/
    ├── presentation/   # screens, ViewModels, UiState (contacts/, details/, editor/, groups/, duplicates/,
    │                   # settings/, reminders/, recents/, import/, widget/, navigation/, intent/;
    │                   # shared helpers in common/: permissions/, call/, share/, calendar/, format/,
    │                   # account/, groups/)
    ├── di/             # Metro dependency graph (needs :data on classpath for codegen)
    └── ui/             # design system: theme tokens + components + adaptive layout helpers
```

- **DI — Metro** (compile-time, no KSP/KAPT) instead of Hilt: smaller generated code, faster builds.
- **Navigation — Navigation 3** (`NavDisplay` + `NavBackStack`) with Material adaptive `ListDetailSceneStrategy` for tablets/foldables, a `NavigationRail` for the top-level destinations from medium width up, and custom slide/fade transition specs.
- **State** — single `UiState` + sealed `Loadable<T>` (Loading/Empty/Content/Error) per screen.
- **Paging** — the list is read page by page, so the first rows appear immediately on a large base.
- **vCard** — parsing and building .vcf live in `:data` behind the `VCardCodec` port from `:domain`, so presentation knows nothing about the format and the UI gets finished text (share/export) or contact forms (import); the port's methods are suspend, so a large file never parses or builds on the main thread; photos, categories, grouped fields, quoted-printable values and structured addresses are supported.
- **Background work** — AlarmManager for reminders and Glance home-screen widgets: both take repositories from the application graph and run without launching the UI.
- **Static analysis** — Detekt + ktlint applied to every module (`detekt`, `ktlintCheck`).

## Stack

Versions below are a snapshot; the source of truth is `gradle/libs.versions.toml`.

| Library | Version |
|---|---|
| Kotlin / AGP / Gradle | 2.5.0 / 9.5.3 / 9.9.3 |
| Compose BOM / compileSdk / minSdk | 2026.12.00 / 37.1 / 26 |
| Metro DI | 1.6.1 |
| Navigation3 / Adaptive | 1.2.2 / 1.4.0-alpha03 |
| Coil / DataStore / kotlinx.serialization | 3.7.0 / 1.3.0 / 1.13.0 |
| ZXing core (QR encoding) | 3.5.4 |
| zxing-android-embedded (QR scanning) | 4.3.0 |
| Detekt / ktlint-gradle | 2.0.0-alpha.7 / 15.0.0 |

## Permissions

No `INTERNET`, no `ACCESS_NETWORK_STATE` — the app cannot open a socket at all.

| Permission | Why |
|---|---|
| `READ_CONTACTS` | read the contact list |
| `WRITE_CONTACTS` | create, edit, delete and merge contacts |
| `CALL_PHONE` | direct calls, with a dialer fallback |
| `READ_SYNC_SETTINGS`, `READ_SYNC_STATS` | the sync state shown on the account filter |
| `POST_NOTIFICATIONS` | birthday and event reminders on Android 13+ |
| `RECEIVE_BOOT_COMPLETED` | restoring reminders after a reboot |
| `VIBRATE` | haptics on row actions, undo and the editor |
| `CAMERA` | scanning a contact QR code |

The camera is an optional hardware feature (`android.hardware.camera.any`, `required=false`), so devices without one can still install the app.

## Build & verify

Requires JDK 21 and the Android SDK for `compileSdk` 37; open the project in Android Studio or use the Gradle wrapper.

```bash
./gradlew :app:assembleDebug          # debug APK
./gradlew :domain:test :data:testDebugUnitTest :app:testDebugUnitTest  # 955 unit tests
./gradlew :app:connectedDebugAndroidTest  # 182 instrumented tests (needs a running emulator)
./gradlew detekt ktlintCheck          # static analysis, all modules
```

`LargeListPerformanceTest` is opt-in (`-Pandroid.testInstrumentationRunnerArguments.contacts.perf=true`); in a normal run its unsatisfied assumption is reported as a failure, so drop it with `-Pandroid.testInstrumentationRunnerArguments.notClass=com.m4isper.contactsapp.data.LargeListPerformanceTest`.

### Coverage

Two reports cover different halves of the suite, because Kover sees only JVM tests and instrumented tests run on a device:

```bash
# Unit tests (Kover): app + data + domain -> build/reports/kover/html
./gradlew koverXmlReport koverHtmlReport

# Instrumented tests (JaCoCo on the device), merged across modules ->
# build/reports/coverage/instrumented/index.html
./gradlew instrumentedCoverageReport \
  -Pandroid.testInstrumentationRunnerArguments.notClass=com.m4isper.contactsapp.data.LargeListPerformanceTest
```

`instrumentedCoverageReport` depends on `:app:createDebugAndroidTestCoverageReport`, so it runs the whole connected suite first (about six minutes on an emulator) and then merges the execution data with the class files of all three modules. The per-module AGP report (`app/build/reports/coverage/androidTest/debug/connected`) only includes `app` classes; the merged task is the one to read when the data layer matters.

## License

Copyright 2026 4isper. Licensed under the [Apache License, Version 2.0](LICENSE); see [NOTICE](NOTICE) for attribution. The name and the icon are not covered by the license (section 6).
