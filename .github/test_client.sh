#!/usr/bin/env bash
set -u
ROOT=$(pwd)
# 1) monde neuf généré avec seulement le mod Rupture
cd srv
rm -rf world mods/patchouli.jar mods/tan.jar mods/glitchcore.jar cmd
mkfifo cmd
java -Xmx3G @libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt nogui < cmd > gen-output.txt 2>&1 &
exec 4>cmd
for i in $(seq 1 240); do grep -q "Done (" gen-output.txt && break; sleep 2; done
echo "stop" >&4
sleep 20
mkdir -p "$ROOT/run/saves"
cp -r world "$ROOT/run/saves/autotest"
cd "$ROOT"
cat > run/options.txt <<'O'
onboardAccessibility:false
pauseOnLostFocus:false
renderDistance:8
simulationDistance:6
tutorialStep:none
skipMultiplayerWarning:true
joinedFirstServer:true
lang:fr_fr
guiScale:2
soundCategory_master:0.0
O
# 2) client sous écran virtuel
sudo apt-get update -qq >/dev/null && sudo apt-get install -y -qq xvfb libgl1-mesa-dri mesa-utils >/dev/null
export LIBGL_ALWAYS_SOFTWARE=1
timeout 1500 xvfb-run -a -s "-screen 0 1280x720x24" gradle runClient -Pautotest --no-daemon -q > client.log 2>&1
echo "=== CLIENT : code de sortie $? ==="
echo "=== ERREURS CLIENT ==="
grep -nE "ERROR|Exception|Unable to|missing|Missing|Failed|Couldn't" client.log | grep -vE "realms|Realms|telemetry|OpenAL|Sound|sound|Narrator|narrator" | head -100
echo "=== CAPTURES ==="
grep -n "Capture" client.log | tail -20
ls -la run/screenshots || true
# 3) publier les captures sur la branche screens
if ls run/screenshots/*.png >/dev/null 2>&1; then
  mkdir pub && cp run/screenshots/*.png pub/ && cp client.log pub/client.log
  cd pub
  git init -q && git checkout -q -b screens
  git add . && git -c user.name=ci -c user.email=ci@users.noreply.github.com commit -qm "captures ${GITHUB_RUN_NUMBER:-0}"
  git push -qf "https://x-access-token:${GH_TOKEN}@github.com/${GITHUB_REPOSITORY}" screens
fi
