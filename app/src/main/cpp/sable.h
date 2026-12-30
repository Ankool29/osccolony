#pragma once
// Sable : un son brisé en grains qui tombent, s'entassent et jouent leur fragment en heurtant quelque chose.
// Physique et son avancent ensemble dans le fil audio, sans verrou ni allocation.
#include <cmath>
#include <memory>
#include <vector>

#include "bande.h"

namespace sable {
// Réglages de 0 à 1, même ordre et mêmes départs que modele/ReglagesSable.kt (vérifié par test). Ajouter seulement à la fin.
#define SAB_REGLAGES(X) \
    X(TAILLE, .40f) \
    X(HAUTEUR, .50f) \
    X(DOUCEUR, .25f) \
    X(DENSITE, .50f) \
    X(NOMBRE, .60f) \
    X(GRAVITE, .50f) \
    X(REBOND, .45f) \
    X(ESPACE, .35f) \
    X(VOLUME, .70f) \
    X(ACCORD, .50f) \
    X(VENT, .0f)
enum Reglage {
#define X(n, d) n,
    SAB_REGLAGES(X)
#undef X
    NB
};

constexpr int GRAINS = 1400, DOIGTS = 10, VOIX = 96, PAS = 192, CHOCS = 9000, PLANCHES = 64, COUCHES = 3;
constexpr float EPAIS = .007f;   // demi-épaisseur d'une planche
constexpr float RAYON = .0115f;  // la boîte a une largeur de 1

struct Son { std::vector<float> g, d; float fs = 48000; };

/** Petite réverbe à peignes amortis et passe-tout (structure de Schroeder et Moorer). */
class Espace {
public:
    void regler(float fs) { if (fs == f) return; f = fs; for (int c = 0; c < 2; ++c) { for (int i = 0; i < 6; ++i) lp[c][i] = std::min(MAXP - 1, (int)(P[i] * fs / 44100) + 23 * c); for (int i = 0; i < 3; ++i) la[c][i] = std::min(MAXA - 1, (int)(A[i] * fs / 44100) + 23 * c); } }
    void passer(float e, float retour, float& g, float& d) {
        for (int c = 0; c < 2; ++c) {
            float s = 0;
            for (int i = 0; i < 6; ++i) { float& x = p[c][i][ip[c][i]]; s += x; m[c][i] += .72f * (x - m[c][i]); x = e + retour * m[c][i] + 1e-20f; if (++ip[c][i] >= lp[c][i]) ip[c][i] = 0; }
            for (int i = 0; i < 3; ++i) { float& x = a[c][i][ia[c][i]]; const float y = x - .5f * s; x = s + .5f * y; s = y; if (++ia[c][i] >= la[c][i]) ia[c][i] = 0; }
            (c ? d : g) = s;
        }
    }
private:
    static constexpr int P[6] = {1116, 1188, 1277, 1356, 1491, 1617}, A[3] = {556, 441, 225}, MAXP = 4000, MAXA = 1400;
    float p[2][6][MAXP] = {}, a[2][3][MAXA] = {}, m[2][6] = {}, f = 0;
    int lp[2][6] = {}, la[2][3] = {}, ip[2][6] = {}, ia[2][3] = {};
};

class Moteur {
public:
    Bande bande;
    Memoire memoire;
    Moteur() { for (int i = 0; i < NB; ++i) regl[i].store(DEPARTS[i]); charger(0, carillon()); }
    ~Moteur() { for (int k = 0; k < COUCHES; ++k) { delete attente[k].load(); delete poubelle[k].load(); delete sons[k]; } }

    // ---- appelés par l'interface ----
    void param(int i, float x) { if (i >= 0 && i < NB) regl[i].store(std::min(1.f, std::max(0.f, x)), std::memory_order_relaxed); }
    /** Met un son dans une couche (un son vide la retire). L'ancien, rendu par le fil audio, est effacé ici : jamais dans le fil audio. */
    void charger(int k, std::unique_ptr<Son> s) { if (k < 0 || k >= COUCHES) return; delete poubelle[k].exchange(nullptr); delete attente[k].exchange(s.release()); }
    /** Les doigts attirent le sable au lieu de le repousser. */
    void aimanter(bool oui) { aimant.store(oui); }
    void incliner(float x, float y) { gx.store(x, std::memory_order_relaxed); gy.store(y, std::memory_order_relaxed); }
    void boite(float h) { haut.store(std::min(2.5f, std::max(.4f, h)), std::memory_order_relaxed); }
    /** Le décor : x0, y0, x1, y1 (y de 0 à 1), ton (-1 grave à 1 aigu), tourne (0 ou 1, autour du centre), par planche. */
    void decor(const float* t, int n) {
        n = std::min(n, PLANCHES);
        for (int i = 0; i < 6 * n; ++i) plan[i].store(t[i], std::memory_order_relaxed);
        nplan.store(n, std::memory_order_release);
    }
    float angle() const { return angleVu.load(std::memory_order_relaxed); }
    void verser() { versement.store(true); }
    void couler(bool oui) { coule.store(oui); }
    void doigt(int j, bool pose, float x, float y) { if (j < 0 || j >= DOIGTS) return; dx[j].store(x, std::memory_order_relaxed); dy[j].store(y, std::memory_order_relaxed); dp[j].store(pose, std::memory_order_release); }
    /** x, y, éclat pour chaque grain ; x < 0 : pas encore versé. */
    void vue(float* t) const { for (int i = 0; i < 3 * GRAINS; ++i) t[i] = image[i].load(std::memory_order_relaxed); }

    // ---- fil audio ----
    void rendre(float* s, int n, float fs) {
        espace.regler(fs);
        for (int i = 0; i < n;) {
            if (reste == 0) { avancer(fs); reste = PAS; }
            const int l = std::min(n - i, reste);
            float g[PAS] = {}, d[PAS] = {};
            for (auto& v : voix) if (v.reste > 0) jouer(v, g, d, l);
            for (int k = 0; k < l; ++k) {
                vol += .002f * (volC - vol);
                esp += .002f * (espC - esp);
                float a, b;
                espace.passer((g[k] + d[k]) * .012f, .80f + .17f * esp, a, b);
                s[2 * (i + k)] = std::tanh((g[k] * (1 - .4f * esp) + a * 3.f * esp) * vol);
                s[2 * (i + k) + 1] = std::tanh((d[k] * (1 - .4f * esp) + b * 3.f * esp) * vol);
            }
            i += l;
            reste -= l;
        }
        bande.copier(s, 2 * n);
        memoire.copier(s, 2 * n);
    }
    int actifs() const { int n = 0; for (auto e : etat) n += e; return n; }
    float px[GRAINS] = {}, py[GRAINS] = {}, vx[GRAINS] = {}, vy[GRAINS] = {};
    bool etat[GRAINS] = {};
    long declenches = 0;

    /** Le son de départ : quelques cloches, pour jouer sans rien enregistrer. */
    static std::unique_ptr<Son> carillon() {
        auto s = std::make_unique<Son>();
        const int n = 48000 * 5;
        s->g.assign(n, 0);
        s->d.assign(n, 0);
        const int notes[] = {50, 57, 62, 65, 69, 74, 72, 77, 81, 76, 69, 62};
        for (int k = 0; k < 12; ++k) {
            const float f = 440 * std::pow(2.f, (notes[k] - 69) / 12.f), pan = .5f + .35f * std::sin(k * 2.1f);
            const int o = k * 19000;
            const float r[] = {1, 2.76f, 5.4f, 8.93f}, a[] = {.5f, .28f, .15f, .07f};
            for (int i = 0; o + i < n && i < 90000; ++i) { float x = 0; for (int h = 0; h < 4; ++h) if (f * r[h] < 16000) x += a[h] * std::exp(-i / 48000.f * (1.6f + 2.2f * h)) * std::sin(6.2831853f * f * r[h] * i / 48000.f); x *= std::min(1.f, i / 60.f); s->g[o + i] += x * (1 - pan); s->d[o + i] += x * pan; }
        }
        return s;
    }

private:
    static constexpr float DEPARTS[] = {
#define X(n, d) d,
        SAB_REGLAGES(X)
#undef X
    };
    struct Voix { const Son* son = nullptr; double pos = 0; float pas = 0, g = 0, d = 0; int reste = 0, total = 1, attaque = 1; };
    struct Choc { int i, j; float nx, ny, v; };
    std::atomic<float> regl[NB], gx{0}, gy{1}, haut{1.2f}, dx[DOIGTS] = {}, dy[DOIGTS] = {}, image[3 * GRAINS] = {};
    std::atomic<float> plan[6 * PLANCHES] = {}, angleVu{0};
    std::atomic<int> nplan{0};
    struct Planche { float x0, y0, x1, y1, ton; bool tourne; } pl[PLANCHES];
    int np = 0;
    float tourAngle = 0;
    std::atomic<bool> versement{true}, coule{false}, aimant{false}, dp[DOIGTS] = {};
    std::atomic<Son*> attente[COUCHES] = {}, poubelle[COUCHES] = {};
    Son* sons[COUCHES] = {};
    int plein[COUCHES] = {}, nc = 0;  // couches occupées, dans l'ordre
    Voix voix[VOIX];
    Espace espace;
    Choc chocs[CHOCS];
    float ax[GRAINS], ay[GRAINS], eclat[GRAINS] = {}, repos[GRAINS] = {}, doigtX[DOIGTS] = {}, doigtY[DOIGTS] = {};
    bool doigtLa[DOIGTS] = {};
    static constexpr int COLS = 44, LIGS = 112;
    int tete[COLS * LIGS], suite[GRAINS], nchocs = 0, reste = 0, prochain = 0, tour = 0;
    float horloge = 0, vol = 0, volC = 0, esp = .3f, espC = .3f, H = 1.2f, niveau[COUCHES] = {}, temps = 0;
    uint32_t graine = 4242;
    float r(int i) const { return regl[i].load(std::memory_order_relaxed); }
    float al() { graine = graine * 1664525u + 1013904223u; return (float)(graine >> 8) / 16777216.f; }
    int voulus() const { return 100 + (int)(r(NOMBRE) * (GRAINS - 100)); }

    void naitre(int i, float ux, float uy) { // en haut, à l'opposé de la pesanteur
        const float cx = .5f, cy = H / 2, k = std::min(.5f / std::max(.001f, std::fabs(ux)), H / 2 / std::max(.001f, std::fabs(uy))) - .03f / std::max(std::fabs(ux), std::fabs(uy));
        const float cote = nc > 1 ? (i % nc - .5f * (nc - 1)) * .24f : 0;  // un bec par couche
        px[i] = std::min(1 - RAYON, std::max(RAYON, cx - ux * k - uy * cote + (al() - .5f) * .07f));
        py[i] = std::min(H - RAYON, std::max(RAYON, cy - uy * k + ux * cote + (al() - .5f) * .03f));
        vx[i] = ux * .3f + (al() - .5f) * .25f;
        vy[i] = uy * .3f + (al() - .5f) * .25f;
        etat[i] = true;
        repos[i] = .05f;
    }

    void avancer(float fs) {
        for (int k = 0; k < COUCHES; ++k)
            if (Son* s = attente[k].exchange(nullptr)) {
                for (auto& v : voix) if (v.son == sons[k]) v.reste = 0;
                Son* a = sons[k];
                sons[k] = s;
                poubelle[k].store(a);
                versement.store(true);
                mesurer(k);
            }
        nc = 0;
        for (int k = 0; k < COUCHES; ++k) if (sons[k] && sons[k]->g.size() >= 64) plein[nc++] = k;
        H += .2f * (haut.load(std::memory_order_relaxed) - H);
        volC = 1.5f * r(VOLUME) * r(VOLUME);
        espC = r(ESPACE);
        const float dt = PAS / fs;
        float X = gx.load(std::memory_order_relaxed), Y = gy.load(std::memory_order_relaxed);
        const float force = std::hypot(X, Y), ux = force > .05f ? X / force : 0, uy = force > .05f ? Y / force : 1, G = .8f * std::pow(12.f, r(GRAVITE));
        if (versement.exchange(false)) { std::fill(etat, etat + GRAINS, false); prochain = 0; horloge = 0; }
        const int n = voulus();
        for (int i = n; i < GRAINS; ++i) etat[i] = false;
        // les grains tombent dans l'ordre du son : en versant, on le réentend
        float duree = 2;
        for (int k = 0; k < nc; ++k) duree = std::max(duree, std::min(8.f, sons[plein[k]]->g.size() / sons[plein[k]]->fs));
        temps += dt;
        if (temps > 6283.1853f) temps -= 6283.1853f;
        horloge += dt;
        while (prochain < n && horloge * n >= prochain * duree) naitre(prochain++, ux, uy);
        if (prochain > n) prochain = n;
        np = nplan.load(std::memory_order_acquire);
        for (int k = 0; k < np; ++k) { auto g = [&](int c) { return plan[6 * k + c].load(std::memory_order_relaxed); }; pl[k] = {g(0), g(1) * H, g(2), g(3) * H, g(4), g(5) > .5f}; }
        const int sous = 2;
        nchocs = 0;
        for (int k = 0; k < sous; ++k) physique(dt / sous, X * G, Y * G, n, ux, uy);
        sonner(n, dt, fs);
        if (++tour >= 3) { tour = 0; for (int i = 0; i < GRAINS; ++i) { image[3 * i].store(etat[i] ? px[i] : -1.f, std::memory_order_relaxed); image[3 * i + 1].store(py[i] / H, std::memory_order_relaxed); image[3 * i + 2].store(eclat[i], std::memory_order_relaxed); } }
        for (float& e : eclat) e *= .93f;
    }

    void ranger(int n) {
        std::fill(tete, tete + COLS * LIGS, -1);
        for (int i = 0; i < n; ++i) if (etat[i]) { const int c = cellule(px[i], py[i]); suite[i] = tete[c]; tete[c] = i; }
    }
    static int cellule(float x, float y) { return std::min(LIGS - 1, std::max(0, (int)(y * (COLS - 1)))) * COLS + std::min(COLS - 1, std::max(0, (int)(x * (COLS - 1)))); }
    void noter(int i, int j, float nx, float ny, float v) { if (nchocs < CHOCS) chocs[nchocs++] = {i, j, nx, ny, v}; }

    void physique(float dt, float X, float Y, int n, float ux, float uy) {
        const int debut = nchocs;
        const float frein = std::exp(-.25f * dt);
        // le vent : des bourrasques qui tournent, plus fortes par endroits
        const float ve = r(VENT) * r(VENT) * 9.f, v1 = std::sin(temps * 1.1f), v2 = std::sin(temps * .37f + 1), v3 = std::cos(temps * .8f);
        const bool attire = aimant.load(std::memory_order_relaxed);
        for (int i = 0; i < n; ++i) if (etat[i]) {
            float fx = X, fy = Y;
            if (ve > 0) { fx += ve * (v1 + .7f * std::sin(5.f * py[i] + temps * 2.3f)); fy += ve * (v2 * .5f + .9f * std::sin(6.f * px[i] + v3 * 3.f) - .35f); }
            float fr = frein;
            if (attire) for (int j = 0; j < DOIGTS; ++j) if (doigtLa[j]) {
                const float x = doigtX[j] - px[i], y = doigtY[j] - py[i], d = std::hypot(x, y);
                if (d < .8f && d > 1e-4f) { const float a = 26.f * (1 - d / .8f); fx += a * x / d; fy += a * y / d; fr *= 1 - 3.f * dt * (1 - d / .8f); }
            }
            vx[i] = (vx[i] + fx * dt) * fr;
            vy[i] = (vy[i] + fy * dt) * fr;
            const float v = std::hypot(vx[i], vy[i]);
            if (v > 4.5f) { vx[i] *= 4.5f / v; vy[i] *= 4.5f / v; }
            ax[i] = px[i];
            ay[i] = py[i];
            px[i] += vx[i] * dt;
            py[i] += vy[i] * dt;
        }
        // les doigts repoussent le sable ; ils bougent sans à-coups
        for (int j = 0; j < DOIGTS; ++j) {
            const bool la = dp[j].load(std::memory_order_acquire);
            const float x = dx[j].load(std::memory_order_relaxed), y = dy[j].load(std::memory_order_relaxed) * H;
            if (la && !doigtLa[j]) { doigtX[j] = x; doigtY[j] = y; }
            doigtLa[j] = la;
            if (!la) continue;
            doigtX[j] += .25f * (x - doigtX[j]);
            doigtY[j] += .25f * (y - doigtY[j]);
        }
        const bool ouvert = coule.load(std::memory_order_relaxed);
        tourAngle += dt * .7f;
        if (tourAngle > 6.2831853f) tourAngle -= 6.2831853f;
        angleVu.store(tourAngle, std::memory_order_relaxed);
        ranger(n);
        for (int tourne = 0; tourne < 3; ++tourne) {
            for (int i = 0; i < n; ++i) {
                if (!etat[i]) continue;
                const int cx = std::min(COLS - 1, std::max(0, (int)(px[i] * (COLS - 1)))), cy = std::min(LIGS - 1, std::max(0, (int)(py[i] * (COLS - 1))));
                for (int q = std::max(0, cy - 1); q <= std::min(LIGS - 1, cy + 1); ++q)
                    for (int p = std::max(0, cx - 1); p <= std::min(COLS - 1, cx + 1); ++p)
                        for (int j = tete[q * COLS + p]; j >= 0; j = suite[j]) {
                            if (j <= i) continue;
                            float x = px[j] - px[i], y = py[j] - py[i];
                            const float d2 = x * x + y * y;
                            if (d2 >= 4 * RAYON * RAYON) continue;
                            const float d = std::sqrt(d2);
                            if (d > 1e-6f) { x /= d; y /= d; } else { x = 1; y = 0; }
                            const float e = .5f * (2 * RAYON - d);
                            px[i] -= x * e;
                            py[i] -= y * e;
                            px[j] += x * e;
                            py[j] += y * e;
                            if (tourne == 0) noter(i, j, x, y, (vx[i] - vx[j]) * x + (vy[i] - vy[j]) * y);
                        }
                if (!attire) for (int j = 0; j < DOIGTS; ++j) if (doigtLa[j]) { const float x = px[i] - doigtX[j], y = py[i] - doigtY[j], d = std::hypot(x, y), R = .065f; if (d < R && d > 1e-5f) { px[i] = doigtX[j] + x / d * R; py[i] = doigtY[j] + y / d * R; if (tourne == 0) noter(i, -1, -x / d, -y / d, (R - d) / dt * .25f); } }
                mur(i, ouvert, ux, uy, tourne);
            }
            for (int k = 0; k < np; ++k) planche(k, tourne);
        }
        // vitesse déduite du déplacement réel, puis rebond et frottement aux contacts
        for (int i = 0; i < n; ++i) if (etat[i]) { vx[i] = (px[i] - ax[i]) / dt; vy[i] = (py[i] - ay[i]) / dt; }
        const float reb = .85f * r(REBOND), frot = .06f;
        for (int k = debut; k < nchocs; ++k) {
            const Choc& c = chocs[k];
            const bool deux = c.j >= 0;
            const float rx = vx[c.i] - (deux ? vx[c.j] : 0), ry = vy[c.i] - (deux ? vy[c.j] : 0), vn = rx * c.nx + ry * c.ny;
            float jn = c.v > .15f ? -reb * c.v - std::max(vn, -reb * c.v) : (vn > 0 ? -vn : 0);
            if (jn > 0) jn = 0;
            const float tx = rx - vn * c.nx, ty = ry - vn * c.ny, m = deux ? .5f : 1.f;
            vx[c.i] += m * (jn * c.nx - frot * tx);
            vy[c.i] += m * (jn * c.ny - frot * ty);
            if (deux) { vx[c.j] -= m * (jn * c.nx - frot * tx); vy[c.j] -= m * (jn * c.ny - frot * ty); }
        }
        // garde-fou : rien ne sort, rien ne diverge
        for (int i = 0; i < n; ++i) if (etat[i] && !(std::isfinite(px[i] + py[i] + vx[i] + vy[i]))) naitre(i, ux, uy);
    }

    /** Repousse les grains proches d'une planche (un trait à bouts ronds). */
    void planche(int k, int tourne) {
        Planche p = pl[k];
        if (p.tourne) {
            const float c = std::cos(tourAngle), s = std::sin(tourAngle), cx = .5f, cy = H / 2;
            auto rot = [&](float& x, float& y) { const float a = x - cx, b = y - cy; x = cx + a * c - b * s; y = cy + a * s + b * c; };
            rot(p.x0, p.y0);
            rot(p.x1, p.y1);
        }
        const float ex = p.x1 - p.x0, ey = p.y1 - p.y0, l2 = ex * ex + ey * ey, D = RAYON + EPAIS, u = COLS - 1;
        const int cx0 = std::max(0, (int)((std::min(p.x0, p.x1) - D) * u) - 1), cx1 = std::min(COLS - 1, (int)((std::max(p.x0, p.x1) + D) * u) + 1), cy0 = std::max(0, (int)((std::min(p.y0, p.y1) - D) * u) - 1), cy1 = std::min(LIGS - 1, (int)((std::max(p.y0, p.y1) + D) * u) + 1);
        const float portee = D + 2.2f / u, long1 = std::sqrt(l2);
        for (int q = cy0; q <= cy1; ++q)
            for (int c = cx0; c <= cx1; ++c) {
                // la case est-elle près du trait ?
                if (long1 > .05f) { const float mx = (c + .5f) / u - p.x0, my = (q + .5f) / u - p.y0; if (std::fabs(mx * ey - my * ex) > portee * long1) continue; }
                for (int i = tete[q * COLS + c]; i >= 0; i = suite[i]) {
                    const float rx = px[i] - p.x0, ry = py[i] - p.y0, t = l2 > 1e-9f ? std::min(1.f, std::max(0.f, (rx * ex + ry * ey) / l2)) : 0;
                    float x = rx - t * ex, y = ry - t * ey;
                    const float d2 = x * x + y * y;
                    if (d2 >= D * D) continue;
                    const float d = std::sqrt(d2);
                    if (d > 1e-6f) { x /= d; y /= d; } else { x = 0; y = -1; }
                    px[i] += x * (D - d);
                    py[i] += y * (D - d);
                    if (tourne == 0) noter(i, -2 - k, -x, -y, -(vx[i] * x + vy[i] * y));
                }
            }
    }

    /** Ton d'une planche, ramené sur une gamme pentatonique mineure : tout décor sonne juste. */
    float intervalle(int k) const {
        static constexpr int G[5] = {0, 3, 5, 7, 10};
        const float v = pl[k].ton * 24.f * r(ACCORD);
        int best = 0;
        for (int o = -2; o <= 2; ++o) for (int g : G) if (std::fabs(12 * o + g - v) < std::fabs(best - v)) best = 12 * o + g;
        return (float)best;
    }

    void mur(int i, bool ouvert, float ux, float uy, int tourne) {
        const float R = RAYON;
        auto un = [&](bool dehors, float nx, float ny, float le) {
            if (!dehors) return;
            // trou au milieu de la paroi du bas : le grain repart d'en haut
            if (ouvert && nx * ux + ny * uy > .7f && le < .05f) { if ((nx < 0 ? px[i] < -R : nx > 0 ? px[i] > 1 + R : ny < 0 ? py[i] < -R : py[i] > H + R)) { naitre(i, ux, uy); ax[i] = px[i] - vx[i] * .002f; ay[i] = py[i] - vy[i] * .002f; } return; }
            if (tourne == 0) noter(i, -1, nx, ny, vx[i] * nx + vy[i] * ny);
            if (nx < 0) px[i] = R; else if (nx > 0) px[i] = 1 - R; else if (ny < 0) py[i] = R; else py[i] = H - R;
        };
        un(px[i] < R, -1, 0, std::fabs(py[i] - H / 2));
        un(px[i] > 1 - R, 1, 0, std::fabs(py[i] - H / 2));
        un(py[i] < R, 0, -1, std::fabs(px[i] - .5f));
        un(py[i] > H - R, 0, 1, std::fabs(px[i] - .5f));
    }

    /** Les chocs les plus forts font sonner leur grain. */
    void sonner(int n, float dt, float fs) {
        for (int i = 0; i < n; ++i) if (repos[i] > 0) repos[i] -= dt;
        if (nc == 0) return;
        const float dens = r(DENSITE);
        tirage += dt * 25.f * std::pow(28.f, dens);  // de 25 à 700 grains par seconde
        int max = (int)tirage;
        tirage -= max;
        max = std::min(max, 12);
        const float seuil = .22f;
        for (int q = 0; q < max; ++q) {
            int m = -1;
            float mv = seuil;
            for (int k = 0; k < nchocs; ++k) { const Choc& c = chocs[k]; if (c.v > mv && (repos[c.i] <= 0 || (c.j >= 0 && repos[c.j] <= 0))) { mv = c.v; m = k; } }
            if (m < 0) break;
            const Choc& c = chocs[m];
            const int i = repos[c.i] <= 0 ? c.i : c.j;
            declencher(i, mv, n, fs, c.j <= -2 && -2 - c.j < np ? intervalle(-2 - c.j) : 0);
            repos[i] = .06f;
        }
    }
    float tirage = 0;

    void declencher(int i, float v, int n, float fs, float plus) {
        Voix* a = nullptr;
        for (auto& z : voix) if (z.reste <= 0) { a = &z; break; }
        if (!a) return;
        // les couches se partagent les grains à tour de rôle
        const int k = plein[i % nc];
        const Son* son = sons[k];
        a->son = son;
        const float N = (float)son->g.size(), ton = std::round((r(HAUTEUR) - .5f) * 48.f);
        a->pas = son->fs / fs * std::exp2((ton + plus) / 12.f);
        const float duree = .012f * std::pow(50.f, r(TAILLE));  // 12 à 600 ms
        const double p0 = std::min(1., (double)(i / nc) / std::max(1, n / nc)) * (N - 5) + 1;
        a->total = std::max(32, (int)std::min(duree * fs, (float)((N - 3 - p0) / a->pas)));
        if (p0 + a->total * a->pas > N - 3) { a->pos = std::max(1., N - 3 - (double)a->total * a->pas); if (a->pos + a->total * a->pas > N - 3) return; } else a->pos = p0;
        a->reste = a->total;
        a->attaque = std::max(16, (int)(a->total * (.02f + .48f * r(DOUCEUR))));
        const float f = std::min(1.f, .25f + .3f * v), pan = .15f + .7f * std::min(1.f, std::max(0.f, px[i])), q = f * niveau[k];
        a->g = q * std::sqrt(1 - pan) * 1.41f;
        a->d = q * std::sqrt(pan) * 1.41f;
        eclat[i] = 1;
        ++declenches;
    }
    void mesurer(int k) { const Son* son = sons[k]; double s = 0; for (size_t i = 0; i < son->g.size(); ++i) s += son->g[i] * son->g[i] + son->d[i] * son->d[i]; niveau[k] = std::min(12.f, .11f / (float)std::sqrt(s / (2 * son->g.size() + 1) + 1e-8)); }

    void jouer(Voix& v, float* g, float* d, int l) {
        const float *G = v.son->g.data(), *D = v.son->d.data();
        for (int k = 0; k < l && v.reste > 0; ++k, --v.reste) {
            const int fait = v.total - v.reste;
            float e = fait < v.attaque ? (float)fait / v.attaque : (float)v.reste / (v.total - v.attaque);
            e = e * e * (3 - 2 * e);
            const int i = (int)v.pos;
            const float f = (float)(v.pos - i);
            auto cub = [&](const float* p) { const float a = p[i - 1], b = p[i], c = p[i + 1], z = p[i + 2]; return b + .5f * f * (c - a + f * (2 * a - 5 * b + 4 * c - z + f * (3 * (b - c) + z - a))); };
            g[k] += e * v.g * cub(G);
            d[k] += e * v.d * cub(D);
            v.pos += v.pas;
        }
    }
};
}  // namespace sable
