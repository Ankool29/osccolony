#pragma once
// Gosier : une bouche à sculpter. L'air part des cordes vocales, traverse un tuyau de 44 anneaux et sort par les lèvres (et le nez).
// Chaque anneau renvoie une partie de l'onde selon son diamètre (modèle de Kelly et Lochbaum, 1962) : la forme fait la voyelle, une fermeture fait la consonne.
// Le conduit est linéaire et commun à toutes les notes : un accord ne coûte qu'un seul conduit. Tout vit dans le fil audio, sans verrou ni allocation.
#include <algorithm>
#include <atomic>
#include <cmath>
#include <cstdint>

#include "bande.h"
#include "sable.h"  // réverbe Espace

namespace gosier {
// Réglages de 0 à 1, même ordre et mêmes départs que ReglagesGosier.kt (vérifié par test). Ajouter seulement à la fin.
#define GOS_REGLAGES(X) \
    X(TENSION, .55f) \
    X(SOUFFLE, .25f) \
    X(RAUQUE, .0f) \
    X(VIBRATO, .30f) \
    X(GLISSE, .30f) \
    X(TAILLE, .50f) \
    X(RESONANCE, .30f) \
    X(NEZ, .0f) \
    X(FOULE, .0f) \
    X(ESPACE, .25f) \
    X(VOLUME, .70f) \
    X(DEBIT, .45f) \
    X(ARTICULE, .60f) \
    X(MELODIE, .40f)
enum Reglage {
#define X(n, d) n,
    GOS_REGLAGES(X)
#undef X
    NB
};
constexpr int ANNEAUX = 44, NARINE = 17, NEZ_N = 28, VOIX = 8, CHANTEURS = 3, VUE = ANNEAUX + 6;
constexpr float DMAX = 3.2f;

// Voyelles : diamètres aux anneaux de contrôle, réglés par mesure des résonances (voir tests-moteur/test_gosier.cpp).
constexpr int REPERES = 7;
constexpr int REPERE[REPERES] = {5, 11, 17, 24, 31, 37, 43};
enum Voyelle { V_A, V_E, V_I, V_O, V_OU, V_TUYAU, VOYELLES };
constexpr float TABLE[VOYELLES][REPERES] = {
    {1.14f, .78f, .92f, 1.47f, 1.99f, 2.42f, 1.49f},
    {1.53f, 1.81f, 1.97f, 1.10f, .85f, 1.26f, 1.51f},
    {1.54f, 2.06f, 2.02f, 1.05f, .60f, .76f, 1.32f},
    {1.97f, .99f, 1.04f, 1.40f, 3.0f, 3.0f, .59f},
    {1.78f, 1.99f, 1.08f, .64f, 2.05f, 1.81f, .44f},
    {1.5f, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f}};
inline void former(const float* r, float* d) {
    for (int i = 0; i < ANNEAUX; ++i) {
        if (i < 3) { d[i] = .6f; continue; }
        int k = 0;
        while (k < REPERES - 2 && i > REPERE[k + 1]) ++k;
        const float t = std::min(1.f, std::max(0.f, (float)(i - REPERE[k]) / (REPERE[k + 1] - REPERE[k])));
        d[i] = r[k] + (r[k + 1] - r[k]) * (.5f - .5f * std::cos(3.14159265f * t));
    }
}
inline void voyelle(int v, float* d) { former(TABLE[std::min(VOYELLES - 1, std::max(0, v))], d); }

/** Un conduit : onde montante, onde descendante, et le nez en dérivation. */
struct Conduit {
    float R[ANNEAUX] = {}, L[ANNEAUX + 1] = {}, jR[ANNEAUX + 1] = {}, jL[ANNEAUX + 1] = {};
    float nR[NEZ_N] = {}, nL[NEZ_N + 1] = {}, kn[NEZ_N] = {};
    float k[ANNEAUX] = {}, dk[ANNEAUX] = {}, forme[ANNEAUX], voile = 0;
    float perte = .999f, levres = -.85f, glotte = .75f, reste = 0, y = 0, sg = 0;
    int bruitEn = 30;
    Conduit() {
        voyelle(V_TUYAU, forme);
        float a[NEZ_N];
        for (int i = 0; i < NEZ_N; ++i) { const float d = 2.f * i / NEZ_N, x = std::min(1.9f, d < 1 ? .4f + 1.6f * d : .5f + 1.5f * (2 - d)); a[i] = x * x; }
        for (int i = 1; i < NEZ_N; ++i) kn[i] = (a[i - 1] - a[i]) / (a[i - 1] + a[i]);
        viser(1);
    }
    static float aire(float d) { return std::max(1e-5f, d * d * (d > 0)); }
    /** Prépare le glissement vers la forme en cours, en n pas du conduit. */
    void viser(int n) {
        for (int i = 1; i < ANNEAUX; ++i) { const float a = aire(forme[i - 1]), b = aire(forme[i]); dk[i] = (std::min(.9995f, std::max(-.9995f, (a - b) / (a + b))) - k[i]) / n; }
    }
    /** Un pas : l'onde avance d'un anneau. */
    float pas(float source, float bruit) {
        R[bruitEn] += bruit * .5f;
        L[bruitEn] += bruit * .5f;
        jR[0] = L[0] * glotte + source;
        jL[ANNEAUX] = R[ANNEAUX - 1] * levres;
        for (int i = 1; i < ANNEAUX; ++i) {
            const float w = k[i] * (R[i - 1] + L[i]);
            jR[i] = R[i - 1] - w;
            jL[i] = L[i] + w;
        }
        float nez = 0;
        if (voile > .02f) { // le voile du palais s'ouvre : trois tuyaux se rejoignent
            const float a = aire(forme[NARINE - 1]), b = aire(forme[NARINE]), c = voile * voile;
            const float p = 2 * (a * R[NARINE - 1] + b * L[NARINE] + c * nL[0]) / (a + b + c);
            jL[NARINE] = p - R[NARINE - 1];
            jR[NARINE] = p - L[NARINE];
            float avant = p - nL[0];
            for (int i = 0; i < NEZ_N; ++i) { // en place : chaque jonction ne lit que l'ancien état
                const float ancien = nR[i];
                nR[i] = avant * perte;
                if (i + 1 < NEZ_N) { const float w = kn[i + 1] * (ancien + nL[i + 1]); avant = ancien - w; nL[i] = (nL[i + 1] + w) * perte; }
                else nL[i] = ancien * levres * perte;
            }
            nez = nR[NEZ_N - 1];
        }
        for (int i = 0; i < ANNEAUX; ++i) { R[i] = jR[i] * perte; L[i] = jL[i + 1] * perte; }
        return R[ANNEAUX - 1] + nez;
    }
    /** Un échantillon : `rythme` pas, comptés en fractions. Un petit conduit en fait beaucoup, un géant moins d'un. */
    float avancer(float source, float bruit, float rythme) {
        float faut = rythme, somme = 0;
        const float ds = source - sg;
        while (faut > 0) {
            if (reste <= 0) { y = pas(sg + ds * (1 - faut / rythme), bruit); reste = 1; }
            const float q = std::min(faut, reste);
            somme += q * y;
            faut -= q;
            reste -= q;
        }
        sg = source;
        for (int i = 1; i < ANNEAUX; ++i) k[i] += dk[i];
        return somme / rythme;
    }
    bool sain() const { float s = 0; for (int i = 0; i < ANNEAUX; ++i) s += std::fabs(R[i]) + std::fabs(L[i]); return s < 1e4f; }
    void vider() { std::fill(R, R + ANNEAUX, 0.f); std::fill(L, L + ANNEAUX + 1, 0.f); std::fill(nR, nR + NEZ_N, 0.f); std::fill(nL, nL + NEZ_N + 1, 0.f); y = 0; }
};

/** Débit d'air des cordes vocales, dérivé (Liljencrants et Fant, réglages Rd de Fant 1995). Recalculé à chaque battement. */
struct Glotte {
    float ph = 0, ta = .01f, te = .5f, decale = 0, delta = 1, alpha = 0, e0 = 0, om = 6, force = 1, etire = 1;
    bool impair = false;
    void battement(float tension, float rauque, float h1, float h2) {
        const float rd = std::min(2.7f, std::max(.5f, 3 * (1 - tension)));
        ta = std::max(.004f, -.01f + .048f * rd);
        const float rk = .224f + .118f * rd, rg = rk / 4 * (.5f + 1.2f * rk) / (.11f * rd - ta * (.5f + 1.2f * rk));
        const float tp = 1 / (2 * rg);
        te = tp * (1 + rk);
        const float ep = 1 / ta;
        decale = std::exp(-ep * (1 - te));
        delta = 1 - decale;
        const float bas = -(te - tp) / 2 + ((decale - 1) / ep + (1 - te) * decale) / delta;
        om = 3.14159265f / tp;
        const float s = std::sin(om * te);
        alpha = std::log(3.14159265f * s * bas / (2 * tp)) / (tp / 2 - te);
        e0 = -1 / (s * std::exp(alpha * te));
        // voix rauque : un battement sur deux s'affaiblit, et le rythme trébuche
        impair = !impair;
        force = (impair ? 1 - .75f * rauque : 1.f) * (1 - .4f * rauque * h1);
        etire = 1 + .10f * rauque * (h2 - .5f) + (impair ? .05f : -.05f) * rauque;
    }
    float onde(float t) const { return (t > te ? (decale - std::exp((te - t) / ta)) / delta : e0 * std::exp(alpha * t) * std::sin(om * t)) * force; }
};

struct Consonne { int lieu, sorte; bool sonore; }; // sorte : 0 occlusive, 1 frottée, 2 nasale, 3 effleurée
constexpr Consonne CONSONNES[14] = {{42, 0, true}, {42, 0, false}, {36, 0, true}, {36, 0, false}, {23, 0, true}, {23, 0, false}, {42, 2, true}, {36, 2, true}, {37, 1, false}, {32, 1, false}, {41, 1, true}, {35, 3, true}, {22, 1, true}, {28, 3, true}};

class Moteur {
public:
    Bande bande;
    Memoire memoire;
    explicit Moteur(uint32_t g = 4099) : graine(g | 1) {
        for (int i = 0; i < NB; ++i) regl[i].store(DEPARTS[i]);
        float d[ANNEAUX];
        voyelle(V_A, d);
        for (int i = 0; i < ANNEAUX; ++i) { voulu[i].store(d[i]); image[i].store(d[i]); for (auto& b : bouches) b.c.forme[i] = d[i]; }
        voyelle(V_TUYAU, neutre);
        inventer();
    }

    // ---- appelés par l'interface ----
    void param(int i, float x) { if (i >= 0 && i < NB) regl[i].store(std::min(1.f, std::max(0.f, x)), std::memory_order_relaxed); }
    /** Les 44 diamètres voulus ; la bouche y va à la vitesse des muscles. */
    void sculpter(const float* d) { for (int i = 0; i < ANNEAUX; ++i) voulu[i].store(std::isfinite(d[i]) ? std::min(DMAX, std::max(-.3f, d[i])) : 1.5f, std::memory_order_relaxed); }
    /** Un doigt dans la bouche la fait chanter, même sans touche enfoncée. */
    void toucher(bool oui) { touche.store(oui); }
    void parler(bool oui) { parle.store(oui); }
    void langue() { nouvelle.store(true); }
    void tenir(bool oui) { tient.store(oui); }
    void molette(float d) { plie.store(d, std::memory_order_relaxed); }
    /** Faux si la file est pleine : à redemander. Un seul fil à la fois. */
    bool note(int n, bool on, float force) {
        if (n < 0 || n > 127) return true;
        const int e = ecrit.load(std::memory_order_relaxed);
        if (e - lu.load(std::memory_order_acquire) >= 128) return false;
        file[e % 128] = {n, on, force};
        ecrit.store(e + 1, std::memory_order_release);
        return true;
    }
    void silence() { taire.store(true); }
    /** 44 diamètres, puis voile, intensité, bruit, anneau du bruit, hauteur (Hz), parole en cours. */
    void vue(float* t) const { for (int i = 0; i < VUE; ++i) t[i] = image[i].load(std::memory_order_relaxed); }

    // ---- fil audio ----
    void rendre(float* s, int n, float fs) {
        espace.regler(fs);
        const float doux = 1 - std::exp(-6.2831853f * 6500.f / fs);
        for (int i = 0; i < n;) {
            if (reste == 0) { controler(fs); reste = BLOC; }
            const int l = std::min(n - i, reste);
            for (int q = 0; q < l; ++q) {
                float g = 0, d = 0;
                for (int b = 0; b < CHANTEURS; ++b) {
                    Bouche& o = bouches[b];
                    if (o.gain < 1e-4f && o.gainVoulu <= 0) continue;
                    o.gain += .0004f * (o.gainVoulu - o.gain);
                    const float bruit = 2 * al() - 1;
                    grave += .12f * (bruit - grave); // le souffle du larynx est plus sourd que le frottement
                    float src = 0, ouvert = 0;
                    for (auto& v : voix) {
                        if (v.env < 1e-5f && !v.vit) continue;
                        Glotte& u = v.g[b];
                        u.ph += v.inc[b] / u.etire;
                        if (u.ph >= 1) { u.ph -= std::floor(u.ph); u.battement(tension, r(RAUQUE), al(), al()); }
                        const float t2 = u.ph - .5f * v.inc[b];
                        const float a = .5f * (u.onde(u.ph) + u.onde(t2 < 0 ? t2 + 1 : t2));
                        v.niv[b] += .004f * (v.env - v.niv[b]);
                        src += a * v.niv[b];
                        ouvert += v.niv[b] * (.35f + .65f * std::max(0.f, std::sin(6.2831853f * u.ph)));
                    }
                    voise[b] += .003f * (voisVoulu - voise[b]);
                    const float vo = voise[b], so = r(SOUFFLE);
                    const float air = std::min(1.6f, ouvert);
                    src = src * vo * (1 - .5f * so * so) + (2.2f * so * so + .9f * (1 - vo)) * air * (.35f * bruit + 1.1f * grave);
                    // un souffle trop aigu siffle au lieu de chuinter
                    s1[b] += doux * (bruit - s1[b]);
                    s2[b] += doux * (s1[b] - s2[b]);
                    const float f = (o.frotte * air * 2.6f + o.claque * 1.6f) * s2[b];
                    o.claque *= o.oubli;
                    float y = o.c.avancer(src + 1e-15f, f, o.rythme);
                    // volume égal d'une forme à l'autre, sans effacer les consonnes
                    o.moy += (y * y - o.moy) * .00006f;
                    y *= o.gain * o.egal;
                    g += y * o.pg;
                    d += y * o.pd;
                }
                vol += .002f * (1.6f * r(VOLUME) * r(VOLUME) - vol);
                esp += .002f * (r(ESPACE) - esp);
                float a, b;
                espace.passer((g + d) * .5f * .02f, .74f + .2f * esp, a, b);
                s[2 * (i + q)] = std::tanh((g + a * 3.f * esp) * vol);
                s[2 * (i + q) + 1] = std::tanh((d + b * 3.f * esp) * vol);
            }
            i += l;
            reste -= l;
        }
        bande.copier(s, 2 * n);
        memoire.copier(s, 2 * n);
    }

private:
    static constexpr float DEPARTS[] = {
#define X(n, d) d,
        GOS_REGLAGES(X)
#undef X
    };
    static constexpr int BLOC = 32;
    struct Evt { int n; bool on; float force; };
    struct Voix { bool vit = false, presse = false, tenue = false, fantome = false; int n = 0; float force = .8f, env = 0, h = 60, inc[CHANTEURS] = {}, niv[CHANTEURS] = {}, age = 0, vib = 0; Glotte g[CHANTEURS]; };
    struct Bouche { Conduit c; float gain = 0, gainVoulu = 0, rythme = 1.9f, frotte = 0, claque = 0, oubli = .99f, moy = 1e-3f, egal = 1, pg = .7f, pd = .7f; int ferme = 0; };
    struct Syllabe { int c, v; };
    std::atomic<float> regl[NB], voulu[ANNEAUX], image[VUE] = {}, plie{0};
    std::atomic<bool> touche{false}, parle{false}, nouvelle{false}, tient{false}, taire{false};
    Evt file[128] = {};
    std::atomic<int> ecrit{0}, lu{0};
    Voix voix[VOIX];
    Bouche bouches[CHANTEURS];
    sable::Espace espace;
    int reste = 0, derniere = 52, tour = 0;
    float neutre[ANNEAUX], vol = 0, esp = .25f, grave = 0, s1[CHANTEURS] = {}, s2[CHANTEURS] = {}, tension = .55f, voise[CHANTEURS] = {1, 1, 1}, voisVoulu = 1, hPrec = 52, temps = 0, errance = 0;
    bool fantome = false, tenait = false;
    uint32_t graine;
    // la parole
    Syllabe mots[10][3];
    int longueur[10], mot = 0, syl = 0, phrase = 0, consCour = -1, voyCour = 0;
    float tSyl = 0, dureeC = .1f, dureeS = .3f, chant = 0, chantVoulu = 0, pause = 0, melange[ANNEAUX], voilePar = 0;
    int inventaire[7], vocal[4];

    float r(int i) const { return regl[i].load(std::memory_order_relaxed); }
    float al() { graine = graine * 1664525u + 1013904223u; return (float)(graine >> 8) / 16777216.f; }
    int de(int n) { return std::min(n - 1, (int)(al() * n)); }

    /** Une langue : quelques consonnes, quelques voyelles, dix mots. C'est la répétition qui la fait sonner comme une langue. */
    void inventer() {
        for (auto& c : inventaire) c = de(14);
        for (auto& v : vocal) v = de(V_TUYAU);
        vocal[0] = V_A;
        for (int m = 0; m < 10; ++m) { longueur[m] = 1 + de(3); for (auto& s : mots[m]) s = {al() < .12f ? -1 : inventaire[de(7)], vocal[de(4)]}; }
        for (auto& x : melange) x = 1;
    }
    void syllabeSuivante() {
        if (++syl >= longueur[mot]) { syl = 0; mot = al() < .5f ? de(4) : de(10); if (++phrase > 3 + de(5)) { phrase = 0; pause = .25f + .5f * al(); } }
        const float v = std::exp2(2.4f * (r(DEBIT) - .5f)); // de lent à très vif
        const Syllabe s = mots[mot][syl];
        consCour = s.c;
        voyCour = s.v;
        dureeC = (.07f + .05f * al()) / std::sqrt(v);
        dureeS = dureeC + (.13f + .12f * al()) / v * (syl == longueur[mot] - 1 ? 1.5f : 1.f);
        chantVoulu = (al() + al() - 1) * 9.f * r(MELODIE) - phrase * .7f * r(MELODIE) + 2 * r(MELODIE);
        tSyl = 0;
    }
    void parole(float dt, float* cible, float& voile) {
        if (nouvelle.exchange(false)) { inventer(); syl = 99; tSyl = 99; pause = 0; }
        const bool oui = parle.load(std::memory_order_relaxed);
        const float ar = r(ARTICULE);
        voisVoulu = 1;
        float vit = 1;
        if (oui) {
            tSyl += dt;
            if (tSyl > dureeS) { if (pause > 0) { pause -= dt; vit = 0; } else syllabeSuivante(); }
        }
        silencePar = oui && vit == 0;
        chant += (1 - std::exp(-dt * 14)) * ((oui ? chantVoulu : 0) - chant);
        // la voyelle déforme ta bouche au lieu de la remplacer
        float f[ANNEAUX];
        voyelle(voyCour, f);
        const float fort = oui ? .30f + .6f * ar : 0, vite = 1 - std::exp(-dt * 22);
        for (int i = 3; i < ANNEAUX; ++i) { melange[i] += vite * (1 + fort * (f[i] / neutre[i] - 1) - melange[i]); cible[i] *= melange[i]; }
        float nasal = 0;
        if (oui && vit > 0 && consCour >= 0 && tSyl < dureeC && ar > .03f) {
            const Consonne& c = CONSONNES[consCour];
            const float vise = c.sorte == 1 ? .30f : c.sorte == 3 ? .55f : -.25f;
            for (int i = 3; i < ANNEAUX; ++i) {
                const float e = std::fabs((float)(i - c.lieu)) / (c.lieu > 40 ? 2.2f : 4.5f);
                if (e < 1) { const float w = (.5f + .5f * std::cos(3.14159f * e)) * std::min(1.f, ar * 1.7f); cible[i] = std::min(cible[i], cible[i] + w * (vise - cible[i])); }
            }
            if (!c.sonore) voisVoulu = 0;
            if (c.sorte == 2) nasal = .45f;
        }
        voilePar += (1 - std::exp(-dt * 60)) * (nasal - voilePar);
        voile = std::max(voile, voilePar);
    }
    bool silencePar = false;

    Voix& libre() {
        Voix* m = nullptr;
        for (auto& v : voix) if (!v.vit && v.env < 1e-4f) return v;
        for (auto& v : voix) if (!v.vit && (!m || v.env < m->env)) m = &v;
        if (!m) for (auto& v : voix) if (!m || v.age > m->age) m = &v;
        return *m;
    }
    void attaquer(int n, float force, bool fant) {
        Voix* v = nullptr;
        for (auto& w : voix) if (w.vit && w.n == n) v = &w;
        if (!v) {
            v = &libre();
            v->h = r(GLISSE) > .01f ? hPrec : (float)n;
            if (v->env < 1e-4f) for (int b = 0; b < CHANTEURS; ++b) { v->g[b].ph = al(); v->g[b].battement(tension, 0, 0, .5f); v->niv[b] = 0; }
            v->age = 0;
        }
        v->vit = true;
        v->n = n;
        v->force = .35f + .65f * force;
        v->fantome = fant;
        v->presse = !fant;
        v->tenue = !fant && tient.load();
        derniere = n;
        hPrec = (float)n;
    }
    void evenements() {
        const bool t = tient.load();
        if (tenait && !t) for (auto& v : voix) { v.tenue = false; if (v.vit && !v.presse && !v.fantome) v.vit = false; }
        tenait = t;
        if (taire.exchange(false)) for (auto& v : voix) v.vit = v.presse = v.tenue = false;
        for (int l = lu.load(std::memory_order_relaxed); l < ecrit.load(std::memory_order_acquire); lu.store(++l, std::memory_order_release)) {
            const Evt e = file[l % 128];
            Voix* v = nullptr;
            for (auto& w : voix) if (w.vit && !w.fantome && w.n == e.n) v = &w;
            if (e.on) { if (v && !v->presse && v->tenue) { v->vit = v->tenue = false; } else attaquer(e.n, e.force, false); }
            else if (v) { v->presse = false; if (!v->tenue) v->vit = false; }
        }
        bool vraie = false;
        for (auto& v : voix) vraie |= v.vit && !v.fantome;
        const bool veut = !vraie && (touche.load() || parle.load());
        for (auto& v : voix) if (v.vit && v.fantome && !veut) v.vit = false;
        if (veut && !fantome) attaquer(derniere, .7f, true);
        fantome = veut;
    }

    void controler(float fs) {
        const float dt = BLOC / fs;
        temps += dt;
        evenements();
        tension += .02f * (r(TENSION) - tension);
        errance += dt * 3 * ((al() - .5f) * 6 - errance);
        float cible[ANNEAUX], voile = .5f * r(NEZ), force = 0, haut = 0;
        for (int i = 0; i < ANNEAUX; ++i) cible[i] = voulu[i].load(std::memory_order_relaxed);
        parole(dt, cible, voile);
        // les voix
        const float gl = r(GLISSE), kg = gl < .01f ? 1 : 1 - std::exp(-dt / (.012f * std::exp2(gl * 5.f)));
        for (auto& v : voix) {
            const float but = v.vit && !silencePar ? v.force : 0;
            v.env += (1 - std::exp(-dt / (but > v.env ? .025f : .07f))) * (but - v.env);
            if (but == 0 && v.env < 1e-5f) v.env = 0;
            v.age += dt;
            v.h += kg * (v.n - v.h);
            v.vib += dt * (5.1f + .5f * std::sin(temps * .7f));
            v.vib -= std::floor(v.vib);
            const float pro = std::min(1.f, std::max(0.f, (v.age - .15f) * 2)), h = v.h + chant + plie.load(std::memory_order_relaxed) + pro * 1.1f * r(VIBRATO) * r(VIBRATO) * std::sin(6.2831853f * v.vib) + .10f * errance;
            static constexpr float FAUX[CHANTEURS] = {0, .13f, -.11f};
            for (int b = 0; b < CHANTEURS; ++b) v.inc[b] = std::min(.45f, 440.f * std::exp2((h + FAUX[b] + (b ? .10f * std::sin(temps * (1.1f + b * .37f) + v.n) : 0) - 69) / 12.f) / fs);
            if (v.env > force) { force = v.env; haut = v.inc[0] * fs; }
        }
        // les bouches
        static constexpr float TAILLE_REL[CHANTEURS] = {1.f, .84f, 1.2f};
        const float fo = r(FOULE), longueurT = std::exp2(3.f * (r(TAILLE) - .5f)), re = r(RESONANCE);
        for (int b = 0; b < CHANTEURS; ++b) {
            Bouche& o = bouches[b];
            o.gainVoulu = b == 0 ? 1 - .3f * fo : .75f * fo;
            const float pan = b == 0 ? .5f : b == 1 ? .5f - .38f * fo : .5f + .38f * fo;
            o.pg = std::sqrt(1 - pan) * 1.2f;
            o.pd = std::sqrt(pan) * 1.2f;
            if (o.gain < 1e-4f && o.gainVoulu <= 0) continue;
            o.rythme = 90600.f / fs / (longueurT * TAILLE_REL[b]);
            o.oubli = std::exp(-1 / (.004f * fs));
            Conduit& c = o.c;
            c.perte = 1 - .0035f * std::pow(.0143f, re);
            c.levres = -(.80f + .185f * re);
            c.glotte = .70f + .27f * re;
            // les chanteurs ne bougent pas tout à fait ensemble
            const float kd = 1 - std::exp(-dt * (b == 0 ? 75.f : b == 1 ? 50.f : 38.f)), vmax = 45 * dt;
            float etroit = 9;
            int ou = 30, fermeA = -1;
            for (int i = 0; i < ANNEAUX; ++i) {
                c.forme[i] += std::min(vmax, std::max(-vmax, kd * (cible[i] - c.forme[i])));
                if (i > 7 && c.forme[i] < etroit) { etroit = c.forme[i]; ou = i; }
            }
            if (etroit < .02f) fermeA = ou;
            // l'air bute puis éclate quand un passage fermé s'ouvre
            if (fermeA >= 0) ++o.ferme;
            else { if (o.ferme * dt > .015f && force > .02f) { o.claque = .9f * std::min(1.f, force * 1.4f) * std::min(1.f, o.ferme * dt * 14); c.bruitEn = std::min(ANNEAUX - 1, ou + 1); } o.ferme = 0; }
            const float passe = std::min(1.f, std::max(0.f, etroit * 9)), serre = std::min(1.f, std::max(0.f, (.75f - etroit) * 2.2f));
            o.frotte += .2f * (passe * serre * serre - o.frotte);
            if (o.claque < .01f) c.bruitEn = std::min(ANNEAUX - 1, ou + 1);
            c.voile += .15f * ((voile > .02f ? voile : 0) - c.voile);
            c.viser(BLOC);
            if (!c.sain()) c.vider();
            const float e = std::sqrt(o.moy) + .012f;
            if (force > .02f) o.egal += .03f * (std::min(5.f, std::max(.12f, .24f * std::sqrt(force) / e)) - o.egal);
        }
        if (++tour >= 12) {
            tour = 0;
            const Bouche& o = bouches[0];
            for (int i = 0; i < ANNEAUX; ++i) image[i].store(o.c.forme[i], std::memory_order_relaxed);
            const float t[6] = {o.c.voile, force, std::max(o.frotte, o.claque) * std::min(1.f, force * 1.5f), (float)o.c.bruitEn, haut, parle.load() ? 1.f : 0.f};
            for (int i = 0; i < 6; ++i) image[ANNEAUX + i].store(t[i], std::memory_order_relaxed);
        }
    }
};
}  // namespace gosier
