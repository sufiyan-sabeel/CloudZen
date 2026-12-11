# Changelog

All notable changes to CloudZen. The project starts from the upstream
cl0udly-mobile 0.0.3 codebase; versions before 0.1.0 are upstream releases and
are not listed here (see the upstream repository).

## 0.1.0 — 2026-12-08

First CloudZen release. Rebrand only: no feature was removed and no behaviour
was intentionally changed.

### Changed
- Application id and Kotlin package: `app.ocmobile` → `com.sabeel.cloudzen`.
  This is a clean break — CloudZen installs alongside cl0udly and does not
  upgrade it.
- App name, wordmark and About screen are CloudZen's own.
- Launcher icon: a new mark (cloud over a zen line) on graphite, paper and
  teal. The upstream cloud mascot icons and the icon looks that imitated other
  products (Claude, ChatGPT, Kimi, notebook, hairline) were removed.
- Self-updater now reads releases from `sabeel-sufiyan/CloudZen` and expects
  `CloudZen-<tag>.apk`; it no longer looks at the upstream repository.
- Deep-link scheme `cl0udly://connect` → `cloudzen://connect`, including the
  QR-pairing script in `tools/`.
- Upstream vendor links (website, Telegram channels) removed from the app.
- Internal file names: `cloudzen-brain.js`, `cloudzen-brain.json`,
  `cloudzen-theme:`, `cloudzen-memory-*.zip`.
- Theme style renamed `Theme.OpenCode` → `Theme.CloudZen`.
- Version reset to `0.1.0` (versionCode 1).

### Added
- `NOTICE`, `THIRD-PARTY.md` and an in-app attribution row: CloudZen is based
  on cl0udly by mistqkw, MIT licensed, not affiliated.
- `docs/ARCHITECTURE.md`, this changelog, and a clean release-notes folder.

### Removed
- Upstream marketing assets (`docs/readme`, `docs/screenshots`,
  `docs/banner.png`) and upstream release notes.

### Not yet done
- Visual redesign and the ten-destination navigation (Phase 3).
- Standalone terminal screen and developer dashboard (Phase 4).
- Security hardening listed in the audit: network-security-config pinned to
  loopback, update-APK signature check, optional backup encryption.
