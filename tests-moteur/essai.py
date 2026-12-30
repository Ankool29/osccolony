# Essai de l'APK sur émulateur : ouvre, sculpte, joue, quitte et revient. Captures dans ecran-*.png.
import subprocess,time,sys
A=lambda *a:subprocess.run(['adb',*a],capture_output=True,text=True).stdout
PK='com.ankool29.osccolony';A('install','-r','osc-colony.apk');A('logcat','-c')
def cap(n): A('shell','screencap','-p','/sdcard/e.png');A('pull','/sdcard/e.png',f'ecran-{n}.png')
def vivant(quand):
    # seuls les plantages de notre app comptent : celles du système plantent parfois au démarrage de l'émulateur
    l=A('logcat','-d','-b','crash');nous='Process: '+PK in l or '>>> '+PK in l
    if nous or not A('shell','pidof',PK).strip(): cap('erreur');print('ECHEC',quand,l[-3000:]);sys.exit(1)
    print('OK',quand,flush=True)
A('shell','am','start','-W','-n',PK+'/.MainActivity');time.sleep(8);vivant('ouverture');cap(1)
w,h=map(int,A('shell','wm','size').split()[-1].split('x'))
A('shell','input','swipe',str(w//3),str(h//4),str(w*2//3),str(h//3),'1500');vivant('pousser')
A('shell','input','motionevent','DOWN',str(w//4),str(int(h*.9)));time.sleep(4);cap(2);A('shell','input','motionevent','UP',str(w//4),str(int(h*.9)));vivant('clavier')
A('shell','input','keyevent','HOME');time.sleep(2);A('shell','am','start','-W','-n',PK+'/.MainActivity');time.sleep(3);vivant('retour');cap(3)
l=A('shell','dumpsys','media.audio_flinger');print('flux audio',"ouvert" if PK in A('shell','dumpsys','audio') else 'non vu')
