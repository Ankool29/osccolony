// Relie la page à l'application Android : enregistrement des fichiers dans Téléchargements.
{const lire=b=>new Promise((ok,non)=>{const f=new FileReader();f.onload=()=>ok(f.result.slice(f.result.indexOf(',')+1));f.onerror=non;f.readAsDataURL(b)});
const save=async({filename,data})=>{if(!NATIF.ouvrir(filename))throw{code:'ecriture'};for(let i=0;i<data.size;i+=750000)if(!NATIF.morceau(await lire(data.slice(i,i+750000))))throw{code:'ecriture'};const ou=NATIF.fermer();if(!ou)throw{code:'ecriture'};return{ou}};
window.claude={use:async n=>n==='downloads'?{save}:null}}
