#!/bin/sh
# Compile et lance les tests du moteur sur une machine ordinaire (sans Android).
set -e
g++ -std=c++17 -O2 -Wall -I app/src/main/cpp -o /tmp/test_colonie tests-moteur/test_moteur.cpp
/tmp/test_colonie
