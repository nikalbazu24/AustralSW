#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Sincroniza Austral con una copia nueva de Eden, conservando los cambios propios.
# Uso (desde la raíz del repo, en main, con historial completo): austral/ci/sync-eden.sh <carpeta-de-eden>
#
# - eden-vendor guarda copias limpias de Eden (solo commits de austral-bot, nunca fusiones).
# - La base es la copia de Eden que main tiene hoy (austral/EDEN_COMMIT), no la historia de fusiones:
#   así da igual si el PR anterior se fusionó con merge, squash o rebase.
# - Los cambios de Eden entre esa copia y la nueva se aplican sobre main con fusión de 3 vías
#   en la rama eden-sync-<sha>. Si chocan con algo propio, se detiene y nombra los archivos.
# Imprime result=none | result=pr y branch=<rama> (también en $GITHUB_OUTPUT si existe).
set -euo pipefail

EDEN_DIR="$1"
BOT_EMAIL="austral-bot@users.noreply.github.com"
die() { echo "::error::$*" >&2; exit 1; }
out() { echo "$1"; [ -n "${GITHUB_OUTPUT:-}" ] && echo "$1" >> "$GITHUB_OUTPUT"; return 0; }
bot() { git -c user.name=austral-bot -c user.email="$BOT_EMAIL" "$@"; }

EDEN_SHA=$(git -C "$EDEN_DIR" rev-parse HEAD)
git checkout -q main
MAIN_EDEN=$(cat austral/EDEN_COMMIT)
IMPORT=$(git log --diff-filter=A --format=%H -- austral/EDEN_COMMIT | tail -n 1)
[ -n "$IMPORT" ] || die "No encuentro la importación inicial de Eden (austral/EDEN_COMMIT)."

if git rev-parse -q --verify refs/remotes/origin/eden-vendor >/dev/null; then
  VSTART=refs/remotes/origin/eden-vendor
else
  VSTART="$IMPORT"
fi

# eden-vendor debe contener solo copias de Eden hechas por austral-bot.
if [ -n "$(git rev-list --merges "$IMPORT..$VSTART")" ] ||
   git log --format=%ae "$IMPORT..$VSTART" | grep -qvx "$BOT_EMAIL"; then
  die "La rama eden-vendor tiene commits o fusiones que no son copias de Eden (¿alguien usó 'Update branch'?). Hay que restaurarla a la última copia de austral-bot antes de sincronizar."
fi

git checkout -q -B eden-vendor "$VSTART"
OLD=$(git log --format=%H -n 1 --grep="^Eden ${MAIN_EDEN:0:10}:" eden-vendor)
[ -n "$OLD" ] || die "No encuentro en eden-vendor la copia de Eden ${MAIN_EDEN:0:10} que usa main."

rsync -a --delete \
  --exclude='.git' \
  --exclude='/.github/' \
  --exclude='/austral/' \
  --exclude='/docs/superpowers/' \
  --exclude='/README.md' \
  --exclude='/AGENTS.md' \
  "$EDEN_DIR"/ ./
grep -qx '.superpowers/' .gitignore 2>/dev/null || printf '\n.superpowers/\n' >> .gitignore
[ -f "$EDEN_DIR/README.md" ] && cp "$EDEN_DIR/README.md" austral/EDEN_README.md
echo "$EDEN_SHA" > austral/EDEN_COMMIT

# -f: los submódulos de Eden pueden traer archivos que su .gitignore oculta
git add -A -f
git diff --cached --quiet || bot commit -q -m "Eden ${EDEN_SHA:0:10}: importar código"
NEW=$(git rev-parse HEAD)

if [ "$NEW" = "$OLD" ]; then
  git checkout -q main
  out "result=none"
  exit 0
fi

SYNC="eden-sync-${EDEN_SHA:0:10}"
git checkout -q -B "$SYNC" main
if ! git diff --binary "$OLD" "$NEW" | git apply -3 --index >/tmp/austral-apply.log 2>&1; then
  FILES=$(git diff --name-only --diff-filter=U; grep -o "patch failed: [^:]*" /tmp/austral-apply.log | cut -d' ' -f3 || true)
  git reset -q --hard main
  git checkout -q main
  die "Los cambios de Eden ${EDEN_SHA:0:10} chocan con cambios de Austral en: $(echo $FILES | tr ' ' ',')"
fi
bot commit -q -m "Sincronizar con Eden ${EDEN_SHA:0:10}"
out "result=pr"
out "branch=$SYNC"
