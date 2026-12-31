# Atelier sonore (dépôt osccolony)

App Android qui réunit les instruments originaux de l'utilisateur : Sable, Osc Colony, Gosier, Biotope, Lieu impossible, Jardin, Forme et matière. Garder l'identifiant `com.ankool29.osccolony`. Pour un utilisateur qui n'a que son Galaxy S25 Ultra. Tout est construit par GitHub Actions. Étapes : `PLAN.md`.

- `AccueilActivity` : une porte par instrument. `ui/Commun.kt` : pièces partagées (Rotatif, Onglets, Bouton, Annonce, BoutonRec).
- Sable : `cpp/sable.h` (physique et grains dans le fil audio), paquet `sable/`. Tests : `tests-moteur/test_sable.cpp`.
- Gosier : `cpp/gosier.h` (conduit vocal, glotte, parole inventée ; voyelles réglées sur leurs résonances, à revérifier par test si on y touche), paquet `gosier/` (`Profil` : géométrie du dessin). Tests : `tests-moteur/test_gosier.cpp`.
- Biotope : `cpp/biotope.h` (vie, horloge et percussions dans le fil audio), paquet `biotope/`. Tests : `tests-moteur/test_biotope.cpp`.
- Lieu impossible : `cpp/lieu.h` (réseau de murs ; aucune matière ne doit rendre plus d'énergie qu'elle n'en reçoit), paquet `lieu/`. Gosier ou Biotope peuvent y jouer : `habiterLieu` dans `jni.cpp`, protégé par `Sortie::occupe`. Tests : `tests-moteur/test_lieu.cpp`.
- Jardin : `cpp/jardin.h` (pousse, sève et sons dans le fil audio ; un nœud a toujours un parent d'indice plus petit), paquet `jardin/`. Tests : `tests-moteur/test_jardin.cpp`.
- Passerelles : `Passerelle` (son en transit) et `Couches` (les trois sons, gardés dans `files/sable`) dans `sable/Couches.kt` ; `Memoire` (dix dernières secondes) dans `cpp/bande.h`. Forme et matière passe par le bouton `#one` de la page, détourné par `Pont.versSable`.
- Forme et matière : page web dans `assets/forme/`, activité Java dans `forme/`, tests `tests-forme/moteur.cjs`. **La source est le dépôt Synthexp** (développé dans d'autres conversations, avec un plugin MPC qui en dépend) : ne pas modifier la copie, `synchroniser-forme.sh` la remplace à chaque construction.
- Osc Colony (`ColonieActivity`) : moteur C++ sans dépendance dans `app/src/main/cpp` : `membrane.h` (sculpture fine 256 x 256 + mouvement 64 x 64), `moteur.h` (lecture, voix, file de notes), `params.h` (réglages, ajouter seulement à la fin), `jni.cpp` (Oboe). Fil audio sans verrou ni allocation. La membrane avance par blocs de 128 échantillons.
- Interface Kotlin + Compose en portrait dans `ui/`. `modele/Reglages.kt` : même ordre que `params.h` (vérifié par test).
- `modele/Photo.kt` : photo vers sculpture, sans dépendance Android (`PhotoTest`). `ui/PanneauPhoto.kt` : écran.
- `modele/Son.kt` : sons (fichiers `files/sons/*.son`) et sons d'origine. `modele/Midi.kt`, `ClaviersMidi.kt`, `Enregistreur.kt` : repris d'arp2600.
- Tests : `tests-moteur/lancer.sh` (g++), `tests-moteur/essai.py` (émulateur, dans la construction).
- APK : https://github.com/Ankool29/osccolony/releases/download/latest/osc-colony.apk
- Ne jamais changer `app/debug.keystore`. Textes et commentaires en français. Boutons explicites, petites icônes.
