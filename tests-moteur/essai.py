# Essai de l'APK sur émulateur : ouvre, sculpte, joue, quitte et revient. Captures dans ecran-*.png.
import subprocess,time,sys
A=lambda *a:subprocess.run(['adb',*a],capture_output=True,text=True).stdout
PK='com.ankool29.osccolony';A('install','-r','osc-colony.apk');A('logcat','-c')
def cap(n): A('shell','screencap','-p','/sdcard/e.png');A('pull','/sdcard/e.png',f'ecran-{n}.png')
def vivant(quand):
    # seuls les plantages de notre app comptent : celles du système plantent parfois au démarrage de l'émulateur
    l=A('logcat','-d','-b','crash');nous='Process: '+PK in l or '>>> '+PK in l
    if nous or not A('shell','pidof',PK).strip(): cap('erreur');i=max(0,l.find('FATAL EXCEPTION'));print('ECHEC',quand,l[i:i+3000]);open('ecran-journal.png.txt','w').write(A('logcat','-d'));sys.exit(1)
    print('OK',quand,flush=True)
A('shell','am','start','-W','-n',PK+'/.AccueilActivity');time.sleep(8);vivant('ouverture');cap(1)
import re
x=''
def ecran():
    global x;A('shell','uiautomator','dump','/sdcard/v.xml');x=A('shell','cat','/sdcard/v.xml')
def toucher(t):
    m=re.search(r'(?:text|content-desc)="'+t+r'"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x);print('trouve',t,bool(m),flush=True)
    if m: a,b,c,d=map(int,m.groups());A('shell','input','tap',str((a+c)//2),str((b+d)//2))
w,h=map(int,A('shell','wm','size').split()[-1].split('x'))
# Jardin
ecran();toucher('Jardin');time.sleep(6);cap('jar1');vivant('jardin');ecran();toucher('Rosier');time.sleep(1);A('shell','input','tap',str(w*45//100),str(int(h*.5)));toucher('Liane');A('shell','input','tap',str(w*6//10),str(int(h*.5)));toucher('Vie');time.sleep(1);cap('jar2');toucher('Graines');toucher('Arroser');toucher('Pluie');time.sleep(1);cap('jar3');A('shell','input','swipe',str(w//2),str(int(h*.5)),str(w//2),str(int(h*.5)),'3000');toucher('Enregistrer');time.sleep(12);cap('jar4');A('shell','input','swipe',str(w*72//100),str(int(h*.19)),str(w//5),str(int(h*.52)),'900');time.sleep(3);cap('jar5');toucher('Enregistrer')
ecran();toucher('Tailler');time.sleep(1);A('shell','input','tap',str(w//2),str(int(h*.5)));toucher('Musique');time.sleep(1);cap('jar6');vivant('jardin vie');ecran();toucher('Accueil');time.sleep(2);ecran();toucher('Jardin');time.sleep(3);cap('jar7');vivant('jardin retour');ecran();toucher('Vers Sable');time.sleep(5);vivant('jardin vers sable');ecran();toucher('Accueil');time.sleep(2)
# Lieu impossible
ecran();toucher('Lieu impossible');time.sleep(3);cap('lieu1');A('shell','input','tap',str(w*2//3),str(int(h*.33)));cap('lieu2');vivant('lieu');ecran();toucher('Escalier');time.sleep(1);toucher('Sons');time.sleep(1);ecran();toucher('Cloche');time.sleep(1);A('shell','input','tap',str(w*3//5),str(int(h*.35)));cap('lieu3')
toucher('Murs');time.sleep(1);ecran();toucher('Porte');cap('lieu4');toucher('Pièces');time.sleep(1);ecran();toucher('Grotte');toucher('Voix');toucher('Enregistrer');time.sleep(4);cap('lieu5');toucher('Rythme');toucher('Espace');time.sleep(3);cap('lieu6');toucher('Enregistrer');vivant('lieu habité');toucher('Pièces');time.sleep(1);ecran();toucher('Étoile');time.sleep(2);toucher("Figer l'écho");time.sleep(1);A('shell','input','swipe',str(w//2),str(int(h*.42)),str(w//3),str(int(h*.35)),'800');cap('lieu7');vivant('lieu figé');ecran();toucher('Vers Sable');time.sleep(5);vivant('lieu vers sable');ecran();toucher('Accueil');time.sleep(2)
# Gosier
ecran();toucher('Gosier');time.sleep(3);cap('gos1');vivant('gosier');A('shell','input','swipe',str(w//2),str(int(h*.24)),str(w//2),str(int(h*.33)),'2500');time.sleep(1);ecran();toucher('Tenir');toucher('OU');time.sleep(1);A('shell','input','tap',str(w//4),str(int(h*.88)));A('shell','input','tap',str(w*2//3),str(int(h*.92)));time.sleep(2);cap('gos2');toucher('I');time.sleep(2);cap('gos3');toucher('Hasard');toucher('Corps');time.sleep(2);cap('gos4');vivant('gosier formes');ecran();toucher('Parole');toucher('Parler');toucher('Enregistrer');time.sleep(3);cap('gos5');time.sleep(1);cap('gos6');print('fil audio :',A('shell','dumpsys','media.audio_flinger')[-1:],A('shell','logcat -d | grep -iE "oboe|AAudio|underrun|audio.*(timeout|dead|disconnect)" | tail -12'));toucher('Enregistrer');time.sleep(3);vivant('gosier parole');ecran();toucher('Vers Sable');time.sleep(5);cap('gos7');vivant('gosier vers sable');ecran();toucher('Accueil');time.sleep(2)
# Biotope
ecran();toucher('Biotope');time.sleep(4);cap('bio1');vivant('biotope');ecran();toucher('Pic');time.sleep(1);A('shell','input','tap',str(w//2),str(h//3));toucher('Nourrir');A('shell','input','swipe',str(w//2),str(h//3),str(w//2),str(h//3),'3500');cap('bio2');toucher('Vie');time.sleep(1);cap('bio3');toucher('Son');toucher('Orage');time.sleep(6);cap('bio4');toucher('Figer');toucher('Enregistrer');time.sleep(3);toucher('Enregistrer');time.sleep(6);vivant('biotope vie')
ecran();toucher('Accueil');time.sleep(2);ecran();toucher('Biotope');time.sleep(3);cap('bio5');vivant('biotope retour');ecran();toucher('Vers Sable');time.sleep(5);cap('bio6');vivant('biotope vers sable');ecran();toucher('Accueil');time.sleep(2)
# Sable
ecran();toucher('Sable');time.sleep(3);cap('sable1');time.sleep(3);cap('sable2');vivant('sable');ecran();toucher('Couler');toucher('Enregistrer');A('emu','sensor','set','acceleration','7:7:0');time.sleep(3);cap('sable3');toucher('Enregistrer');time.sleep(8);A('emu','sensor','set','acceleration','0:9.8:0');vivant('sable incliné')
ecran();toucher('Décor');time.sleep(1);ecran();toucher('Sablier');time.sleep(1);toucher('Verser');time.sleep(5);cap('decor1');toucher('Tamis');toucher('Tracer');time.sleep(1);A('shell','input','swipe',str(w//8),str(int(h*.62)),str(w*3//5),str(int(h*.68)),'600');toucher('Verser');time.sleep(4);cap('decor2');toucher('Moulin');toucher('Verser');time.sleep(6);cap('decor3');vivant('sable décor')
A('shell','pm','grant',PK,'android.permission.RECORD_AUDIO');ecran();toucher('Micro');time.sleep(3);cap('sable4');vivant('sable micro');ecran();toucher('Sons');time.sleep(1);ecran();toucher('Couche 2');toucher('Reverser');time.sleep(5);cap('couches1');ecran();toucher('Monde');toucher('Aimant');A('shell','input','swipe',str(w//2),str(h//3),str(w//2),str(h//3),'3000');cap('aimant');vivant('sable couches');A('shell','input','keyevent','BACK');time.sleep(2)
print('WAV jardin :',A('shell','ls','-l','/sdcard/Music/Jardin/').strip());print('WAV lieu :',A('shell','ls','-l',"'/sdcard/Music/Lieu impossible/'").strip());print('WAV gosier :',A('shell','ls','-l','/sdcard/Music/Gosier/').strip());print('WAV biotope :',A('shell','ls','-l','/sdcard/Music/Biotope/').strip());print('WAV sable :',A('shell','ls','-l','/sdcard/Music/Sable/').strip())
# Forme et matière
ecran();toucher('Forme et matière');time.sleep(3);cap('forme0')
for _ in range(25):
    ecran()
    if 'Frapper' in x: break
    time.sleep(3)
print('forme ouverte','Frapper' in x);time.sleep(8);cap('forme');open('ecran-journal.png.txt','w').write(A('logcat','-d'))
ecran();print('forme toujours la','Frapper' in x,A('shell','dumpsys activity activities | grep -E ResumedActivity').strip());vivant('forme');toucher('Vers Sable  ›');time.sleep(12);cap('pont1');vivant('forme vers sable');ecran();toucher('Accueil');time.sleep(3);ecran();toucher('Osc Colony');time.sleep(5);vivant('colonie')
A('shell','input','swipe',str(w//3),str(h//4),str(w*2//3),str(h//3),'1500');vivant('pousser')
A('shell','input','motionevent','DOWN',str(w//4),str(int(h*.9)));time.sleep(4);cap(2);A('shell','input','motionevent','UP',str(w//4),str(int(h*.9)));vivant('clavier')
# onglet Échange, puis le comportement Panique, note tenue
A('shell','uiautomator','dump','/sdcard/v.xml');x=A('shell','cat','/sdcard/v.xml')
toucher('Tenir les notes');toucher('Échange');time.sleep(1);A('shell','uiautomator','dump','/sdcard/v.xml');x=A('shell','cat','/sdcard/v.xml');toucher('Essaim');A('shell','input','tap',str(w//4),str(int(h*.9)));A('shell','input','tap',str(w*2//3),str(int(h*.9)));time.sleep(5);cap(4);vivant('échange')
A('shell','input','keyevent','HOME');time.sleep(2);A('shell','am','start','-W','-n',PK+'/.AccueilActivity');time.sleep(3);vivant('retour');cap(3)
l=A('shell','dumpsys','media.audio_flinger');print('flux audio',"ouvert" if PK in A('shell','dumpsys','audio') else 'non vu')
# la photo : une image de collines est poussée dans la galerie, puis choisie
A('push','tests-moteur/collines.jpg','/sdcard/Pictures/collines.jpg');A('shell','content','call','--uri','content://media','--method','scan_volume','--arg','external_primary');time.sleep(3)
ecran();toucher('Photo');time.sleep(1);ecran();toucher('Galerie');time.sleep(8);cap('galerie');ecran()
m=re.search(r'content-desc="[^"]*(?:Photo taken|Photo prise|collines)[^"]*"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x);print('miniature',bool(m))
if m: a,b,c,d=map(int,m.groups());A('shell','input','tap',str((a+c)//2),str((b+d)//2))
time.sleep(5);ecran()
for q in ('Motif','Couleurs','Relief','Horizon'): toucher(q);time.sleep(3);vivant('photo, '+q)
cap(5)
# la scène : charger un son d'origine, en mémoriser un, enregistrer trois secondes
ecran();toucher('Garder la photo');ecran();toucher('Sons');time.sleep(2);ecran();toucher('Orgue de sel');time.sleep(2);toucher('Nom du son');time.sleep(1);A('shell','input','text','Essai');time.sleep(1);ecran();toucher('Mémoriser');time.sleep(2);cap(6);vivant('sons');ecran();toucher('Fermer');time.sleep(1);ecran()
A('shell','input','tap',str(w//4),str(int(h*.9)));toucher('Enregistrer');time.sleep(3);cap(8);toucher('Enregistrer');time.sleep(25);cap(7);vivant('enregistrement')
print('fichier son :',A('shell','run-as',PK,'ls','-l','files/sons').strip());print('WAV :',A('shell','ls','-l','/sdcard/Music/Osc\\ Colony/').strip())
# passerelle : Osc Colony vers Sable
ecran();A('shell','input','swipe',str(w//4),str(int(h*.9)),str(w//4),str(int(h*.9)),'2500');toucher('Vers Sable');time.sleep(6);cap('pont2');vivant('colonie vers sable')
