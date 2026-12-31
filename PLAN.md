# Atelier sonore : plan

Une seule app pour tous les instruments expérimentaux : accueil (`AccueilActivity`), puis Sable, Osc Colony, Gosier, Biotope, Lieu impossible, Jardin, Forme et matière. Un nouveau concept = une activité et une porte sur l'accueil.

## Sable

1. **La boîte** : verser, incliner, secouer, remuer au doigt, couler en boucle ; micro, fichier, WAV. (validée)
2. **Le décor** : planches à tracer, gomme, décors tout faits (sablier, marches, tamis, moulin) ; chaque planche transpose ses grains sur une gamme pentatonique (réglage Accord). (validée)
3. **Les couches** : trois sons mêlés, vent, aimant. (en test)
4. **Les passerelles** : « Vers Sable » dans Osc Colony (dix dernières secondes jouées) et Forme et matière (son actuel) ; « Reverser » reprend la sortie de Sable. (en test)

## Gosier

Une bouche à sculpter : simulation du conduit vocal par tuyaux (Kelly et Lochbaum), source glottique de Liljencrants et Fant. La forme fait la voyelle, une fermeture fait la consonne.

1. **La bouche** : sculpture au doigt, 6 formes, hasard, taille de 6 à 48 cm, nez, foule de trois bouches, parole inventée, clavier, MIDI, WAV, vers Sable. (validée)

Idées gardées : geste enregistré en boucle, faire dire un texte, plusieurs bouches à formes différentes.

## Lieu impossible

Une pièce à dessiner : chaque mur est un nœud d'un réseau de lignes à retard longues comme les vraies distances (diffusion entre murs, De Sena et al., 2015). Sept matières, dont cinq qui trichent : monte, descend, envers, harpe, porte.

1. **La pièce** : coins et murs à tirer, 5 pièces et hasard, claque, goutte, cloche, micro, Gosier ou Biotope qui jouent dedans, écho figé, respiration, WAV, vers Sable. (validée)

Idées gardées : pièces reliées en labyrinthe, promenade enregistrée, tes sons de Sable comme habitants.

## Jardin

La plante est la partition : la sève part de la racine en rythme, chaque nœud atteint sonne, plus aigu s'il est haut. Une fourche fait deux voix, un entre-nœud long un silence.

1. **Le jardin** : cinq espèces, pousse, fleurs, fanaison, graines qui varient, soleil que les tiges suivent, arrosage, taille (la pointe coupée réveille le bourgeon d'en dessous), gammes, WAV, vers Sable. (en test)

Idées gardées : boutures (copier une branche), greffe entre espèces, sortie MIDI, le jardin comme habitant du Lieu.

## Biotope

Rythmes vivants : chaque percussion est une créature dont les gènes portent un motif de 16 pas. Elle mange les pas que son espèce laisse libres ; les rythmes s'emboîtent par la concurrence.

1. **L'étang** : cinq espèces, naissances, mutations, prédation, orage, figer, nourrir, poser, retirer ; tempo, swing, WAV, vers Sable. (validée)

Idées gardées : créatures faites d'un son de Sable ou d'un objet de Forme et matière, saisons, sortie MIDI vers l'OXI et la MPC.

## Osc Colony

Instrument original à jouer en direct : une surface que l'on sculpte donne le timbre, une colonie d'oscillateurs qui s'écoutent la parcourt.

1. **La membrane** : surface à pousser, creuser, bomber (doigts et stylet), lue en boucle par chaque note ; clavier, 10 réglages. (validée)
2. **La colonie** : chaque note devient un essaim de petites voix qui se désaccordent, s'attirent et se synchronisent (modèle de Kuramoto). (validée)
3. **L'échange** : chaque membre creuse la membrane sous lui et glisse vers les creux ; comportements Calme, Essaim, Panique. (validée)
4. **La photo** : relief, horizon, motif ou couleurs d'une photo deviennent la sculpture ; sculpture fine 256 x 256. (validée) Idées gardées : silhouette, traversée.
5. **La scène** : 8 sons d'origine, sons mémorisés, enregistrement WAV, clavier MIDI (force, molette, pédale, modulation = Vent, pression = pousser). (validée)
6. **Plugin MPC**.

Principe : synthèse « scannée » (Verplank, Mathews, Shaw, 1998-2000). La membrane bouge sous 15 Hz environ ; la hauteur vient seulement de la vitesse de lecture.
