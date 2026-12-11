# Architecture

CloudZen is a single-module Android app. One activity, one service, Compose for
all UI, and a Linux container underneath.

```
MainActivity ── Compose UI ── Graph (service locator)
                    │
                    ├── api/      OpenCodeApi + EventHub  ── HTTP/SSE ──┐
                    ├── data/     state objects (chat, memory, prefs)   │
                    └── runtime/  RuntimeController, ServerService      │
                                        │                               │
                                        ▼                               │
                              proot + Ubuntu 24.04 rootfs               │
                                        │                               │
                                        └──── opencode serve :4096 ─────┘
                                              (127.0.0.1 only)
```

## Modules

### `runtime/` — the container
- `RuntimeController` downloads the Ubuntu Base tarball and the OpenCode
  binary, verifies them, unpacks into app storage and starts `opencode serve`
  through `proot` (`ProotCommand`). OpenCode is pinned to `OC_VERSION`.
- `ServerService` is a foreground service; it keeps the server alive while the
  app is in the background and restarts it after Android kills the process.
- `TarExtractor`, `Downloader`, `Storage`, `RuntimePaths`, `RuntimeState`
  handle the mechanics; `OcUpdater` updates the OpenCode binary without
  reinstalling the app.

The container runs unprivileged. Nothing requires root, and nothing is
installed system-wide.

### `api/` — talking to OpenCode
`OpenCodeApi` is a REST client; `EventHub` consumes the SSE stream and turns it
into a flow the UI collects. `Models` holds the serialised shapes and is the
part covered by unit tests (`ApiModelsTest`).

### `data/` — application state
Plain Kotlin objects with flows, no DI framework.
- Chat: `Chat`, `ChatHub`, `ChatKind`, `Timeline`, `Review`, `Rewind`
- Models and providers: `Catalog`, `CustomProviders`, `FreeModels`, `Limits`
- Agent: `Persona`, `Team`, `AgentSettings`, `Skills`, `Memory`, `MemoryIO`
- Platform: `Git`, `GitHub`, `PhoneBridge` (MCP server), `Scheduler`,
  `LiveNotify`, `Speech`, `Backup`, `Updater`, `Vault`, `Prefs`
- `I18n` reads `assets/i18n/*.tsv`; keys are the English source strings.

### `ui/` — Compose
- `Root.kt` renders the current `Route` (`Nav.kt`) inside a navigation stack.
- `screens/` one file per destination; `components/` shared pieces (markdown,
  code, charts, composer, file viewer, diff).
- `theme/` colours, typography, the `Look` abstraction and `AppIcons`.

## Data and privacy

- The server binds to `127.0.0.1`. Remote connections require the pairing code
  in `ConnectLink` (QR), not an open port.
- Chats, memory and project files live in app storage. Backup exports them to a
  user-chosen location.
- Credentials for model providers and GitHub are stored through `Vault`; they
  are never written to logs. **Open item:** confirm Keystore-backed encryption
  covers every secret path (tracked in the audit, §3.4).

## Build constraints

- `targetSdk = 28` is required for `exec` from the app data directory (proot).
  This also rules out Play distribution.
- `jniLibs.useLegacyPackaging = true` so the `.so` files are extracted and can
  be executed.
- `abiFilters` defaults to `arm64-v8a`; `-Pabi=armeabi-v7a` builds the
  connector-only variant.
