# ZapA

A native WhatsApp desktop client combining **Compose Multiplatform Desktop (Material 3 Expressive Green-Slate UI)** with **ZapFast's Rust protocol/archive/media engine** via an in-process C-ABI bridge (`zapa-bridge`).

Built with **Amper (`./kotlin`)**, targeting **Linux x86_64 (Debian / Ubuntu / Zorin OS)** and **Windows x86_64**.

## Architecture

- **UI (`ZapA`)**: Compose Multiplatform Desktop with Material 3 Expressive Green-Slate theme, `Google Sans Flex`, local `AppIcons` (no `material-icons-extended`), dynamic grouped bubbles, pre-parsed WhatsApp markup with clickable links, custom title bar, theme & font scale selectors, and full screen set (Login QR / phone pairing, App Lock, Chats, Calls, Updates/Statuses, Communities, Info panel, Picker, Dialogs, Settings).
- **Engine (`zap-m3/zapa-bridge`)**: In-process shared library (`libzapa_bridge.so` / `zapa_bridge.dll`) wrapping ZapFast's headless `App`, `Backend`, `Archive` (SQLCipher + OS keyring), `whatsapp-rust`, `calls` (VoIP + AEC3), `video` (OpenH264), `voice` (OGG/Opus), `markup`, `qr`, `single_instance`, `notify`, and `tray`.
- **Bridge**: Panic-safe C-ABI loaded via JNA with typed JSON snapshots/commands (`serde_json` ↔ `kotlinx.serialization.json`), Condvar-backed `zapa_wait_wake` (no busy polling, no native JVM callbacks), and direct buffer copy for video/call RGBA frames.

## Build & Run (Development)

1. Build the Rust engine bridge in `~/Code/rust/zap-m3`:
   ```sh
   cargo build -p zapa-bridge --lib
   ```
   *(On Debian/Zorin OS, install build deps first: `sudo apt-get install -y libpipewire-0.3-dev clang libclang-dev libxkbcommon-dev libwayland-dev libgl1-mesa-dev libasound2-dev cmake perl`.)*

2. Run ZapA (real account or offline demo):
   ```sh
   ./kotlin run -m desktopApp
   ./kotlin run -m desktopApp -- --demo
   ```
   If the native library lives elsewhere, pass `-Dzapa.native.path=/path/to/libzapa_bridge.so` (or set `ZAPA_NATIVE_PATH`).

3. Run tests:
   ```sh
   ./kotlin test
   ```

## Packaging

- **Linux Debian / Zorin OS (`.deb`)**: `bash scripts/build-linux-deb.sh`
- **Windows x86_64 (`.msi` / `app-image`)**: `powershell -File scripts/build-windows.ps1`
