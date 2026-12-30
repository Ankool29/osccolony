#!/bin/sh
# Forme et matière se développe dans le dépôt Synthexp (page, moteur et plugin MPC). On en reprend ici la dernière version.
# Sans réseau, la copie déjà présente sert.
set -e
T=$(mktemp -d)
if git clone -q --depth 1 https://github.com/Ankool29/Synthexp "$T/s"; then
    cp "$T"/s/app/src/main/assets/* app/src/main/assets/forme/
    sed 's#main/assets/engine.js#main/assets/forme/engine.js#' "$T/s/tests/moteur.cjs" > tests-forme/moteur.cjs
    echo "Forme et matière : $(git -C "$T/s" log -1 --format='%h %s')"
fi
rm -rf "$T"
