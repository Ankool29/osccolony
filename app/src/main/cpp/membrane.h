#pragma once
// Membrane de N x N masses reliées par des ressorts, bords fixes. Elle bouge lentement (moins de 15 Hz environ) :
// Deux grilles : la sculpture, fine (FIN x FIN), et le mouvement autour d'elle, large et donc grossier (N x N). Hauteur = les deux ajoutées.
// on ne l'entend pas directement, c'est sa forme lue en boucle qui donne le son (synthèse « scannée » de Verplank, Mathews et Shaw).
#include <algorithm>
#include <atomic>
#include <cmath>
#include <cstdint>

namespace col {
constexpr int N = 64, NN = N * N, DOIGTS = 10, FIN = 256, FF = FIN * FIN;

struct Doigt { int mode = 0; float x = 0, y = 0, force = 0; };  // mode : 0 absent, 1 pousser, 2 creuser, 3 bomber

class Membrane {
public:
    float e[NN] = {}, v[NN] = {};   // écart à la sculpture, vitesse
    std::atomic<float> repos[FF];   // la sculpture : écrite par le fil audio, lue aussi par l'écran

    Membrane() { for (auto& x : repos) x.store(0, std::memory_order_relaxed); }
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

    /** Remplace la sculpture. La surface part de sa forme actuelle et rejoint la nouvelle en ondulant. */
    void charger(const float* r) {
        for (int i = 0; i < FF; ++i) repos[i].store(r[i], std::memory_order_relaxed);
        float avant[NN];
        std::copy(bas, bas + NN, avant);
        resumer();
        for (int y = 1; y < N - 1; ++y) for (int x = 1; x < N - 1; ++x) { const int i = y * N + x; e[i] = std::min(3.f, std::max(-3.f, e[i] + avant[i] - bas[i])); }
    }

    // Sculptures toutes faites, calculées hors du fil audio
    static void depart(float* t) { std::fill(t, t + FF, 0.f); bosse<FIN>(t, .30f, .34f, .11f, .8f); bosse<FIN>(t, .70f, .40f, .08f, -.7f); bosse<FIN>(t, .46f, .74f, .13f, .6f); }
    static void hasard(float* t, uint32_t graine) {
        auto al = [&] { graine = graine * 1664525u + 1013904223u; return (float)(graine >> 8) / 16777216.f; };
        for (int i = 0; i < 4; ++i) al();
        std::fill(t, t + FF, 0.f);
        const int k = 4 + (int)(al() * 5);
        for (int i = 0; i < k; ++i) { const float x = .15f + .7f * al(), y = .15f + .7f * al(), l = .05f + .13f * al(); bosse<FIN>(t, x, y, l, al() < .5f ? -.8f : .8f); }
        for (int i = 0; i < FF; ++i) t[i] = std::min(1.f, std::max(-1.f, t[i]));
    }

    /** Avance de dt secondes. */
    void avancer(float dt, const Doigt* d) {
        const int pas = std::max(1, (int)std::ceil(dt * 1500.f));
        const float duree = dt;
        dt /= pas;
        const float f1 = .3f * std::pow(28.f, tension), c = f1 * N / .7071f, c2 = c * c;
        const float w0 = 6.2832f * 6.f * rappel, k = w0 * w0 + .4f, fr = .12f * std::pow(180.f, amorti), visc = 1.5f + 40.f * amorti * amorti;
        bool sculpte = false;
        for (int j = 0; j < DOIGTS; ++j)
            if (d[j].mode >= 2) {
                sculpte = true;
                const float h = (d[j].mode == 2 ? -1.f : 1.f) * 1.8f * duree * d[j].force;
                zone<FIN>(d[j].x, d[j].y, .045f + .03f * d[j].force, [&](int i, float p) { repos[i].store(std::min(1.f, std::max(-1.f, repos[i].load(std::memory_order_relaxed) + h * p)), std::memory_order_relaxed); });
            }
        if (sculpte) resumer();
        const float kp = 3200.f * empreinte * empreinte * (1.f + 5.f * tension * tension);
        if (vent > 0) souffler(duree);
        for (int s = 0; s < pas; ++s) {
            for (int y = 1; y < N - 1; ++y)
                for (int x = 1; x < N - 1; ++x) {
                    const int i = y * N + x;
                    const float lap = e[i - 1] + e[i + 1] + e[i - N] + e[i + N] - 4.f * e[i];
                    const float lv = v[i - 1] + v[i + 1] + v[i - N] + v[i + N] - 4.f * v[i];
                    a[i] = c2 * lap - k * e[i] - fr * v[i] + visc * lv + (vent > 0 ? air[i] : 0.f)
                           - (kp > 0 ? std::min(1.5f, poids[i]) * (kp * (bas[i] + e[i] + .9f) + 25.f * v[i]) : 0.f);
                }
            for (int j = 0; j < DOIGTS; ++j)
                if (d[j].mode == 1) appuyer(d[j]);
            for (int y = 1; y < N - 1; ++y)
                for (int x = 1; x < N - 1; ++x) {
                    const int i = y * N + x;
                    v[i] += dt * a[i];
                    e[i] += dt * v[i];
                    if (!(std::fabs(e[i]) < 3.f)) { e[i] = e[i] > 0 ? 3.f : (e[i] < 0 ? -3.f : 0.f); v[i] = 0; }
                }
        }
    }

    /** Hauteur en un point (0..1), interpolée. */
    float hauteur(float x, float y) const {
        x = std::min(std::max(x, 0.f), .9999f);
        y = std::min(std::max(y, 0.f), .9999f);
        const float X = x * (N - 1), Y = y * (N - 1);
        const int ix = (int)X, iy = (int)Y, i = iy * N + ix;
        const float fx = lisse(X - ix), fy = lisse(Y - iy);
        const float h = e[i] + fx * (e[i + 1] - e[i]), b = e[i + N] + fx * (e[i + N + 1] - e[i + N]);
        return h + fy * (b - h) + sculpture(x, y);
    }
    float sculpture(float x, float y) const {
        x *= FIN - 1;
        y *= FIN - 1;
        const int ix = (int)x, iy = (int)y, i = iy * FIN + ix;
        const float fx = x - ix, fy = y - iy, p = lire(i), q = lire(i + 1), s = lire(i + FIN), t = lire(i + FIN + 1), h = p + fx * (q - p);
        return h + fy * (s + fx * (t - s) - h);
    }

private:
    float bas[NN] = {};  // la sculpture vue par la grille du mouvement
    float a[NN] = {}, air[NN] = {}, sx[3] = {.3f, .7f, .5f}, sy[3] = {.6f, .3f, .8f}, sa[3] = {}, phase = 0;
    uint32_t graine = 20261230;
    float lire(int i) const { return repos[i].load(std::memory_order_relaxed); }
    void resumer() {
        for (int y = 0; y < N; ++y)
            for (int x = 0; x < N; ++x) {
                const int X = std::min(FIN - 4, std::max(0, x * (FIN - 1) / (N - 1) - 1)), Y = std::min(FIN - 4, std::max(0, y * (FIN - 1) / (N - 1) - 1));
                float z = 0;
                for (int j = 0; j < 4; ++j) for (int i = 0; i < 4; ++i) z += lire((Y + j) * FIN + X + i);
                bas[y * N + x] = z / 16;
            }
    }
    static float lisse(float t) { return t * t * (3.f - 2.f * t); }
    float alea() { graine = graine * 1664525u + 1013904223u; return (float)(graine >> 8) / 16777216.f; }

    template <int G, class F> static void zone(float x, float y, float r, F f) {
        const float cx = x * (G - 1), cy = y * (G - 1), R = r * G;
        const int x0 = std::max(1, (int)(cx - 2.6f * R)), x1 = std::min(G - 2, (int)(cx + 2.6f * R) + 1), y0 = std::max(1, (int)(cy - 2.6f * R)), y1 = std::min(G - 2, (int)(cy + 2.6f * R) + 1);
        for (int j = y0; j <= y1; ++j)
            for (int i = x0; i <= x1; ++i) { // la bosse s'annule en douceur à 2,6 R : pas de couture visible ni audible
                constexpr float B = .034047f;
                const float p = (std::exp(-((i - cx) * (i - cx) + (j - cy) * (j - cy)) / (2 * R * R)) - B) / (1.f - B);
                if (p > 0) f(j * G + i, p);
            }
    }
    template <int G> static void bosse(float* t, float x, float y, float r, float h) { zone<G>(x, y, r, [&](int i, float p) { t[i] += h * p; }); }
    void appuyer(const Doigt& d) { zone<N>(d.x, d.y, .05f, [&](int i, float p) { a[i] += p * (7000.f * (-1.1f * d.force - bas[i] - e[i]) - 60.f * v[i]); }); }
    void souffler(float dt) { // trois courants d'air qui se promènent
        phase += dt;
        std::fill(air, air + NN, 0.f);
        for (int j = 0; j < 3; ++j) {
            sx[j] += dt * .5f * std::sin(phase * (.7f + .31f * j) + 2.f * j);
            sy[j] += dt * .5f * std::cos(phase * (.53f + .27f * j) + 1.3f * j);
            sx[j] = std::min(.85f, std::max(.15f, sx[j]));
            sy[j] = std::min(.85f, std::max(.15f, sy[j]));
            sa[j] += std::min(1.f, dt * 9.f) * (2.f * alea() - 1.f - sa[j]);
            bosse<N>(air, sx[j], sy[j], .09f, sa[j] * 2600.f * vent * vent);
        }
    }
};
}  // namespace col
