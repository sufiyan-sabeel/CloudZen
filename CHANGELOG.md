# Changelog

## 1.0.0-beta.2 — 2026-12-12

### Changed
- New app icon: the CloudZen mark, a cloud with a brain inside, on every
  platform (Android adaptive icon with a themed-icon layer, and the desktop
  `.png`, `.ico` and `.icns`).
- The launcher icon picker now offers one icon instead of three colour variants.
- Android cold start shows the CloudZen robot artwork before the app draws.
- Android version `1.0.0-beta.2` (versionCode 3).

## 1.0.0-beta.1 — 2026-12-11

First release with both apps in one repository and one release.

### Added
- `desktop/`: CloudZen for Linux, Windows and macOS (Compose Desktop, 87 Kotlin
  files), rebranded from cl0udly-desktop 0.0.1-beta-5.
- One `v*` tag now publishes Android, Linux, Windows and both macOS builds.
- Desktop icons (png, ico, icns) drawn for CloudZen.

### Changed
- Android version `1.0.0-beta.1` (versionCode 2).
- Android and desktop self-updaters read `sufiyan-sabeel/CloudZen` releases.
- Desktop package name, bundle id `app.cloudzen`, window title and install
  paths are CloudZen's.
- The launcher mark was redrawn with symmetric geometry.

### Unchanged from 0.1.0
- Package `com.sabeel.cloudzen`, deep links `cloudzen://`, no upstream vendor
  links, attribution in About, `NOTICE` and `THIRD-PARTY.md`.

### Not done yet
- Visual redesign and ten-destination navigation.
- Standalone terminal screen and developer dashboard.
- Security hardening: loopback-only network config, update-APK signature check,
  optional backup encryption.
