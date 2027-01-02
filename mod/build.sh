#!/usr/bin/env bash
# Builds RimTownQoL without Gradle. Works in Git Bash on Windows, and in bash on Linux and macOS.
#
#   ./build.sh <game folder of an instance that has the needed mods>
#
# Optional settings, as environment variables:
#   JAVA_HOME      a JDK, 21 or newer (a JRE has no compiler)
#   LIBRARIES      the launcher's "libraries" folder; Prism Launcher's is found by itself
#   NEOFORGE       NeoForge version; the newest downloaded 21.1.x by default
set -euo pipefail
fail() { echo "ERROR: $*" >&2; exit 1; }
[ $# -ge 1 ] || fail "usage: ./build.sh <game folder, the one with mods/ in it>"
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=';'; native() { cygpath -m "$1"; };; *) SEP=':'; native() { printf '%s\n' "$1"; };; esac
[ -d "$1/mods" ] || fail "no mods folder in: $1"
MODS="$(native "$(cd "$1/mods" && pwd)")"
cd "$(dirname "${BASH_SOURCE[0]}")"

BIN=""
if [ -n "${JAVA_HOME:-}" ]; then h="$(native "$JAVA_HOME")"; if [ -x "$h/bin/javac" ] || [ -x "$h/bin/javac.exe" ]; then BIN="$h/bin/"; fi; fi
[ -n "$BIN" ] || command -v javac >/dev/null || fail "no JDK found. Install JDK 21 or newer and set JAVA_HOME to it."
V="$("${BIN}javac" -version 2>&1 | sed -E 's/^javac ([0-9]+).*/\1/')"
[ "$V" -ge 21 ] 2>/dev/null || fail "JDK 21 or newer is needed, this one is: $V"

if [ -z "${LIBRARIES:-}" ]; then
  for d in "$MODS/../../../../libraries" "${APPDATA:-/none}/PrismLauncher/libraries" "$HOME/.local/share/PrismLauncher/libraries" \
           "$HOME/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/libraries" "$HOME/Library/Application Support/PrismLauncher/libraries"; do
    if [ -d "$d/net/neoforged/neoforge" ]; then LIBRARIES="$d"; break; fi
  done
fi
[ -d "${LIBRARIES:-}/net/neoforged/neoforge" ] || fail "launcher libraries not found; set LIBRARIES to the launcher's libraries folder"
L="$(native "$(cd "$LIBRARIES" && pwd)")"

if [ -z "${NEOFORGE:-}" ]; then
  for f in "$L"/net/neoforged/neoforge/21.1.*/neoforge-*-client.jar; do [ -f "$f" ] && basename "$(dirname "$f")"; done | sort -V | tail -1 > .neoforge || true
  NEOFORGE="$(cat .neoforge)"; rm -f .neoforge
fi
N="$L/net/neoforged/neoforge/$NEOFORGE/neoforge-$NEOFORGE"
[ -f "$N-client.jar" ] && [ -f "$N-universal.jar" ] || fail "NeoForge 21.1.x not found in $L; start a NeoForge 1.21.1 instance once so the launcher downloads it"

CP="$N-client.jar$SEP$N-universal.jar"
add() { [ -f "$1" ] || fail "missing: $2"; CP="$CP$SEP$1"; }
newest() { find "$1" -name "$2" 2>/dev/null | grep -vE 'natives|sources' | sort -V | tail -1 || true; }
add "$(newest "$L/net/minecraft/client" '*-srg.jar')" "Minecraft 1.21.1 client (srg) in $L"
# Minecraft 1.21.1 uses mod loader 4.x; newer Minecraft versions bring later ones.
add "$(newest "$L/net/neoforged/fancymodloader/loader" 'loader-4.*.jar')" "FancyModLoader 4.x in $L"
for d in net/neoforged/bus net/neoforged/mergetool net/fabricmc/sponge-mixin com/electronwill/night-config/core \
         org/joml/joml com/mojang/brigadier com/mojang/datafixerupper com/mojang/logging com/mojang/authlib org/slf4j/slf4j-api com/google/code/gson/gson org/apache/maven/maven-artifact \
         com/google/guava/guava it/unimi/dsi/fastutil org/jetbrains/annotations org/ow2/asm/asm-tree org/ow2/asm/asm io/netty/netty-buffer; do
  f="$(newest "$L/$d" '*.jar')"; if [ -n "$f" ]; then CP="$CP$SEP$f"; fi
done
# Minecraft 1.21.1 runs on LWJGL 3.3.3; launchers may also hold newer ones for other versions.
for m in lwjgl lwjgl-glfw lwjgl-opengl; do add "$L/org/lwjgl/$m/3.3.3/$m-3.3.3.jar" "$m 3.3.3"; done
for p in emi jei thaumcraft-neoforge diegesis relics bettercombat-neoforge ImmediatelyFast curios-neoforge tacz-neoforge loot_journal fragmentum ysm hemodynamics uranus acceleratedrendering seamless-loading-screen sophisticatedcore sophisticatedbackpacks enchdesc; do
  add "$(find "$MODS" -maxdepth 1 -name "$p-[0-9N]*.jar" -o -maxdepth 1 -name "$p-*1.21.1*.jar" 2>/dev/null | sort -V | tail -1)" "mod $p in $MODS"
done

rm -rf build; mkdir -p build/classes build/tests build/nested
# MixinExtras comes inside NeoForge.
(cd build/nested && "${BIN}jar" xf "$N-universal.jar" META-INF/jarjar)
add "$(find build/nested -name 'mixinextras-*.jar' | head -1)" "MixinExtras inside NeoForge $NEOFORGE"
# Ponder comes inside Create.
CREATE="$(find "$MODS" -maxdepth 1 -name 'create-1.21.1-*.jar' | sort -V | tail -1)"
[ -n "$CREATE" ] || fail "missing: mod create in $MODS"
(cd build/nested && "${BIN}jar" xf "$CREATE" META-INF/jarjar)
add "$(find build/nested -name 'ponder-neoforge-*.jar' | head -1)" "Ponder inside Create"

echo "JDK $V, NeoForge $NEOFORGE"
find java -name '*.java' > build/sources.txt
"${BIN}javac" --release 21 -encoding UTF-8 -proc:none -nowarn -Xlint:none -cp "$CP" -d build/classes @build/sources.txt
"${BIN}javac" --release 21 -encoding UTF-8 -proc:none -cp "build/classes$SEP$CP" -d build/tests test/*.java
for t in test/*.java; do "${BIN}java" -cp "build/classes${SEP}build/tests${SEP}$CP" "$(basename "$t" .java)"; done
VERSION="$(sed -nE 's/^version="([^"]+)".*/\1/p' res/META-INF/neoforge.mods.toml | head -1)"
OUT="build/RimTownQoL-$VERSION-neoforge-1.21.1.jar"
"${BIN}jar" --create --file "$OUT" -C build/classes . -C res .
echo "Built mod/$OUT"
