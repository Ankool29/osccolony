// Sortie audio Oboe (faible latence) et pont JNI vers com.ankool29.osccolony.Moteur
#include <chrono>
#include <jni.h>
#include <oboe/Oboe.h>

#include <memory>
#include <mutex>
#include <vector>

#include "moteur.h"
#include "sable.h"
#include "biotope.h"
#include "gosier.h"
#include "lieu.h"
#include "jardin.h"

namespace {
col::Moteur gMoteur;

/** Une sortie par instrument : passer de l'un à l'autre ne coupe jamais le nouveau. */
template <class M> class Sortie : public oboe::AudioStreamDataCallback, public oboe::AudioStreamErrorCallback {
public:
    explicit Sortie(M& m) : moteur(m) {}
    bool ouvrir() {
        std::lock_guard<std::mutex> l(verrou);
        voulu = true;
        return ouvrirFlux();
    }

    int frequence() {
        std::lock_guard<std::mutex> l(verrou);
        return flux ? flux->getSampleRate() : 0;
    }

    void fermer() {
        std::lock_guard<std::mutex> l(verrou);
        voulu = false;
        fermerFlux();
    }

    /** Un moteur ne tourne que dans un fil à la fois : sa propre sortie, ou le lieu qu'il habite. */
    std::atomic_flag occupe = ATOMIC_FLAG_INIT;

    oboe::DataCallbackResult onAudioReady(oboe::AudioStream* s, void* d, int32_t n) override {
        auto* sortie = static_cast<float*>(d);
        const float fs = (float)s->getSampleRate();
        if (occupe.test_and_set(std::memory_order_acquire)) std::fill(sortie, sortie + 2 * n, 0.f);
        else { moteur.rendre(sortie, n, fs); occupe.clear(std::memory_order_release); }
        if (reglage) reglage->tune();
        return oboe::DataCallbackResult::Continue;
    }

    // Casque branché ou débranché : on rouvre sur la nouvelle sortie, sauf si l'app est quittée.
    void onErrorAfterClose(oboe::AudioStream*, oboe::Result) override {
        std::lock_guard<std::mutex> l(verrou);
        reglage.reset();
        flux.reset();
        fermerFlux();
        if (voulu) ouvrirFlux();
    }

private:
    void fermerFlux() {
        if (flux) {
            flux->stop();
            flux->close();
            reglage.reset();
            flux.reset();
        }
    }

    bool ouvrirFlux() {
        if (flux) return true;
        oboe::AudioStreamBuilder b;
        b.setDirection(oboe::Direction::Output)
            ->setPerformanceMode(oboe::PerformanceMode::LowLatency)
            ->setSharingMode(oboe::SharingMode::Exclusive)
            ->setUsage(oboe::Usage::Media)
            ->setFormat(oboe::AudioFormat::Float)
            ->setChannelCount(oboe::ChannelCount::Stereo)
            ->setFormatConversionAllowed(true)
            ->setChannelConversionAllowed(true)
            ->setDataCallback(this)
            ->setErrorCallback(this);
        std::shared_ptr<oboe::AudioStream> s;
        if (b.openStream(s) != oboe::Result::OK) return false;
        s->setBufferSizeInFrames(2 * s->getFramesPerBurst());
        reglage = std::make_unique<oboe::LatencyTuner>(*s);
        if (s->requestStart() != oboe::Result::OK) {
            s->close();
            reglage.reset();
            return false;
        }
        flux = s;
        return true;
    }

    M& moteur;
    std::mutex verrou;
    bool voulu = false;
    std::shared_ptr<oboe::AudioStream> flux;
    std::unique_ptr<oboe::LatencyTuner> reglage;
};

Sortie<col::Moteur> gSortie(gMoteur);
sable::Moteur gSable;
Sortie<sable::Moteur> gSortieSable(gSable);
biotope::Moteur gBiotope((uint32_t)std::chrono::system_clock::now().time_since_epoch().count());
Sortie<biotope::Moteur> gSortieBiotope(gBiotope);
gosier::Moteur gGosier((uint32_t)std::chrono::system_clock::now().time_since_epoch().count());
Sortie<gosier::Moteur> gSortieGosier(gGosier);
jardin::Moteur gJardin((uint32_t)std::chrono::system_clock::now().time_since_epoch().count());
Sortie<jardin::Moteur> gSortieJardin(gJardin);
lieu::Moteur gLieu;
Sortie<lieu::Moteur> gSortieLieu(gLieu);
std::atomic<int> gHabitant{0};
template <class S, class M> void loger(S& sortie, M& m, float* s, int n, float fs) {
    if (sortie.occupe.test_and_set(std::memory_order_acquire)) return;
    m.rendre(s, n, fs);
    sortie.occupe.clear(std::memory_order_release);
}
/** L'instrument qui joue dans le lieu : 1 la voix de Gosier, 2 les rythmes de Biotope. */
void habiterLieu(float* s, int n, float fs) {
    const int h = gHabitant.load(std::memory_order_relaxed);
    if (h == 1) loger(gSortieGosier, gGosier, s, n, fs);
    else if (h == 2) loger(gSortieBiotope, gBiotope, s, n, fs);
}
}  // namespace

namespace {
/** Les dernières secondes jouées, en tableau Java. */
jfloatArray reprise(JNIEnv* env, const Memoire& m) {
    std::vector<float> b(1 << 20);
    const int n = m.reprendre(b.data(), (int)b.size());
    jfloatArray t = env->NewFloatArray(n);
    if (t) env->SetFloatArrayRegion(t, 0, n, b.data());
    return t;
}
}  // namespace

#define JNI(type, nom) JNIEXPORT type JNICALL Java_com_ankool29_osccolony_Moteur_##nom
extern "C" {
JNI(jboolean, demarrer)(JNIEnv*, jobject) { return gSortie.ouvrir(); }
JNI(void, arreter)(JNIEnv*, jobject) { gSortie.fermer(); }
JNI(jint, frequence)(JNIEnv*, jobject) { return gSortie.frequence(); }
JNI(void, param)(JNIEnv*, jobject, jint i, jfloat x) { gMoteur.param(i, x); }
JNI(jboolean, note)(JNIEnv*, jobject, jint n, jboolean on, jfloat force) { return gMoteur.note(n, on, force); }
JNI(jfloatArray, reprendre)(JNIEnv* env, jobject) { return reprise(env, gMoteur.memoire); }
JNI(void, molette)(JNIEnv*, jobject, jfloat d) { gMoteur.molette(d); }
JNI(void, enregistrer)(JNIEnv*, jobject, jboolean oui) { gMoteur.enregistrer(oui); }
JNI(jboolean, aDeborde)(JNIEnv*, jobject) { return gMoteur.aDeborde(); }
JNI(jint, lireEnregistrement)(JNIEnv* env, jobject, jfloatArray t) {
    float b[4096];
    const int n = gMoteur.lireEnregistrement(b, std::min<int>(4096, env->GetArrayLength(t)));
    env->SetFloatArrayRegion(t, 0, n, b);
    return n;
}
JNI(void, tenir)(JNIEnv*, jobject, jboolean oui) { gMoteur.tenir(oui); }
JNI(void, ordre)(JNIEnv*, jobject, jint o) { gMoteur.ordre(o); }
JNI(void, doigt)(JNIEnv*, jobject, jint j, jint mode, jfloat x, jfloat y, jfloat force) { gMoteur.doigt(j, mode, x, y, force); }
JNI(void, positions)(JNIEnv* env, jobject, jfloatArray p) { float b[col::POINTS]; gMoteur.positions(b); env->SetFloatArrayRegion(p, 0, col::POINTS, b); }
JNI(void, peindre)(JNIEnv* env, jobject, jintArray t) {
    static uint32_t px[col::FF];  // un seul fil dessine
    gMoteur.peindre(px);
    env->SetIntArrayRegion(t, 0, col::FF, reinterpret_cast<const jint*>(px));
}
JNI(void, lireRepos)(JNIEnv* env, jobject, jfloatArray t) { std::vector<float> a(col::FF); gMoteur.lireRepos(a.data()); env->SetFloatArrayRegion(t, 0, col::FF, a.data()); }
JNI(jboolean, chargerRepos)(JNIEnv* env, jobject, jfloatArray t) { std::vector<float> a(col::FF); env->GetFloatArrayRegion(t, 0, col::FF, a.data()); return gMoteur.chargerRepos(a.data()); }
JNI(void, hasard)(JNIEnv* env, jobject, jfloatArray t, jint graine) { std::vector<float> a(col::FF); col::Membrane::hasard(a.data(), (uint32_t)graine); env->SetFloatArrayRegion(t, 0, col::FF, a.data()); }
}

#define JNS(type, nom) JNIEXPORT type JNICALL Java_com_ankool29_osccolony_sable_MoteurSable_##nom
extern "C" {
JNS(jboolean, demarrer)(JNIEnv*, jobject) { return gSortieSable.ouvrir(); }
JNS(void, arreter)(JNIEnv*, jobject) { gSortieSable.fermer(); }
JNS(jint, frequence)(JNIEnv*, jobject) { return gSortieSable.frequence(); }
JNS(void, param)(JNIEnv*, jobject, jint i, jfloat x) { gSable.param(i, x); }
std::mutex gChargement;  // entre fils de l'interface seulement
JNS(void, charger)(JNIEnv* env, jobject, jint k, jfloatArray t, jint fs) {
    const int n = env->GetArrayLength(t) / 2;
    std::vector<float> b(2 * n);
    env->GetFloatArrayRegion(t, 0, 2 * n, b.data());
    auto s = std::make_unique<sable::Son>();
    s->fs = (float)fs;
    s->g.resize(n);
    s->d.resize(n);
    for (int i = 0; i < n; ++i) { s->g[i] = b[2 * i]; s->d[i] = b[2 * i + 1]; }
    std::lock_guard<std::mutex> l(gChargement);
    gSable.charger(k, std::move(s));
}
JNS(void, aimanter)(JNIEnv*, jobject, jboolean oui) { gSable.aimanter(oui); }
JNS(jfloatArray, reprendre)(JNIEnv* env, jobject) { return reprise(env, gSable.memoire); }
JNS(void, carillon)(JNIEnv*, jobject, jint k) { auto s = sable::Moteur::carillon(); std::lock_guard<std::mutex> l(gChargement); gSable.charger(k, std::move(s)); }
JNS(void, incliner)(JNIEnv*, jobject, jfloat x, jfloat y) { gSable.incliner(x, y); }
JNS(void, boite)(JNIEnv*, jobject, jfloat h) { gSable.boite(h); }
JNS(void, decor)(JNIEnv* env, jobject, jfloatArray t) { float b[6 * sable::PLANCHES] = {}; const int n = std::min<int>(6 * sable::PLANCHES, env->GetArrayLength(t)) / 6; env->GetFloatArrayRegion(t, 0, 6 * n, b); gSable.decor(b, n); }
JNS(jfloat, angle)(JNIEnv*, jobject) { return gSable.angle(); }
JNS(void, verser)(JNIEnv*, jobject) { gSable.verser(); }
JNS(void, couler)(JNIEnv*, jobject, jboolean oui) { gSable.couler(oui); }
JNS(void, doigt)(JNIEnv*, jobject, jint j, jboolean pose, jfloat x, jfloat y) { gSable.doigt(j, pose, x, y); }
JNS(void, vue)(JNIEnv* env, jobject, jfloatArray t) { static float b[3 * sable::GRAINS]; gSable.vue(b); env->SetFloatArrayRegion(t, 0, 3 * sable::GRAINS, b); }
JNS(void, enregistrer)(JNIEnv*, jobject, jboolean oui) { gSable.bande.enregistrer(oui); }
JNS(jboolean, aDeborde)(JNIEnv*, jobject) { return gSable.bande.aDeborde(); }
JNS(jint, lireEnregistrement)(JNIEnv* env, jobject, jfloatArray t) { float b[4096]; const int n = gSable.bande.lire(b, std::min<int>(4096, env->GetArrayLength(t))); env->SetFloatArrayRegion(t, 0, n, b); return n; }
}

#define JNB(type, nom) JNIEXPORT type JNICALL Java_com_ankool29_osccolony_biotope_MoteurBiotope_##nom
extern "C" {
JNB(jboolean, demarrer)(JNIEnv*, jobject) { return gSortieBiotope.ouvrir(); }
JNB(void, arreter)(JNIEnv*, jobject) { gSortieBiotope.fermer(); }
JNB(jint, frequence)(JNIEnv*, jobject) { return gSortieBiotope.frequence(); }
JNB(void, param)(JNIEnv*, jobject, jint i, jfloat x) { gBiotope.param(i, x); }
JNB(void, jouer)(JNIEnv*, jobject, jboolean oui) { gBiotope.jouer(oui); }
JNB(void, geler)(JNIEnv*, jobject, jboolean oui) { gBiotope.geler(oui); }
JNB(void, orage)(JNIEnv*, jobject) { gBiotope.orage(); }
JNB(void, renaitre)(JNIEnv*, jobject) { gBiotope.renaitre(); }
JNB(void, poser)(JNIEnv*, jobject, jint e, jfloat x, jfloat y) { gBiotope.poser(e, x, y); }
JNB(void, retirer)(JNIEnv*, jobject, jfloat x, jfloat y) { gBiotope.retirer(x, y); }
JNB(void, nourrir)(JNIEnv*, jobject, jboolean oui, jfloat x, jfloat y) { gBiotope.nourrir(oui, x, y); }
JNB(void, boite)(JNIEnv*, jobject, jfloat h) { gBiotope.boite(h); }
constexpr int VUE_BIOTOPE = biotope::MAX * biotope::CHAMPS + 3;
JNB(void, vue)(JNIEnv* env, jobject, jfloatArray t) { float b[VUE_BIOTOPE]; gBiotope.vue(b); env->SetFloatArrayRegion(t, 0, VUE_BIOTOPE, b); }
JNB(void, restaurer)(JNIEnv* env, jobject, jfloatArray t) { if (env->GetArrayLength(t) < VUE_BIOTOPE) return; float b[VUE_BIOTOPE]; env->GetFloatArrayRegion(t, 0, VUE_BIOTOPE, b); gBiotope.restaurer(b); }
JNB(jfloatArray, reprendre)(JNIEnv* env, jobject) { return reprise(env, gBiotope.memoire); }
JNB(void, enregistrer)(JNIEnv*, jobject, jboolean oui) { gBiotope.bande.enregistrer(oui); }
JNB(jboolean, aDeborde)(JNIEnv*, jobject) { return gBiotope.bande.aDeborde(); }
JNB(jint, lireEnregistrement)(JNIEnv* env, jobject, jfloatArray t) { float b[4096]; const int n = gBiotope.bande.lire(b, std::min<int>(4096, env->GetArrayLength(t))); env->SetFloatArrayRegion(t, 0, n, b); return n; }
}

#define JNG(type, nom) JNIEXPORT type JNICALL Java_com_ankool29_osccolony_gosier_MoteurGosier_##nom
extern "C" {
JNG(jboolean, demarrer)(JNIEnv*, jobject) { return gSortieGosier.ouvrir(); }
JNG(void, arreter)(JNIEnv*, jobject) { gSortieGosier.fermer(); }
JNG(jint, frequence)(JNIEnv*, jobject) { return gSortieGosier.frequence(); }
JNG(void, param)(JNIEnv*, jobject, jint i, jfloat x) { gGosier.param(i, x); }
JNG(jboolean, note)(JNIEnv*, jobject, jint n, jboolean on, jfloat force) { return gGosier.note(n, on, force); }
JNG(void, molette)(JNIEnv*, jobject, jfloat d) { gGosier.molette(d); }
JNG(void, tenir)(JNIEnv*, jobject, jboolean oui) { gGosier.tenir(oui); }
JNG(void, toucher)(JNIEnv*, jobject, jboolean oui) { gGosier.toucher(oui); }
JNG(void, parler)(JNIEnv*, jobject, jboolean oui) { gGosier.parler(oui); }
JNG(void, langue)(JNIEnv*, jobject) { gGosier.langue(); }
JNG(void, silence)(JNIEnv*, jobject) { gGosier.silence(); }
JNG(void, sculpter)(JNIEnv* env, jobject, jfloatArray t) { if (env->GetArrayLength(t) != gosier::ANNEAUX) return; float d[gosier::ANNEAUX]; env->GetFloatArrayRegion(t, 0, gosier::ANNEAUX, d); gGosier.sculpter(d); }
JNG(void, former)(JNIEnv* env, jobject, jfloatArray r, jfloatArray t) { if (env->GetArrayLength(r) != gosier::REPERES) return; float a[gosier::REPERES], d[gosier::ANNEAUX]; env->GetFloatArrayRegion(r, 0, gosier::REPERES, a); gosier::former(a, d); env->SetFloatArrayRegion(t, 0, gosier::ANNEAUX, d); }
JNG(void, voyelle)(JNIEnv* env, jobject, jint v, jfloatArray t) { float d[gosier::ANNEAUX]; gosier::voyelle(v, d); env->SetFloatArrayRegion(t, 0, gosier::ANNEAUX, d); }
JNG(void, vue)(JNIEnv* env, jobject, jfloatArray t) { float b[gosier::VUE]; gGosier.vue(b); env->SetFloatArrayRegion(t, 0, gosier::VUE, b); }
JNG(jfloatArray, reprendre)(JNIEnv* env, jobject) { return reprise(env, gGosier.memoire); }
JNG(void, enregistrer)(JNIEnv*, jobject, jboolean oui) { gGosier.bande.enregistrer(oui); }
JNG(jboolean, aDeborde)(JNIEnv*, jobject) { return gGosier.bande.aDeborde(); }
JNG(jint, lireEnregistrement)(JNIEnv* env, jobject, jfloatArray t) { float b[4096]; const int n = gGosier.bande.lire(b, std::min<int>(4096, env->GetArrayLength(t))); env->SetFloatArrayRegion(t, 0, n, b); return n; }
}

#define JNL(type, nom) JNIEXPORT type JNICALL Java_com_ankool29_osccolony_lieu_MoteurLieu_##nom
extern "C" {
JNL(jboolean, demarrer)(JNIEnv*, jobject) { gLieu.habiter = habiterLieu; return gSortieLieu.ouvrir(); }
JNL(void, arreter)(JNIEnv*, jobject) { gSortieLieu.fermer(); }
JNL(jint, frequence)(JNIEnv*, jobject) { return gSortieLieu.frequence(); }
JNL(void, param)(JNIEnv*, jobject, jint i, jfloat x) { gLieu.param(i, x); }
JNL(void, piece)(JNIEnv* env, jobject, jfloatArray xy, jintArray m) {
    const int n = std::min<int>(lieu::MURS, std::min<int>(env->GetArrayLength(xy) / 2, env->GetArrayLength(m)));
    if (n < 3) return;
    float a[2 * lieu::MURS]; jint b[lieu::MURS]; int c[lieu::MURS];
    env->GetFloatArrayRegion(xy, 0, 2 * n, a); env->GetIntArrayRegion(m, 0, n, b);
    std::copy(b, b + n, c);
    gLieu.piece(n, a, c);
}
JNL(void, oreille)(JNIEnv*, jobject, jfloat x, jfloat y) { gLieu.oreille(x, y); }
JNL(void, placer)(JNIEnv*, jobject, jfloat x, jfloat y) { gLieu.placer(x, y); }
JNL(void, habitant)(JNIEnv*, jobject, jint h) { gHabitant.store(h); }
JNL(void, frapper)(JNIEnv*, jobject, jint sorte, jfloat x, jfloat y) { gLieu.frapper(sorte, x, y); }
JNL(void, figer)(JNIEnv*, jobject, jboolean oui) { gLieu.figer(oui); }
JNL(void, taire)(JNIEnv*, jobject) { gLieu.taire(); }
JNL(void, charger)(JNIEnv* env, jobject, jfloatArray t, jint fs) {
    auto s = std::make_unique<std::vector<float>>(env->GetArrayLength(t));
    env->GetFloatArrayRegion(t, 0, (jsize)s->size(), s->data());
    std::lock_guard<std::mutex> l(gChargement);
    gLieu.charger(std::move(s), (float)fs);
}
JNL(void, vue)(JNIEnv* env, jobject, jfloatArray t) { float b[lieu::VUE]; gLieu.vue(b); env->SetFloatArrayRegion(t, 0, lieu::VUE, b); }
JNL(jfloatArray, reprendre)(JNIEnv* env, jobject) { return reprise(env, gLieu.memoire); }
JNL(void, enregistrer)(JNIEnv*, jobject, jboolean oui) { gLieu.bande.enregistrer(oui); }
JNL(jboolean, aDeborde)(JNIEnv*, jobject) { return gLieu.bande.aDeborde(); }
JNL(jint, lireEnregistrement)(JNIEnv* env, jobject, jfloatArray t) { float b[4096]; const int n = gLieu.bande.lire(b, std::min<int>(4096, env->GetArrayLength(t))); env->SetFloatArrayRegion(t, 0, n, b); return n; }
}

#define JNJ(type, nom) JNIEXPORT type JNICALL Java_com_ankool29_osccolony_jardin_MoteurJardin_##nom
extern "C" {
JNJ(jboolean, demarrer)(JNIEnv*, jobject) { return gSortieJardin.ouvrir(); }
JNJ(void, arreter)(JNIEnv*, jobject) { gSortieJardin.fermer(); }
JNJ(jint, frequence)(JNIEnv*, jobject) { return gSortieJardin.frequence(); }
JNJ(void, param)(JNIEnv*, jobject, jint i, jfloat x) { gJardin.param(i, x); }
JNJ(void, jouer)(JNIEnv*, jobject, jboolean oui) { gJardin.jouer(oui); }
JNJ(void, geler)(JNIEnv*, jobject, jboolean oui) { gJardin.geler(oui); }
JNJ(void, planter)(JNIEnv*, jobject, jint e, jfloat x) { gJardin.planter(e, x); }
JNJ(void, tailler)(JNIEnv*, jobject, jfloat x, jfloat y) { gJardin.tailler(x, y); }
JNJ(void, pluie)(JNIEnv*, jobject) { gJardin.pluie(); }
JNJ(void, renouveler)(JNIEnv*, jobject) { gJardin.renouveler(); }
JNJ(void, arroser)(JNIEnv*, jobject, jboolean oui, jfloat x) { gJardin.arroser(oui, x); }
JNJ(void, soleil)(JNIEnv*, jobject, jfloat x, jfloat h) { gJardin.soleil(x, h); }
JNJ(void, boite)(JNIEnv*, jobject, jfloat h) { gJardin.boite(h); }
JNJ(jint, tailleVue)(JNIEnv*, jobject) { return jardin::VUE; }
JNJ(void, vue)(JNIEnv* env, jobject, jfloatArray t) { if (env->GetArrayLength(t) < jardin::VUE) return; static thread_local float b[jardin::VUE]; gJardin.vue(b); env->SetFloatArrayRegion(t, 0, jardin::VUE, b); }
JNJ(void, restaurer)(JNIEnv* env, jobject, jfloatArray t) { if (env->GetArrayLength(t) != jardin::VUE) return; std::vector<float> b(jardin::VUE); env->GetFloatArrayRegion(t, 0, jardin::VUE, b.data()); gJardin.restaurer(b.data()); }
JNJ(jfloatArray, reprendre)(JNIEnv* env, jobject) { return reprise(env, gJardin.memoire); }
JNJ(void, enregistrer)(JNIEnv*, jobject, jboolean oui) { gJardin.bande.enregistrer(oui); }
JNJ(jboolean, aDeborde)(JNIEnv*, jobject) { return gJardin.bande.aDeborde(); }
JNJ(jint, lireEnregistrement)(JNIEnv* env, jobject, jfloatArray t) { float b[4096]; const int n = gJardin.bande.lire(b, std::min<int>(4096, env->GetArrayLength(t))); env->SetFloatArrayRegion(t, 0, n, b); return n; }
}
