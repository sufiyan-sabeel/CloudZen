# CloudZen Desktop

The same OpenCode client as the phone, as a desktop application for Linux,
Windows and macOS: a chat with the agent, a real terminal, a browser preview for
what the agent builds, and the QR code the phone scans to pair with this
machine.

It is Compose Desktop (JVM 21). Nothing is installed system-wide.

> CloudZen Desktop is an independent derivative of
> [cl0udly-desktop](https://github.com/mistqkw/cl0udly-desktop) (MIT,
> © 2026 mistqkw). See the repository [`NOTICE`](../NOTICE).

## Install

Download the build for your system from [Releases](../../releases):

| System | File |
|---|---|
| Linux x64 | `CloudZen-desktop-<tag>-linux-x64.tar.gz` |
| Windows x64 | `CloudZen-desktop-<tag>-windows-x64.msi` (or the portable `.zip`) |
| macOS Apple silicon | `CloudZen-desktop-<tag>-macos-arm64.dmg` |
| macOS Intel | `CloudZen-desktop-<tag>-macos-x64.dmg` |

The builds are unsigned. macOS: right-click the app → Open the first time.
Windows: More info → Run anyway.

On Linux you can also let the script install the latest release into
`~/.local/share/cloudzen-app` with a menu entry:

```bash
curl -fsSL https://raw.githubusercontent.com/sufiyan-sabeel/CloudZen/main/desktop/get.sh | bash
```

## Run from source

```bash
cd desktop
./gradlew run          # JDK 21 required
```

`./dev.sh` does the same with a few development flags.

## Build installers

```bash
./gradlew packageDmg        # macOS
./gradlew packageMsi        # Windows
./gradlew createDistributable   # any system, portable app image
```

`createDistributable` writes to `build/compose/binaries/main/app/CloudZen`.

CI builds all four platforms on every `v*` tag
(`.github/workflows/release-desktop.yml`).

## What it talks to

The desktop app is a client. It connects to an OpenCode server: one running on
this machine, one on your phone over the network, or one you start yourself.
Chats, memory and project files stay on the machine you point it at.

## Licence

MIT — see the repository [`LICENSE`](../LICENSE). Third-party components are
listed in [`THIRD-PARTY.md`](../THIRD-PARTY.md).
