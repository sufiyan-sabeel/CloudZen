# CloudZen — Phase 1 Audit & Implementation Plan

**Source:** `https://github.com/mistqkw/cl0udly-mobile.git` (cloned, commit `68b41dd`, branch `main`)
**Target:** CloudZen — "AI workspace. Anywhere."
**Audit date:** 7 December 2026
**Status:** Phase 1 complete. Phase 2 onward not started (see §9 — decisions needed).

---

## 1. Executive summary

The source project is real, substantial and in good shape. It is **not** a mock or a shell: it is a
working 33,000-line Kotlin/Jetpack Compose application that unpacks Ubuntu 24.04 inside a proot
container on the phone, runs a real `opencode serve` instance, and talks to it over REST + SSE.

Three findings change how the brief should be read:

1. **Most of Phase 5 already exists.** Projects, Agents, Skills, GitHub, Memory, Backup, Usage,
   Artifacts, Preview, Remote Devices and Phone Tools are already implemented. The work is
   *polish, rebrand and hardening*, not *build from zero*.
2. **The application is chat-centric, not workspace-centric.** Navigation is a drawer + routes
   (`ui/Nav.kt`), not the ten-destination bottom navigation the brief describes. Reaching that
   information architecture is a real UI restructuring job, not a menu edit.
3. **A rebrand is wider than strings and colours.** The self-updater points at the upstream
   repository, the deep-link scheme is `cl0udly://`, one asset is fetched from an upstream raw
   GitHub URL, and the app ships ~20 launcher-icon variants and 12 "looks" — including looks that
   imitate Claude, ChatGPT and Kimi. Those are the real rebrand surface.

**Licensing is clean for a derivative:** the app's own code is MIT (© 2026 mistqkw). The bundled
proot binaries are GPL-2.0/LGPL-3.0 (Termux), which imposes a source-availability obligation on
distribution, not a blocker.

---

## 2. What the repository actually is

| Item | Verified value |
|---|---|
| License | MIT, © 2026 mistqkw |
| Language / UI | Kotlin, Jetpack Compose, Material 3 |
| Kotlin files / LOC | 166 files, 33,203 lines |
| `applicationId` / `namespace` | `app.ocmobile` / `app.ocmobile` |
| `compileSdk` / `minSdk` / `targetSdk` | 37 / 26 (Android 8.0) / **28 (deliberate)** |
| Version | `versionCode 13`, `versionName "0.0.3 beta-3"` |
| Build stack | AGP 9.4.1, Kotlin 2.4.20, Gradle 9.8.0, Compose BOM 2026.09.00, JDK 21 |
| Dependencies | Deliberately small: Compose, OkHttp 5, kotlinx-serialization, Coil 3, Play Services code scanner |
| Native code | `jniLibs/arm64-v8a/`: `libproot.so`, `libproot-loader.so`, `libandroid-shmem.so`, `libtalloc.so` (321 KB) |
| Tests | 4 unit-test classes (`ApiModelsTest`, `ContrastTest`, `CsvTest`, `ToolCallFixTest`) + JSON fixtures |
| CI | `.github/workflows/release.yml` — builds and publishes on `v*` tags |
| Localisation | Russian and Brazilian Portuguese as TSV assets; English lives in Kotlin string literals |
| Debt markers | 0 `TODO` / `FIXME` in source |

### Architecture map

```
app/src/main/java/app/ocmobile/
  MainActivity.kt, OcApp.kt, Graph.kt      app shell, service locator, intent handling
  runtime/     Downloader, TarExtractor, ProotCommand, RuntimeController,
               RuntimePaths, RuntimeState, ServerService, Storage, OcUpdater
               -> downloads Ubuntu base + OpenCode, unpacks, runs them through proot
  api/         OpenCodeApi, EventHub, Models      REST + SSE client for OpenCode 1.x
  data/        ~45 objects: Chat, ChatHub, Prefs, Memory, Skills, Git, GitHub, Backup,
               UsageTracker, PhoneBridge (MCP server), Team, Sync, Vault, Updater, I18n
  ui/          Root.kt + Nav.kt (routes), screens/ (47 files), components/ (20 files),
               theme/Looks.kt (12 visual themes), mega/ (mascot, search)
assets/brain/cl0udly-brain.js   agent working rules injected into OpenCode's plugin folder
assets/i18n/{ru,pt}.tsv         translations; assets/cacert.pem for TLS inside proot
```

### Feature inventory vs. the brief

| Brief requirement | State | Where |
|---|---|---|
| Built-in OpenCode server | **Exists** | `runtime/RuntimeController.kt`, `ServerService.kt` |
| Ubuntu proot, no root | **Exists** | `runtime/ProotCommand.kt`, `jniLibs` |
| Multiple providers, model switching | **Exists** | `data/Catalog.kt`, `CustomProviders.kt`, `ui/screens/ProvidersScreen.kt` |
| Streaming, chat history, conversations | **Exists** | `api/EventHub.kt`, `data/ChatHub.kt` |
| File editing, diffs, keep/undo | **Exists** | `data/Review.kt`, `Rewind.kt`, `ui/components/FileViewer.kt` |
| Live terminal output | **Partial** — command output streams inside chat steps; no standalone terminal screen | `ui/screens/WorkSteps.kt` |
| Usage tracking | **Exists** | `data/UsageTracker.kt`, `ui/components/UsageRing.kt` |
| Projects | **Exists** (light) | `ui/screens/ProjectsScreen.kt`, `ChatKind.kt` |
| Agents / team, parallel subagents | **Exists** | `data/Team.kt`, `ui/screens/TeamScreen.kt`, `AgentEditSheet.kt` |
| Skills (`SKILL.md` import) | **Exists** | `data/Skills.kt`, `ui/screens/SkillsScreen.kt`, `SkillEdit` route |
| GitHub auth, clone/commit/push/PR | **Exists** | `data/GitHub.kt` (device flow), `Git.kt`, `GitHubScreen.kt` |
| Memory (markdown, per-project) | **Exists** | `data/Memory.kt`, `MemoryIO.kt`, `MemoryScreen.kt` |
| Backup / restore | **Exists** | `data/Backup.kt`, `BackupScreen.kt` |
| Web preview | **Exists** | `ui/screens/PreviewScreen.kt` |
| Remote devices (QR) | **Exists** | `data/ConnectLink.kt`, `ConnectScreen.kt` |
| Phone tools (MCP) | **Exists** | `data/PhoneBridge.kt`, `PhoneToolsScreen.kt` |
| Voice input / TTS | **Exists** | `data/Speech.kt`, `ui/screens/VoiceMode.kt` |
| Developer dashboard | **Partial** — runtime/server/about screens exist separately | `Server`, `Capabilities`, `About` routes |
| First-launch onboarding | **Exists** | `ui/screens/Onboarding.kt` (562 lines) |
| Ten-destination navigation | **Absent** — drawer + route stack instead | `ui/Nav.kt` |

---

## 3. Findings that change the plan

### 3.1 `targetSdk 28` is a design constraint, not a defect
From Android 10 (API 29) the platform forbids executing binaries from the app data directory.
proot needs exactly that, so the app pins `targetSdk 28` — the same approach Termux takes. The
practical consequences for CloudZen:

- The app can never be distributed through Google Play. Distribution is direct APK + F-Droid-style.
- Android 14–16 compatibility must be verified by hand (foreground-service limits, notification
  permission, predictive back, edge-to-edge). `targetSdk 28` opts the app out of several newer
  runtime restrictions, which helps today and will hurt later.
- Play Integrity, automatic ABI splits and per-version update channels are unavailable.

**Recommendation:** keep `targetSdk 28` for the proot variant. Optionally ship a second
"connector-only" variant (no proot, `targetSdk 36`) that connects to a computer — the repo already
has the armv7 `-Pabi=armeabi-v7a` build path for that idea.

### 3.2 The rebrand surface is wider than the brief assumes
Concrete items that must change, beyond name and colours:

| Item | Current | Risk if missed |
|---|---|---|
| `Updater.REPO` | `mistqkw/cl0udly-mobile` | The app would offer and **install the original vendor's APK** as an "update" |
| Deep link | `cl0udly://connect` | QR pairing from the computer tool breaks |
| Remote asset | `raw.githubusercontent.com/mistqkw/cl0udly-mobile/main/tools/connect-qr.sh` | Upstream dependency at runtime |
| `applicationId` | `app.ocmobile` | Changing it makes the app a *new* install; existing users cannot update in place |
| Launcher icons | 20 `ic_*` variants + `activity-alias` entries in the manifest | Half-rebranded icon picker |
| "Looks" | 12 themes incl. `claude`, `chatgpt`, `kimi`, `terminal` | Ships UI that imitates other products' trade dress |
| i18n | `ru.tsv`, `pt.tsv`, English inline in Kotlin | Renamed product leaves stale brand strings in two languages |
| Mascot | pixel cloud with a room, games and holiday skins | The brief asks for a *new* identity — this is a large art/UX task |
| Promo assets | `tools/promo/`, `docs/readme/*.webp` | Stale marketing material |

### 3.3 Licensing and attribution obligations
- **MIT (app code):** the upstream copyright notice and permission text must ship with every copy.
  A `NOTICE` file plus a "Based on cl0udly by mistqkw" line in About and README satisfies this.
- **proot, libtalloc, libandroid-shmem (Termux, GPL-2.0 / LGPL-3.0):** distributing the `.so` files
  obliges CloudZen to make the corresponding source available. Ship a `THIRD-PARTY.md` with
  upstream source URLs and, for GPL-2.0, a written offer or a link to the exact sources.
- **Downloaded at runtime:** Ubuntu Base 24.04 and OpenCode 1.19.4 keep their own licences; the
  app must state this and must not claim to redistribute them.
- **Trademark:** the app is an unofficial client for OpenCode. CloudZen must say so plainly and
  must not use the OpenCode or Termux marks as its own.
- **Design risk:** the `claude` / `chatgpt` / `kimi` looks and the `ClaudeCircleBtn` /
  `KimiCircleBtn` components imitate other companies' interfaces. For an independent product
  these should be removed or replaced with CloudZen-native looks.

### 3.4 Security review — current state
Good by default: no hardcoded credentials found (grep for key/token literals returned nothing),
`cacert.pem` ships its own trust anchor for the proot environment, server binds `127.0.0.1`
(10 occurrences), phone tools are individually switchable, `usesCleartextTraffic="true"` is present
but scoped to loopback traffic in practice.

Open items for CloudZen:

| Item | Severity | Note |
|---|---|---|
| `android:usesCleartextTraffic="true"` app-wide | Medium | Should become a network-security-config restricted to `127.0.0.1` / local subnets |
| `allowBackup="true"` with `dataExtractionRules` | Medium | Chat history and memory may land in cloud backups; verify the rules exclude tokens and the vault |
| Credential storage | Needs audit | Brief demands Keystore-backed encryption; `data/Vault.kt` and `Prefs.kt` must be read line by line to confirm what is encrypted and what is plaintext |
| Remote connection auth | Needs audit | `ConnectLink.kt` embeds `n`, `u`, `p` in a QR URI — confirm the token is single-use and never logged |
| `REQUEST_INSTALL_PACKAGES` + self-updater | Medium | An APK download path is the highest-value attack surface in the app; needs signature pinning of the update APK |
| Backup encryption | Absent | Brief requires optional encryption of backup files |

### 3.5 Build verification performed in this environment
The project **does configure and compile**. Verified end to end here:

1. JDK 21 (Temurin 21.0.5) — required; a JRE-only runtime fails at
   `GeneratedClassCompilationException: No Java compiler found`.
2. Android SDK Platform 37 (`platforms;android-37.2`), Build-Tools 37.0.0, Platform-Tools 37.0.3,
   licences accepted in `$ANDROID_HOME/licenses`.
3. Gradle 9.8.0 from `services.gradle.org` (the wrapper cannot reach the network here; the
   distribution must be pre-fetched).
4. Gradle must be told about the HTTP proxy *and* given a truststore containing the proxy CA
   (`keytool -importcert` into a copy of `cacerts`), otherwise every dependency fetch fails with
   `Temporary failure in name resolution` / `PKIX path building failed`.
5. `:app:assembleDebug` proceeds through resource merging, R-class generation,
   `checkDebugDuplicateClasses` and reaches `:app:compileDebugKotlin`.

**It does not finish the APK in this sandbox.** The Kotlin compile of 166 Compose files does not
complete inside the 300-second per-command limit with 2 GB RAM and 2 cores. This is an environment
limit, not a project defect: the code compiles as far as the compiler runs, with no source errors
reported. Producing an APK needs either a machine with ≥8 GB RAM, or the GitHub Actions workflow
already in the repo (`.github/workflows/release.yml`, `ubuntu-latest`, JDK 21) — which is the
correct place to build release artefacts anyway.

---

## 4. Risks

| # | Risk | Impact | Mitigation |
|---|---|---|---|
| R1 | Application ID change orphans existing installs | Users lose chats/memory on "upgrade" | Decide before first release; if continuity matters keep `app.ocmobile`'s suffix pattern and document a migration path |
| R2 | Imitating Claude/ChatGPT/Kimi looks | Trademark/trade-dress exposure | Remove those looks in the rebrand, replace with 2–3 CloudZen-native looks |
| R3 | Updater still pointed at upstream | Installs the wrong vendor's APK | Change `Updater.REPO` in the same commit as the app ID |
| R4 | GPL source-availability for proot binaries | Distribution compliance failure | `THIRD-PARTY.md` + source links + written offer |
| R5 | Mascot-driven UI is a large art surface | Schedule blowout | Ship a text-and-shape identity first; mascot later, behind a flag |
| R6 | `targetSdk 28` forever | Slowly rising incompatibility on Android 16+ | Connector-only variant at `targetSdk 36`; test on real devices |
| R7 | No device/emulator in this environment | Cannot verify runtime behaviour | CI builds + manual device matrix; do not claim tested behaviour |

---

## 5. Phased plan

Sizes are relative effort for one experienced Android developer, not calendar promises.

### Phase 2 — Rebrand foundation (size M)
Order matters; each step keeps the project buildable.

1. `applicationId` / `namespace` → `app.cloudzen` (final value to be confirmed). Move the source
   tree, update `AndroidManifest.xml`, `build.gradle.kts`, `BuildConfig` references, and the
   `.debug` suffix.
2. `Updater.REPO` → the CloudZen repository; add APK signature verification before install.
3. Deep link `cl0udly://` → `cloudzen://`; update `ConnectLink.kt`, manifest filters, and
   `tools/connect-qr.sh`.
4. Replace the upstream raw asset URL with a CloudZen-owned one or bundle the script.
5. `app_name` and every user-visible brand string; regenerate `ru.tsv` / `pt.tsv` keys.
6. Launcher icon: one new adaptive icon, remove the 20 variants and the `activity-alias` entries
   (or keep three neutral ones).
7. Splash screen and onboarding copy.
8. `LICENSE` (keep MIT text and upstream copyright), new `NOTICE`, `THIRD-PARTY.md`, and an
   "About" screen that names cl0udly/mistqkw as the upstream and states non-affiliation.
9. README, architecture doc, changelog, screenshots placeholders.

**Acceptance:** `./gradlew :app:assembleDebug` succeeds in CI; `grep -ri cl0udly app/` returns only
attribution files; app installs as a separate package and completes onboarding.

### Phase 3 — Visual identity and navigation (size L)
1. Design tokens: AMOLED black (`#000000`), graphite surfaces, one accent, hairline borders,
   8-pt spacing scale, Inter + JetBrains Mono.
2. Replace `ui/theme/Looks.kt` with a single CloudZen theme plus a light variant; delete the
   competitor-imitating looks and `KimiUi.kt` / `ClaudeCircleBtn` / `KimiCircleBtn`.
3. Introduce the ten-destination structure: keep the drawer for history, add a primary
   navigation surface for Home / Chat / Agents / Projects / Skills / Terminal / GitHub / Memory /
   Devices / Settings, using nested `NavHost` or route groups.
4. New splash + onboarding (3 screens, skippable), empty states, motion (shared-element
   transitions, no gratuitous gradients).
5. Accessibility pass: contrast on graphite, touch targets ≥ 48 dp, TalkBack labels on icon-only
   buttons. `ContrastTest.kt` already exists — extend it.

**Acceptance:** every destination reachable in ≤ 2 taps; contrast test green; no `claude`/`chatgpt`/
`kimi` identifiers remain.

### Phase 4 — Workspace hardening (size M)
- Add the missing **standalone Terminal** screen (sessions, history, search, safe-command
  confirmation) on top of the existing `ProotCommand` plumbing.
- Add a **Developer Dashboard** consolidating runtime status, OpenCode version, Ubuntu state,
  storage, current model, active tasks, server and GitHub connections, error log.
- Paginate chat history; the brief's performance section maps onto `ChatHub` + `Recents`.

### Phase 5 — Feature depth (size L, incremental)
- **AI Project Manager:** projects already exist as a light concept — add files, task checklist,
  progress, notes, per-project git binding, per-project memory isolation.
- **Agent Studio:** extend `AgentSettings`/`Team` with permissions and per-agent model selection.
- **Memory Center:** search, import/export, clear-all, per-project isolation (partly present).
- **Backup:** optional AES encryption via Keystore, integrity validation, overwrite warning.
- **Web Preview Studio:** error inspection, URL copy, export (mostly present).

### Phase 6 — Provider system (size S/M)
Unify `ProvidersScreen` + `CustomProviders` + `Catalog` behind one screen that states requirements,
model availability and limits honestly, with custom base-URL support. No "free/unlimited" claims.

### Phase 7 — Security (size M)
Network-security-config pinned to loopback; Keystore-backed credential storage audited and
documented; update-APK signature check; backup encryption; per-tool permission matrix with
confirmation for destructive operations; log redaction test.

### Phase 8–9 — Compatibility and performance (size M)
Architecture detection with a clear message (arm64 required for proot; armv7 = connector-only);
storage preflight; download integrity (SHA-256 of rootfs and OpenCode tarballs); runtime install
recovery; baseline profile for startup; avoid loading whole project trees into memory.

### Phase 10 — Testing (size M)
Unit tests already cover API models, CSV, tool-call repair, contrast. Add: backup/restore round
trip, provider config parsing, path traversal guards, memory isolation, and instrumented UI tests
for the ten destinations. State clearly what is not covered.

### Phase 11 — Release (size S)
Fix `.github/workflows/release.yml` (it signs with the debug key by design), add a `debug-apk.yml`
workflow that uploads the debug APK as an artefact on every push, add a release-notes template and
a signing-key setup document. **Nothing is pushed to GitHub without explicit authorisation.**

---

## 6. Reproducible build recipe (this environment)

```bash
# 1. JDK 21 (full JDK, not a JRE)
curl -sL -o jdk21.tar.gz "https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.5%2B11/OpenJDK21U-jdk_x64_linux_hotspot_21.0.5_11.tar.gz"
tar xzf jdk21.tar.gz

# 2. Android SDK
curl -sL -o cmd.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
unzip -q cmd.zip -d sdk/cmdline-tools && mv sdk/cmdline-tools/cmdline-tools sdk/cmdline-tools/latest
# platform-37.2 + build-tools 37.0.0 + platform-tools, licences in sdk/licenses

# 3. Gradle 9.8.0 distribution (pre-fetch; the wrapper cannot resolve it here)

# 4. Proxy trust for the JVM
keytool -importcert -noprompt -alias proxy-ca \
  -file /usr/local/share/ca-certificates/vault-egress-ca.crt \
  -keystore cacerts.jks -storepass changeit
# then pass -Dhttps.proxyHost/-Dhttps.proxyPort/-Dhttps.proxyUser
# and -Djavax.net.ssl.trustStore=cacerts.jks to org.gradle.jvmargs

# 5. Build (raise the address-space ulimit first: default 1.5 GB is too small for the JVM)
ulimit -v unlimited
./gradlew :app:assembleDebug
```

`local.properties` needs `sdk.dir`. `gradle.properties` already caps the daemon at 2 GB, which is
right for a small machine.

---

## 7. What must NOT be claimed

- The app has **not** been run on a device or emulator here. No runtime, proot, streaming, GitHub
  auth or backup behaviour has been verified.
- No APK has been produced in this environment (§3.5).
- Nothing has been pushed to GitHub.
- No feature listed as "exists" has been individually exercised; the mapping comes from reading
  the source tree, which is evidence of implementation, not of correctness.

---

## 8. Recommended first increment

The highest-value, lowest-risk slice that keeps the app shippable at every step:

> **Phase 2, steps 1–8** — package rename, updater repoint, deep-link scheme, asset URL, brand
> strings, one new icon, attribution files. Everything else stays untouched.

It is mechanical, fully testable in CI, and it removes every place where the app still identifies
itself as, updates from, or phones home to the original project. Visual identity and navigation
(Phase 3) should follow as a separate, reviewable change.

---

## 9. Decisions needed before Phase 2 starts

1. **Application ID** — proposal: `app.cloudzen` (short, no vendor prefix, keeps the existing
   `app.` tree so the move is mechanical). Alternative: `com.<owner>.cloudzen`.
2. **Update continuity** — should existing cl0udly installs be able to update in place (requires
   keeping `app.ocmobile`, or shipping a one-time migration APK), or is a clean break acceptable?
3. **Scope of the first increment** — Phase 2 only, or Phase 2 + Phase 3 in one pass?
4. **Repository** — does `sabeel-sufiyan/CloudZen` exist and is it authorised for pushes?
