# CloudZen

**AI workspace. Anywhere.**

CloudZen runs a full OpenCode server on your Android phone: it unpacks Ubuntu
24.04 inside proot (no root), starts `opencode serve` on the device, and gives
it a touch-first app. The agent writes and runs code, builds pages you can open
straight away, answers with charts, and can act on the phone itself.

> **CloudZen is an independent derivative of [cl0udly-mobile](https://github.com/mistqkw/cl0udly-mobile)**
> (MIT, © 2026 mistqkw). It is not affiliated with that project, with OpenCode,
> or with Termux. See [`NOTICE`](NOTICE) and [`THIRD-PARTY.md`](THIRD-PARTY.md).

## Status

`0.1.0` — rebrand complete (package, icon, strings, updater, deep links,
attribution). Feature work continues on top of the upstream implementation.
See [`CHANGELOG.md`](CHANGELOG.md).

## What it does

- **A coding agent on the phone.** OpenCode runs in a Linux container on the
  device; files and commands live there, not on a server.
- **Any model.** OpenCode Zen, GitHub Copilot, a key for any provider OpenCode
  supports, or your own endpoint (Ollama, vLLM, LM Studio, anything speaking the
  OpenAI or Anthropic API). No "free and unlimited" claims anywhere in the app.
- **Review what changed.** Every command, diff and thought is one tap away;
  after a task you keep or undo each edited file.
- **Agents and skills.** Helpers with their own role and model run as subagents.
  Skills are ordinary `SKILL.md` folders, so skills from other tools import
  as-is.
- **GitHub.** Device-code sign-in; clone, commit, push, open pull requests.
- **Memory.** The agent keeps what it learns in markdown files you can read and
  edit.
- **Phone tools.** Notifications, reminders, alarms, clipboard, camera,
  location, Downloads and Share, through an MCP server the app gives the agent.
  Every tool can be switched off.
- **Your computer.** Scan a QR code to connect to OpenCode on a computer on the
  same network; chats and memory move between the two.
- **Backup.** Export conversations, skills and memory; restore with an
  overwrite warning.

## Install

1. Download the APK for your device from Releases.
2. Android asks you to allow installs from this source.
3. On first launch the app downloads Ubuntu Base and OpenCode, so it needs
   internet and free storage (a few GB).

| Device | Build | What you get |
|---|---|---|
| Android 8+, arm64 | `CloudZen-<version>.apk` | The full app with its own server on the phone |
| Android, 32-bit (armv7) | `CloudZen-<version>-armv7.apk.zip` | Connects to OpenCode on a computer; no local server |

**Architecture matters.** proot and the OpenCode binary are arm64 only. On
armv7 the app is a remote client by design, and it says so instead of failing
later.

## Build

Requires **JDK 21** and the Android SDK with **platform 37**, **build-tools
37.0.0** and **platform-tools**.

```
./gradlew :app:assembleDebug
```

Release builds run on GitHub Actions when a `v*` tag is pushed
(`.github/workflows/release.yml`). Signing keys are never committed — see the
workflow for the secret it expects.

`targetSdk` is **28 on purpose**: from API 29 Android forbids executing binaries
from the app data directory, and proot needs that (Termux does the same). That
is also why CloudZen ships as an APK and not through Google Play.

## Architecture

```
app/src/main/java/com/sabeel/cloudzen/
  runtime/   downloads and unpacks the rootfs and OpenCode, runs them through proot;
             ServerService is the foreground service that keeps the server alive
  api/       REST + SSE client for OpenCode 1.x
  data/      chat state, model catalog, usage, memory, skills, GitHub sign-in,
             the phone MCP server, translations, backup, updates
  ui/        the Compose app: screens/, components/, theme/
```

More detail in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Licence

MIT — see [`LICENSE`](LICENSE). The original copyright notice is kept, as the
licence requires. Bundled GPL/LGPL binaries and their source are described in
[`THIRD-PARTY.md`](THIRD-PARTY.md).
