#pragma once
// Jardin : la plante est la partition. La sève part de la racine en rythme ; chaque nœud qu'elle atteint sonne, plus aigu s'il est haut.
// Une fourche fait deux voix, un entre-nœud long fait un silence. Les plantes poussent, fleurissent, fanent et se ressèment en changeant un peu.
// Tout vit dans le fil audio, sans verrou ni allocation.
#include <algorithm>
#include <atomic>
#include <cmath>
#include <cstdint>

#include "bande.h"
#include "sable.h"  // réverbe Espace

namespace jardin {
// Réglages de 0 à 1, même ordre et mêmes départs que ReglagesJardin.kt (vérifié par test). Ajouter seulement à la fin.
#define JAR_REGLAGES(X) \
    X(CROISSANCE, .50f) \
    X(VIE, .50f) \
    X(RAMURE, .50f) \
    X(SEMIS, .50f) \
    X(TEMPO, .40f) \
    X(GAMME, .0f) \
    X(TONIQUE, .82f) \
    X(ESPACE, .35f) \
    X(VOLUME, .70f)
enum Reglage {
#define X(n, d) n,
    JAR_REGLAGES(X)
#undef X
    NB
};
enum Espece { FOUGERE, BAMBOU, ROSIER, LIANE, CACTUS, ESPECES };
enum Sorte { TIGE, FEUILLE, FLEUR };
constexpr int PLANTES = 9, NOEUDS = 36, CN = 10, CP = 9, CHUTES = 8, VOIX = 40;
constexpr int VUE = PLANTES * NOEUDS * CN + PLANTES * CP + 3 + CHUTES * 3;
constexpr float SOL = .14f; // hauteur du sol, en largeurs de vue

/** Le port de chaque espèce. pas : longueur des entre-nœuds en doubles croches. */
struct Port { int periode, etages, nmax, pas[4]; float longueur, fourche, angle, feuille; int octave; };
constexpr Port PORT[ESPECES] = {
    {16, 9, 24, {1, 1, 2, 1}, .085f, .06f, .55f, .85f, 0},
    {12, 8, 14, {2, 1, 2, 1}, .135f, .10f, .25f, .22f, 0},
    {24, 5, 26, {3, 2, 3, 4}, .150f, .62f, .50f, .18f, 1},
    {32, 15, 26, {2, 3, 1, 2}, .095f, .10f, .70f, .30f, 0},
    {16, 5, 14, {4, 3, 2, 4}, .105f, .38f, 1.2f, .0f, -1}};
constexpr int GAMMES = 5;
constexpr int GAMME_N[GAMMES] = {5, 5, 7, 5, 6};
constexpr int GAMME_T[GAMMES][7] = {{0, 3, 5, 7, 10}, {0, 2, 4, 7, 9}, {0, 2, 3, 5, 7, 9, 10}, {0, 2, 3, 7, 8}, {0, 2, 4, 6, 8, 10}};

struct Noeud { int parent = -1, sorte = TIGE, pas = 1, etage = 0, cumul = 0; float angle = 0, pousse = 0, x = 0, y = 0, eclat = 0; bool bourgeon = false; };
struct Plante {
    int espece = -1, n = 0, depart = 0, age = 0, pas[4] = {1, 1, 1, 1};
    float x = .5f, eau = .6f, courbe = 0, seve = 0, penche = 0;
    bool fane = false;
    Noeud p[NOEUDS];
};

class Moteur {
public:
    Bande bande;
    Memoire memoire;
    Plante g[PLANTES];
    long notes = 0, naissances = 0;

    explicit Moteur(uint32_t s = 5113) : graine(s | 1) { for (int i = 0; i < NB; ++i) regl[i].store(DEPARTS[i]); semerJardin(); montrer(); }

    // ---- appelés par l'interface (un seul fil) ----
    void param(int i, float x) { if (i >= 0 && i < NB) regl[i].store(std::min(1.f, std::max(0.f, x)), std::memory_order_relaxed); }
    void jouer(bool oui) { marche.store(oui); }
    /** Les plantes chantent toujours, mais ne changent plus. */
    void geler(bool oui) { gele.store(oui); }
    void planter(int e, float x) { ordre({1, e, x, 0}); }
    /** Coupe la branche la plus proche ; au ras du sol, arrache la plante. */
    void tailler(float x, float y) { ordre({2, 0, x, y}); }
    void pluie() { ordre({3, 0, 0, 0}); }
    void renouveler() { ordre({4, 0, 0, 0}); }
    void arroser(bool oui, float x) { ax.store(x, std::memory_order_relaxed); arrose.store(oui, std::memory_order_release); }
    /** Le soleil : x de 0 à 1 ; h de 0 (nuit) à 1 (plein jour). */
    void soleil(float x, float h) { sx.store(borne(x)); sh.store(borne(h)); }
    void boite(float h) { haut.store(std::min(2.5f, std::max(.5f, h)), std::memory_order_relaxed); }
    /** Nœuds : sorte (-1 : vide), x, y, parent, pousse, éclat, cumul, angle, pas, bourgeon. Plantes : espèce (-1 : vide), x, eau, départ, période, âge, gènes, courbe, fane. Puis position, compte des chutes, éclat de pluie, et les chutes : x, y, espèce. */
    void vue(float* t) const { for (int i = 0; i < VUE; ++i) t[i] = image[i].load(std::memory_order_relaxed); }
    void restaurer(const float* t) { if (aRestaurer.load(std::memory_order_acquire)) return; std::copy(t, t + VUE, garde); aRestaurer.store(true, std::memory_order_release); }

    // ---- fil audio ----
    void rendre(float* s, int n, float fs) {
        espace.regler(fs);
        for (int i = 0; i < n;) {
            if (reste == 0) { avancer(fs); reste = BLOC; }
            const int l = std::min(n - i, reste);
            float a[BLOC] = {}, b[BLOC] = {};
            for (int k = 0; k < l;) {
                const bool va = marche.load(std::memory_order_relaxed);
                const int m = va ? std::min(l - k, std::max(1, (int)std::ceil(attente))) : l - k;
                for (auto& v : voix) if (v.vit) sonner(v, a + k, b + k, m, fs);
                k += m;
                if (va) { attente -= m; if (attente <= 0) { pas(); attente += duree(fs); } }
            }
            for (int k = 0; k < l; ++k) {
                vol += .002f * (1.5f * r(VOLUME) * r(VOLUME) - vol);
                esp += .002f * (r(ESPACE) - esp);
                float x, y;
                espace.passer((a[k] + b[k]) * .01f, .74f + .2f * esp, x, y);
                s[2 * (i + k)] = std::tanh((a[k] + x * 4.f * esp) * vol);
                s[2 * (i + k) + 1] = std::tanh((b[k] + y * 4.f * esp) * vol);
            }
            i += l;
            reste -= l;
        }
        bande.copier(s, 2 * n);
        memoire.copier(s, 2 * n);
    }
    float tempo() const { return 50 + 110 * r(TEMPO); }
    int population() const { int n = 0; for (auto& p : g) n += p.espece >= 0; return n; }

private:
    static constexpr float DEPARTS[] = {
#define X(n, d) d,
        JAR_REGLAGES(X)
#undef X
    };
    static constexpr int BLOC = 192;
    struct Ordre { int quoi, espece; float x, y; };
    struct Voix { bool vit = false; int espece = 0; float t = 0, f = 0, ph = 0, ph2 = 0, dur = .3f, att = .003f, g = 0, d = 0, env = 1, b1 = 0, b2 = 0, clair = .5f, fleur = 0; };
    std::atomic<float> regl[NB], ax{0}, sx{.7f}, sh{.75f}, haut{1.4f}, image[VUE] = {};
    std::atomic<bool> marche{true}, gele{false}, arrose{false}, aRestaurer{false};
    Ordre file[64] = {};
    std::atomic<int> ecrit{0}, lu{0};
    float garde[VUE] = {};
    Voix voix[VOIX];
    sable::Espace espace;
    int reste = 0, position = -1, desert = 0, chutes = 0;
    float attente = 0, vol = 0, esp = .35f, pluvieux = 0, chute[CHUTES][3] = {};
    uint32_t graine;

    static float borne(float x) { return std::isfinite(x) ? std::min(1.f, std::max(0.f, x)) : .5f; }
    float r(int i) const { return regl[i].load(std::memory_order_relaxed); }
    float al() { graine = graine * 1664525u + 1013904223u; return (float)(graine >> 8) / 16777216.f; }
    int de(int n) { return std::min(n - 1, (int)(al() * n)); }
    void ordre(Ordre o) { const int e = ecrit.load(std::memory_order_relaxed); if (e - lu.load(std::memory_order_acquire) >= 64) return; file[e % 64] = o; ecrit.store(e + 1, std::memory_order_release); }
    float duree(float fs) const { return fs * 15.f / tempo(); }

    // ---- la croissance ----
    Plante* semer(int e, float x, const Plante* mere = nullptr) {
        Plante* p = nullptr;
        for (auto& q : g) if (q.espece < 0) { p = &q; break; }
        if (!p) return nullptr;
        *p = Plante();
        p->espece = e;
        p->x = std::min(.94f, std::max(.06f, x));
        for (int k = 0; k < 4; ++k) p->pas[k] = mere ? mere->pas[k] : PORT[e].pas[k];
        p->courbe = mere ? mere->courbe : (al() - .5f) * .3f;
        // une graine n'est jamais tout à fait sa mère
        if (mere || al() < .6f) p->pas[de(4)] = 1 + de(e == CACTUS || e == ROSIER ? 4 : 3);
        if (mere) p->courbe = std::min(.4f, std::max(-.4f, p->courbe + (al() - .5f) * .25f));
        p->depart = (position / 4 + 1) * 4;
        p->eau = .8f;
        p->n = 1;
        p->p[0].bourgeon = true;
        p->p[0].x = p->x;
        ++naissances;
        return p;
    }
    void semerJardin() {
        for (auto& p : g) p.espece = -1;
        const int e[4] = {FOUGERE, de(2) ? BAMBOU : LIANE, ROSIER, CACTUS};
        for (int k = 0; k < 4; ++k) if (Plante* p = semer(e[k], .14f + .24f * k + .06f * (al() - .5f))) for (int q = 5 + de(5); q > 0; --q) { pousser(*p); for (int i = 0; i < p->n; ++i) p->p[i].pousse = 1; }
    }
    Noeud* ajouter(Plante& p, int parent, int sorte, int pas, float angle) {
        if (p.n >= std::min(NOEUDS, PORT[p.espece].nmax)) return nullptr;
        Noeud& q = p.p[p.n];
        const Noeud& m = p.p[parent];
        q = Noeud();
        q.parent = parent; q.sorte = sorte; q.pas = pas; q.etage = m.etage + 1; q.cumul = m.cumul + pas; q.angle = std::min(1.9f, std::max(-1.9f, angle)); q.x = m.x; q.y = m.y;
        ++p.n;
        return &q;
    }
    /** Un bourgeon s'ouvre. Faux si la plante est adulte. */
    bool pousser(Plante& p) {
        const Port& o = PORT[p.espece];
        int b[NOEUDS], n = 0;
        for (int i = 0; i < p.n; ++i) if (p.p[i].bourgeon) b[n++] = i;
        if (!n) return false;
        // la pointe la plus basse d'abord, avec un peu de hasard : le port reste équilibré
        int m = b[de(n)];
        for (int k = 0; k < n; ++k) if (p.p[b[k]].etage < p.p[m].etage && al() < .7f) m = b[k];
        p.p[m].bourgeon = false;
        const int et = p.p[m].etage;
        if (et >= o.etages || p.n + 2 > o.nmax) { if (m) p.p[m].sorte = FLEUR; return true; }
        const float a = p.p[m].angle, cote = (et & 1) ? 1.f : -1.f;
        float neuf = a * .8f + p.courbe * .35f + (al() - .5f) * .18f;
        if (p.espece == LIANE) neuf = .95f * std::sin(et * .8f + p.courbe * 8) + (al() - .5f) * .3f;
        if (p.espece == CACTUS) neuf = a * .25f;
        const int pas = p.pas[et % 4];
        const bool fourche = et > 0 && al() < std::min(.95f, o.fourche * 2 * r(RAMURE));
        if (fourche && p.espece != CACTUS) neuf -= cote * o.angle * .55f;
        if (Noeud* q = ajouter(p, m, TIGE, pas, neuf)) q->bourgeon = true;
        const int fils = p.n - 1;
        if (fourche) if (Noeud* q = ajouter(p, m, TIGE, p.pas[(et + 1) % 4], neuf + cote * o.angle * (p.espece == CACTUS ? 1.f : 1.3f))) q->bourgeon = true;
        if (al() < o.feuille) ajouter(p, fils, FEUILLE, 1, neuf + cote * (1.0f + .25f * al()));
        return true;
    }
    /** Enlève un nœud et tout ce qu'il porte. */
    void couper(Plante& p, int i, bool tombe) {
        bool mort[NOEUDS] = {};
        int neuf[NOEUDS], n = 0;
        for (int k = 0; k < p.n; ++k) mort[k] = k == i || (p.p[k].parent >= 0 && mort[p.p[k].parent]);
        for (int k = 0; k < p.n; ++k) {
            if (mort[k]) { if (tombe) { float* c = chute[chutes % CHUTES]; c[0] = p.p[k].x; c[1] = p.p[k].y; c[2] = (float)p.espece; ++chutes; } continue; }
            neuf[k] = n;
            if (n != k) p.p[n] = p.p[k];
            if (p.p[n].parent >= 0) p.p[n].parent = neuf[p.p[n].parent];
            ++n;
        }
        p.n = n;
        if (!n) p.espece = -1;
    }
    float libre(float autour, float rayon) { // la place la plus dégagée
        float mieux = -1, x = autour;
        for (int k = 0; k < 8; ++k) { const float c = std::min(.94f, std::max(.06f, autour + rayon * (2 * al() - 1))); float d = 1; for (auto& p : g) if (p.espece >= 0) d = std::min(d, std::fabs(p.x - c)); if (d > mieux) { mieux = d; x = c; } }
        return x;
    }
    void vivre() { // à chaque pas
        const float jour = sh.load(std::memory_order_relaxed), cr = r(CROISSANCE);
        if (cr > .02f) for (auto& p : g) {
            if (p.espece < 0 || p.fane) continue;
            p.seve += .16f * std::exp2(4.4f * (cr - .5f)) * (.12f + p.eau) * (.10f + .9f * jour) * (p.n < 6 ? 1.6f : 1.f);
            if (p.seve >= 1) { p.seve -= 1; if (!pousser(p)) p.seve = 0; }
        }
        if (position % PASMES) return;
        // à chaque mesure : l'âge, la fanaison, les graines
        const float v = r(VIE), duree = v > .98f ? 1e9f : 14 * std::exp2(4 * v); // de 14 à 220 mesures, puis éternel
        for (auto& p : g) {
            if (p.espece < 0) continue;
            ++p.age;
            p.eau = std::max(.25f, p.eau * .94f);
            if (p.age > duree) p.fane = true;
            if (p.fane && v > .98f) p.fane = false;
        }
        for (auto& p : g) if (p.espece >= 0 && p.fane) for (int k = 0; k < 2 && p.espece >= 0; ++k) { // les bouts tombent en premier
            int i = p.n - 1;
            for (; i > 0; --i) { bool porte = false; for (int j = i + 1; j < p.n; ++j) porte |= p.p[j].parent == i; if (!porte) break; }
            if (p.p[i].sorte == FLEUR && al() < r(SEMIS) * .75f && population() < 7) { const Plante mere = p; semer(al() < .12f ? de(ESPECES) : mere.espece, libre(mere.x, .30f), &mere); }
            frapper(p, p.p[i], .5f, -1);
            couper(p, i, true);
        }
        desert = population() ? 0 : desert + 1;
        if (desert > 1 && r(SEMIS) > .05f) { semer(de(ESPECES), libre(.5f, .4f)); desert = 0; } // le vent en apporte toujours une
    }
    static constexpr int PASMES = 16;

    void pas() {
        ++position;
        if (position > 1 << 28) position &= 0xFFFF; // des mois plus tard
        if (!gele.load(std::memory_order_relaxed)) vivre();
        int deja[16], nd = 0;
        for (auto& p : g) {
            if (p.espece < 0) continue;
            const int per = PORT[p.espece].periode, t = position - p.depart;
            for (int i = 1; i < p.n; ++i) {
                Noeud& q = p.p[i];
                if (t < q.cumul || (t - q.cumul) % per || q.pousse < .55f) continue;
                q.eclat = 1;
                // les tiges de la fougère et du rosier portent sans chanter
                if (q.sorte == TIGE && (p.espece == FOUGERE || (p.espece == ROSIER && !q.bourgeon))) continue;
                const int h = hauteur(p, q), cle = h + 200 * p.espece;
                bool vu = false;
                for (int k = 0; k < nd; ++k) vu |= deja[k] == cle;
                if (vu || nd >= 16) continue;
                deja[nd++] = cle;
                frapper(p, q, q.sorte == FLEUR ? 1.f : q.sorte == FEUILLE ? .72f : .6f, h);
            }
        }
    }
    /** Trois octaves du sol au ciel, sur la gamme. */
    int hauteur(const Plante& p, const Noeud& q) const {
        const int ga = std::min(GAMMES - 1, (int)std::lround(r(GAMME) * (GAMMES - 1))), n = GAMME_N[ga];
        const float ciel = std::max(.4f, haut.load(std::memory_order_relaxed) - SOL);
        const int deg = std::min(3 * n + 2, std::max(0, (int)(q.y / ciel * 3 * n)));
        return 45 + (int)std::lround(r(TONIQUE) * 11) - (r(TONIQUE) > .5f ? 12 : 0) + 12 + 12 * PORT[p.espece].octave + GAMME_T[ga][deg % n] + 12 * (deg / n);
    }

    // ---- le corps ----
    void placer(float dt) {
        const float s = sx.load(std::memory_order_relaxed), jour = sh.load(std::memory_order_relaxed), ciel = std::max(.4f, haut.load(std::memory_order_relaxed) - SOL), ech = std::min(1.25f, ciel / 1.2f);
        for (auto& p : g) {
            if (p.espece < 0) continue;
            // les tiges cherchent la lumière
            p.penche += (1 - std::exp(-dt * .9f)) * ((s - p.x) * .95f * jour * (p.espece == CACTUS ? .25f : 1.f) - p.penche);
            for (int i = 1; i < p.n; ++i) {
                Noeud& q = p.p[i];
                const Noeud& m = p.p[q.parent];
                q.pousse += (1 - std::exp(-dt * 2.2f)) * (1.02f - q.pousse);
                q.pousse = std::min(1.f, q.pousse);
                q.eclat *= std::exp(-dt * 5);
                const float l = PORT[p.espece].longueur * ech * (q.sorte == FEUILLE ? .62f : .82f + .10f * q.pas) * std::max(.45f, 1 - .035f * q.etage) * q.pousse;
                const float a = q.angle + p.penche * std::min(1.f, q.etage * .16f);
                q.x = std::min(.985f, std::max(.015f, m.x + l * std::sin(a)));
                q.y = std::min(ciel - .02f, std::max(.012f, m.y + l * std::cos(a)));
            }
        }
    }
    void avancer(float fs) {
        for (int l = lu.load(std::memory_order_relaxed); l < ecrit.load(std::memory_order_acquire); lu.store(++l, std::memory_order_release)) obeir(file[l % 64]);
        if (aRestaurer.load(std::memory_order_acquire)) { reprendre(); aRestaurer.store(false, std::memory_order_release); }
        const float dt = BLOC / fs;
        pluvieux *= std::exp(-dt * .5f);
        if (arrose.load(std::memory_order_acquire)) for (auto& p : g) if (p.espece >= 0 && std::fabs(p.x - ax.load(std::memory_order_relaxed)) < .14f) p.eau = std::min(1.6f, p.eau + dt * .9f);
        placer(dt);
        montrer();
    }
    void obeir(const Ordre& o) {
        if (o.quoi == 1 && o.espece >= 0 && o.espece < ESPECES) semer(o.espece, o.x);
        else if (o.quoi == 2) {
            float d = .06f;
            Plante* p = nullptr;
            int i = 0;
            for (auto& q : g) if (q.espece >= 0) for (int k = 0; k < q.n; ++k) { const float e = std::hypot(q.p[k].x - o.x, q.p[k].y - o.y); if (e < d) { d = e; p = &q; i = k; } }
            if (!p) return;
            const int m = p->p[i].parent;
            frapper(*p, p->p[i], .8f, -1);
            couper(*p, i, true);
            // la pointe coupée réveille le bourgeon d'en dessous
            if (m > 0 && p->espece >= 0) { p->p[m].bourgeon = p->p[m].sorte != FEUILLE; if (p->p[m].sorte == FLEUR) p->p[m].sorte = TIGE; p->eau = std::max(p->eau, .7f); }
        } else if (o.quoi == 3) { pluvieux = 1; for (auto& p : g) p.eau = 1.4f; }
        else if (o.quoi == 4) semerJardin();
    }
    void reprendre() {
        const float* t = garde;
        for (int i = 0; i < VUE; ++i) if (!std::isfinite(t[i])) return;
        const float* q = t + PLANTES * NOEUDS * CN;
        for (int k = 0; k < PLANTES; ++k, q += CP) {
            Plante p;
            p.espece = (int)q[0];
            if (p.espece >= 0 && p.espece < ESPECES) {
                p.x = borne(q[1]); p.eau = std::min(1.6f, std::max(.25f, q[2])); p.age = std::max(0, (int)std::min(1e6f, q[5])); p.courbe = std::min(.4f, std::max(-.4f, q[7])); p.fane = q[8] > .5f;
                int ge = (int)q[6];
                for (int& s : p.pas) { s = std::min(4, std::max(1, ge % 8)); ge /= 8; }
                p.depart = (std::max(0, position) / 4 + 1) * 4;
                for (; p.n < PORT[p.espece].nmax; ++p.n) {
                    const float* a = t + (k * NOEUDS + p.n) * CN;
                    if (a[0] < 0) break;
                    Noeud& m = p.p[p.n];
                    m.parent = p.n ? (int)a[3] : -1;
                    if (p.n && (m.parent < 0 || m.parent >= p.n)) break;
                    m.sorte = std::min(2, (int)a[0]); m.pousse = borne(a[4]); m.angle = std::min(1.9f, std::max(-1.9f, a[7])); m.pas = std::min(4, std::max(1, (int)a[8])); m.bourgeon = a[9] > .5f;
                    if (p.n) { m.etage = p.p[m.parent].etage + 1; m.cumul = p.p[m.parent].cumul + m.pas; } else m.x = p.x;
                }
                if (!p.n) p.espece = -1;
            } else p.espece = -1;
            g[k] = p;
        }
        if (!population()) semerJardin();
    }
    void montrer() {
        auto met = [&](int i, float v) { image[i].store(v, std::memory_order_relaxed); };
        int c = 0;
        for (auto& p : g) for (int i = 0; i < NOEUDS; ++i, c += CN) {
            if (p.espece < 0 || i >= p.n) { met(c, -1); continue; }
            const Noeud& q = p.p[i];
            const float t[CN] = {(float)q.sorte, q.x, q.y, (float)q.parent, q.pousse, q.eclat, (float)q.cumul, q.angle, (float)q.pas, q.bourgeon ? 1.f : 0.f};
            for (int k = 0; k < CN; ++k) met(c + k, t[k]);
        }
        for (auto& p : g) {
            const float t[CP] = {(float)p.espece, p.x, p.eau, (float)p.depart, p.espece < 0 ? 1.f : (float)PORT[p.espece].periode, (float)p.age, (float)(p.pas[0] + 8 * p.pas[1] + 64 * p.pas[2] + 512 * p.pas[3]), p.courbe, p.fane ? 1.f : 0.f};
            for (int k = 0; k < CP; ++k) met(c++, t[k]);
        }
        met(c++, position + 1 - std::min(1.f, std::max(0.f, attente / std::max(1.f, dernier))));
        met(c++, (float)chutes);
        met(c++, pluvieux);
        for (auto& h : chute) for (float v : h) met(c++, v);
    }
    float dernier = 6000;

    // ---- les voix ----
    void frapper(const Plante& p, const Noeud& q, float force, int h) {
        if (h < 0) h = hauteur(p, q);
        Voix* b = &voix[0];
        for (auto& v : voix) { if (!v.vit) { b = &v; break; } if (v.env * v.g < b->env * b->g) b = &v; }
        Voix& v = *b;
        v = Voix();
        ++notes;
        v.vit = true;
        v.espece = p.espece;
        v.f = 440.f * std::exp2((h - 69) / 12.f);
        v.clair = .25f + .75f * sh.load(std::memory_order_relaxed);
        v.fleur = q.sorte == FLEUR ? 1.f : 0.f;
        static constexpr float DUR[ESPECES] = {.26f, .16f, .75f, .42f, .30f}, NIV[ESPECES] = {.22f, .30f, .20f, .20f, .42f}, ATT[ESPECES] = {.002f, .001f, .001f, .035f, .003f};
        v.dur = DUR[p.espece] * (1 + 1.1f * v.fleur) * std::sqrt(std::min(2.f, std::max(.5f, 330 / v.f)));
        v.att = ATT[p.espece];
        const float n = NIV[p.espece] * force * (.8f + .4f * std::min(1.f, p.eau)) * (position % 4 == 0 ? 1.f : .85f), pan = p.espece == CACTUS ? .5f + .2f * (q.x - .5f) : .1f + .8f * q.x;
        v.g = n * std::sqrt(1 - pan) * 1.41f;
        v.d = n * std::sqrt(pan) * 1.41f;
    }
    void sonner(Voix& v, float* a, float* b, int n, float fs) {
        const float dt = 1 / fs, W = 6.2831853f, env = std::exp(-dt / v.dur);
        dernier = duree(fs);
        for (int k = 0; k < n; ++k) {
            v.ph += v.f * dt; v.ph -= std::floor(v.ph);
            float x = 0;
            switch (v.espece) {
                case FOUGERE: // corde pincée douce
                    v.ph2 += 2 * v.f * dt; v.ph2 -= std::floor(v.ph2);
                    x = std::sin(W * v.ph + 2.2f * v.clair * std::exp(-v.t * 14) * std::sin(W * v.ph2)) + .25f * v.fleur * std::sin(2 * W * v.ph);
                    break;
                case BAMBOU: // lame de bois
                    v.ph2 += 3.93f * v.f * dt; v.ph2 -= std::floor(v.ph2);
                    x = std::sin(W * v.ph) + (.5f + .5f * v.clair) * .6f * std::exp(-v.t * 55) * std::sin(W * v.ph2);
                    break;
                case ROSIER: // cloche
                    v.ph2 += 3.51f * v.f * dt; v.ph2 -= std::floor(v.ph2);
                    x = std::sin(W * v.ph + 1.9f * v.clair * std::exp(-v.t * 5) * std::sin(W * v.ph2)) * .8f + .2f * std::sin(2.003f * W * v.ph);
                    break;
                case LIANE: { // flûte, avec son souffle
                    const float s = 2 * al() - 1;
                    v.b1 += std::min(.9f, W * 2 * v.f * dt) * (s - v.b1);
                    x = std::sin(W * v.ph + .035f * std::sin(W * 5 * v.t)) + .28f * v.clair * std::sin(2 * W * v.ph) + .22f * (s - v.b1) * std::exp(-v.t * 9) * v.clair;
                    break; }
                default: { // basse pincée
                    const float f = v.f * dt;
                    float s = 2 * v.ph - 1;
                    if (v.ph < f) { const float q = v.ph / f; s -= q + q - q * q - 1; } else if (v.ph > 1 - f) { const float q = (v.ph - 1) / f; s -= q * q + q + q + 1; }
                    const float c = std::min(.6f, W * v.f * (1.4f + 9 * v.clair * std::exp(-v.t * 9)) * dt);
                    v.b1 += c * (s - v.b1);
                    v.b2 += c * (v.b1 - v.b2);
                    x = std::tanh(1.6f * v.b2); }
            }
            x *= v.env * std::min(1.f, v.t / v.att);
            a[k] += x * v.g;
            b[k] += x * v.d;
            v.env *= env;
            v.t += dt;
        }
        if (v.env < 4e-4f) v.vit = false;
    }
};
}  // namespace jardin
