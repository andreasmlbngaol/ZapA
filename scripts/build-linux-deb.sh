#!/usr/bin/env bash
set -euo pipefail

# Build ZapA for Debian/Ubuntu/Zorin OS (x86_64) as a .deb package with bundled Rust engine.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ZAPA_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
RUST_DIR="${ZAPFAST_DIR:-$HOME/Code/rust/zap-m3}"
OUT_DIR="$ZAPA_DIR/dist/linux-x64"
INPUT_DIR="$OUT_DIR/jpackage-input"
APP_VERSION="${ZAPA_VERSION:-0.1.3}"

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
  --java-options '--add-opens=java.desktop/sun.awt.X11=ALL-UNNAMED' \
  --java-options '-XX:+UseG1GC' \
  --java-options '-XX:MaxGCPauseMillis=100' \
  --dest "$OUT_DIR"

echo "==> Verifying bundled runtime supports all JAR bytecode versions"
python3 - "$OUT_DIR/zapa" <<'PY'
import glob, os, re, struct, sys, zipfile

app_dir = sys.argv[1]
release_text = open(os.path.join(app_dir, "lib", "runtime", "release"), encoding="utf-8").read()
m = re.search(r'^JAVA_VERSION="(\d+)', release_text, re.M)
if not m:
    sys.exit("ERROR: Could not parse JAVA_VERSION from bundled runtime release file")
runtime_major = int(m.group(1))
max_allowed = runtime_major + 44
max_found = 0
offender = None
for jar in sorted(glob.glob(os.path.join(app_dir, "lib", "app", "*.jar"))):
    with zipfile.ZipFile(jar) as z:
        for name in z.namelist():
            if name.endswith(".class") and not name.startswith("META-INF/versions/"):
                data = z.read(name)
                if len(data) >= 8:
                    major = struct.unpack(">H", data[6:8])[0]
                    if major > max_found:
                        max_found = major
                        offender = f"{os.path.basename(jar)}:{name}"
if max_found > max_allowed:
    sys.exit(f"ERROR: Bytecode major {max_found} ({offender}) exceeds bundled Java {runtime_major} limit ({max_allowed})")
print(f"    OK: max bytecode major {max_found} <= bundled Java {runtime_major} ({max_allowed})")
PY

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
