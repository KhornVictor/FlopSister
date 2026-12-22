#!/bin/sh
# Minimal Maven Wrapper launcher (only-script) using apache-maven-3.9.16.
set -eu

SCRIPT_DIR=$(CDPATH='' cd -- "$(dirname -- "$0")" && pwd)
PROPS="$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties"
DIST_URL=$(awk -F= '/^distributionUrl=/{sub(/^distributionUrl=/,""); print}' "$PROPS")
if [ -z "$DIST_URL" ]; then
  echo "ERROR: distributionUrl missing in $PROPS" >&2
  exit 1
fi

ARCHIVE_NAME=$(basename "$DIST_URL")
MVN_VERSION=${ARCHIVE_NAME%-bin.zip}

if command -v sha256sum >/dev/null 2>&1; then
  URL_HASH=$(printf '%s' "$DIST_URL" | sha256sum | awk '{print $1}')
elif command -v shasum >/dev/null 2>&1; then
  URL_HASH=$(printf '%s' "$DIST_URL" | shasum -a 256 | awk '{print $1}')
else
  echo "ERROR: sha256sum or shasum is required" >&2
  exit 1
fi

DIST_ROOT="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/$MVN_VERSION/$URL_HASH"
MVN_BIN=$(find "$DIST_ROOT" -maxdepth 3 -path '*/bin/mvn' -type f 2>/dev/null | head -n 1 || true)

if [ -z "$MVN_BIN" ]; then
  mkdir -p "$DIST_ROOT"
  TMP_ZIP="$DIST_ROOT/$ARCHIVE_NAME"
  curl -fsSL -o "$TMP_ZIP" "$DIST_URL"
  unzip -q -o "$TMP_ZIP" -d "$DIST_ROOT"
  rm -f "$TMP_ZIP"
  MVN_BIN=$(find "$DIST_ROOT" -maxdepth 3 -path '*/bin/mvn' -type f | head -n 1)
fi

exec "$MVN_BIN" "$@"
