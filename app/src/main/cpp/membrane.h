#pragma once
// Membrane de N x N masses reliées par des ressorts, bords fixes. Elle bouge lentement (moins de 15 Hz environ) :
// on ne l'entend pas directement, c'est sa forme lue en boucle qui donne le son (synthèse « scannée » de Verplank, Mathews et Shaw).
#include <algorithm>
#include <cmath>
#include <cstdint>

namespace col {
constexpr int N = 64, NN = N * N, DOIGTS = 10;

struct Doigt { int mode = 0; float x = 0, y = 0, force = 0; };  // mode : 0 absent, 1 pousser, 2 creuser, 3 bomber

class Membrane {
public:
    float u[NN] = {}, v[NN] = {}, repos[NN] = {};
    float tension = 0, rappel = 0, amorti = 0, vent = 0;  // 0..1
    float poids[NN] = {}, empreinte = 0;                    // la colonie posée dessus : où, et avec quelle force

    void alleger() { std::fill(poids, poids + NN, 0.f); }
    void poser(float x, float y, float force) {  // appelée des dizaines de fois par bloc : un noyau sans exponentielle
        const float cx = x * (N - 1), cy = y * (N - 1), R = 7.f;
        const int x0 = std::max(1, (int)std::ceil(cx - R)), x1 = std::min(N - 2, (int)(cx + R)), y0 = std::max(1, (int)std::ceil(cy - R)), y1 = std::min(N - 2, (int)(cy + R));
        for (int j = y0; j <= y1; ++j)
            for (int i = x0; i <= x1; ++i) {
                const float p = std::max(0.f, 1.f - ((i - cx) * (i - cx) + (j - cy) * (j - cy)) / (R * R));
                poids[j * N + i] += force * p * p;
            }
    }

    void aplanir() { std::fill(repos, repos + NN, 0.f); }
    void hasard() {
        aplanir();
        const int k = 4 + (int)(alea() * 5);
        for (int i = 0; i < k; ++i) bosse(repos, .15f + .7f * alea(), .15f + .7f * alea(), .05f + .13f * alea(), alea() < .5f ? -.8f : .8f);
        borner();
    }
    void depart() {
        aplanir();
        bosse(repos, .30f, .34f, .11f, .8f);
        bosse(repos, .70f, .40f, .08f, -.7f);
        bosse(repos, .46f, .74f, .13f, .6f);
        std::copy(repos, repos + NN, u);
    }

    /** Avance de dt secondes. */
    void avancer(float dt, const Doigt* d) {
        const int pas = std::max(1, (int)std::ceil(dt * 1500.f));
        dt /= pas;
        const float f1 = .3f * std::pow(28.f, tension), c = f1 * N / .7071f, c2 = c * c;
        const float w0 = 6.2832f * 6.f * rappel, k = w0 * w0 + .4f, fr = .12f * std::pow(180.f, amorti), visc = 1.5f + 40.f * amorti * amorti;
        for (int j = 0; j < DOIGTS; ++j)
            if (d[j].mode >= 2) bosse(repos, d[j].x, d[j].y, .045f + .03f * d[j].force, (d[j].mode == 2 ? -1.f : 1.f) * 1.8f * dt * pas * d[j].force);
        const float kp = 3200.f * empreinte * empreinte * (1.f + 5.f * tension * tension);
        if (vent > 0) souffler(dt * pas);
        for (int s = 0; s < pas; ++s) {
            for (int y = 1; y < N - 1; ++y)
                for (int x = 1; x < N - 1; ++x) {
                    const int i = y * N + x;
                    const float e = u[i] - repos[i];
                    const float lap = (u[i - 1] - repos[i - 1]) + (u[i + 1] - repos[i + 1]) + (u[i - N] - repos[i - N]) + (u[i + N] - repos[i + N]) - 4.f * e;
                    const float lv = v[i - 1] + v[i + 1] + v[i - N] + v[i + N] - 4.f * v[i];
                    a[i] = c2 * lap - k * e - fr * v[i] + visc * lv + (vent > 0 ? air[i] : 0.f)
                           - (kp > 0 ? std::min(1.5f, poids[i]) * (kp * (u[i] + .9f) + 25.f * v[i]) : 0.f);
                }
            for (int j = 0; j < DOIGTS; ++j)
                if (d[j].mode == 1) appuyer(d[j]);
            for (int y = 1; y < N - 1; ++y)
                for (int x = 1; x < N - 1; ++x) {
                    const int i = y * N + x;
                    v[i] += dt * a[i];
                    u[i] += dt * v[i];
                    if (!(std::fabs(u[i]) < 3.f)) { u[i] = u[i] > 0 ? 3.f : (u[i] < 0 ? -3.f : 0.f); v[i] = 0; }
                }
        }
        borner();
    }

    /** Hauteur en un point (0..1), interpolée. */
    float hauteur(float x, float y) const {
        x = std::min(std::max(x, 0.f), .9999f) * (N - 1);
        y = std::min(std::max(y, 0.f), .9999f) * (N - 1);
        const int ix = (int)x, iy = (int)y, i = iy * N + ix;
        const float fx = lisse(x - ix), fy = lisse(y - iy);
        const float h = u[i] + fx * (u[i + 1] - u[i]), b = u[i + N] + fx * (u[i + N + 1] - u[i + N]);
        return h + fy * (b - h);
    }

private:
    float a[NN] = {}, air[NN] = {}, sx[3] = {.3f, .7f, .5f}, sy[3] = {.6f, .3f, .8f}, sa[3] = {}, phase = 0;
    uint32_t graine = 20261230;
    static float lisse(float t) { return t * t * (3.f - 2.f * t); }
    float alea() { graine = graine * 1664525u + 1013904223u; return (float)(graine >> 8) / 16777216.f; }

    template <class F> static void zone(float x, float y, float r, F f) {
        const float cx = x * (N - 1), cy = y * (N - 1), R = r * N;
        const int x0 = std::max(1, (int)(cx - 2.6f * R)), x1 = std::min(N - 2, (int)(cx + 2.6f * R) + 1), y0 = std::max(1, (int)(cy - 2.6f * R)), y1 = std::min(N - 2, (int)(cy + 2.6f * R) + 1);
        for (int j = y0; j <= y1; ++j)
            for (int i = x0; i <= x1; ++i) { // la bosse s'annule en douceur à 2,6 R : pas de couture visible ni audible
                constexpr float B = .034047f;
                const float p = (std::exp(-((i - cx) * (i - cx) + (j - cy) * (j - cy)) / (2 * R * R)) - B) / (1.f - B);
                if (p > 0) f(j * N + i, p);
            }
    }
    void bosse(float* t, float x, float y, float r, float h) { zone(x, y, r, [&](int i, float p) { t[i] += h * p; }); }
    void appuyer(const Doigt& d) { zone(d.x, d.y, .05f, [&](int i, float p) { a[i] += p * (7000.f * (-1.1f * d.force - u[i]) - 60.f * v[i]); }); }
    void souffler(float dt) { // trois courants d'air qui se promènent
        phase += dt;
        std::fill(air, air + NN, 0.f);
        for (int j = 0; j < 3; ++j) {
            sx[j] += dt * .5f * std::sin(phase * (.7f + .31f * j) + 2.f * j);
            sy[j] += dt * .5f * std::cos(phase * (.53f + .27f * j) + 1.3f * j);
            sx[j] = std::min(.85f, std::max(.15f, sx[j]));
            sy[j] = std::min(.85f, std::max(.15f, sy[j]));
            sa[j] += std::min(1.f, dt * 9.f) * (2.f * alea() - 1.f - sa[j]);
            bosse(air, sx[j], sy[j], .09f, sa[j] * 2600.f * vent * vent);
        }
    }
    void borner() { for (float& r : repos) r = std::min(1.f, std::max(-1.f, r)); }
};
}  // namespace col
