# CloudZen

<img src="docs/brand.png" width="240" alt="CloudZen: a robot running through clouds with code brackets">

**AI workspace. Anywhere.**

CloudZen runs a full OpenCode server on your own hardware: inside a proot
container on an Android phone, or as a desktop app on Linux, Windows and macOS.
The agent writes and runs code, builds pages you can open straight away, answers
with charts, and can act on the device it runs on.

> CloudZen is an independent derivative of
> [cl0udly-mobile](https://github.com/mistqkw/cl0udly-mobile) and
> [cl0udly-desktop](https://github.com/mistqkw/cl0udly-desktop), both MIT licensed,
> © 2026 mistqkw. It is not affiliated with those projects, with OpenCode, or
> with Termux. See [`NOTICE`](NOTICE) and [`THIRD-PARTY.md`](THIRD-PARTY.md).

## What is in this repository

| Folder | What it is | Docs |
|---|---|---|
| [`android/`](android) | The Android app: OpenCode in proot on the phone | [README](android/README-android.md) · [architecture](android/docs/ARCHITECTURE.md) |
| [`desktop/`](desktop) | The desktop app: same client, Compose Desktop for Linux, Windows and macOS | [README](desktop/README.md) |
| [`docs/`](docs) | Release notes for each version | |
| [`.github/workflows/`](.github/workflows) | Build and release pipelines | |

## Downloads

Every release carries all platforms from one tag:

| Platform | File |
|---|---|
| Android 8+, arm64 | `CloudZen-<tag>.apk` |
| Android 32-bit (armv7) | `CloudZen-<tag>-armv7.apk.zip` — remote client only, no local server |
| Linux x64 | `CloudZen-desktop-<tag>-linux-x64.tar.gz` |
| Windows x64 | `CloudZen-desktop-<tag>-windows-x64.msi` and `.zip` |
| macOS (Apple silicon) | `CloudZen-desktop-<tag>-macos-arm64.dmg` |
| macOS (Intel) | `CloudZen-desktop-<tag>-macos-x64.dmg` |

On the phone, the first launch downloads Ubuntu Base and OpenCode: it needs
internet and a few GB of free storage.

## Build locally

Both projects need **JDK 21**.

```bash
# Android (needs the Android SDK: platform 37, build-tools 37.0.0, platform-tools)
cd android && ./gradlew :app:assembleDebug

# Desktop (runs on the machine it is built on)
cd desktop && ./gradlew run
```

Release builds are made by GitHub Actions when a `v*` tag is pushed. The
workflows build and publish everything to that tag's release. Signing keys are
never committed — see `.github/workflows/release-android.yml` for the secret the
Android build expects.

`targetSdk` for Android is **28 on purpose**: from API 29 Android forbids
executing binaries from the app data directory, and proot needs that (Termux
does the same). That is also why CloudZen ships as an APK and not through
Google Play.

## Licence

MIT — see [`LICENSE`](LICENSE). The upstream copyright notices are kept, as the
licence requires. Bundled GPL/LGPL binaries and their source are described in
[`THIRD-PARTY.md`](THIRD-PARTY.md).
