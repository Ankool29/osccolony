#include <chrono>
#include <cstdio>
#include <vector>
#include "sable.h"
using namespace sable;
static int echecs = 0;
static void ok(const char* n, bool v, double x = 0) { printf("%s %s (%.4g)\n", v ? "OK   " : "ECHEC", n, x); if (!v) ++echecs; }
static std::vector<float> rendre(Moteur& m, float s, float fs = 48000) { std::vector<float> b(2 * (int)(s * fs)); for (size_t i = 0; i < b.size() / 2; i += 96) m.rendre(&b[2 * i], (int)std::min<size_t>(96, b.size() / 2 - i), fs); return b; }
static double eff(const std::vector<float>& b) { double s = 0; for (float x : b) s += x * x; return std::sqrt(s / b.size()); }
static bool sain(const std::vector<float>& b) { for (float x : b) if (!(std::fabs(x) <= 1)) return false; return true; }
static bool dedans(const Moteur& m, float H) { for (int i = 0; i < GRAINS; ++i) if (m.etat[i] && !(m.px[i] > -.05f && m.px[i] < 1.05f && m.py[i] > -.05f && m.py[i] < H + .05f)) return false; return true; }

int main() {
    { auto m = new Moteur; m->boite(1.2f); auto a = rendre(*m, 5.f); ok("verser sonne", sain(a) && eff(a) > .03 && eff(a) < .45, eff(a)); printf("      %ld grains entendus, %d dans la boite\n", m->declenches, m->actifs());
      rendre(*m, 6.f); long d = m->declenches; auto c = rendre(*m, 1.f); ok("puis le calme", eff(c) < 2e-3 && m->declenches - d < 5, eff(c)); ok("tout reste dans la boite", dedans(*m, 1.2f));
      double bas = 0, chev = 0; int n = 0; for (int i = 0; i < GRAINS; ++i) if (m->etat[i]) { bas += m->py[i]; ++n; for (int j = i + 1; j < GRAINS; ++j) if (m->etat[j]) chev = std::max(chev, 1 - std::hypot(m->px[i] - m->px[j], m->py[i] - m->py[j]) / (2. * RAYON)); } ok("entasse en bas", bas / n > .85, bas / n); ok("grains peu ecrases", chev < .5, chev);
      m->incliner(-1, 0); a = rendre(*m, 1.5f); double x = 0; for (int i = 0; i < GRAINS; ++i) if (m->etat[i]) x += m->px[i]; ok("incliner fait couler", x / n < .3 && eff(a) > .02, x / n);
      m->incliner(0, -1); a = rendre(*m, 2.f); ok("retourner", eff(a) > .02 && dedans(*m, 1.2f), eff(a)); rendre(*m, 6.f);
      m->doigt(0, true, .2f, .05f); rendre(*m, .1f); d = m->declenches; for (int k = 0; k < 40; ++k) { m->doigt(0, true, .2f + .015f * k, .05f); a = rendre(*m, .02f); } ok("le doigt remue", m->declenches - d > 20, m->declenches - d); m->doigt(0, false, 0, 0); delete m; }
    { auto m = new Moteur; m->couler(true); rendre(*m, 20.f); auto a = rendre(*m, 5.f); ok("couler ne s'arrete pas", eff(a) > .015, eff(a)); delete m; }
    for (float fs : {44100.f, 96000.f}) for (int c = 0; c < 5; ++c) { auto m = new Moteur; srand(c); for (int i = 0; i < NB; ++i) m->param(i, c == 0 ? 1 : (rand() % 3) / 2.f); m->couler(c & 1); m->boite(.6f + .4f * c); bool s = true; for (int k = 0; k < 60; ++k) { m->incliner((rand() % 5 - 2), (rand() % 5 - 2)); for (int j = 0; j < DOIGTS; ++j) m->doigt(j, rand() % 2, (rand() % 100) / 99.f, (rand() % 100) / 99.f); s = s && sain(rendre(*m, .1f, fs)); } ok("secoue dans tous les sens", s && dedans(*m, .6f + .4f * c)); delete m; }
    { auto m = new Moteur; for (int k = 0; k < 20; ++k) { auto s = std::make_unique<Son>(); s->g.assign(k == 3 ? 0 : k == 4 ? 70 : 9000 * k + 100, .1f); s->d = s->g; s->fs = k & 1 ? 44100 : 16000; m->param(HAUTEUR, k % 3 / 2.f); m->param(TAILLE, 1); m->charger(std::move(s)); if (k & 1) sain(rendre(*m, .3f)); } ok("changer de son sans casse", sain(rendre(*m, 3.f))); delete m; }
    { auto m = new Moteur; m->bande.enregistrer(true); std::vector<float> a, b; float t[4096]; for (int k = 0; k < 40; ++k) { auto x = rendre(*m, .05f); a.insert(a.end(), x.begin(), x.end()); int n; while ((n = m->bande.lire(t, 4096))) b.insert(b.end(), t, t + n); } ok("enregistrement fidele", a == b); delete m; }
    { auto m = new Moteur; for (int i : {NOMBRE, DENSITE, TAILLE}) m->param(i, 1); m->couler(true); rendre(*m, 10.f); std::vector<float> b(2 * PAS), t; for (int i = 0; i < 2500; ++i) { if (i % 250 == 0) m->incliner(i % 500 ? 1 : 0, i % 500 ? 0 : 1); auto t0 = std::chrono::steady_clock::now(); m->rendre(b.data(), PAS, 48000); t.push_back(std::chrono::duration<float>(std::chrono::steady_clock::now() - t0).count()); } std::sort(t.begin(), t.end()); double s = 0; for (float x : t) s += x; ok("charge au maximum", s / t.size() / .004 < .5, s / t.size() / .004); printf("      bloc median %.2f ms, 99,9 %% sous %.2f, sur 4\n", t[1250] * 1e3, t[2497] * 1e3); delete m; }
    printf(echecs ? "%d ECHEC(S)\n" : "Tout est bon\n", echecs);
    return echecs ? 1 : 0;
}
