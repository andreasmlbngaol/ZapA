<div align="center">

# ZapA

**A native WhatsApp desktop client that runs on your own machine.**

[![Kotlin Toolchain](https://img.shields.io/badge/Kotlin_Toolchain-0.15.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose-M3%20Expressive-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![JVM](https://img.shields.io/badge/JVM-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![JNA](https://img.shields.io/badge/JNA-5.18.1-4E9A06?style=for-the-badge)](https://github.com/java-native-access/jna)
[![Rust](https://img.shields.io/badge/Rust-Edition%202024-000000?style=for-the-badge&logo=rust&logoColor=white)](https://www.rust-lang.org/)  
[![SQLCipher](https://img.shields.io/badge/SQLCipher-Encrypted-2E7D32?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.zetetic.net/sqlcipher/)
[![Linux](https://img.shields.io/badge/Linux-x86__64%20.deb-25D366?style=for-the-badge&logo=linux&logoColor=white)](../../releases/latest)
[![Windows](https://img.shields.io/badge/Windows-x86__64%20.msi-0078D6?style=for-the-badge&logo=windows&logoColor=white)](../../releases/latest)
[![Release](https://img.shields.io/github/v/release/andreasmlbngaol/ZapA?style=for-the-badge&color=blue)](../../releases)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-yellow?style=for-the-badge&logo=opensourceinitiative&logoColor=white)](./LICENSE)

<img src="docs/images/hero.png" alt="ZapA main chat window" width="900">

</div>

ZapA is a native WhatsApp client for Linux and Windows. Chats, messages, media, and calls run locally on your machine through the [ZapFast (`zap-m3`)](https://github.com/andreasmlbngaol/zap-m3) Rust engine. No browser engine, no telemetry, no third-party server, and no automation.

ZapFast handles the protocol, encrypted archive, media, VoIP, notifications, and tray. ZapA wraps all of that in a Material 3 Expressive Compose Desktop interface over a small in-process C-ABI bridge.

## What it does

- **Chats, groups, and communities.** Direct messages, groups, broadcast lists, and communities with pins, archives, mute, drafts, unread counts, and search.
- **Formatting and replies.** WhatsApp markup with clickable links, replies, inline reactions, edits, deletes, forwarding, starring, `@` mentions, and inline `:emoji` search.
- **Contacts and phone numbers.** Click shared contact cards (`vCard`) to view numbers and start a chat or call. Click phone numbers in messages to message, call, or copy inside ZapA instead of opening an external dialer.
- **Drag, drop, and preview.** Drop files, photos, or videos straight into a chat. Edit media before sending with crop, rotate, HD, and view-once toggles, and group multi-media sends into one collage.
- **Viewer and player.** Expandable photo viewer with scroll zoom, video player with a seekable timeline and speed controls, voice messages, stickers, GIFs, and polls.
- **Voice and video calls.** 1:1 and group calling through `whatsapp-rust` VoIP with built-in acoustic echo cancellation.
- **Multiple accounts.** Link and switch between WhatsApp accounts with isolated local archives, session files, and media caches.
- **Desktop details.** System tray, desktop notifications that open the matching chat when clicked, native window dragging and edge snapping, collapsible sidebar with tooltips, keyboard shortcuts, and optional App Lock.
- **Light and dark.** A green-slate Material 3 Expressive theme with `Google Sans Flex` and adjustable font scale.

## How you use it

| You do | What happens |
|---|---|
| Open the app | Link your account by scanning the QR code or entering a phone-number pairing code |
| Pick a chat | Messages load from your local encrypted archive |
| Type or drop a file | Preview opens before sending, with crop, rotate, HD, and view-once for media |
| Hover or double-click | Action menu shows on hover; double-click a line to reply, or pick reactions inline |
| Click a contact or number | Opens an in-app dialog to copy, message, or start a call |
| Collapse the sidebar | Shows avatars with short names, tooltips, and quick Starred and Archived buttons |

<img src="docs/images/light.png" alt="ZapA in light mode" width="900">

## The engine

`zapa-bridge` inside [`zap-m3`](https://github.com/andreasmlbngaol/zap-m3), loaded in-process through JNA.

| Part | What it handles |
|---|---|
| Protocol | `whatsapp-rust` (linked-device sync, messages, reactions, polls, VoIP) |
| Archive | SQLCipher-encrypted SQLite database with its key in the OS keyring |
| Media & calls | OpenH264 video, OGG/Opus voice notes, AEC3 acoustic echo cancellation |
| Bridge | Panic-safe C-ABI, JSON snapshots and commands, Condvar wake loop |

The UI never touches protobufs or opens the database directly. Every update crosses the bridge as a typed snapshot, and every user action goes back as a JSON command.

### Get the bridge

Installers from the [Releases page](../../releases/latest) already bundle `libzapa_bridge.so` or `zapa_bridge.dll`. If you are building from source, build it from the companion [`zap-m3`](https://github.com/andreasmlbngaol/zap-m3) repo:

```bash
cargo build --manifest-path ~/Code/rust/zap-m3/Cargo.toml -p zapa-bridge --lib
```

On Debian, Ubuntu, or Zorin OS, install the native build dependencies first:

```bash
sudo apt-get install -y libpipewire-0.3-dev clang libclang-dev libxkbcommon-dev libwayland-dev libgl1-mesa-dev libasound2-dev cmake perl
```

## Stack

| Layer | What is in it |
|---|---|
| UI | Compose Multiplatform Desktop, Material 3 Expressive, `Google Sans Flex`, local `AppIcons` |
| Toolchain | Kotlin Toolchain `0.15.0` (`./kotlin`), JVM `21` |
| App libs | `kotlinx-coroutines` `1.11.0`, `androidx-lifecycle` `2.11.1`, `logback` `1.6.8` |
| Bridge | JNA `5.18.1`, `zapa-bridge` C-ABI, JSON snapshots and commands |
| Engine | Rust (Edition 2024), ZapFast (`zap-m3` `0.22.1`), `whatsapp-rust` |
| Storage | SQLCipher-encrypted SQLite, OS keyring |
| Packaging | `jpackage`, `.deb` (Linux x86_64), `.msi` (Windows x86_64), GitHub Actions |

## Run it

Download the latest release from the **[Releases page](../../releases/latest)**. Both the JVM runtime and the native Rust bridge are bundled, so no separate Java or Rust install is needed.

On Debian, Ubuntu, or Zorin OS (`x86_64`):

```bash
sudo apt install ./zapa_*_amd64.deb
```

On Windows (`x86_64`), run `ZapA-*.msi` and open **ZapA** from the Start menu.

### Settings

| Variable or property | Default | What it does |
|---|---|---|
| `ZAPA_NATIVE_PATH` | auto-detect | Path to `libzapa_bridge.so` or `zapa_bridge.dll` |
| `-Dzapa.native.path` | auto-detect | Same override as a JVM property |
| `-Dzapa.demo` | `false` | Runs offline demo mode when set to `true` |
| `ZAPFAST_DIR` | `~/Code/rust/zap-m3` | Engine path for `scripts/build-linux-deb.sh` |
| `ZAPA_VERSION` | `0.1.4` | Package version override for `scripts/build-linux-deb.sh` |
| `SKIP_RUST_BUILD` | `0` | Set to `1` to reuse an already-built release `libzapa_bridge.so` |

### From source

You need JDK 21 and a built `zapa-bridge` library from `~/Code/rust/zap-m3`.

```bash
./kotlin run -m desktopApp
```

For offline sample chats without linking a real account:

```bash
./kotlin run -m desktopApp -- --demo
```

To run the tests:

```bash
./kotlin test
```

To package locally:

```bash
bash scripts/build-linux-deb.sh
powershell -File scripts/build-windows.ps1
```

Pushing a `v*` tag triggers [`.github/workflows/release.yml`](./.github/workflows/release.yml). It caches `libzapa_bridge.so` and `zapa_bridge.dll` under a prerelease tag keyed by the `zap-m3` commit SHA, so UI-only releases skip recompiling Rust.

## Command line

| Flag or argument | What it does |
|---|---|
| `--demo` | Runs offline with sample chats and media |
| `--demo-page=<page>` | Opens a specific page in demo mode |
| `--start-hidden` | Starts directly in the system tray |
| `--verbose`, `-v` | Turns on verbose logging |
| `whatsapp://...`, `wa.me/...`, `<number>` | Opens a chat directly |
| `chat.whatsapp.com/...` | Opens a group invite link preview |

## Project layout

```
desktopApp/src/         window setup, tray/lifecycle, drag-and-drop, main.kt
shared/src/App.kt       top-level navigation and dialog wiring
shared/src/data/        DTOs, JNA bridge wrapper, repository and state loop
shared/src/ui/          theme, shared components, and screens
scripts/                Linux .deb and Windows .msi packaging scripts
docs/images/            screenshots used here
.github/workflows/      release pipeline with per-commit Rust bridge caching
```

## More screens

| Calls | Updates |
|---|---|
| <img src="docs/images/calls.png" alt="Calls view" width="420"> | <img src="docs/images/updates.png" alt="Updates view" width="420"> |

| Settings | Collapsed sidebar |
|---|---|
| <img src="docs/images/settings.png" alt="Settings view" width="420"> | <img src="docs/images/collapsed.png" alt="Collapsed sidebar view" width="420"> |

## Notes

- Your archive, session database, and keyring key stay on your machine. Do not share `archive.db`, `session.db`, or raw logs.
- No bots, scripting APIs, or automated replies. WhatsApp bans accounts for automation, so ZapA is strictly for manual use.
- On Linux Wayland/XWayland, Java AWT does not currently forward two-finger touchpad pinch events to Compose; scroll-wheel zoom works in the photo viewer.
- The Locked chats menu is omitted from the ZapA UI.
- The native bridge lives in [`zap-m3`](https://github.com/andreasmlbngaol/zap-m3) instead of being copied into this repository.
- Release builds bundle JDK 21 and target Java 21 bytecode.

## Credits

- [ZapFast](https://github.com/crmne/zapfast) by Carmine Paolino (MIT License), forked as [`zap-m3`](https://github.com/andreasmlbngaol/zap-m3) for the engine and desktop integration.
- [whatsapp-rust](https://github.com/oxidezap/whatsapp-rust) for the WhatsApp protocol and VoIP stack.
- [fastframe](https://fastframe.dev), used by `zap-m3`.
- [Pidgin](https://pidgin.im) notification sounds (`receive.wav` and `alert.wav`), distributed under the GPL-2.0 inside `zap-m3/assets/sounds/`.
- Google Sans Flex, under the SIL Open Font License 1.1.
- Local desktop vector icons instead of `material-icons-extended`.

ZapA is an unofficial client and is not affiliated with WhatsApp or Meta. Using an unofficial client may be against WhatsApp's terms of service and could get an account suspended. Use it at your own risk. WhatsApp is a trademark of WhatsApp LLC.

## License

Apache License 2.0. See [LICENSE](./LICENSE).

The companion [`zap-m3`](https://github.com/andreasmlbngaol/zap-m3) engine (forked from [ZapFast](https://github.com/crmne/zapfast)) remains under the MIT License (`Copyright (c) 2026 Carmine Paolino`), and the Pidgin notification sounds in `zap-m3/assets/sounds/` remain separate data files under the GPL-2.0.
