#!/usr/bin/env bash
# =====================================================================
# The Cozy Corner - build and run (macOS / Linux)
#
# Needs only a JDK (17 or newer). The first run downloads the matching
# JavaFX SDK (about 50 MB) into ./javafx-sdk; after that no internet is needed.
# =====================================================================
set -e
cd "$(dirname "$0")"

# ---- 1. Check the JDK -------------------------------------------------
if ! command -v java >/dev/null 2>&1 || ! command -v javac >/dev/null 2>&1; then
  echo "Java (JDK 17 or newer) isn't installed or isn't on your PATH."
  echo "Install it from https://adoptium.net/temurin/releases and try again."
  exit 1
fi
JAVA_VERSION=$(java -version 2>&1 | grep -i 'version' | head -1 | sed -E 's/.*version "([^"]+)".*/\1/')
JAVA_MAJOR=${JAVA_VERSION%%[-.+]*}
if [ "$JAVA_MAJOR" = "1" ]; then JAVA_MAJOR=$(echo "$JAVA_VERSION" | cut -d. -f2); fi
if [ "$JAVA_MAJOR" -lt 17 ] 2>/dev/null; then
  echo "Found Java $JAVA_VERSION, but The Cozy Corner needs JDK 17 or newer."
  echo "Install it from https://adoptium.net/temurin/releases and try again."
  exit 1
fi

# ---- 2. Get the JavaFX SDK (first run only) ---------------------------
if [ ! -f javafx-sdk/lib/javafx.controls.jar ]; then
  # JavaFX 25 needs JDK 23+; JavaFX 21 runs on JDK 17 and newer.
  if [ "$JAVA_MAJOR" -ge 23 ]; then VERSIONS="25.0.5.1 25.0.6 25.0.5 25.0.4 25.0.1"
  else VERSIONS="21.0.13.1 21.0.14 21.0.13 21.0.12 21.0.9"; fi

  case "$(uname -s)-$(uname -m)" in
    Darwin-arm64)               PLATFORM=osx-aarch64 ;;
    Darwin-*)                   PLATFORM=osx-x64 ;;
    Linux-aarch64|Linux-arm64)  PLATFORM=linux-aarch64 ;;
    *)                          PLATFORM=linux-x64 ;;
  esac

  echo "Downloading the JavaFX SDK for $PLATFORM (one time only, about 50 MB)..."
  mkdir -p out
  rm -f out/javafx.zip
  for V in $VERSIONS; do
    URL="${JAVAFX_URL:-https://download2.gluonhq.com/openjfx/$V/openjfx-${V}_${PLATFORM}_bin-sdk.zip}"
    if curl -fsSL -o out/javafx.zip "$URL"; then echo "Got JavaFX $V."; break; fi
    rm -f out/javafx.zip
    [ -n "$JAVAFX_URL" ] && break
  done
  if [ ! -f out/javafx.zip ]; then
    echo
    echo "Couldn't download JavaFX automatically (no internet, or the version moved)."
    echo "Download the SDK yourself from https://gluonhq.com/products/javafx/ ,"
    echo "unzip it, rename the folder to 'javafx-sdk', put it in this folder, and run this again."
    exit 1
  fi
  rm -rf out/unzip && mkdir -p out/unzip
  if command -v unzip >/dev/null 2>&1; then unzip -q out/javafx.zip -d out/unzip
  else (cd out/unzip && jar xf ../javafx.zip); fi
  rm -rf javafx-sdk
  mv out/unzip/javafx-sdk-* javafx-sdk
  rm -rf out/unzip out/javafx.zip
  echo "JavaFX is ready in ./javafx-sdk"
fi

# ---- 3. Compile ---------------------------------------------------------
echo "Building The Cozy Corner..."
rm -rf out/cli
mkdir -p out/cli
javac -encoding UTF-8 -d out/cli --module-path javafx-sdk/lib $(find src -name '*.java')

# Copy the FXML screens, stylesheet and fonts next to the compiled classes.
(cd src && find . -type f ! -name '*.java' | while read -r f; do
  mkdir -p "../out/cli/$(dirname "$f")"; cp "$f" "../out/cli/$f"; done)

# ---- 4. Run -------------------------------------------------------------
# (JAVA_OPTS lets you pass extra JVM options if you ever need them.)
java $JAVA_OPTS --module-path "javafx-sdk/lib:out/cli" \
     -m com.teamprism.cozycorner/com.teamprism.cozycorner.MainApp
