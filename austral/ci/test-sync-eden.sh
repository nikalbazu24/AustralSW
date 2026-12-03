#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Prueba de austral/ci/sync-eden.sh con repositorios de juguete.
# Uso: austral/ci/test-sync-eden.sh   (sale con 0 si todo pasa)
set -euo pipefail

SCRIPT="$(cd "$(dirname "$0")" && pwd)/sync-eden.sh"
T=$(mktemp -d)
trap '[ -n "${KEEP:-}" ] || rm -rf "$T"' EXIT; echo "dir $T"
PASS=0; FAIL=0
ok()   { echo "  ok   $1"; PASS=$((PASS+1)); }
bad()  { echo "  FAIL $1"; FAIL=$((FAIL+1)); }
check(){ if eval "$2"; then ok "$1"; else bad "$1"; fi; }

bot() { git -c user.name=austral-bot -c user.email=austral-bot@users.noreply.github.com "$@"; }
me()  { git -c user.name=Nicolas -c user.email=nico@example.com "$@"; }

# --- Eden de juguete ---
mkdir "$T/eden" && cd "$T/eden" && git init -q -b master
printf '%s\n' 1 2 3 4 5 6 7 > a.txt; echo "eden readme" > README.md
me add -A && me commit -qm e1
E1=$(git rev-parse HEAD)

# --- Austral de juguete: importación inicial + edición propia ---
new_austral() {
  rm -rf "$T/repo" && mkdir "$T/repo" && cd "$T/repo" && git init -q -b main
  mkdir -p austral .github/workflows && echo "ours" > README.md && echo wf > .github/workflows/austral-x.yml
  me add -A && me commit -qm base
  git -C "$T/eden" show "$E1:a.txt" > a.txt && mkdir -p austral && echo "$E1" > austral/EDEN_COMMIT
  bot add -A && bot commit -qm "Eden ${E1:0:10}: importar código"
  printf '%s\n' '1 austral' 2 3 4 5 6 7 > a.txt; mkdir -p src && echo kt > src/x.kt
  me add -A && me commit -qm "marca austral"
}

eden_commit() { cd "$T/eden" && eval "$1" && me add -A && me commit -qm "$2" && git rev-parse HEAD; }

echo "Caso 1: sincronización normal conserva lo propio"
new_austral
E2=$(eden_commit "printf '%s\n' 1 2 3 4 5 6 '7 eden' > a.txt; echo b > b.txt" e2)
cd "$T/repo"
if bash "$SCRIPT" "$T/eden" > "$T/out1" 2>&1; then
  check "rama eden-sync creada" "git rev-parse -q --verify eden-sync-${E2:0:10} >/dev/null"
  check "a.txt tiene ambas ediciones" "[ \"\$(git show eden-sync-${E2:0:10}:a.txt)\" = \"\$(printf '%s\n' '1 austral' 2 3 4 5 6 '7 eden')\" ]"
  check "archivo nuevo de Eden llega" "git show eden-sync-${E2:0:10}:b.txt >/dev/null 2>&1"
  check "archivo propio sigue" "git show eden-sync-${E2:0:10}:src/x.kt >/dev/null 2>&1"
  check "EDEN_COMMIT actualizado" "[ \"\$(git show eden-sync-${E2:0:10}:austral/EDEN_COMMIT)\" = \"$E2\" ]"
  check "main no se tocó" "[ \"\$(git show main:austral/EDEN_COMMIT)\" = \"$E1\" ]"
else bad "el script falló en el caso normal: $(tail -3 "$T/out1")"; fi

echo "Caso 2: eden-vendor contaminado con una fusión de main -> se detiene"
cd "$T/repo" && git checkout -q main
V1=$(git log --format=%H -n1 --grep="^Eden ${E2:0:10}:" eden-vendor)
git checkout -q -b contaminado "$V1" && me merge -q --no-edit -m "Update branch" main >/dev/null 2>&1 || true
git update-ref refs/remotes/origin/eden-vendor contaminado && git checkout -q main
if bash "$SCRIPT" "$T/eden" > "$T/out2" 2>&1; then bad "debió detenerse"; else
  check "explica el motivo" "grep -q 'eden-vendor' $T/out2"; fi

echo "Caso 3: la sincronización anterior se fusionó con squash -> la siguiente igual funciona"
new_austral
cd "$T/eden" && git reset -q --hard "$E1"
E2=$(eden_commit "printf '%s\n' 1 2 3 4 5 6 '7 eden' > a.txt; echo b > b.txt" e2)
cd "$T/repo" && bash "$SCRIPT" "$T/eden" > "$T/out3a" 2>&1
git update-ref refs/remotes/origin/eden-vendor eden-vendor
git checkout -q main
me merge -q --squash "eden-sync-${E2:0:10}" && me commit -qm "Sincronizar (squash)"
E3=$(eden_commit "printf '%s\n' 1 2 3 '4 eden' 5 6 '7 eden' > a.txt" e3)
cd "$T/repo"
if bash "$SCRIPT" "$T/eden" > "$T/out3" 2>&1; then
  check "tras squash, a.txt tiene las tres ediciones" "[ \"\$(git show eden-sync-${E3:0:10}:a.txt)\" = \"\$(printf '%s\n' '1 austral' 2 3 '4 eden' 5 6 '7 eden')\" ]"
else bad "falló tras squash: $(tail -3 "$T/out3")"; fi

echo "Caso 4: Eden sin cambios -> no hace nada"
cd "$T/repo" && git checkout -q main && me merge -q --no-edit "eden-sync-${E3:0:10}" >/dev/null
git update-ref refs/remotes/origin/eden-vendor eden-vendor
OUT=$(bash "$SCRIPT" "$T/eden" 2>&1 || true)
check "informa sin cambios" "echo \"\$OUT\" | grep -q 'result=none'"

echo "Caso 5: conflicto real -> se detiene y nombra el archivo"
cd "$T/repo" && printf '%s\n' '1 austral' 2 3 '4 austral' 5 6 '7 eden' > a.txt && me commit -qam "choque"
E4=$(eden_commit "printf '%s\n' 1 2 3 '4 eden2' 5 6 '7 eden' > a.txt" e4)
cd "$T/repo"
if bash "$SCRIPT" "$T/eden" > "$T/out5" 2>&1; then bad "debió detenerse por conflicto"; else
  check "nombra a.txt" "grep -q 'a.txt' $T/out5"; fi

echo "Resultado: $PASS ok, $FAIL fallas"
[ "$FAIL" -eq 0 ]
