# Puts the built jar into the AR instance once no game is running, keeping the old one in previous/.
R="$(cd "$(dirname "$0")" && pwd)"; M="$(cygpath -m "$APPDATA")/PrismLauncher/instances/AR/minecraft/mods"; cd "$R" || exit 1
N=RimTownQoL-1.9.1-neoforge-1.21.1.jar; O=RimTownQoL-1.9.0-neoforge-1.21.1.jar
while [ "$(powershell -NoProfile -c "@(Get-Process javaw,java -ErrorAction SilentlyContinue).Count" | tr -d '\r')" != 0 ]; do sleep 3; done
cp $M/$O previous/ && cmp $M/$O previous/$O && cp $N $M/$N.new && cmp $N $M/$N.new && rm $M/$O && mv $M/$N.new $M/$N; echo "installed at $(date +%T)"; ls $M | grep RimTownQoL
