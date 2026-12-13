#!/usr/bin/env bash
set -u
cd srv
mkfifo cmd
java -Xmx3G @libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt nogui < cmd > test-output.txt 2>&1 &
exec 3>cmd
for i in $(seq 1 240); do
  if grep -q "Done (" test-output.txt; then break; fi
  if grep -qE "Crash report saved|Failed to start the minecraft server|net.minecraftforge.fml.ModLoadingException" test-output.txt; then break; fi
  sleep 2
done
if ! grep -q "Done (" test-output.txt; then
  echo "=== LE SERVEUR N'A PAS DÉMARRÉ ==="
  tail -120 test-output.txt
  exit 1
fi
send() { echo "$1" >&3; sleep 3; }
send "forceload add -64 -64 64 64"
for s in capsule avant_poste tour_radio bunker epave nid; do
  send "place template rupture:$s 0 150 $((RANDOM % 40))"
  send "locate structure rupture:$s"
done
for t in capsule avant_poste avant_poste_stock tour_base tour_sommet bunker_dortoir bunker_armurerie bunker_generateur bunker_commandement epave_soute epave_moteurs epave_cockpit nid; do
  send "loot spawn 0 160 0 loot rupture:chests/$t"
done
send "summon rupture:rampant 5 160 5"
send "summon rupture:broyeur 8 160 8"
send "setblock 2 150 2 rupture:base_core"
send "setblock 3 150 2 rupture:dispatcher"
send "setblock 4 150 2 rupture:extractor"
send "rupture"
send "rupture assaut"
send "rupture declencher"
sleep 75
send "rupture"
send "stop"
sleep 15
echo "=== ERREURS ET AVERTISSEMENTS ==="
grep -nE "ERROR|Exception|Couldn't|Failed to|Unknown|Invalid|No such|missing|Caused by" test-output.txt | grep -vE "Configuration file|Incorrect key|is missing mods.toml|uses unexpected schema" | head -120 || true
echo "=== MOD RUPTURE ==="
grep -niE "rupture" test-output.txt | grep -vE "Incorrect key|Configuration file" | head -80 || true
echo "=== CONSOLE APRÈS DÉMARRAGE ==="
sed -n '/Done (/,$p' test-output.txt | head -200
