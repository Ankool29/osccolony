#include <chrono>
#include <cstdio>
#include <string>
#include <vector>
#include "biotope.h"
using namespace biotope;
static int echecs = 0;
static void ok(const char* n, bool v, double x = 0) { printf("%s %s (%.4g)\n", v ? "OK   " : "ECHEC", n, x); if (!v) ++echecs; }
static std::vector<float> rendre(Moteur& m, float s, float fs = 48000) { std::vector<float> b(2 * (int)(s * fs)); for (size_t i = 0; i < b.size() / 2; i += 96) m.rendre(&b[2 * i], (int)std::min<size_t>(96, b.size() / 2 - i), fs); return b; }
static double eff(const std::vector<float>& b) { double s = 0; for (float x : b) s += x * x; return std::sqrt(s / b.size()); }
static bool sain(const std::vector<float>& b) { for (float x : b) if (!(std::fabs(x) <= 1)) return false; return true; }
static float mes(const Moteur& m) { return 240.f / m.tempo(); }
static std::vector<int> motifs(const Moteur& m) { std::vector<int> v; for (auto& a : m.c) v.push_back(a.vit ? a.espece * 65536 + a.motif : -1); return v; }
static void grille(const Moteur& m) { const char* N[] = {"tambour ", "claqueur", "grillon ", "pic     ", "rodeur  "}; for (int e = 0; e < ESPECES; ++e) { std::string s; for (int p = 0; p < 16; ++p) { int n = 0; for (auto& a : m.c) n += a.vit && a.espece == e && (a.motif >> p & 1); s += n == 0 ? (p % 4 ? '.' : ':') : (char)('0' + n); } printf("      %s %s  x%d\n", N[e], s.c_str(), m.population(e)); } }

int main() {
    { auto m = new Moteur; auto s = rendre(*m, 8.f); ok("ca joue", sain(s) && eff(s) > .05 && eff(s) < .4, eff(s)); m->jouer(false); rendre(*m, 6.f); s = rendre(*m, 1.f); ok("arret : silence", eff(s) < 1e-3, eff(s)); delete m; }
    // l'horloge : un tambour seul sur les temps, mesuré sur le son
    { auto m = new Moteur; for (auto& a : m->c) a.vit = false; m->c[0].vit = true; m->c[0].espece = TAMBOUR; m->c[0].motif = 0x1111; m->c[0].duree = 0; m->geler(true); m->param(ESPACE, 0); m->param(SWING, 0); m->param(TEMPO, 60 / 130.f); rendre(*m, 1.f); auto s = rendre(*m, 10.f); std::vector<int> t; int silence = 0; for (size_t i = 0; i < s.size() / 2; ++i) { const float a = std::fabs(s[2 * i]); if (a > .1f && silence > 3000) t.push_back(i); if (a > .1f) silence = 0; else ++silence; } double pire = 0;  for (size_t k = 1; k < t.size(); ++k) pire = std::max(pire, std::fabs(t[k] - t[k - 1] - 24000.)); ok("120 a la noire, au millieme pres", t.size() >= 18 && pire < 48, pire); delete m; }
    // évolution sur la durée
    int vides = 0;
    for (int g = 0; g < 8; ++g) { auto m = new Moteur(1000 + 77 * g); m->param(EVOLUTION, .8f); m->param(TEMPO, 1); m->param(FERTILITE, .3f + .1f * (g % 4)); int mn = 99, mx = 0, chg = 0, pireChg = 0; double tot = 0; long abs = 0; auto av = motifs(*m); int n = 0; for (int k = 0; k < 300; ++k) { rendre(*m, mes(*m), 12000); auto ap = motifs(*m); int d = 0; for (int i = 0; i < MAX; ++i) d += ap[i] != av[i]; av = ap; chg += d; pireChg = std::max(pireChg, d); const int p = m->population(); if (k > 20) { mn = std::min(mn, p); mx = std::max(mx, p); tot += p; ++n; for (int e = 0; e < ESPECES; ++e) abs += !m->population(e); } } double foule = 0, nb = 0; for (auto& f : m->foule) for (int p : f) if (p) { foule += p; ++nb; }
        printf("   graine %d : population %d a %d (moyenne %.1f), %.2f changements par mesure (au pire %d), especes absentes %.0f %%, coups par pas occupe %.2f, %ld naissances %ld morts\n", g, mn, mx, tot / n, chg / 300., pireChg, 100. * abs / n / ESPECES, foule / nb, m->naissances, m->morts); if (g < 3) grille(*m); ok("   ecosysteme vivant et mesure", mn >= 3 && mx <= MAX && chg > 40 && pireChg <= 6 && abs < n * ESPECES * .25 && foule / nb < 1.5, tot / n); vides += mn < 3; delete m; }
    { auto m = new Moteur; rendre(*m, 20.f); m->geler(true); rendre(*m, 3.f); auto a = motifs(*m); rendre(*m, 40.f); ok("gele : le rythme ne bouge plus", a == motifs(*m)); m->orage(); rendre(*m, .1f); ok("l'orage change tout", a != motifs(*m)); auto s = rendre(*m, 3.f); ok("   et reste sain", sain(s)); delete m; }
    { auto m = new Moteur; m->geler(true); rendre(*m, 1.f); int p = m->population(); m->poser(PIC, .3f, .3f); rendre(*m, .1f); ok("poser", m->population() == p + 1); m->retirer(.3f, .3f); rendre(*m, .1f); ok("retirer", m->population() == p); for (int k = 0; k < 40; ++k) m->poser(k % 5, .5f, .5f); rendre(*m, .2f); ok("etang plein : pas de casse", m->population() == MAX && sain(rendre(*m, 4.f)), eff(rendre(*m, 2.f))); delete m; }
    { auto m = new Moteur; m->geler(true); rendre(*m, .1f); float e0 = 0; for (auto& a : m->c) e0 += a.vit ? a.energie : 0; m->nourrir(true, .5f, .5f); rendre(*m, 6.f); float e1 = 0; int pres = 0; for (auto& a : m->c) if (a.vit) { e1 += a.energie; pres += std::hypot(a.x - .5f, a.y - .5f) < .3f; } ok("nourrir attire et rassasie", e1 > e0 + 1 && pres >= m->population() * .6, pres); delete m; }
    { auto m = new Moteur; rendre(*m, 15.f); std::vector<float> t(MAX * CHAMPS + 3); m->vue(t.data()); auto n = new Moteur(5); n->geler(true); n->restaurer(t.data()); rendre(*n, .1f); m->vue(t.data()); ok("biotope retrouve", motifs(*m) == motifs(*n)); for (float& x : t) x = NAN; n->restaurer(t.data()); ok("   donnees abimees sans danger", sain(rendre(*n, 1.f)) && n->population() > 0); delete m; delete n; }
    for (int k = 0; k < 6; ++k) { auto m = new Moteur(k); srand(k); for (int i = 0; i < NB; ++i) m->param(i, (rand() % 3) / 2.f); bool s = true; for (int q = 0; q < 40; ++q) { if (rand() % 3 == 0) m->orage(); if (rand() % 6 == 0) m->renaitre(); m->poser(rand() % 5, (rand() % 100) / 99.f, (rand() % 100) / 99.f); m->nourrir(rand() % 2, .1f * (rand() % 10), .5f); m->boite(.5f + rand() % 2); s = s && sain(rendre(*m, .5f, k & 1 ? 44100 : 96000)); } for (auto& a : m->c) if (a.vit) s = s && a.x >= 0 && a.x <= 1 && a.y >= 0 && a.y <= 1 && a.motif > 0; ok("malmene", s); delete m; }
    { auto m = new Moteur; for (int k = 0; k < 40; ++k) m->poser(k % 5, .5f, .5f); m->geler(true); m->param(TEMPO, 1); rendre(*m, 2.f); auto t = std::chrono::steady_clock::now(); rendre(*m, 10.f); const double ch = std::chrono::duration<double>(std::chrono::steady_clock::now() - t).count() / 10; ok("charge, etang plein", ch < .3, ch); delete m; }
    printf(echecs ? "%d ECHEC(S)\n" : "Tout est bon\n", echecs);
    return echecs ? 1 : 0;
}
