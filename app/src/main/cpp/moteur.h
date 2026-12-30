#pragma once
// Moteur sonore, sans dépendance Android. Le fil audio n'alloue rien et ne prend aucun verrou.
#include <atomic>
#include <complex>

#include "bande.h"
#include "membrane.h"
#include "params.h"

namespace col {
constexpr int T = 1024, NIV = 9, BLOC = 128, VOIX = 10, ESSAIM = 12, POINTS = VOIX * ESSAIM, PAS = 32;
using Cplx = std::complex<float>;

inline void fft(Cplx* x, const Cplx* w, bool inverse) {  // T points
    for (int i = 1, j = 0; i < T; ++i) {
        int b = T >> 1;
        for (; j & b; b >>= 1) j ^= b;
        j ^= b;
        if (i < j) std::swap(x[i], x[j]);
    }
    for (int l = 2; l <= T; l <<= 1)
        for (int i = 0, h = l / 2, p = T / l; i < T; i += l)
            for (int k = 0; k < h; ++k) {
                const Cplx c = inverse ? std::conj(w[k * p]) : w[k * p], a = x[i + k], q = x[i + k + h];
                const Cplx b(q.real() * c.real() - q.imag() * c.imag(), q.real() * c.imag() + q.imag() * c.real());
                x[i + k] = a + b;
                x[i + k + h] = a - b;
            }
}

/** Une forme d'onde, en neuf versions de moins en moins riches pour ne jamais dépasser l'audible. */
struct Onde {
    float t[NIV][T + 4];
    void vider() { for (auto& n : t) std::fill(n, n + T + 4, 0.f); }
    static float lire(const float* p, float pos) {
        const int i = (int)pos;
        const float f = pos - i, a = p[i], b = p[i + 1], c = p[i + 2], d = p[i + 3];
        return b + .5f * f * (c - a + f * (2 * a - 5 * b + 4 * c - d + f * (3 * (b - c) + d - a)));
    }
};

struct Voix {
    int note = -1;
    bool tenue = false;
    float freq = 0, phase = 0, env = 0, force = 1, appui = 1;  // appui : force de frappe, lissée
    uint32_t age = 0;
    // la colonie de cette note
    float th[ESSAIM] = {}, ecart[ESSAIM] = {}, humeur[ESSAIM] = {}, inc[ESSAIM] = {}, poids[ESSAIM] = {}, glisse[ESSAIM] = {};
    float unisson = 0, gain = 1;
};

class Moteur {
public:
    Moteur() {
        for (int i = 0; i < NB_REGLAGES; ++i) reglages[i].store(DEPARTS[i], std::memory_order_relaxed);
        for (int i = 0; i < T / 2; ++i) w[i] = std::polar(1.f, -6.2831853f * i / T);
        Membrane::depart(aCharger);
        membrane.charger(aCharger);
        std::fill(membrane.e, membrane.e + NN, 0.f);
        for (auto& c : ondes) for (auto& o : c) o.vider();
        montrer();
    }

    // ---- appelés par l'interface ----
    void param(int i, float x) { if (i >= 0 && i < NB_REGLAGES) reglages[i].store(std::min(1.f, std::max(0.f, x)), std::memory_order_relaxed); }
    void doigt(int j, int mode, float x, float y, float force) {
        if (j < 0 || j >= DOIGTS) return;
        dx[j].store(x, std::memory_order_relaxed);
        dy[j].store(y, std::memory_order_relaxed);
        df[j].store(force, std::memory_order_relaxed);
        dm[j].store(mode, std::memory_order_release);
    }
    /** Renvoie false si la file est pleine : l'appelant réessaie, une note relâchée ne doit jamais se perdre. */
    bool note(int n, bool on, float force = 1) {
        const int e = ecrit.load(std::memory_order_relaxed);
        if (e - lu.load(std::memory_order_acquire) >= FILE_N) return false;
        file[e % FILE_N] = on ? n + 128 * (int)(127 * std::min(1.f, std::max(0.f, force))) : -1 - n;
        ecrit.store(e + 1, std::memory_order_release);
        return true;
    }
    void molette(float demiTons) { pli.store(demiTons, std::memory_order_relaxed); }
    // Enregistrement : le fil audio copie sa sortie dans un anneau, un autre fil la vide.
    void enregistrer(bool oui) {
        if (oui) { recLu.store(recEcrit.load()); debordement.store(false); }
        enregistre.store(oui);
    }
    bool aDeborde() const { return debordement.load(); }
    int lireEnregistrement(float* t, int max) {
        const uint32_t l = recLu.load(std::memory_order_relaxed);
        const int n = std::min<int>(max, recEcrit.load(std::memory_order_acquire) - l);
        for (int i = 0; i < n; ++i) t[i] = rec[(l + i) % FILE_REC];
        recLu.store(l + n, std::memory_order_release);
        return n;
    }
    void tenir(bool oui) { tenu.store(oui, std::memory_order_relaxed); }
    void ordre(int o) { action.store(o, std::memory_order_release); }  // 3 tout lâcher
    void positions(float* pos) const { for (int i = 0; i < POINTS; ++i) pos[i] = points[i].load(std::memory_order_relaxed); }
    void lireRepos(float* r) const { for (int i = 0; i < FF; ++i) r[i] = membrane.repos[i].load(std::memory_order_relaxed); }
    /** Faux si la sculpture précédente n'a pas encore été prise : l'appelant réessaie. */
    bool chargerRepos(const float* r) {
        if (charge.load(std::memory_order_acquire)) return false;
        for (int i = 0; i < FF; ++i) aCharger[i] = std::isfinite(r[i]) ? std::min(1.f, std::max(-1.f, r[i])) : 0.f;
        charge.store(true, std::memory_order_release);
        return true;
    }
    /** La membrane en image FIN x FIN (ARGB), éclairée d'en haut à gauche. */
    void peindre(uint32_t* px) const {
        static thread_local float h[FF], m[NN];
        for (int i = 0; i < NN; ++i) m[i] = image[i].load(std::memory_order_relaxed);
        for (int y = 0; y < FIN; ++y) {
            const float Y = y * (N - 1.f) / (FIN - 1);
            const int iy = std::min(N - 2, (int)Y);
            const float fy = Y - iy;
            for (int x = 0; x < FIN; ++x) {
                const float X = x * (N - 1.f) / (FIN - 1);
                const int ix = std::min(N - 2, (int)X), i = iy * N + ix;
                const float fx = X - ix, a = m[i] + fx * (m[i + 1] - m[i]), b = m[i + N] + fx * (m[i + N + 1] - m[i + N]);
                h[y * FIN + x] = a + fy * (b - a) + membrane.repos[y * FIN + x].load(std::memory_order_relaxed);
            }
        }
        static constexpr int C[6][3] = {{14, 27, 58}, {51, 39, 107}, {110, 59, 134}, {199, 95, 118}, {242, 162, 101}, {252, 227, 174}};
        for (int y = 0; y < FIN; ++y)
            for (int x = 0; x < FIN; ++x) {
                const int i = y * FIN + x, g = x ? i - 1 : i, d = x < FIN - 1 ? i + 1 : i, o = y ? i - FIN : i, b = y < FIN - 1 ? i + FIN : i;
                const float gx = (h[d] - h[g]) * 10.f, gy = (h[b] - h[o]) * 10.f;
                const float l = std::min(1.7f, std::max(.25f, (gx * .55f + gy * .7f + .75f) / std::sqrt(1 + gx * gx + gy * gy) / .75f));
                const float t = std::min(4.999f, std::max(0.f, (h[i] * .42f + .42f) * 5));
                const int k = (int)t;
                uint32_t c = 0xFF;
                for (int q = 0; q < 3; ++q) c = c << 8 | (uint32_t)std::min(255.f, (C[k][q] + (t - k) * (C[k + 1][q] - C[k][q])) * l);
                px[i] = c;
            }
    }

    // ---- fil audio ----
    void rendre(float* sortie, int n, float fs) {
        for (int i = 0; i < n;) {
            if (reste == 0) bloc(fs);
            if (reste % PAS == 0) for (auto& v : voix) if (v.note >= 0) ecouter(v, fs);
            const int l = std::min(n - i, (reste - 1) % PAS + 1);
            float g[PAS] = {}, d[PAS] = {};
            const float k0 = 1.f - (float)reste / BLOC;
            for (int j = 0; j < VOIX; ++j) {
                Voix& v = voix[j];
                if (v.note < 0) continue;
                float a[PAS] = {}, b[PAS] = {};
                for (int m = 0; m < ESSAIM; ++m) {
                    if (v.poids[m] < 1e-4f) continue;
                    // les membres se répartissent de gauche à droite
                    const float pan = .5f + .5f * largeur * (m & 1 ? -1.f : 1.f) * (float)(m / 2 + 1) / (ESSAIM / 2), pg = v.poids[m] * std::sqrt(2.f * (1.f - pan)), pd = v.poids[m] * std::sqrt(2.f * pan);
                    float th = v.th[m];
                    for (int x = 0; x < l; ++x) {
                        th += v.inc[m];
                        th -= std::floor(th);
                        const float p = th * T, k = k0 + (float)x / BLOC;
                        const float ga = Onde::lire(formes[j][0][0], p), gb = Onde::lire(formes[j][1][0], p), da = Onde::lire(formes[j][0][1], p), db = Onde::lire(formes[j][1][1], p);
                        a[x] += pg * (ga + k * (gb - ga));
                        b[x] += pd * (da + k * (db - da));
                    }
                    v.th[m] = th;
                }
                for (int x = 0; x < l; ++x) {
                    v.env += (v.tenue ? 1.f - v.env : -v.env) * (v.tenue ? ka : kr);
                    v.gain += .001f * (v.unisson - v.gain);  // voir ecouter()
                    v.appui += .004f * (v.force - v.appui);
                    const float q = v.env * v.gain * v.appui;
                    g[x] += q * a[x];
                    d[x] += q * b[x];
                }
                v.phase += v.freq / fs * l;
                v.phase -= std::floor(v.phase);
                if (!v.tenue && v.env < 2e-5f) v.note = -1;
            }
            for (int x = 0; x < l; ++x) {
                vol += .002f * (volCible - vol);
                sortie[2 * (i + x)] = borne(g[x] * vol);
                sortie[2 * (i + x) + 1] = borne(d[x] * vol);
            }
            i += l;
            reste -= l;
        }
        memoire.copier(sortie, 2 * n);
        if (enregistre.load(std::memory_order_relaxed)) {
            const uint32_t e = recEcrit.load(std::memory_order_relaxed);
            if (e - recLu.load(std::memory_order_acquire) + 2 * n > FILE_REC) debordement.store(true);
            else {
                for (int i = 0; i < 2 * n; ++i) rec[(e + i) % FILE_REC] = sortie[i];
                recEcrit.store(e + 2 * n, std::memory_order_release);
            }
        }
    }
    /** Accord de la colonie jouant cette note : 0 dispersée, 1 parfaitement ensemble (h = 2 : en deux clans). */
    float accord(int note, int h = 1) const {
        for (auto& v : voix) if (v.note == note) { float c = 0, z = 0, q = 0; for (int m = 0; m < ESSAIM; ++m) { c += v.poids[m] * std::cos(6.2831853f * h * v.th[m]); z += v.poids[m] * std::sin(6.2831853f * h * v.th[m]); q += v.poids[m]; } return std::hypot(c, z) / q; }
        return 0;
    }
    Membrane membrane;
    Memoire memoire;

private:
    static constexpr float DEPARTS[] = {
#define X(n, d) d,
        COL_REGLAGES(X)
#undef X
    };
    static constexpr int FILE_N = 128;
    static constexpr uint32_t FILE_REC = 1u << 19;  // plus de cinq secondes
    float rec[FILE_REC] = {};
    std::atomic<uint32_t> recEcrit{0}, recLu{0};
    std::atomic<bool> enregistre{false}, debordement{false};
    std::atomic<float> pli{0};
    float pliLisse = 0;
    std::atomic<float> reglages[NB_REGLAGES], dx[DOIGTS] = {}, dy[DOIGTS] = {}, df[DOIGTS] = {}, image[NN] = {}, points[POINTS] = {};
    std::atomic<int> dm[DOIGTS] = {}, ecrit{0}, lu{0}, action{0};
    std::atomic<bool> tenu{false}, charge{false};
    int file[FILE_N] = {};
    float aCharger[FF];
    bool enfonce[128] = {};
    Voix voix[VOIX];
    uint32_t horloge = 0;
    Cplx w[T / 2], spectre[T], temp[T];
    Onde ondes[2][2];  // [côté][ancienne, nouvelle]
    int neuve = 0, reste = 0, images = 0;
    float niveau = 1, vol = 0, volCible = 0, ka = .01f, kr = .001f, lisseRayon = .6f, lissePetales = 0;
    float formes[VOIX][2][2][T + 4] = {};  // [voix][ancienne, nouvelle][côté] : déjà adaptées à la hauteur
    float largeur = .3f, ronde = 0;
    uint32_t graine = 77;

    float r(int i) const { return reglages[i].load(std::memory_order_relaxed); }
    static float borne(float x) { return std::tanh(x); }

    float alea() { graine = graine * 1664525u + 1013904223u; return (float)(graine >> 8) / 8388608.f - 1.f; }

    /** Un membre de rang m est présent selon la taille de colonie voulue (fondu entre deux tailles). */
    float presence(int m) const { return std::min(1.f, std::max(0.f, 1.f + r(NOMBRE) * (ESSAIM - 1) - m)); }

    void naitre(Voix& v) {
        // désaccords répartis régulièrement, puis mélangés pour que gauche et droite s'équilibrent
        for (int m = 0; m < ESSAIM; ++m) {
            v.ecart[m] = m == 0 ? 0.f : (m & 1 ? -1.f : 1.f) * (.25f + .75f * (float)((m * 5) % ESSAIM) / (ESSAIM - 1)) + .08f * alea();
            v.humeur[m] = v.glisse[m] = 0;
            v.th[m] = m == 0 ? 0.f : .12f * alea();
            v.th[m] -= std::floor(v.th[m]);
            v.poids[m] = presence(m);
        }
        v.unisson = v.gain = .5f;
    }

    /** Modèle de Kuramoto : chacun garde son allure propre, mais se laisse tirer vers la phase moyenne du groupe (ou s'en écarte). */
    void ecouter(Voix& v, float fs) {
        const float a = 2.f * r(ATTIRANCE) - 1.f, x = r(DESACCORD), e = r(ERRANCE), dt = PAS / fs;
        const float cents = 70.f * x * x, flou = 45.f * e * e;
        const int h = 1 + (int)(r(CLANS) * 3.f + .5f);  // en h clans : l'attirance vise h points du cercle au lieu d'un
        float c[ESSAIM], z[ESSAIM], C = 0, Z = 0, q = 0, C1 = 0, Z1 = 0;
        for (int m = 0; m < ESSAIM; ++m) {
            v.poids[m] += .02f * (presence(m) - v.poids[m]);
            const float t = 6.2831853f * v.th[m], p = v.poids[m];
            c[m] = std::cos(h * t);
            z[m] = std::sin(h * t);
            C += p * c[m];
            Z += p * z[m];
            C1 += p * (h == 1 ? c[m] : std::cos(t));
            Z1 += p * (h == 1 ? z[m] : std::sin(t));
            q += p;
        }
        C /= q;
        Z /= q;
        // force proportionnelle à la dispersion : le groupe bascule vers les deux tiers du bouton, à toutes les hauteurs
        const float hz = v.freq * (cents + flou) * 5.8e-4f, zone = std::max(0.f, std::fabs(a) - .04f) / .96f;
        const float k = std::min(.5f / dt / 6.2831853f, zone * zone * (4.f * hz + .8f)) * (a < 0 ? -1.f : 1.f) / h;
        float d[ESSAIM], centre = 0;
        for (int m = 0; m < ESSAIM; ++m) {
            v.humeur[m] += dt * 3.f * -v.humeur[m] + std::sqrt(dt * 6.f) * 1.2f * alea();
            d[m] = cents * v.ecart[m] + flou * std::min(2.f, std::max(-2.f, v.humeur[m]));
            centre += v.poids[m] * d[m] / q;
        }
        for (int m = 0; m < ESSAIM; ++m) {
            const float f = v.freq * std::exp2((d[m] - centre) / 1200.f);  // la colonie reste centrée sur la note
            v.inc[m] = (f + k * (Z * c[m] - C * z[m]) + v.glisse[m]) / fs;  // Z c - C z = r sin(psi - theta)
        }
        // ensemble, la colonie est plus forte : on en garde une partie seulement
        const float ens = std::hypot(C1, Z1) / q, s = std::sqrt(q);
        v.unisson = 1.f / (s * (1.f + (s - 1.f) * .7f * ens));
    }

    /** Prépare pour une voix les deux formes d'onde entre lesquelles elle glisse pendant ce bloc. */
    void preparer(int i, float fs) {
        const float lv = std::log2(std::max(1e-6f, 256.f * voix[i].freq * 1.05f / (.45f * fs))), c = std::ceil(lv);
        const int n = std::min(NIV - 1, std::max(0, (int)c)), m = std::min(NIV - 1, n + 1);
        const float q = lv <= -1 ? 0.f : std::min(1.f, std::max(0.f, lv - (c - 1)));
        for (int a = 0; a < 2; ++a)
            for (int k = 0; k < 2; ++k) {
                const Onde& o = ondes[k][a ? neuve : neuve ^ 1];
                for (int x = 0; x < T + 4; ++x) formes[i][a][k][x] = o.t[n][x] + q * (o.t[m][x] - o.t[n][x]);
            }
    }

    void jouer(int n, bool on, float force) {
        if (n < 0 || n > 127) return;
        enfonce[n] = on;
        if (!on) return;
        Voix* c = nullptr;
        for (auto& v : voix) if (v.note == n) c = &v;
        if (!c) for (auto& v : voix) if (v.note < 0) { c = &v; c->phase = 0; c->env = 0; c->appui = force; naitre(v); break; }
        if (!c) { c = &voix[0]; for (auto& v : voix) if ((v.tenue ? 1 : 0) < (c->tenue ? 1 : 0) || (v.tenue == c->tenue && v.age < c->age)) c = &v; }
        c->note = n;
        c->tenue = true;
        c->force = force;
        c->age = ++horloge;
        c->freq = 440.f * std::pow(2.f, (n - 69) / 12.f);
    }

    void bloc(float fs) {
        reste = BLOC;
        for (int l = lu.load(std::memory_order_relaxed); l < ecrit.load(std::memory_order_acquire); lu.store(++l, std::memory_order_release)) {
            const int e = file[l % FILE_N];
            e >= 0 ? jouer(e % 128, true, .15f + .85f * (e / 128) / 127.f) : jouer(-1 - e, false, 0);
        }
        const int o = action.exchange(0, std::memory_order_acq_rel);
        if (o == 3) std::fill(enfonce, enfonce + 128, false);
        const bool garder = tenu.load(std::memory_order_relaxed) && o != 3;
        for (auto& v : voix) if (v.note >= 0 && v.tenue && !enfonce[v.note] && !garder) v.tenue = false;
        if (charge.load(std::memory_order_acquire)) { membrane.charger(aCharger); charge.store(false, std::memory_order_release); }

        pliLisse += .3f * (pli.load(std::memory_order_relaxed) - pliLisse);
        for (auto& v : voix) if (v.note >= 0) v.freq = 440.f * std::exp2((v.note + pliLisse - 69) / 12.f);
        membrane.tension = r(TENSION);
        membrane.rappel = r(RAPPEL);
        membrane.amorti = r(AMORTI);
        membrane.vent = r(VENT);
        Doigt d[DOIGTS];
        for (int j = 0; j < DOIGTS; ++j) { d[j].mode = dm[j].load(std::memory_order_acquire); d[j].x = dx[j].load(std::memory_order_relaxed); d[j].y = dy[j].load(std::memory_order_relaxed); d[j].force = df[j].load(std::memory_order_relaxed); }
        echanger(fs);
        membrane.avancer(BLOC / fs, d);

        ka = 1.f - std::exp(-1.f / (fs * .002f * std::pow(1000.f, r(ATTAQUE))));
        kr = 1.f - std::exp(-1.f / (fs * .008f * std::pow(500.f, r(RELACHE))));
        volCible = 1.1f * r(VOLUME) * r(VOLUME);
        lisseRayon += .05f * (r(RAYON) - lisseRayon);
        lissePetales += .05f * (r(PETALES) - lissePetales);
        largeur += .05f * (r(LARGEUR) - largeur);
        neuve ^= 1;
        scanner(largeur);
        for (int i = 0; i < VOIX; ++i) if (voix[i].note >= 0) preparer(i, fs);
        if (++images >= 5) { images = 0; montrer(); }
    }

    /** Point du trajet, a en tours. */
    void trajet(float a, float& x, float& y) const {
        const float t = 6.2831853f * a, pet = .45f * lissePetales, R = (.05f + .40f * lisseRayon) * (1.f + pet * std::cos(5.f * t)) / (1.f + pet);
        x = .5f + R * std::cos(t);
        y = .5f + R * std::sin(t);
    }
    /** Place d'un membre sur le trajet, relative à sa note : lente, donc visible, et assez lente pour agir sur la membrane. */
    float place(int i, int m) const { const float p = voix[i].th[m] - voix[i].phase + ronde + i * .381966f; return p - std::floor(p); }

    /** L'échange : chaque membre pèse sur la membrane là où il se trouve, et glisse vers les creux. */
    void echanger(float fs) {
        ronde += 2.f * r(RONDE) * r(RONDE) * BLOC / fs;
        ronde -= std::floor(ronde);
        membrane.empreinte = r(EMPREINTE);
        membrane.alleger();
        const float pente = r(PENTE) * r(PENTE);
        for (int i = 0; i < VOIX; ++i) {
            Voix& v = voix[i];
            if (v.note < 0) continue;
            float q = 1e-6f;
            for (float p : v.poids) q += p;
            const float hz = v.freq * (70.f * r(DESACCORD) * r(DESACCORD) + 45.f * r(ERRANCE) * r(ERRANCE)) * 5.8e-4f, force = std::min(12.f, pente * (5.f * hz + 1.5f));
            for (int m = 0; m < ESSAIM; ++m) {
                if (v.poids[m] < .01f) continue;
                const float a = place(i, m);
                float x, y;
                if (membrane.empreinte > 0) { trajet(a, x, y); membrane.poser(x, y, v.env * v.poids[m] / q); }
                float s = 0;
                if (force > 0) {
                    trajet(a + .02f, x, y);
                    s = membrane.hauteur(x, y);
                    trajet(a - .02f, x, y);
                    s -= membrane.hauteur(x, y);
                }
                v.glisse[m] = -force * std::min(1.f, std::max(-1.f, 5.f * s));
            }
        }
    }

    /** Lit la hauteur le long du trajet, un par oreille, et en tire les formes d'onde. */
    void scanner(float largeur) {
        // les deux trajets sont réels : un seul calcul de spectre suffit pour les deux
        for (int i = 0; i < T; ++i) {
            const float a = 6.2831853f * i / T, pet = 1.f + .45f * lissePetales * std::cos(5.f * a), R = (.05f + .40f * lisseRayon) * pet / (1.f + .45f * lissePetales);
            const float ca = std::cos(a), sa = std::sin(a), e = .16f * largeur * R / .45f;
            spectre[i] = Cplx(membrane.hauteur(.5f - e + R * ca, .5f + R * sa), membrane.hauteur(.5f + e + R * ca, .5f + R * sa));
        }
        fft(spectre, w, false);
        spectre[0] = 0;
        float puissance = 0;
        for (int i = 1; i < T; ++i) puissance += std::norm(spectre[i]);
        const float eff = std::sqrt(puissance * .5f) / T;
        // rattrape en partie les formes très plates ou très creusées
        const float cible = .30f / std::sqrt(eff * eff + .0036f) * std::min(1.f, eff / .004f);
        niveau += .08f * (cible - niveau);
        Onde &g = ondes[0][neuve], &d = ondes[1][neuve];
        for (int n = 0, h = 256; n < NIV; ++n, h >>= 1) {
            std::fill(temp, temp + T, Cplx(0));
            for (int i = 1; i <= h; ++i) { const float p = i > h * .75f ? 1.f - (i - h * .75f) / (h * .25f + 1.f) : 1.f; temp[i] = spectre[i] * p; temp[T - i] = spectre[T - i] * p; }
            fft(temp, w, true);
            const float q = niveau / T;
            for (int i = 0; i < T; ++i) { g.t[n][i + 1] = temp[i].real() * q; d.t[n][i + 1] = temp[i].imag() * q; }
            for (Onde* z : {&g, &d}) { z->t[n][0] = z->t[n][T]; z->t[n][T + 1] = z->t[n][1]; z->t[n][T + 2] = z->t[n][2]; z->t[n][T + 3] = z->t[n][3]; }
        }
    }

    void montrer() {
        // positions relatives à la note, sur une ronde lente : on voit la colonie se disperser ou se regrouper
        for (int i = 0; i < VOIX; ++i)
            for (int m = 0; m < ESSAIM; ++m) {
                const Voix& v = voix[i];
                points[i * ESSAIM + m].store(v.note >= 0 && v.env > .01f && v.poids[m] > .3f ? place(i, m) : -1.f, std::memory_order_relaxed);
            }
        for (int i = 0; i < NN; ++i) image[i].store(membrane.e[i], std::memory_order_relaxed);
    }
};
}  // namespace col
