#pragma once
// Moteur sonore, sans dépendance Android. Le fil audio n'alloue rien et ne prend aucun verrou.
#include <atomic>
#include <complex>

#include "membrane.h"
#include "params.h"

namespace col {
constexpr int T = 512, NIV = 8, BLOC = 128, VOIX = 10;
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

/** Une forme d'onde, en huit versions de moins en moins riches pour ne jamais dépasser l'audible. */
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
    float freq = 0, phase = 0, env = 0;
    uint32_t age = 0;
};

class Moteur {
public:
    Moteur() {
        for (int i = 0; i < NB_REGLAGES; ++i) reglages[i].store(DEPARTS[i], std::memory_order_relaxed);
        for (int i = 0; i < T / 2; ++i) w[i] = std::polar(1.f, -6.2831853f * i / T);
        membrane.depart();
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
    bool note(int n, bool on) {
        const int e = ecrit.load(std::memory_order_relaxed);
        if (e - lu.load(std::memory_order_acquire) >= FILE_N) return false;
        file[e % FILE_N] = on ? n : -1 - n;
        ecrit.store(e + 1, std::memory_order_release);
        return true;
    }
    void tenir(bool oui) { tenu.store(oui, std::memory_order_relaxed); }
    void ordre(int o) { action.store(o, std::memory_order_release); }  // 1 aplanir, 2 hasard, 3 tout lâcher
    void vue(float* u, float* pos) const { for (int i = 0; i < NN; ++i) u[i] = image[i].load(std::memory_order_relaxed); for (int i = 0; i < VOIX; ++i) pos[i] = points[i].load(std::memory_order_relaxed); }
    void lireRepos(float* r) const { for (int i = 0; i < NN; ++i) r[i] = imageRepos[i].load(std::memory_order_relaxed); }
    bool chargerRepos(const float* r) {
        if (charge.load(std::memory_order_acquire)) return false;
        for (int i = 0; i < NN; ++i) aCharger[i] = std::isfinite(r[i]) ? std::min(1.f, std::max(-1.f, r[i])) : 0.f;
        charge.store(true, std::memory_order_release);
        return true;
    }

    // ---- fil audio ----
    void rendre(float* sortie, int n, float fs) {
        for (int i = 0; i < n; ++i) {
            if (reste == 0) bloc(fs);
            const float k = 1.f - (float)reste / BLOC;
            float g = 0, d = 0;
            for (auto& v : voix) {
                if (v.note < 0) continue;
                v.env += (v.tenue ? 1.f - v.env : -v.env) * (v.tenue ? ka : kr);
                if (!v.tenue && v.env < 2e-5f) { v.note = -1; continue; }
                v.phase += v.freq / fs;
                v.phase -= (int)v.phase;
                const float p = v.phase * T;
                g += v.env * son(0, v, p, k);
                d += v.env * son(1, v, p, k);
            }
            vol += .002f * (volCible - vol);
            sortie[2 * i] = borne(g * vol);
            sortie[2 * i + 1] = borne(d * vol);
            --reste;
        }
    }
    Membrane membrane;

private:
    static constexpr float DEPARTS[] = {
#define X(n, d) d,
        COL_REGLAGES(X)
#undef X
    };
    static constexpr int FILE_N = 128;
    std::atomic<float> reglages[NB_REGLAGES], dx[DOIGTS] = {}, dy[DOIGTS] = {}, df[DOIGTS] = {}, image[NN] = {}, imageRepos[NN] = {}, points[VOIX] = {};
    std::atomic<int> dm[DOIGTS] = {}, ecrit{0}, lu{0}, action{0};
    std::atomic<bool> tenu{false}, charge{false};
    int file[FILE_N] = {};
    float aCharger[NN] = {};
    bool enfonce[128] = {};
    Voix voix[VOIX];
    uint32_t horloge = 0;
    Cplx w[T / 2], spectre[T], temp[T];
    Onde ondes[2][2];  // [côté][ancienne, nouvelle]
    int neuve = 0, reste = 0, images = 0;
    float niveau = 1, vol = 0, volCible = 0, ka = .01f, kr = .001f, lisseRayon = .6f, lissePetales = 0;
    int niv[VOIX] = {};
    float fondu[VOIX] = {};

    float r(int i) const { return reglages[i].load(std::memory_order_relaxed); }
    static float borne(float x) { return std::tanh(x); }

    float son(int cote, const Voix& v, float p, float k) const {
        const int i = (int)(&v - voix), n = niv[i], m = std::min(NIV - 1, n + 1);
        const Onde &a = ondes[cote][neuve ^ 1], &b = ondes[cote][neuve];
        const float q = fondu[i];
        const float x = Onde::lire(a.t[n], p) * (1 - q) + (q > 0 ? Onde::lire(a.t[m], p) * q : 0.f);
        const float y = Onde::lire(b.t[n], p) * (1 - q) + (q > 0 ? Onde::lire(b.t[m], p) * q : 0.f);
        return x + k * (y - x);
    }

    void jouer(int n, bool on) {
        if (n < 0 || n > 127) return;
        enfonce[n] = on;
        if (!on) return;
        Voix* c = nullptr;
        for (auto& v : voix) if (v.note == n) c = &v;
        if (!c) for (auto& v : voix) if (v.note < 0) { c = &v; c->phase = 0; c->env = 0; break; }
        if (!c) { c = &voix[0]; for (auto& v : voix) if ((v.tenue ? 1 : 0) < (c->tenue ? 1 : 0) || (v.tenue == c->tenue && v.age < c->age)) c = &v; }
        c->note = n;
        c->tenue = true;
        c->age = ++horloge;
        c->freq = 440.f * std::pow(2.f, (n - 69) / 12.f);
    }

    void bloc(float fs) {
        reste = BLOC;
        for (int l = lu.load(std::memory_order_relaxed); l < ecrit.load(std::memory_order_acquire); lu.store(++l, std::memory_order_release)) {
            const int e = file[l % FILE_N];
            e >= 0 ? jouer(e, true) : jouer(-1 - e, false);
        }
        const int o = action.exchange(0, std::memory_order_acq_rel);
        if (o == 1) membrane.aplanir();
        if (o == 2) membrane.hasard();
        if (o == 3) std::fill(enfonce, enfonce + 128, false);
        const bool garder = tenu.load(std::memory_order_relaxed) && o != 3;
        for (auto& v : voix) if (v.note >= 0 && v.tenue && !enfonce[v.note] && !garder) v.tenue = false;
        if (charge.load(std::memory_order_acquire)) { std::copy(aCharger, aCharger + NN, membrane.repos); charge.store(false, std::memory_order_release); }

        membrane.tension = r(TENSION);
        membrane.rappel = r(RAPPEL);
        membrane.amorti = r(AMORTI);
        membrane.vent = r(VENT);
        Doigt d[DOIGTS];
        for (int j = 0; j < DOIGTS; ++j) { d[j].mode = dm[j].load(std::memory_order_acquire); d[j].x = dx[j].load(std::memory_order_relaxed); d[j].y = dy[j].load(std::memory_order_relaxed); d[j].force = df[j].load(std::memory_order_relaxed); }
        membrane.avancer(BLOC / fs, d);

        ka = 1.f - std::exp(-1.f / (fs * .002f * std::pow(1000.f, r(ATTAQUE))));
        kr = 1.f - std::exp(-1.f / (fs * .008f * std::pow(500.f, r(RELACHE))));
        volCible = 1.1f * r(VOLUME) * r(VOLUME);
        lisseRayon += .05f * (r(RAYON) - lisseRayon);
        lissePetales += .05f * (r(PETALES) - lissePetales);
        for (int i = 0; i < VOIX; ++i) {
            const float lv = std::log2(std::max(1e-6f, 128.f * voix[i].freq / (.45f * fs))), c = std::ceil(lv);
            niv[i] = std::min(NIV - 1, std::max(0, (int)c));
            fondu[i] = lv <= -1 ? 0.f : std::min(1.f, std::max(0.f, lv - (c - 1)));
            points[i].store(voix[i].note >= 0 && voix[i].env > .01f ? voix[i].phase : -1.f, std::memory_order_relaxed);
        }
        neuve ^= 1;
        scanner(r(LARGEUR));
        if (++images >= 5) { images = 0; montrer(); }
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
        for (int n = 0, h = 128; n < NIV; ++n, h >>= 1) {
            std::fill(temp, temp + T, Cplx(0));
            for (int i = 1; i <= h; ++i) { const float p = i > h * .75f ? 1.f - (i - h * .75f) / (h * .25f + 1.f) : 1.f; temp[i] = spectre[i] * p; temp[T - i] = spectre[T - i] * p; }
            fft(temp, w, true);
            const float q = niveau / T;
            for (int i = 0; i < T; ++i) { g.t[n][i + 1] = temp[i].real() * q; d.t[n][i + 1] = temp[i].imag() * q; }
            for (Onde* z : {&g, &d}) { z->t[n][0] = z->t[n][T]; z->t[n][T + 1] = z->t[n][1]; z->t[n][T + 2] = z->t[n][2]; z->t[n][T + 3] = z->t[n][3]; }
        }
    }

    void montrer() { for (int i = 0; i < NN; ++i) { image[i].store(membrane.u[i], std::memory_order_relaxed); imageRepos[i].store(membrane.repos[i], std::memory_order_relaxed); } }
};
}  // namespace col
