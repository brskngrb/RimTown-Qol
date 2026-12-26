set -e
cd "$(dirname "$0")"
J="$HOME/.jdks/azul-25.0.4.1/bin"; L="$(cygpath -m "$APPDATA")/PrismLauncher/libraries"; I="$(cygpath -m "$APPDATA")/PrismLauncher/instances/AR/minecraft/mods"
N="$L/net/neoforged/neoforge/21.1.268"
CP="$N/neoforge-21.1.268-client.jar;$N/neoforge-21.1.268-universal.jar;$(ls $L/net/minecraft/client/1.21.1-*/*-srg.jar)"
for d in net/neoforged/bus net/neoforged/mergetool com/electronwill/night-config/core org/joml/joml com/mojang/brigadier com/mojang/datafixerupper com/mojang/logging com/mojang/authlib org/slf4j/slf4j-api com/google/code/gson/gson com/google/guava/guava it/unimi/dsi/fastutil org/jetbrains/annotations org/lwjgl/lwjgl-glfw org/lwjgl/lwjgl org/ow2/asm/asm-tree org/ow2/asm/asm io/netty/netty-buffer; do
  f=$(find "$L/$d" -name '*.jar' 2>/dev/null | grep -vE 'natives|sources' | sort -V | tail -1); [ -n "$f" ] && CP="$CP;$f"; done
CP="$CP;$L/net/neoforged/fancymodloader/loader/4.0.45/loader-4.0.45.jar"
CP="$CP;$(find $L/net/fabricmc/sponge-mixin -name "*.jar" | sort -V | tail -1);$(ls $I/emi-1*.jar);$(ls $I/jei-1*.jar)"
CP="$CP;$(ls $I/thaumcraft-neoforge-*.jar);$(ls $I/diegesis-*.jar);$(ls $I/relics-1*.jar);$(ls $I/bettercombat-neoforge-*.jar);$(ls $I/ImmediatelyFast-*.jar);lib/mixinextras.jar;$(ls $I/curios-neoforge-*.jar);$(ls $I/tacz-neoforge-*.jar);$(ls $I/loot_journal-*.jar);$(ls $I/fragmentum-*.jar)"
CP="$CP;$L/org/lwjgl/lwjgl/3.3.3/lwjgl-3.3.3.jar;$L/org/lwjgl/lwjgl-opengl/3.3.3/lwjgl-opengl-3.3.3.jar"
rm -rf cls tcls *.jar; mkdir -p cls tcls
"$J/javac" --release 21 -encoding UTF-8 -proc:none -Xlint:-options -cp "$CP" -d cls $(find java -name "*.java") 2>&1 | grep -vE 'Cannot find annotation|reason: class file|^ *$|class file for' || true
[ -f cls/local/rimtownqol/RimTownQoL.class ] || { echo "BUILD FAILED"; exit 1; }
"$J/javac" --release 21 -cp cls -d tcls test/*.java && "$J/java" -cp "cls;tcls" TableTest && "$J/java" -cp "cls;tcls" TrayTest && "$J/java" -cp "cls;tcls" TabTest && "$J/java" -cp "cls;tcls" ShareTest
"$J/jar" --create --file RimTownQoL-1.9.1-neoforge-1.21.1.jar -C cls . -C res .
