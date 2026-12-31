#pragma once
// Lieu impossible : une pièce dessinée, dont chaque mur est un nœud. Tous les murs se renvoient le son par des lignes à retard longues comme les vraies distances
// (réseau de diffusion, d'après De Sena, Hacıhabiboğlu, Cvetković et Smith, 2015). Puis certains murs trichent : ils transposent, renversent le temps, chantent ou ouvrent sur un autre mur.
// Chaque mur rend au plus l'énergie reçue : quelle que soit la pièce, rien ne s'emballe. Tout vit dans le fil audio, sans verrou ni allocation.
#include <algorithm>
#include <atomic>
#include <cmath>
#include <cstdint>
#include <cstdlib>
#include <memory>
#include <vector>

#include "bande.h"

namespace lieu {
// Réglages de 0 à 1, même ordre et mêmes départs que ReglagesLieu.kt (vérifié par test). Ajouter seulement à la fin.
#define LIEU_REGLAGES(X) \
    X(ECHELLE, .45f) \
    X(DUREE, .50f) \
    X(LUMIERE, .60f) \
    X(RESPIRE, .0f) \
    X(INTERVALLE, 1.0f) \
    X(DIRECT, .50f) \
    X(HABITANT, .60f) \
    X(VOLUME, .70f)
enum Reglage {
#define X(n, d) n,
    LIEU_REGLAGES(X)
#undef X
    NB
};
enum Matiere { PIERRE, RIDEAU, MONTE, DESCEND, ENVERS, HARPE, PORTE, MATIERES };
enum Frappe { CLAQUE, GOUTTE, CLOCHE, MICRO, FRAPPES };
constexpr int MURS = 10, SOURCES = 6, VUE = 2 + 3 * MURS; // source 0 : l'habitant
constexpr int LONG = 1 << 16, LMAX = LONG - 80, TRANSPO = 1 << 13, RETOUR = 1 << 16, CORDE = 2048;

class Moteur {
public:
    Bande bande;
    Memoire memoire;
    /** Un autre instrument qui joue dans la pièce : remplit n trames stéréo. */
    void (*habiter)(float*, int, float) = nullptr;

    explicit Moteur(uint32_t g = 911) : graine(g | 1) {
        for (int i = 0; i < NB; ++i) regl[i].store(DEPARTS[i]);
        // calloc : les pages ne sont prises que si l'on ouvre l'instrument
        lignes.reset((float*)std::calloc((size_t)MURS * MURS * LONG, sizeof(float)));
        entrees.reset((float*)std::calloc((size_t)SOURCES * LONG, sizeof(float)));
        sorties.reset((float*)std::calloc((size_t)MURS * LONG, sizeof(float)));
        retours.reset((float*)std::calloc((size_t)MURS * RETOUR, sizeof(float)));
        const float d[] = {.12f, .2f, .88f, .2f, .88f, 1.1f, .12f, 1.1f};
        const int m[4] = {};
        piece(4, d, m);
        oreille(.35f, .8f);
        placer(.6f, .45f);
    }
    ~Moteur() { delete enAttente.load(); delete aJeter.load(); delete micro; }

    // ---- appelés par l'interface (un seul fil) ----
    void param(int i, float x) { if (i >= 0 && i < NB) regl[i].store(std::min(1.f, std::max(0.f, x)), std::memory_order_relaxed); }
    /** Coins x, y (largeur 1), et la matière du mur qui part de chaque coin. */
    void piece(int n, const float* xy, const int* m) {
        n = std::min(MURS, std::max(3, n));
        for (int i = 0; i < n; ++i) { cx[i].store(borne(xy[2 * i])); cy[i].store(borne(xy[2 * i + 1])); mat[i].store(std::min(MATIERES - 1, std::max(0, m[i]))); }
        nb.store(n);
    }
    void oreille(float x, float y) { ox.store(borne(x)); oy.store(borne(y)); }
    void placer(float x, float y) { hx.store(borne(x)); hy.store(borne(y)); }
    void frapper(int sorte, float x, float y) { const int e = ecrit.load(std::memory_order_relaxed); if (e - lu.load(std::memory_order_acquire) >= 32) return; file[e % 32] = {sorte, borne(x), borne(y)}; ecrit.store(e + 1, std::memory_order_release); }
    /** Figer : la résonance en cours dure toujours, et plus rien n'y entre. */
    void figer(bool oui) { fige.store(oui); }
    void taire() { silence.store(true); }
    /** Le son du micro, mono. */
    void charger(std::unique_ptr<std::vector<float>> s, float fs) { delete aJeter.exchange(nullptr); auto* p = new Prise{std::move(*s), fs}; delete enAttente.exchange(p); }
    /** Nombre de murs, niveau de l'habitant, puis x, y du coin (respiration comprise) et niveau du mur. */
    void vue(float* t) const { for (int i = 0; i < VUE; ++i) t[i] = image[i].load(std::memory_order_relaxed); }

    // ---- fil audio ----
    void rendre(float* s, int n, float fs) {
        if (!lignes || !entrees || !sorties || !retours) { std::fill(s, s + 2 * n, 0.f); return; }
        for (int i = 0; i < n;) {
            if (reste == 0) { controler(fs); reste = BLOC; }
            const int l = std::min(n - i, reste);
            float hab[2 * BLOC] = {};
            if (habiter) habiter(hab, l, fs);
            for (int q = 0; q < l; ++q) {
                const float x = .5f * (hab[2 * q] + hab[2 * q + 1]) * nivHab;
                suiviHab += .002f * (std::fabs(x) - suiviHab);
                echantillon(x, s[2 * (i + q)], s[2 * (i + q) + 1], fs);
            }
            i += l;
            reste -= l;
        }
        bande.copier(s, 2 * n);
        memoire.copier(s, 2 * n);
    }
    /** Énergie qui circule entre les murs, pour les tests. */
    double energie() const { double e = 0; for (int a = 0; a < murs; ++a) for (int b = 0; b < murs; ++b) if (a != b) for (int i = 1; i <= (int)d[a][b].v; ++i) { const float v = ligne(a, b)[(t - i) & (LONG - 1)]; e += v * v; } return e; }

private:
    static constexpr float DEPARTS[] = {
#define X(n, d) d,
        LIEU_REGLAGES(X)
#undef X
    };
    static constexpr int BLOC = 64;
    struct Libre { void operator()(float* p) const { std::free(p); } };
    using Tampon = std::unique_ptr<float[], Libre>;
    struct Prise { std::vector<float> d; float fs; };
    struct Coup { int sorte; float x, y; };
    /** Un retard qui glisse : bouger un mur fait un effet Doppler, jamais un clic. À l'arrêt il est entier, donc sans perte. */
    struct Retard { float v = 100, pas = 0; };
    struct Corps { bool vit = false; int sorte = 0; float x = .5f, y = .5f, t = 0, ph = 0, ph2 = 0, f = 440, b1 = 0, b2 = 0; double lit = 0; };
    std::atomic<float> regl[NB], cx[MURS], cy[MURS], ox{.5f}, oy{.5f}, hx{.5f}, hy{.5f}, image[VUE] = {};
    std::atomic<int> mat[MURS] = {}, nb{4}, ecrit{0}, lu{0};
    std::atomic<bool> fige{false}, silence{false};
    std::atomic<Prise*> enAttente{nullptr}, aJeter{nullptr};
    Prise* micro = nullptr;
    Coup file[32] = {};
    Tampon lignes, entrees, sorties, retours;
    float transpo[MURS][TRANSPO] = {}, corde[MURS][CORDE] = {};
    Retard d[MURS][MURS], dS[SOURCES][MURS], dO[MURS], dD[SOURCES];
    float gS[SOURCES][MURS] = {}, gD[SOURCES] = {}, gG[MURS] = {}, gR[MURS] = {}, pG[SOURCES] = {}, pD[SOURCES] = {};
    float filtre[MURS][MURS] = {}, niveau[MURS] = {}, phT[MURS] = {}, phR[MURS] = {}, grille[MURS] = {};
    int age[MURS] = {}, ageS = 0, murs = 0, matiere[MURS] = {}, lc[MURS] = {};
    Corps corps[SOURCES];
    int suivant = 0, reste = 0, tour = 0;
    uint32_t t = 0, graine;
    float g = .9f, clair = .8f, vol = 0, direct = .5f, nivHab = 0, suiviHab = 0, entree = 1, rapide = 0, souffle = 0, mute = 1, crete = 0;
    bool gel = false;

    static float borne(float x) { return std::isfinite(x) ? std::min(3.f, std::max(0.f, x)) : .5f; }
    float r(int i) const { return regl[i].load(std::memory_order_relaxed); }
    float al() { graine = graine * 1664525u + 1013904223u; return (float)(graine >> 8) / 16777216.f; }
    float* ligne(int a, int b) const { return &lignes[(size_t)(a * MURS + b) * LONG]; }
    float lire(const float* l, Retard& r) const {
        r.v += r.pas;
        const int e = (int)r.v;
        const float f = r.v - e, a = l[(t - e) & (LONG - 1)];
        return f == 0 ? a : a + f * (l[(t - e - 1) & (LONG - 1)] - a);
    }
    /** Vise un retard en échantillons ; la vitesse est limitée, comme celle d'une ambulance très pressée. */
    void viser(Retard& r, float cible, bool saut) {
        cible = std::min((float)LMAX, std::max(2.f, std::round(cible)));
        if (saut || r.v < 2) { r.v = cible; r.pas = 0; return; }
        const float e = cible - r.v;
        if (std::fabs(e) < 1.f) { r.v = cible; r.pas = 0; return; } // moins d'un échantillon : on se cale
        r.pas = std::min(.45f, std::max(-.45f, e * .012f / BLOC * 4));
        if (std::fabs(r.pas) * BLOC < 1.f) r.pas = std::copysign(std::min(1.f, std::fabs(e)) / BLOC, e);
    }

    float son(Corps& c, float fs) {
        if (!c.vit) return 0;
        const float dt = 1 / fs, W = 6.2831853f;
        float x = 0;
        c.t += dt;
        switch (c.sorte) {
            case CLAQUE: { // trois petits paquets de bruit, comme deux mains
                const float b = 2 * al() - 1;
                float e = 0;
                for (float q : {0.f, .009f, .019f}) if (c.t > q) e += std::exp(-(c.t - q) * (q > .015f ? 55.f : 380.f));
                c.b1 += .55f * (b - c.b1);
                c.b2 += .09f * (c.b1 - c.b2);
                x = (c.b1 - c.b2) * e * 1.1f;
                if (c.t > .25f) c.vit = false;
                break; }
            case GOUTTE:
                c.ph += c.f * (1 + 1.4f * std::min(1.f, c.t * 14)) * dt; c.ph -= std::floor(c.ph);
                x = std::sin(W * c.ph) * std::exp(-c.t * 26) * std::min(1.f, c.t * 900) * .9f;
                if (c.t > .4f) c.vit = false;
                break;
            case CLOCHE:
                c.ph += c.f * dt; c.ph -= std::floor(c.ph);
                c.ph2 += c.f * 3.51f * dt; c.ph2 -= std::floor(c.ph2);
                x = std::sin(W * c.ph + 1.6f * std::exp(-c.t * 6) * std::sin(W * c.ph2)) * std::exp(-c.t * 3.2f) * std::min(1.f, c.t * 900) * .55f;
                if (c.t > 2.5f) c.vit = false;
                break;
            default: {
                const int i = (int)c.lit;
                if (!micro || i + 1 >= (int)micro->d.size()) { c.vit = false; break; }
                const float f = (float)(c.lit - i);
                x = (micro->d[i] + f * (micro->d[i + 1] - micro->d[i])) * std::min(1.f, c.t * 400);
                c.lit += micro->fs / fs; }
        }
        return x;
    }

    /** Ce que le mur fait du son avant de le rendre. Jamais plus d'énergie qu'il n'en reçoit. */
    float tricher(int k, float x, float fs) {
        switch (matiere[k]) {
            case MONTE: case DESCEND: {
                float* b = transpo[k];
                b[t & (TRANSPO - 1)] = x;
                const float w = std::min(6000.f, .06f * fs), v = matiere[k] == MONTE ? rapide : -rapide;
                phT[k] += std::exp2(v / 12) / w - 1 / w;
                phT[k] -= std::floor(phT[k]);
                float s = 0;
                for (int h = 0; h < 2; ++h) { float p = phT[k] + .5f * h; p -= std::floor(p); const float q = 1 + (1 - p) * w; const int e = (int)q; const float f = q - e, a = b[(t - e) & (TRANSPO - 1)], u = std::sin(3.14159265f * p); s += u * u * (a + f * (b[(t - e - 1) & (TRANSPO - 1)] - a)); }
                if (matiere[k] == DESCEND) { grille[k] += .006f * (s - grille[k]); s -= grille[k]; } // sous 45 Hz, il ne reste qu'un grondement
                return s; }
            case ENVERS: { // deux têtes qui reculent, en fondu
                float* b = &retours[(size_t)k * RETOUR];
                b[t & (RETOUR - 1)] = x;
                const float w = std::min(30000.f, .42f * fs);
                phR[k] += 1 / w;
                phR[k] -= std::floor(phR[k]);
                float s = 0;
                for (int h = 0; h < 2; ++h) { float p = phR[k] + .5f * h; p -= std::floor(p); const float u = std::sin(3.14159265f * p); s += u * u * b[(t - 1 - (uint32_t)(2 * p * w)) & (RETOUR - 1)]; }
                return s; }
            case HARPE: { // une corde longue comme le mur : passe-tout accordé, moitié-moitié
                float* b = corde[k];
                const float v = b[(t - lc[k]) & (CORDE - 1)], y = v - .93f * x, e = x + .93f * y;
                b[t & (CORDE - 1)] = e;
                return .5f * (x - y); }
            case RIDEAU: grille[k] += .12f * (x - grille[k]); return grille[k] * .4f;
            default: return x;
        }
    }

    void echantillon(float hab, float& sg, float& sd, float fs) {
        const int n = murs, m = n - 1;
        const uint32_t ici = t & (LONG - 1);
        float src[MURS] = {}, G = 0, D = 0;
        for (int q = 0; q < SOURCES; ++q) {
            float* l = &entrees[(size_t)q * LONG];
            l[ici] = q == 0 ? hab : son(corps[q], fs);
            for (int k = 0; k < n; ++k) src[k] += gS[q][k] * lire(l, dS[q][k]);
            const float x = gD[q] * lire(l, dD[q]) * direct;
            G += x * pG[q];
            D += x * pD[q];
        }
        float dehors[MURS][MURS] = {}, sonne[MURS];
        for (int k = 0; k < n; ++k) {
            float in[MURS], s = 0;
            const float inj = .5f * src[k] * entree;
            for (int j = 0; j < n; ++j) {
                if (j == k) continue;
                float v = std::min(age[j], age[k]) > (int)d[j][k].v + 2 ? lire(ligne(j, k), d[j][k]) : (d[j][k].v += d[j][k].pas, 0.f);
                if (!gel) { filtre[j][k] += clair * (v - filtre[j][k]); v = filtre[j][k] * g; }
                in[j] = v + inj;
                s += in[j];
            }
            // le reflet se sépare en deux : ce que toutes les directions ont en commun, et le reste
            const float commun = s / m;
            float rendu = commun, garde = 1;
            const int q = matiere[k];
            if (!gel && q != PIERRE && q != PORTE) { rendu = tricher(k, commun, fs); garde = q == RIDEAU ? .3f : q == HARPE ? .97f : .86f; }
            for (int j = 0; j < n; ++j) if (j != k) dehors[k][j] = rendu + (commun - in[j]) * garde;
            sonne[k] = 2 * rendu;
        }
        if (!gel) { // les portes échangent tout ce qu'elles reçoivent ; une porte seule donne sur le vide
            int portes[MURS], np = 0;
            for (int k = 0; k < n; ++k) if (matiere[k] == PORTE) portes[np++] = k;
            if (np == 1) { sonne[portes[0]] = 0; std::fill(dehors[portes[0]], dehors[portes[0]] + n, 0.f); }
            else if (np > 1) {
                float copie[MURS][MURS], son[MURS];
                for (int i = 0; i < np; ++i) { son[i] = sonne[portes[i]]; for (int j = 0, c = 0; j < n; ++j) if (j != portes[i]) copie[i][c++] = dehors[portes[i]][j]; }
                for (int i = 0; i < np; ++i) { const int b = portes[(i + 1) % np]; sonne[b] = son[i]; for (int j = 0, c = 0; j < n; ++j) if (j != b) dehors[b][j] = copie[i][c++]; }
            }
        }
        for (int k = 0; k < n; ++k) {
            niveau[k] += .001f * (std::fabs(sonne[k]) - niveau[k]);
            float* o = &sorties[(size_t)k * LONG];
            o[ici] = sonne[k];
            const float y = lire(o, dO[k]);
            G += y * gG[k];
            D += y * gR[k];
        }
        for (int k = 0; k < n; ++k) for (int j = 0; j < n; ++j) if (j != k) { const float v = dehors[k][j] * mute; ligne(k, j)[ici] = std::fabs(v) < 1e-18f ? 0 : v; }
        for (int k = 0; k < n; ++k) if (age[k] < 1 << 20) ++age[k];
        ++t;
        // une longue résonance s'accumule : on la retient au lieu de la saturer
        const float fort = std::max(std::fabs(G), std::fabs(D)) * vol;
        crete += (fort > crete ? .002f : .00003f) * (fort - crete);
        const float tenue = vol * (crete > .32f ? .32f / crete : 1.f);
        sg = std::tanh(G * tenue);
        sd = std::tanh(D * tenue);
        vol += .002f * (2.6f * r(VOLUME) * r(VOLUME) - vol);
    }

    static float cote(float ax, float ay, float bx, float by, float px, float py) { return (bx - ax) * (py - ay) - (by - ay) * (px - ax); }

    void controler(float fs) {
        if (auto* p = enAttente.load(std::memory_order_acquire)) if (!aJeter.load()) if (enAttente.compare_exchange_strong(p, nullptr)) { aJeter.store(micro); micro = p; for (auto& c : corps) if (c.sorte == MICRO) c.vit = false; }
        const float dt = BLOC / fs;
        const bool veutTaire = silence.exchange(false);
        if (veutTaire) { for (int k = 0; k < MURS; ++k) { age[k] = 0; std::fill(filtre[k], filtre[k] + MURS, 0.f); std::fill(transpo[k], transpo[k] + TRANSPO, 0.f); std::fill(corde[k], corde[k] + CORDE, 0.f); } std::fill(&sorties[0], &sorties[0] + (size_t)MURS * LONG, 0.f); std::fill(&retours[0], &retours[0] + (size_t)MURS * RETOUR, 0.f); for (auto& c : corps) c.vit = false; }
        gel = fige.load();
        entree += .3f * ((gel ? 0.f : 1.f) - entree);
        direct = 1.6f * r(DIRECT);
        nivHab += .1f * (1.8f * r(HABITANT) * r(HABITANT) - nivHab);
        rapide = 1 + std::round(11 * r(INTERVALLE));
        const int n = nb.load();
        for (int k = murs; k < n; ++k) { age[k] = 0; for (int j = 0; j < MURS; ++j) { d[k][j].v = d[j][k].v = 0; filtre[k][j] = filtre[j][k] = 0; dS[j % SOURCES][k].v = 0; } dO[k].v = 0; std::fill(&sorties[(size_t)k * LONG], &sorties[(size_t)k * LONG] + LONG, 0.f); }
        for (auto& s : dS) for (int k = murs; k < n; ++k) s[k].v = 0;
        murs = n;
        // les coins, et la pièce qui respire
        const float re = gel ? 0 : r(RESPIRE);
        souffle += dt * (.12f + .35f * re);
        float X[MURS], Y[MURS], mx = 0, my = 0;
        for (int i = 0; i < n; ++i) { X[i] = cx[i].load(std::memory_order_relaxed); Y[i] = cy[i].load(std::memory_order_relaxed); mx += X[i] / n; my += Y[i] / n; }
        for (int i = 0; i < n; ++i) { const float e = 1 + .38f * re * std::sin(6.2831853f * souffle + 2.1f * i); X[i] = mx + (X[i] - mx) * e; Y[i] = my + (Y[i] - my) * e; }
        const float metres = 2 * std::pow(75.f, r(ECHELLE)), pas = metres / 343 * fs; // largeur de la vue : 2 à 150 m
        // le coup suivant
        for (int l = lu.load(std::memory_order_relaxed); l < ecrit.load(std::memory_order_acquire); lu.store(++l, std::memory_order_release)) {
            const Coup& o = file[l % 32];
            const int q = 1 + suivant;
            suivant = (suivant + 1) % (SOURCES - 1);
            Corps& c = corps[q];
            c = Corps();
            c.vit = true; c.sorte = std::min(FRAPPES - 1, std::max(0, o.sorte)); c.x = o.x; c.y = o.y;
            static constexpr int GAMME[12] = {0, 2, 4, 7, 9, 12, 14, 16, 19, 21, 24, 26};
            c.f = (c.sorte == GOUTTE ? 330.f : 220.f) * std::exp2(GAMME[std::min(11, std::max(0, (int)(o.x * 12)))] / 12.f);
            for (auto& k : dS[q]) k.v = 0;
            dD[q].v = 0;
            std::fill(&entrees[(size_t)q * LONG], &entrees[(size_t)q * LONG] + LONG, 0.f);
        }
        const float ex = ox.load(), ey = oy.load();
        corps[0].x = hx.load(); corps[0].y = hy.load();
        float px[MURS], py[MURS], total = 0;
        for (int k = 0; k < n; ++k) { // le nœud : là où le premier écho touche le mur
            const int b = (k + 1) % n;
            const float vx = X[b] - X[k], vy = Y[b] - Y[k], l2 = vx * vx + vy * vy + 1e-6f, l = std::sqrt(l2);
            const float a = std::fabs(cote(X[k], Y[k], X[b], Y[b], corps[0].x, corps[0].y)) / l, c = std::fabs(cote(X[k], Y[k], X[b], Y[b], ex, ey)) / l;
            const float ua = ((corps[0].x - X[k]) * vx + (corps[0].y - Y[k]) * vy) / l2, uc = ((ex - X[k]) * vx + (ey - Y[k]) * vy) / l2;
            const float u = std::min(.92f, std::max(.08f, a + c > 1e-4f ? (ua * c + uc * a) / (a + c) : .5f));
            px[k] = X[k] + u * vx;
            py[k] = Y[k] + u * vy;
            matiere[k] = mat[k].load(std::memory_order_relaxed);
            // la corde du mur : plus il est court, plus elle est aiguë, sur une gamme pentatonique
            static constexpr int PENTA[5] = {0, 3, 5, 7, 10};
            const int h = std::min(17, std::max(0, (int)(18 - 15 * l)));
            lc[k] = std::min(CORDE - 1, std::max(8, (int)std::round(fs / (110.f * std::exp2((PENTA[h % 5] + 12 * (h / 5)) / 12.f)))));
        }
        auto dist = [&](float ax, float ay, float bx, float by) { return std::hypot(ax - bx, ay - by); };
        for (int k = 0; k < n; ++k) {
            for (int j = 0; j < n; ++j) if (j != k) { const float q = dist(px[k], py[k], px[j], py[j]) * pas; total += std::min((float)LMAX, q); if (!gel) viser(d[k][j], q, false); else d[k][j].pas = 0, d[k][j].v = std::round(d[k][j].v); }
            const float q = dist(px[k], py[k], ex, ey), ang = (px[k] - ex) / (q + .02f);
            viser(dO[k], q * pas, false);
            const float a = 1.5f / (1 + 2.5f * q) / std::sqrt((float)n);
            gG[k] += .05f * (a * std::sqrt(.5f - .42f * ang) * 1.41f - gG[k]);
            gR[k] += .05f * (a * std::sqrt(.5f + .42f * ang) * 1.41f - gR[k]);
        }
        for (int q = 0; q < SOURCES; ++q) {
            const float sx = corps[q].x, sy = corps[q].y, e = dist(sx, sy, ex, ey), ang = (ex - sx) / (e + .05f);
            const bool neuf = dD[q].v < 1;
            viser(dD[q], e * pas, neuf);
            // un mur entre les deux étouffe le son direct
            bool cache = false;
            for (int k = 0; k < n; ++k) { const int b = (k + 1) % n; cache |= cote(X[k], Y[k], X[b], Y[b], sx, sy) * cote(X[k], Y[k], X[b], Y[b], ex, ey) < 0 && cote(sx, sy, ex, ey, X[k], Y[k]) * cote(sx, sy, ex, ey, X[b], Y[b]) < 0; }
            const float gd = (cache ? .15f : 1.f) / (1 + 2.5f * e), kk = neuf ? 1 : .05f;
            gD[q] += kk * (gd - gD[q]);
            pG[q] += kk * (std::sqrt(.5f + .42f * ang) * 1.41f - pG[q]);
            pD[q] += kk * (std::sqrt(.5f - .42f * ang) * 1.41f - pD[q]);
            for (int k = 0; k < n; ++k) { const float f = dist(sx, sy, px[k], py[k]); viser(dS[q][k], f * pas, neuf || dS[q][k].v < 2); gS[q][k] += kk * (1.5f / (1 + 2.5f * f) - gS[q][k]); }
        }
        // durée voulue : la perte à chaque mur dépend du trajet moyen, pas de la taille
        const float moyen = std::max(8.f, total / (n * (n - 1))), t60 = .25f * std::pow(160.f, r(DUREE));
        g = std::pow(10.f, -3 * moyen / (t60 * fs));
        clair = 1 - std::exp(-6.2831853f * 900.f * std::pow(20.f, r(LUMIERE)) / fs);
        if (++tour >= 6) {
            tour = 0;
            image[0].store((float)n, std::memory_order_relaxed);
            image[1].store(suiviHab, std::memory_order_relaxed);
            for (int i = 0; i < n; ++i) { image[2 + 3 * i].store(X[i], std::memory_order_relaxed); image[3 + 3 * i].store(Y[i], std::memory_order_relaxed); image[4 + 3 * i].store(niveau[i], std::memory_order_relaxed); }
        }
    }
};
}  // namespace lieu
