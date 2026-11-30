#!/usr/bin/env bash
# Wraps the Linux jpackage app-image into an AppImage (one file that runs on most distributions).
#
# Usage: bash packaging/linux/build-appimage.sh <app-image dir> <output dir>
#   <app-image dir>  the folder jpackage produced (contains bin/Arqueo, lib/)
#   <output dir>     where Arqueo-x86_64.AppImage is written
#
# The AppImage is only as portable as the system that builds it: build on the oldest distribution you want to
# support (the CI job uses Ubuntu 22.04).
set -euo pipefail

APP_IMAGE="${1:?app-image dir missing}"
OUT_DIR="${2:?output dir missing}"
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

APPDIR="$WORK/Arqueo.AppDir"
mkdir -p "$APPDIR/usr" "$OUT_DIR"
cp -a "$APP_IMAGE/." "$APPDIR/usr/"
ln -s usr/bin/Arqueo "$APPDIR/AppRun"
cp "$HERE/arqueo.desktop" "$APPDIR/arqueo.desktop"
cp "$HERE/../icons/arqueo.png" "$APPDIR/arqueo.png"
cp "$HERE/../icons/arqueo.png" "$APPDIR/.DirIcon"

# appimagetool only publishes a rolling "continuous" release.
TOOL="$WORK/appimagetool.AppImage"
curl -fsSL -o "$TOOL" \
  "https://github.com/AppImage/appimagetool/releases/download/continuous/appimagetool-x86_64.AppImage"
chmod +x "$TOOL"

# --appimage-extract-and-run: the build machines have no FUSE.
ARCH=x86_64 "$TOOL" --appimage-extract-and-run "$APPDIR" "$OUT_DIR/Arqueo-x86_64.AppImage"
echo "Built $OUT_DIR/Arqueo-x86_64.AppImage"
