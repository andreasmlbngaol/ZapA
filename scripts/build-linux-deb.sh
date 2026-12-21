#!/usr/bin/env bash
set -euo pipefail

# Build ZapA for Debian/Ubuntu/Zorin OS (x86_64) as a .deb package with bundled Rust engine.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ZAPA_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
RUST_DIR="${ZAPFAST_DIR:-$HOME/Code/rust/zap-m3}"
OUT_DIR="$ZAPA_DIR/dist/linux-x64"
INPUT_DIR="$OUT_DIR/jpackage-input"
APP_VERSION="${ZAPA_VERSION:-0.1.0}"

if [[ "${SKIP_RUST_BUILD:-0}" != "1" ]]; then
  echo "==> Building native Rust engine (release) in $RUST_DIR"
  cargo build --manifest-path "$RUST_DIR/Cargo.toml" -p zapa-bridge --lib --release
fi

echo "==> Packaging ZapA release executable JAR with Amper"
cd "$ZAPA_DIR"
./kotlin package -m desktopApp -v release -f executable-jar

echo "==> Preparing jpackage input directory"
rm -rf "$OUT_DIR"
mkdir -p "$INPUT_DIR/native"

JAR_PATH="$ZAPA_DIR/build/tasks/_desktopApp_executableJarJvm/desktopApp-jvm-executable.jar"
if [[ ! -f "$JAR_PATH" ]]; then
  JAR_PATH="$(find "$ZAPA_DIR/build" -maxdepth 6 -name "*executable*.jar" | head -n 1 || true)"
fi
if [[ -z "$JAR_PATH" || ! -f "$JAR_PATH" ]]; then
  echo "ERROR: Could not locate desktopApp executable JAR under $ZAPA_DIR/build" >&2
  exit 1
fi
echo "==> Extracting flat classpath JARs for fast native startup"
TMP_EXTRACT="$OUT_DIR/extract"
mkdir -p "$TMP_EXTRACT"
unzip -q "$JAR_PATH" "BOOT-INF/lib/*.jar" -d "$TMP_EXTRACT"
mv "$TMP_EXTRACT"/BOOT-INF/lib/*.jar "$INPUT_DIR/"
rm -rf "$TMP_EXTRACT"
cp "$RUST_DIR/target/release/libzapa_bridge.so" "$INPUT_DIR/native/libzapa_bridge.so"

echo "==> Building portable app-image via jpackage"
jpackage \
  --type app-image \
  --name zapa \
  --app-version "$APP_VERSION" \
  --vendor "ZapA" \
  --description "Native WhatsApp desktop client powered by ZapFast Rust engine and Compose M3 Expressive UI" \
  --icon "$ZAPA_DIR/desktopApp/resources/zapa_app_icon.png" \
  --input "$INPUT_DIR" \
  --main-jar desktopApp-jvm.jar \
  --main-class id.andreasmlbngaol.zap_a.MainKt \
  --java-options '-Dzapa.native.path=$APPDIR/native/libzapa_bridge.so' \
  --java-options '--enable-native-access=ALL-UNNAMED' \
  --java-options '-XX:+UseG1GC' \
  --java-options '-XX:MaxGCPauseMillis=100' \
  --dest "$OUT_DIR"

echo "==> Packaging .deb via jpackage"
jpackage \
  --type deb \
  --name zapa \
  --app-version "$APP_VERSION" \
  --vendor "ZapA" \
  --description "Native WhatsApp desktop client powered by ZapFast Rust engine and Compose M3 Expressive UI" \
  --app-image "$OUT_DIR/zapa" \
  --linux-menu-group "Network;InstantMessaging;" \
  --linux-shortcut \
  --dest "$OUT_DIR"

echo "==> Done! Packages written to $OUT_DIR"
ls -lh "$OUT_DIR"
