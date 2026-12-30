#include <chrono>
#include <cstdio>
#include <cstdlib>
#include <vector>
#include "moteur.h"
using namespace col;
static int echecs = 0;
static void ok(const char* nom, bool v, double x = 0) { printf("%s %s (%.4g)\n", v ? "OK   " : "ECHEC", nom, x); if (!v) ++echecs; }
static std::vector<float> rendre(Moteur& m, float s, float fs = 48000) { std::vector<float> b(2 * (int)(s * fs)); for (size_t i = 0; i < b.size() / 2; i += 96) m.rendre(&b[2 * i], (int)std::min<size_t>(96, b.size() / 2 - i), fs); return b; }
static double eff(const std::vector<float>& b, double a = 0, double z = 1) { double s = 0; size_t i0 = a * b.size(), i1 = z * b.size(); for (size_t i = i0; i < i1; ++i) s += b[i] * b[i]; return std::sqrt(s / (i1 - i0)); }
static bool sain(const std::vector<float>& b) { for (float x : b) if (!(std::fabs(x) <= 1.f)) return false; return true; }
static double raie(const std::vector<float>& b, double f, double fs) { double c = 0, s = 0; size_t n = b.size() / 2; for (size_t i = 0; i < n; ++i) { double w = .5 - .5 * std::cos(6.283185307 * i / n), p = 6.283185307 * f * i / fs; c += w * b[2 * i] * std::cos(p); s += w * b[2 * i] * std::sin(p); } return 4 * std::hypot(c, s) / n; }

int main() {
    { auto m = new Moteur; auto s = rendre(*m, .3f); ok("silence sans note", eff(s) < 1e-6, eff(s));
      m->note(57, true); rendre(*m, .5f); s = rendre(*m, 1.f); ok("note audible", eff(s) > .08 && eff(s) < .5, eff(s)); ok("signal sain", sain(s));
      double juste = 0, faux = 0; for (int h = 1; h < 12; ++h) { juste += raie(s, 220. * h, 48000); faux += raie(s, 220. * h + 110, 48000); } ok("hauteur juste (La 220)", juste > 100 * faux, juste / faux);
      m->note(57, false); rendre(*m, 3.f); s = rendre(*m, .2f); ok("silence apres relache", eff(s) < 1e-3, eff(s)); delete m; }
    // repliement : une note très aiguë ne doit contenir que ses harmoniques
    for (float fs : {44100.f, 48000.f}) { auto m = new Moteur; m->membrane.hasard(); m->param(PETALES, 1); m->note(103, true); m->param(AMORTI, .7f); m->param(VOLUME, .3f); rendre(*m, 8.f, fs); auto s = rendre(*m, 1.f, fs); double f = 440 * std::pow(2., (103 - 69) / 12.), h = 0; for (int k = 1; k * f < fs / 2; ++k) h += std::pow(raie(s, k * f, fs), 2) / 2; double tot = 0; size_t n = s.size() / 2; for (size_t i = 0; i < n; ++i) tot += s[2 * i] * s[2 * i]; tot /= n; ok("aigu sans repliement", std::fabs(tot - h) / tot < .02, (tot - h) / tot); delete m; }
    // la membrane : pousser fait onduler, puis tout se calme ; stable dans les cas extrêmes
    { auto m = new Moteur; m->note(45, true); rendre(*m, 1.f); std::vector<float> a(m->membrane.u, m->membrane.u + NN); m->doigt(0, 1, .4f, .5f, 1); rendre(*m, .3f); float c = m->membrane.hauteur(.4f, .5f); ok("le doigt enfonce", c < -.6f, c); m->doigt(0, 0, 0, 0, 0); rendre(*m, .1f); double e = 0; for (int i = 0; i < NN; ++i) e += std::fabs(m->membrane.v[i]); ok("ca ondule", e / NN > .02, e / NN); rendre(*m, 12.f); double d = 0; for (int i = 0; i < NN; ++i) d = std::max(d, (double)std::fabs(m->membrane.u[i] - a[i])); ok("retour a la sculpture", d < .05, d);
      m->doigt(1, 3, .7f, .7f, 1); rendre(*m, .6f); m->doigt(1, 0, 0, 0, 0); ok("bomber sculpte", m->membrane.repos[45 * N + 45] > .5f, m->membrane.repos[45 * N + 45]); std::vector<float> r(NN); m->ordre(1); rendre(*m, .1f); m->lireRepos(r.data()); double z = 0; for (float x : r) z += std::fabs(x); ok("aplanir", z == 0, z); delete m; }
    for (float fs : {44100.f, 48000.f, 96000.f}) for (int cas = 0; cas < 6; ++cas) { auto m = new Moteur; srand(cas); for (int i = 0; i < 7; ++i) m->param(i, cas == 0 ? 0 : cas == 1 ? 1 : (rand() % 3) / 2.f); m->param(VOLUME, 1); for (int k = 0; k < 12; ++k) m->note(30 + 7 * k, true); bool s = true; for (int k = 0; k < 30; ++k) { for (int j = 0; j < DOIGTS; ++j) m->doigt(j, rand() % 4, (rand() % 100) / 99.f, (rand() % 100) / 99.f, 1); s = s && sain(rendre(*m, .1f, fs)); } float x = 0; for (float u : m->membrane.u) x = std::max(x, std::fabs(u)); for (int j = 0; j < DOIGTS; ++j) m->doigt(j, 0, 0, 0, 0); m->param(AMORTI, .6f); m->param(VENT, 0); s = s && sain(rendre(*m, 5.f, fs)); float e = 0; for (int i = 0; i < NN; ++i) e = std::max(e, std::fabs(m->membrane.u[i] - m->membrane.repos[i])); ok("cas extreme puis retour au calme", s && x <= 3.f && e < .15f, e); delete m; }
    { auto m = new Moteur; m->param(VENT, 1); m->ordre(1); m->note(45, true); rendre(*m, 2.f); auto s = rendre(*m, 1.f); ok("le vent anime une surface plate", eff(s) > .02, eff(s)); delete m; }
    { auto m = new Moteur; std::vector<float> r(NN, .5f), q(NN); m->chargerRepos(r.data()); rendre(*m, .1f); m->lireRepos(q.data()); ok("sculpture rechargee", q == r); delete m; }
    { auto m = new Moteur; bool plein = false; for (int i = 0; i < 200; ++i) plein |= !m->note(60, i & 1); ok("file pleine signalee", plein); delete m; }
    { auto m = new Moteur; for (int k = 0; k < 10; ++k) m->note(40 + 5 * k, true); rendre(*m, .2f); float pire = 0; std::vector<float> b(256); auto t0 = std::chrono::steady_clock::now(); for (int i = 0; i < 3750; ++i) { auto t = std::chrono::steady_clock::now(); m->rendre(b.data(), 128, 48000); pire = std::max(pire, std::chrono::duration<float>(std::chrono::steady_clock::now() - t).count()); } double ch = std::chrono::duration<double>(std::chrono::steady_clock::now() - t0).count() / 10; ok("charge a 10 voix (part du temps reel)", ch < .5, ch); printf("      pire bloc %.2f ms sur 2.67\n", pire * 1e3); delete m; }
    printf(echecs ? "%d ECHEC(S)\n" : "Tout est bon\n", echecs);
    return echecs ? 1 : 0;
}
