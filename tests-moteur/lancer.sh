#!/bin/sh
# Compile et lance les tests du moteur sur une machine ordinaire (sans Android).
set -e
g++ -std=c++17 -O2 -Wall -I app/src/main/cpp -o /tmp/test_colonie tests-moteur/test_moteur.cpp
/tmp/test_colonie
g++ -std=c++17 -O2 -Wall -I app/src/main/cpp -o /tmp/test_sable tests-moteur/test_sable.cpp
/tmp/test_sable
g++ -std=c++17 -O2 -Wall -Wno-misleading-indentation -I app/src/main/cpp -o /tmp/test_biotope tests-moteur/test_biotope.cpp
/tmp/test_biotope
g++ -std=c++17 -O2 -Wall -Wno-misleading-indentation -I app/src/main/cpp -o /tmp/test_gosier tests-moteur/test_gosier.cpp
/tmp/test_gosier
g++ -std=c++17 -O2 -Wall -Wno-misleading-indentation -I app/src/main/cpp -o /tmp/test_lieu tests-moteur/test_lieu.cpp
/tmp/test_lieu
g++ -std=c++17 -O2 -Wall -Wno-misleading-indentation -I app/src/main/cpp -o /tmp/test_jardin tests-moteur/test_jardin.cpp
/tmp/test_jardin
