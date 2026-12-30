package com.ankool29.osccolony.forme;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.webkit.JavascriptInterface;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Ce que la page peut demander au téléphone. Un keygroup arrive en .zip et ressort en dossier prêt pour la MPC. */
class Pont {
    private static final String DOSSIER = "Forme et matiere";
    private final FormeActivity app;
    private File tampon;
    private OutputStream flux;
    private String nom;
    volatile boolean versSable;

    Pont(FormeActivity a) { app = a; }

    @JavascriptInterface public void couleur(String c) { app.runOnUiThread(() -> app.couleur(c)); }

    @JavascriptInterface public synchronized boolean ouvrir(String n) {
        try { if (flux != null) flux.close(); nom = n.replaceAll("[^A-Za-z0-9._-]", "_"); tampon = new File(app.getCacheDir(), "export"); flux = new FileOutputStream(tampon); return true; }
        catch (IOException e) { Log.e("Forme", "ouvrir", e); return false; }
    }
    @JavascriptInterface public synchronized boolean morceau(String b) {
        try { flux.write(Base64.decode(b, Base64.DEFAULT)); return true; } catch (IOException | RuntimeException e) { Log.e("Forme", "morceau", e); return false; }
    }
    /** Renvoie l'endroit où le fichier se trouve, ou une chaîne vide en cas d'échec. */
    @JavascriptInterface public synchronized String fermer() {
        try {
            flux.close(); flux = null;
            if (versSable && nom.endsWith(".wav")) {
                versSable = false;
                return app.verser(tampon, nom.substring(0, nom.length() - 4).replace('_', ' ')) ? "Sable" : "";
            }
            String base = Environment.DIRECTORY_DOWNLOADS + "/" + DOSSIER;
            if (!nom.endsWith(".zip")) { try (InputStream e = new FileInputStream(tampon)) { poser(base, nom, e); } return "Téléchargements, dossier " + DOSSIER; }
            String d = nom.substring(0, nom.length() - 4), libre = d;
            for (int i = 2; pris(base + "/" + libre + "/"); i++) libre = d + "_" + i;
            try (ZipInputStream z = new ZipInputStream(new FileInputStream(tampon))) {
                for (ZipEntry e; (e = z.getNextEntry()) != null; ) if (!e.isDirectory()) poser(base + "/" + libre, new File(e.getName()).getName(), z);
            }
            return "Téléchargements, dossier " + DOSSIER + "/" + libre;
        } catch (IOException | RuntimeException e) { Log.e("Forme", "fermer", e); return ""; }
        finally { if (tampon != null) tampon.delete(); }
    }
    private boolean pris(String chemin) {
        try (Cursor c = app.getContentResolver().query(MediaStore.Downloads.EXTERNAL_CONTENT_URI, new String[]{MediaStore.Downloads._ID}, MediaStore.Downloads.RELATIVE_PATH + "=?", new String[]{chemin}, null)) { return c != null && c.getCount() > 0; }
    }
    private void poser(String chemin, String n, InputStream e) throws IOException {
        ContentResolver r = app.getContentResolver();
        ContentValues v = new ContentValues();
        v.put(MediaStore.Downloads.DISPLAY_NAME, n);
        v.put(MediaStore.Downloads.MIME_TYPE, n.toLowerCase().endsWith(".wav") ? "audio/x-wav" : "application/octet-stream");
        v.put(MediaStore.Downloads.RELATIVE_PATH, chemin);
        v.put(MediaStore.Downloads.IS_PENDING, 1);
        Uri u = r.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
        if (u == null) throw new IOException("création refusée");
        try (OutputStream o = r.openOutputStream(u)) { byte[] t = new byte[65536]; int k; while ((k = e.read(t)) > 0) o.write(t, 0, k); }
        v.clear(); v.put(MediaStore.Downloads.IS_PENDING, 0); r.update(u, v, null, null);
    }
}
