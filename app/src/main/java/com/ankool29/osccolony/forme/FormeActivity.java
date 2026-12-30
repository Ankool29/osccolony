package com.ankool29.osccolony.forme;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import com.ankool29.osccolony.AccueilActivityKt;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Affiche la page embarquée dans l'application. Aucun accès à Internet. */
public class FormeActivity extends Activity {
    static final String HOTE = "forme-et-matiere.app";
    private static final int CHOIX = 1, MICRO = 2;
    private WebView web;
    private FrameLayout cadre;
    private ValueCallback<Uri[]> attente;
    private PermissionRequest demande;
    private final Pont pont = new Pont(this);
    private long relance = -60000;

    @Override protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        cadre = new FrameLayout(this);
        couleur("#b9772f");
        float d = getResources().getDisplayMetrics().density;
        android.widget.TextView retour = new android.widget.TextView(this);
        retour.setText("‹  Accueil");
        retour.setTextSize(16);
        retour.setTextColor(0xFF1D0F02);
        retour.setGravity(android.view.Gravity.CENTER_VERTICAL);
        retour.setPadding((int) (16 * d), 0, (int) (24 * d), 0);
        retour.setOnClickListener(v -> AccueilActivityKt.allerAccueil(this));
        cadre.addView(retour, new FrameLayout.LayoutParams(-2, (int) (44 * d)));
        android.widget.TextView sable = new android.widget.TextView(this);
        sable.setText("Vers Sable  ›");
        sable.setTextSize(16);
        sable.setTextColor(0xFF1D0F02);
        sable.setGravity(android.view.Gravity.CENTER_VERTICAL);
        sable.setPadding((int) (24 * d), 0, (int) (16 * d), 0);
        // la page fabrique le WAV du son actuel ; le pont le détourne vers Sable au lieu de l'écrire dans Téléchargements
        sable.setOnClickListener(v -> { if (web == null) return; pont.versSable = true; web.evaluateJavascript("(function(){var b=document.getElementById('one');if(!b)return false;b.click();return true})()", r -> { if (!"true".equals(r)) pont.versSable = false; }); });
        cadre.addView(sable, new FrameLayout.LayoutParams(-2, (int) (44 * d), android.view.Gravity.END));
        setContentView(cadre);
        // sous Android 15, l'app passe sous les barres du système : on laisse leur place
        cadre.setOnApplyWindowInsetsListener((v, w) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets b = w.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(b.left, b.top, b.right, b.bottom);
            } else v.setPadding(w.getSystemWindowInsetLeft(), w.getSystemWindowInsetTop(), w.getSystemWindowInsetRight(), w.getSystemWindowInsetBottom());
            return w;
        });
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        // la page se charge une fois l'écran affiché : le retour marche tout de suite
        cadre.post(() -> { if (!isDestroyed()) charger(etat); });
    }

    private void charger(Bundle etat) {
        web = new WebView(this);
        web.setBackgroundColor(Color.TRANSPARENT);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(-1, -1);
        place.topMargin = (int) (44 * getResources().getDisplayMetrics().density);
        cadre.addView(web, place);
        if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) WebView.setWebContentsDebuggingEnabled(true);
        WebSettings r = web.getSettings();
        r.setJavaScriptEnabled(true);
        r.setDomStorageEnabled(true);
        r.setMediaPlaybackRequiresUserGesture(false);
        r.setAllowFileAccess(false);
        r.setAllowContentAccess(false);
        r.setTextZoom(100);
        web.addJavascriptInterface(pont, "NATIF");
        web.setWebViewClient(new Fichiers());
        web.setWebChromeClient(new Demandes());
        if (etat == null || web.restoreState(etat) == null) web.loadUrl("https://" + HOTE + "/index.html");
    }

    void couleur(String c) {
        try {
            int k = Color.parseColor(c);
            cadre.setBackgroundColor(k);
            getWindow().setStatusBarColor(k);
            getWindow().setNavigationBarColor(k);
        } catch (IllegalArgumentException ignore) { }
    }

    /** Sert les fichiers de l'application à la page ; tout le reste est refusé. */
    private class Fichiers extends WebViewClient {
        @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest q) {
            Uri u = q.getUrl();
            String s = u.getScheme();
            if (!"https".equals(s) && !"http".equals(s)) return null; // blob: et data: restent internes
            String nom = u.getPath() == null ? "" : u.getPath().replaceFirst("^/", "");
            if (HOTE.equals(u.getHost()) && !nom.contains("/")) try {
                byte[] d = lire(getAssets().open("forme/" + nom));
                if (nom.equals("index.html")) d = new String(d, StandardCharsets.UTF_8)
                    .replaceFirst("<link rel=\"stylesheet\" href=\"https://fonts[^>]*>", "<link rel=\"stylesheet\" href=\"polices.css\"><script src=\"natif.js\"></script>")
                    .getBytes(StandardCharsets.UTF_8);
                return new WebResourceResponse(type(nom), nom.endsWith("woff2") ? null : "utf-8", new ByteArrayInputStream(d));
            } catch (IOException ignore) { }
            return new WebResourceResponse("text/plain", "utf-8", 404, "Absent", null, new ByteArrayInputStream(new byte[0]));
        }
        /** Android peut arrêter le composant web (mémoire, plantage) : sans ceci, il ferme toute l'app. On le relance, sauf s'il retombe aussitôt. */
        @Override public boolean onRenderProcessGone(WebView v, android.webkit.RenderProcessGoneDetail det) {
            android.util.Log.w("Forme", "composant web arrêté, plantage : " + det.didCrash());
            if (v != web) return true;
            cadre.removeView(v);
            v.destroy();
            web = null;
            long t = android.os.SystemClock.elapsedRealtime();
            if (t - relance < 15000) { finish(); return true; }
            relance = t;
            cadre.post(() -> { if (!isDestroyed()) charger(null); });
            return true;
        }
        @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest q) { return !HOTE.equals(q.getUrl().getHost()); }
    }
    private static String type(String n) { return n.endsWith(".html") ? "text/html" : n.endsWith(".js") ? "text/javascript" : n.endsWith(".css") ? "text/css" : n.endsWith(".woff2") ? "font/woff2" : "text/plain"; }
    private static byte[] lire(InputStream i) throws IOException {
        try (InputStream e = i) { ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] t = new byte[16384]; int n; while ((n = e.read(t)) > 0) o.write(t, 0, n); return o.toByteArray(); }
    }

    private class Demandes extends WebChromeClient {
        @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> r, FileChooserParams p) {
            if (attente != null) attente.onReceiveValue(null);
            attente = r;
            try { startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*"), CHOIX); }
            catch (android.content.ActivityNotFoundException e) { attente = null; r.onReceiveValue(null); }
            return true;
        }
        @Override public void onPermissionRequest(PermissionRequest q) {
            boolean micro = false;
            for (String s : q.getResources()) micro |= PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(s);
            if (!micro || !HOTE.equals(q.getOrigin().getHost())) { q.deny(); return; }
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) accorder(q);
            else { demande = q; requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MICRO); }
        }
    }
    private void accorder(PermissionRequest q) { q.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE}); }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        super.onRequestPermissionsResult(code, p, r);
        if (code != MICRO || demande == null) return;
        PermissionRequest q = demande; demande = null;
        if (r.length > 0 && r[0] == PackageManager.PERMISSION_GRANTED) accorder(q); else q.deny();
    }
    @Override protected void onActivityResult(int code, int res, Intent d) {
        super.onActivityResult(code, res, d);
        if (code != CHOIX || attente == null) return;
        ValueCallback<Uri[]> r = attente; attente = null;
        r.onReceiveValue(res == RESULT_OK && d != null && d.getData() != null ? new Uri[]{d.getData()} : null);
    }
    @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); if (web != null) web.saveState(b); }
    // Retour : ferme la fenêtre ouverte dans la page, sinon met l'application en arrière-plan.
    // la page ferme d'abord ses propres fenêtres, puis on revient à l'accueil
    @Override public void onBackPressed() { if (web == null) { finish(); return; } web.evaluateJavascript("!!(window.__retour&&__retour())", v -> { if (!"true".equals(v)) finish(); }); }
    @Override protected void onDestroy() { cadre.removeAllViews(); if (web != null) web.destroy(); super.onDestroy(); }

    /** Lit le WAV préparé par la page et le verse dans Sable. */
    boolean verser(java.io.File f, String nom) {
        try {
            com.ankool29.osccolony.sable.SonBrut b = com.ankool29.osccolony.sable.Sons.INSTANCE.ouvrir(this, Uri.fromFile(f));
            com.ankool29.osccolony.sable.SonBrut s = new com.ankool29.osccolony.sable.SonBrut(nom, b.getDonnees(), b.getFs());
            runOnUiThread(() -> AccueilActivityKt.versSable(this, s));
            return true;
        } catch (Exception e) { android.util.Log.e("Forme", "verser", e); return false; }
    }
}
