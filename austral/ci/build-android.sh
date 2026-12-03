#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Compila el APK de Austral (arm64) usando el script de Eden y deja el resultado en out/austral-arm64.apk.
# Uso: austral/ci/build-android.sh [Release|RelWithDebInfo|Debug]
set -euo pipefail

TYPE="${1:-Release}"
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"

# Sin -r: no activamos el buscador de actualizaciones de Eden (apunta a sus servidores).
sh .ci/android/build.sh -t standard -b "$TYPE"

APK=$(ls -1 artifacts/*.apk 2>/dev/null | head -n 1 || true)
if [ -z "$APK" ]; then
  echo "::error::No se generó ningún APK en artifacts/. Si Eden cambió su forma de compilar, revisar .ci/android/build.sh"
  exit 1
fi

mkdir -p out
cp "$APK" out/austral-arm64.apk
echo "APK listo: out/austral-arm64.apk ($(du -h out/austral-arm64.apk | cut -f1))"
