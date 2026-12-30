#pragma once
// Biotope : des percussions vivantes. Chaque créature porte un motif de 16 pas ; elle se nourrit des pas que son espèce laisse vides.
// Les rythmes s'emboîtent donc d'eux-mêmes, comme les voix d'une forêt où chaque animal cherche sa place dans le son.
// Vie, horloge et son avancent dans le fil audio, sans verrou ni allocation.
#include <algorithm>
#include <atomic>
#include <cmath>
#include <cstdint>

#include "bande.h"
#include "sable.h"  // réverbe Espace

namespace biotope {
// Réglages de 0 à 1, même ordre et mêmes départs que ReglagesBiotope.kt (vérifié par test). Ajouter seulement à la fin.
#define BIO_REGLAGES(X) \
    X(FERTILITE, .50f) \
    X(EVOLUTION, .50f) \
    X(MUTATION, .35f) \
    X(INSTINCT, .65f) \
    X(TEMPO, .42f) \
    X(SWING, .20f) \
    X(ESPACE, .25f) \
    X(VOLUME, .70f)
enum Reglage {
#define X(n, d) n,
    BIO_REGLAGES(X)
#undef X
    NB
};

enum Espece { TAMBOUR, CLAQUEUR, GRILLON, PIC, RODEUR, ESPECES };
constexpr int MAX = 20, PASMES = 16, VOIX = 40, CHAMPS = 10;

/** Ce que chaque espèce aime : le poids de chaque pas de la mesure. */
constexpr float GOUT[ESPECES][PASMES] = {
    {1.2f, .15f, .3f, .55f, .45f, .15f, .5f, .4f, .95f, .2f, .65f, .4f, .4f, .15f, .5f, .2f},
    {.05f, .1f, .2f, .3f, 1.3f, .1f, .25f, .5f, .1f, .5f, .35f, .3f, 1.3f, .15f, .4f, .5f},
    {.75f, .5f, 1.f, .55f, .75f, .5f, 1.f, .6f, .75f, .5f, 1.f, .55f, .75f, .5f, 1.f, .65f},
    {.3f, .5f, .5f, 1.f, .3f, .7f, .95f, .5f, .3f, .75f, .6f, 1.f, .3f, .7f, .95f, .5f},
    {.6f, .3f, .55f, .85f, .2f, .4f, .95f, .5f, .4f, .35f, .85f, .7f, .2f, .45f, .95f, .4f}};
constexpr int COUPS_MAX[ESPECES] = {5, 4, 8, 5, 5}, FAMILLE_MAX[ESPECES] = {3, 3, 4, 4, 3};

struct Creature {
    bool vit = false;
    int espece = 0, motif = 0, hauteur = 0, age = 0, id = 0;
    float duree = .5f, timbre = .5f, force = .8f, energie = 1;
    float x = .5f, y = .5f, vx = 0, vy = 0, cap = 0, eclat = 0;
};
inline int coups(int m) { int n = 0; for (; m; m &= m - 1) ++n; return n; }

class Moteur {
public:
    Bande bande;
    Memoire memoire;
    Creature c[MAX];
    int mesure = 0;
    long naissances = 0, morts = 0;

    explicit Moteur(uint32_t g = 7301) : graine(g) { for (int i = 0; i < NB; ++i) regl[i].store(DEPARTS[i]); semer(); montrer(); }

    // ---- appelés par l'interface (un seul fil) ----
    void param(int i, float x) { if (i >= 0 && i < NB) regl[i].store(std::min(1.f, std::max(0.f, x)), std::memory_order_relaxed); }
    void jouer(bool oui) { marche.store(oui); }
    void geler(bool oui) { gele.store(oui); }
    void orage() { ordre({1, 0, 0, 0}); }
    void renaitre() { ordre({2, 0, 0, 0}); }
    void poser(int espece, float x, float y) { ordre({3, espece, x, y}); }
    void retirer(float x, float y) { ordre({4, 0, x, y}); }
    void nourrir(bool oui, float x, float y) { nx.store(x, std::memory_order_relaxed); ny.store(y, std::memory_order_relaxed); nourrit.store(oui, std::memory_order_release); }
    void boite(float h) { haut.store(std::min(2.5f, std::max(.3f, h)), std::memory_order_relaxed); }
    /** Par créature : espèce (-1 : place vide), x, y, cap, motif, énergie, éclat, hauteur, durée, timbre. Puis pas en cours, mesure, éclair. */
    void vue(float* t) const { for (int i = 0; i < MAX * CHAMPS + 3; ++i) t[i] = image[i].load(std::memory_order_relaxed); }
    /** Remet un biotope gardé, au format de vue(). */
    void restaurer(const float* t) { if (aRestaurer.load(std::memory_order_acquire)) return; std::copy(t, t + MAX * CHAMPS, garde); aRestaurer.store(true, std::memory_order_release); }

    // ---- fil audio ----
    void rendre(float* s, int n, float fs) {
        espace.regler(fs);
        for (int i = 0; i < n;) {
            if (reste == 0) { avancer(fs); reste = BLOC; }
            const int l = std::min(n - i, reste);
            float g[BLOC] = {}, d[BLOC] = {}, e[BLOC] = {};
            // l'horloge tombe à l'échantillon près
            for (int k = 0; k < l;) {
                const bool va = marche.load(std::memory_order_relaxed);
                const int m = va ? std::min(l - k, std::max(1, (int)std::ceil(attente))) : l - k;
                for (auto& v : voix) if (v.vit) sonner(v, g + k, d + k, e + k, m, fs);
                k += m;
                if (va) { attente -= m; if (attente <= 0) { pas(fs); attente += duree(fs); } }
            }
            for (int k = 0; k < l; ++k) {
                vol += .002f * (1.5f * r(VOLUME) * r(VOLUME) - vol);
                esp += .002f * (r(ESPACE) - esp);
                float a, b;
                espace.passer(e[k] * .02f, .72f + .2f * esp, a, b);
                s[2 * (i + k)] = std::tanh((g[k] + a * 3.f * esp) * vol);
                s[2 * (i + k) + 1] = std::tanh((d[k] + b * 3.f * esp) * vol);
            }
            i += l;
            reste -= l;
        }
        bande.copier(s, 2 * n);
        memoire.copier(s, 2 * n);
    }
    int population(int e = -1) const { int n = 0; for (auto& a : c) n += a.vit && (e < 0 || a.espece == e); return n; }
    /** Battements par minute. */
    float tempo() const { return 60 + 130 * r(TEMPO); }
    /** Derniers coups déclenchés, pour les tests. */
    int foule[ESPECES][PASMES] = {};

private:
    static constexpr float DEPARTS[] = {
#define X(n, d) d,
        BIO_REGLAGES(X)
#undef X
    };
    static constexpr int BLOC = 192;
    struct Ordre { int quoi, espece; float x, y; };
    struct Voix { bool vit = false; int espece = 0; float t = 0, f = 0, ph = 0, ph2 = 0, dur = .1f, timbre = 0, g = 0, d = 0, b1 = 0, b2 = 0, env = 1, res[6] = {}; };
    std::atomic<float> regl[NB], nx{0}, ny{0}, haut{1.2f}, image[MAX * CHAMPS + 3] = {};
    std::atomic<bool> marche{true}, gele{false}, nourrit{false}, aRestaurer{false};
    Ordre file[64] = {};
    std::atomic<int> ecrit{0}, lu{0};
    float garde[MAX * CHAMPS] = {};
    Voix voix[VOIX];
    sable::Espace espace;
    int reste = 0, numero = 1, pasEnCours = 15, absence[ESPECES] = {}, tour = 0, attenteGen = 0;
    float attente = 0, vol = 0, esp = .25f, H = 1.2f, eclair = 0;
    uint32_t graine;

    float r(int i) const { return regl[i].load(std::memory_order_relaxed); }
    float al() { graine = graine * 1664525u + 1013904223u; return (float)(graine >> 8) / 16777216.f; }
    int de(int n) { return std::min(n - 1, (int)(al() * n)); }
    void ordre(Ordre o) { const int e = ecrit.load(std::memory_order_relaxed); if (e - lu.load(std::memory_order_acquire) >= 64) return; file[e % 64] = o; ecrit.store(e + 1, std::memory_order_release); }

    /** Durée du pas qui commence, swing compris : les pas impairs arrivent en retard. */
    float duree(float fs) const { const float d = fs * 15.f / tempo(), s = .34f * r(SWING); return pasEnCours % 2 == 0 ? d * (1 + s) : d * (1 - s); }

    // ---- la vie ----
    int gouter(int e, int n) { // n pas, choisis selon le goût de l'espèce
        int m = 0;
        for (int essai = 0; coups(m) < n && essai < 200; ++essai) { const int p = de(PASMES); if (al() < GOUT[e][p] * .8f) m |= 1 << p; }
        return m ? m : 1;
    }
    Creature* place() { for (auto& a : c) if (!a.vit) return &a; return nullptr; }
    Creature* creer(int e, int motif, float x, float y) {
        Creature* a = place();
        if (!a) return nullptr;
        *a = Creature();
        a->vit = true;
        a->espece = e;
        a->motif = motif;
        a->hauteur = de(5);
        a->duree = .25f + .5f * al();
        a->timbre = al();
        a->force = .65f + .35f * al();
        a->x = x;
        a->y = y;
        a->cap = al() * 6.2831853f;
        a->id = numero++;
        a->eclat = .6f;
        ++naissances;
        return a;
    }
    void semer() {
        for (auto& a : c) a.vit = false;
        auto hz = [&] { return .2f + .6f * al(); };
        creer(TAMBOUR, 1 << 0 | 1 << 8, hz(), hz());
        if (al() < .6f) creer(TAMBOUR, gouter(TAMBOUR, 1), hz(), hz());
        creer(CLAQUEUR, 1 << 4 | 1 << 12, hz(), hz());
        creer(GRILLON, 0x4444, hz(), hz());
        creer(GRILLON, gouter(GRILLON, 3), hz(), hz());
        creer(PIC, gouter(PIC, 2 + de(2)), hz(), hz());
        creer(PIC, gouter(PIC, 2), hz(), hz());
        creer(RODEUR, gouter(RODEUR, 2 + de(2)), hz(), hz());
        attenteGen = 2;
    }
    void muter(Creature& a) {
        const float q = al();
        const int n = coups(a.motif);
        if (q < .45f) { // déplace un coup
            int p; do p = de(PASMES); while (!(a.motif >> p & 1));
            static constexpr int D[6] = {-1, 1, -2, 2, 4, -4};
            const int v = (p + D[de(6)] + PASMES) % PASMES;
            if (!(a.motif >> v & 1)) a.motif = (a.motif & ~(1 << p)) | 1 << v;
        } else if (q < .62f && n < COUPS_MAX[a.espece]) a.motif |= 1 << de(PASMES);
        else if (q < .76f && n > 1) { int p; do p = de(PASMES); while (!(a.motif >> p & 1)); a.motif &= ~(1 << p); }
        else if (q < .88f) a.hauteur = std::min(9, std::max(0, a.hauteur + (al() < .5f ? -1 : 1)));
        else { a.duree = std::min(1.f, std::max(.05f, a.duree + .4f * (al() - .5f))); a.timbre = std::min(1.f, std::max(0.f, a.timbre + .5f * (al() - .5f))); }
    }
    void compter() {
        for (auto& f : foule) std::fill(f, f + PASMES, 0);
        for (auto& a : c) if (a.vit) for (int p = 0; p < PASMES; ++p) foule[a.espece][p] += a.motif >> p & 1;
    }
    /** Ce qu'une créature mange en une mesure, une fois la foule comptée. */
    float repas(const Creature& a) const {
        const float fert = .55f + 1.5f * r(FERTILITE), inst = r(INSTINCT);
        float s = 0;
        for (int p = 0; p < PASMES; ++p) if (a.motif >> p & 1) {
            int tous = 0;
            for (auto& f : foule) tous += f[p];
            const float gout = .6f + inst * (GOUT[a.espece][p] - .6f);
            s += fert * std::max(.02f, gout) / (float)(foule[a.espece][p] * foule[a.espece][p] * foule[a.espece][p]) / (1 + .22f * std::max(0, tous - 2));
        }
        return s;
    }
    void generation() {
        compter();
        for (auto& a : c) if (a.vit) {
            a.energie += .42f * (repas(a) - (.42f + .30f * coups(a.motif) * (a.espece == GRILLON ? .85f : 1.f)));
            a.energie = std::min(a.energie, 2.6f);
            ++a.age;
            if (a.age > 40) a.energie -= .02f * (a.age - 40);
        }
        // le rôdeur mange qui frappe en même temps que lui, tout près
        for (auto& a : c) if (a.vit && a.espece == RODEUR) for (auto& b : c) if (b.vit && b.espece != RODEUR && b.espece != GRILLON) {
            const int e = coups(a.motif & b.motif);
            if (e && std::hypot(a.x - b.x, a.y - b.y) < .32f) { b.energie -= .16f * e; a.energie += .10f * e; }
        }
        // au plus quelques changements par génération : le groove évolue, il ne saute pas
        int budget = 1 + (int)(r(EVOLUTION) * 2.2f);
        Creature* faible = nullptr;
        for (auto& a : c) if (a.vit && a.energie <= 0 && (!faible || a.energie < faible->energie)) faible = &a;
        if (faible && population() > 3) { faible->vit = false; ++morts; --budget; }
        for (; budget > 0; --budget) {
            Creature* f = nullptr;
            for (auto& a : c) if (a.vit && a.energie > 1.5f && population(a.espece) < FAMILLE_MAX[a.espece] && (!f || a.energie > f->energie)) f = &a;
            if (!f) break;
            f->energie *= .5f;
            const Creature mere = *f;
            if (Creature* b = creer(mere.espece, mere.motif, mere.x + .06f * (al() - .5f), mere.y + .06f * (al() - .5f))) {
                b->hauteur = mere.hauteur;
                b->duree = mere.duree;
                b->timbre = mere.timbre;
                b->force = mere.force;
                b->energie = mere.energie;
                // un petit identique affamerait sa mère : il naît toujours un peu différent
                const int fois = 1 + (int)(r(MUTATION) * 4 + al());
                // une portée d'essais : celui qui trouve le plus de place dans le rythme naît
                Creature mieux = *b;
                float mv = -1;
                for (int essai = 0; essai < 6; ++essai) {
                    Creature e = *b;
                    e.motif = mere.motif;
                    for (int k = 0; k < fois; ++k) muter(e);
                    for (int k = 0; k < 8 && e.motif == mere.motif; ++k) muter(e);
                    b->motif = e.motif;
                    compter();
                    const float v = repas(e) - .3f * coups(e.motif);
                    if (essai == 0 || v > mv) { mv = v; mieux = e; }
                }
                *b = mieux;
            }
        }
        // les vivants changent aussi un peu
        if (al() < r(MUTATION) * .5f) { const int k = de(MAX); if (c[k].vit) { Creature av = c[k]; compter(); const float m0 = repas(av); muter(c[k]); compter(); if (repas(c[k]) < m0 * .8f) c[k] = av; } }
        // une espèce disparue revient de l'extérieur après quelques générations
        for (int e = 0; e < ESPECES; ++e) {
            absence[e] = population(e) ? 0 : absence[e] + 1;
            if (absence[e] > 3 && r(FERTILITE) > .05f) { creer(e, gouter(e, e == GRILLON ? 4 : 2), al() < .5f ? .04f : .96f, .2f + .6f * al()); absence[e] = 0; break; }
        }
    }

    void pas(float fs) {
        pasEnCours = (pasEnCours + 1) % PASMES;
        if (pasEnCours == 0) {
            ++mesure;
            if (!gele.load(std::memory_order_relaxed) && --attenteGen <= 0) { // de toutes les 8 mesures à chaque mesure
                const float ev = r(EVOLUTION);
                attenteGen = ev < .02f ? 1 << 30 : ev < .25f ? 8 : ev < .5f ? 4 : ev < .75f ? 2 : 1;
                generation();
            } else if (attenteGen > 1000 && r(EVOLUTION) >= .02f) attenteGen = 1;
        }
        compter();
        for (auto& a : c) if (a.vit && (a.motif >> pasEnCours & 1)) { a.eclat = 1; frapper(a, fs, foule[a.espece][pasEnCours]); }
    }

    // ---- les mouvements ----
    void avancer(float fs) {
        for (int l = lu.load(std::memory_order_relaxed); l < ecrit.load(std::memory_order_acquire); lu.store(++l, std::memory_order_release)) obeir(file[l % 64]);
        if (aRestaurer.load(std::memory_order_acquire)) {
            for (int i = 0; i < MAX; ++i) {
                const float* t = garde + i * CHAMPS;
                Creature a;
                a.vit = t[0] >= 0 && t[0] < ESPECES && (int)t[4] > 0 && (int)t[4] < 65536 && std::isfinite(t[1] + t[2] + t[3] + t[5]);
                if (a.vit) { a.espece = (int)t[0]; a.x = clamp(t[1]); a.y = clamp(t[2]); a.cap = t[3]; a.motif = (int)t[4]; a.energie = std::min(2.6f, std::max(.2f, t[5])); a.hauteur = std::min(9, std::max(0, (int)t[7])); a.duree = clamp(t[8]); a.timbre = clamp(t[9]); a.id = numero++; }
                c[i] = a;
            }
            if (population() == 0) semer();
            aRestaurer.store(false, std::memory_order_release);
        }
        H += .2f * (haut.load(std::memory_order_relaxed) - H);
        const float dt = BLOC / fs;
        const bool mange = nourrit.load(std::memory_order_acquire);
        const float fx = nx.load(std::memory_order_relaxed), fy = ny.load(std::memory_order_relaxed);
        for (auto& a : c) {
            if (!a.vit) continue;
            a.eclat *= std::exp(-dt * 7.f);
            // nage : un cap qui dérive, on s'écarte des siens, le rôdeur poursuit, les autres fuient
            float ax = .05f * std::cos(a.cap), ay = .05f * std::sin(a.cap);
            a.cap += dt * 2.2f * std::sin(a.id * 1.7f + a.age + a.x * 9 + a.y * 7);
            for (auto& b : c) if (b.vit && &b != &a) {
                float x = b.x - a.x, y = (b.y - a.y) * H;
                const float d = std::hypot(x, y) + 1e-4f;
                x /= d;
                y /= d;
                if (d < .15f) { ax -= .5f * (.15f - d) / .15f * x; ay -= .5f * (.15f - d) / .15f * y; }
                if (d < .4f && a.espece == RODEUR && b.espece != RODEUR && b.espece != GRILLON) { ax += .05f * x; ay += .05f * y; }
                if (d < .3f && b.espece == RODEUR && a.espece != RODEUR && a.espece != GRILLON) { ax -= .07f * x; ay -= .07f * y; }
            }
            if (mange) {
                float x = fx - a.x, y = (fy - a.y) * H;
                const float d = std::hypot(x, y) + 1e-4f;
                if (d < .6f) { ax += .5f * x / d * std::min(1.f, d / .1f); ay += .5f * y / d * std::min(1.f, d / .1f); }
                if (d < .2f) a.energie = std::min(2.6f, a.energie + dt * .7f);
            }
            const float m = .13f;
            if (a.x < m) ax += 3 * (m - a.x); if (a.x > 1 - m) ax -= 3 * (a.x - 1 + m);
            if (a.y * H < m) ay += 3 * (m - a.y * H); if (a.y * H > H - m) ay -= 3 * (a.y * H - H + m);
            a.vx += dt * (2.5f * ax - 1.6f * a.vx);
            a.vy += dt * (2.5f * ay - 1.6f * a.vy);
            // chaque coup est aussi un coup de nageoire
            const float el = 1 + 2.2f * a.eclat;
            const float bx = .065f, by = .065f / H;  // jamais coupée par le bord
            a.x = std::min(1 - bx, std::max(bx, a.x + dt * a.vx * el));
            a.y = std::min(1 - by, std::max(by, a.y + dt * a.vy * el / H));
            if (std::hypot(a.vx, a.vy) > .01f) { float d = std::atan2(a.vy, a.vx) - a.cap; d -= 6.2831853f * std::round(d / 6.2831853f); a.cap += dt * 1.5f * d; }
        }
        eclair *= std::exp(-dt * 3.f);
        if (++tour >= 3) { tour = 0; montrer(); }
    }
    static float clamp(float x) { return std::min(1.f, std::max(0.f, x)); }
    void obeir(const Ordre& o) {
        if (o.quoi == 1) { // l'orage : les faibles meurent, les autres mutent
            eclair = 1;
            for (auto& a : c) if (a.vit) { if (al() < .35f && population() > 4) { a.vit = false; ++morts; } else { const int n = 2 + de(3); for (int k = 0; k < n; ++k) muter(a); a.energie = std::max(a.energie, .8f); } }
            tonner();
        } else if (o.quoi == 2) semer();
        else if (o.quoi == 3 && o.espece >= 0 && o.espece < ESPECES) {
            // il choisit les pas les plus libres : poser une créature complète le rythme au lieu de le brouiller
            compter();
            int best = 1;
            float bv = -1;
            for (int k = 0; k < 24; ++k) { Creature a; a.espece = o.espece; a.motif = gouter(o.espece, o.espece == GRILLON ? 3 + de(3) : 1 + de(3)); for (int p = 0; p < PASMES; ++p) foule[a.espece][p] += a.motif >> p & 1; const float v = repas(a) / std::sqrt((float)coups(a.motif)); for (int p = 0; p < PASMES; ++p) foule[a.espece][p] -= a.motif >> p & 1; if (v > bv) { bv = v; best = a.motif; } }
            if (Creature* a = creer(o.espece, best, clamp(o.x), clamp(o.y))) { a->energie = 1.3f; }
        } else if (o.quoi == 4) {
            Creature* p = nullptr;
            float pd = .11f;
            for (auto& a : c) if (a.vit) { const float d = std::hypot(a.x - o.x, (a.y - o.y) * H); if (d < pd) { pd = d; p = &a; } }
            if (p) { p->vit = false; ++morts; }
        }
    }
    void montrer() {
        for (int i = 0; i < MAX; ++i) { const Creature& a = c[i]; const float t[CHAMPS] = {a.vit ? (float)a.espece : -1.f, a.x, a.y, a.cap, (float)a.motif, a.energie, a.eclat, (float)a.hauteur, a.duree, a.timbre}; for (int k = 0; k < CHAMPS; ++k) image[i * CHAMPS + k].store(t[k], std::memory_order_relaxed); }
        image[MAX * CHAMPS].store((float)pasEnCours, std::memory_order_relaxed);
        image[MAX * CHAMPS + 1].store((float)mesure, std::memory_order_relaxed);
        image[MAX * CHAMPS + 2].store(eclair, std::memory_order_relaxed);
    }

    // ---- les voix ----
    Voix* libre() { Voix* b = &voix[0]; for (auto& v : voix) { if (!v.vit) return &v; if (v.t > b->t) b = &v; } return b; }
    void frapper(const Creature& a, float fs, int nombre) {
        static constexpr int GAMME[10] = {0, 3, 5, 7, 10, 12, 15, 17, 19, 22};
        Voix& v = *libre();
        v = Voix();
        v.vit = true;
        v.espece = a.espece;
        v.timbre = a.timbre;
        const float ton = std::exp2(GAMME[a.hauteur] / 12.f), accent = pasEnCours % 4 == 0 ? 1.f : .84f;
        static constexpr float NIVEAU[ESPECES] = {.95f, .62f, .26f, .42f, .50f};
        float n = NIVEAU[a.espece] * a.force * accent / std::sqrt((float)std::max(1, nombre));
        switch (a.espece) {
            case TAMBOUR: v.f = 44.f * std::exp2(a.hauteur / 24.f); v.dur = .10f + .32f * a.duree; break;
            case CLAQUEUR: v.f = 165.f * std::exp2(a.hauteur / 18.f); v.dur = .05f + .16f * a.duree; break;
            case GRILLON: v.f = 5200.f * std::exp2(a.hauteur / 14.f); v.dur = .012f + .10f * a.duree * a.duree; break;
            case PIC: v.f = 220.f * ton; v.dur = .05f + .22f * a.duree; break;
            default: v.f = 55.f * ton; v.dur = .09f + .30f * a.duree;
        }
        const float pan = a.espece == TAMBOUR || a.espece == RODEUR ? .5f + .15f * (a.x - .5f) : .12f + .76f * a.x;
        v.g = n * std::sqrt(1 - pan) * 1.41f;
        v.d = n * std::sqrt(pan) * 1.41f;
        (void)fs;
    }
    void tonner() { Voix& v = *libre(); v = Voix(); v.vit = true; v.espece = ESPECES; v.dur = .9f; v.g = v.d = .5f; }

    void sonner(Voix& v, float* g, float* d, float* e, int n, float fs) {
        const float dt = 1 / fs, W = 6.2831853f;
        const float env = std::exp(-dt / v.dur);
        for (int k = 0; k < n; ++k) {
            float x = 0;
            const float att = std::min(1.f, v.t * 1400.f);
            switch (v.espece) {
                case TAMBOUR: { // sinus qui chute, avec un claquement
                    const float f = v.f * (1 + (3.5f + 3 * v.timbre) * std::exp(-v.t * 55.f));
                    v.ph += f * dt; v.ph -= std::floor(v.ph);
                    x = std::sin(W * v.ph) * v.env;
                    x = std::tanh(x * (1.2f + 1.4f * v.timbre)) + .25f * (2 * al() - 1) * std::exp(-v.t * 420.f);
                    break; }
                case CLAQUEUR: { // bruit filtré et deux corps de peau
                    const float b = 2 * al() - 1, c1 = std::min(.9f, W * (900.f + 1800.f * v.timbre) * dt);
                    v.b1 += c1 * (b - v.b1);
                    v.ph += v.f * (1 + .6f * std::exp(-v.t * 60.f)) * dt; v.ph -= std::floor(v.ph);
                    x = (b - v.b1) * v.env * .9f + std::sin(W * v.ph) * std::exp(-v.t * 28.f) * .7f;
                    break; }
                case GRILLON: { // six carrés inharmoniques, passe-haut
                    static constexpr float R[6] = {1.f, 1.342f, 1.2312f, 1.6532f, 1.9523f, 2.1523f};
                    float s = 0;
                    for (int q = 0; q < 6; ++q) { v.res[q] += v.f * .23f * R[q] * dt; v.res[q] -= std::floor(v.res[q]); s += v.res[q] < .5f ? 1 : -1; }
                    s = s / 6 * (1 - .6f * v.timbre) + (2 * al() - 1) * .8f * v.timbre;
                    const float c1 = std::min(.95f, W * v.f * dt * .7f);
                    v.b1 += c1 * (s - v.b1);
                    const float h = s - v.b1;
                    v.b2 += c1 * (h - v.b2);
                    x = (h - v.b2) * v.env * 1.6f;
                    break; }
                case PIC: { // bois ou cloche selon le timbre : deux opérateurs FM
                    const float ra = v.timbre < .5f ? 2.76f : 1.41f;
                    v.ph += v.f * dt; v.ph -= std::floor(v.ph);
                    v.ph2 += v.f * ra * dt; v.ph2 -= std::floor(v.ph2);
                    x = std::sin(W * v.ph + (1.f + 2.6f * v.timbre) * std::exp(-v.t / (v.dur * .35f)) * std::sin(W * v.ph2)) * v.env;
                    break; }
                case RODEUR: { // basse : dent de scie adoucie, filtre qui se referme
                    const float f0 = v.f * dt;
                    v.ph += f0; if (v.ph >= 1) v.ph -= 1;
                    float s = 2 * v.ph - 1;
                    if (v.ph < f0) { const float q = v.ph / f0; s -= q + q - q * q - 1; } else if (v.ph > 1 - f0) { const float q = (v.ph - 1) / f0; s -= q * q + q + q + 1; }
                    const float c1 = std::min(.6f, W * (v.f * 1.5f + (500.f + 2600.f * v.timbre) * std::exp(-v.t / (v.dur * .45f))) * dt);
                    v.b1 += c1 * (s - v.b1);
                    v.b2 += c1 * (v.b1 - v.b2);
                    x = std::tanh(v.b2 * 1.8f) * v.env;
                    break; }
                default: v.b1 += .02f * (2 * al() - 1 - v.b1); v.b2 += .02f * (v.b1 - v.b2); x = v.b2 * 22.f * v.env * std::min(1.f, v.t * 30.f);
            }
            x *= att;
            g[k] += x * v.g;
            d[k] += x * v.d;
            if (v.espece != TAMBOUR && v.espece != RODEUR) e[k] += x * (v.g + v.d) * .5f;
            v.env *= env;
            v.t += dt;
        }
        if (v.t > .02f && v.env < 3e-4f) v.vit = false;
    }
};
}  // namespace biotope
