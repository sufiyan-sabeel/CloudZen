# Third-party components

CloudZen is built from other people's work. This file lists what is bundled or
downloaded, under which licence, and where the source lives.

## Bundled in the APK

| Component | Files | Licence | Source |
|---|---|---|---|
| proot | `app/src/main/jniLibs/arm64-v8a/libproot.so`, `libproot-loader.so` | GPL-2.0 | https://github.com/termux/proot |
| libtalloc | `app/src/main/jniLibs/arm64-v8a/libtalloc.so` | LGPL-3.0 | https://github.com/termux/proot (bundled dependency) |
| libandroid-shmem | `app/src/main/jniLibs/arm64-v8a/libandroid-shmem.so` | Apache-2.0 | https://github.com/termux/libandroid-shmem |
| CA bundle | `app/src/main/assets/cacert.pem` | Mozilla Public License 2.0 | https://curl.se/ca/cacert.pem |

**GPL-2.0 obligation.** `libproot.so` is distributed under GPL-2.0. CloudZen
ships it unmodified. The corresponding source code is available from the Termux
project at the URL above, and a written offer to supply it accompanies every
release. If you redistribute CloudZen, you must keep that offer available.

## Downloaded by the app at first launch

| Component | Licence | Source |
|---|---|---|
| Ubuntu Base 24.04 (arm64 rootfs) | Ubuntu and third-party licences | https://cdimage.ubuntu.com/ubuntu-base/releases/24.04/release/ |
| OpenCode (server binary, pinned to 1.19.4) | MIT | https://github.com/anomalyco/opencode |

CloudZen does not redistribute these; the app downloads them on the user's
device and they keep their own licences.

## Libraries linked at build time

Jetpack Compose (Apache-2.0), AndroidX (Apache-2.0), OkHttp (Apache-2.0),
kotlinx.coroutines and kotlinx.serialization (Apache-2.0), Coil (Apache-2.0),
Google Play Services Code Scanner (Google terms), JUnit (EPL-1.0, tests only).

## Fonts

Inter, Source Serif 4, Red Hat Display and JetBrains Mono, all under the SIL
Open Font License 1.1.

## Desktop application (`desktop/`)

| Component | Licence |
|---|---|
| JetBrains Compose Multiplatform (Desktop) | Apache-2.0 |
| JavaFX 21 (base, graphics, controls, media, web, swing) | GPL-2.0 with the Classpath Exception |
| JediTerm (terminal widget) | LGPL-3.0 |
| pty4j | EPL-2.0 |
| Apache PDFBox | Apache-2.0 |
| JNA | Apache-2.0 / LGPL-2.1 |
| zxing core | Apache-2.0 |
| sqlite-jdbc (Xerial) | Apache-2.0 |
| dbus-java | MIT |
| OkHttp, kotlinx-coroutines, kotlinx-serialization | Apache-2.0 |

JavaFX ships per platform and is bundled into each installer by jpackage.

## Upstream applications

CloudZen is a derivative of cl0udly-mobile and cl0udly-desktop, both MIT
licensed, Copyright (c) 2026 mistqkw:

  - https://github.com/mistqkw/cl0udly-mobile
  - https://github.com/mistqkw/cl0udly-desktop

See `NOTICE`.
