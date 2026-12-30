// Sortie audio Oboe (faible latence) et pont JNI vers com.ankool29.osccolony.Moteur
#include <jni.h>
#include <oboe/Oboe.h>

#include <memory>
#include <mutex>
#include <vector>

#include "moteur.h"

namespace {
col::Moteur gMoteur;

class Sortie : public oboe::AudioStreamDataCallback, public oboe::AudioStreamErrorCallback {
public:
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

    oboe::DataCallbackResult onAudioReady(oboe::AudioStream* s, void* d, int32_t n) override {
        auto* sortie = static_cast<float*>(d);
        const float fs = (float)s->getSampleRate();
        gMoteur.rendre(sortie, n, fs);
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

    std::mutex verrou;
    bool voulu = false;
    std::shared_ptr<oboe::AudioStream> flux;
    std::unique_ptr<oboe::LatencyTuner> reglage;
};

Sortie gSortie;
}  // namespace

#define JNI(type, nom) JNIEXPORT type JNICALL Java_com_ankool29_osccolony_Moteur_##nom
extern "C" {
JNI(jboolean, demarrer)(JNIEnv*, jobject) { return gSortie.ouvrir(); }
JNI(void, arreter)(JNIEnv*, jobject) { gSortie.fermer(); }
JNI(jint, frequence)(JNIEnv*, jobject) { return gSortie.frequence(); }
JNI(void, param)(JNIEnv*, jobject, jint i, jfloat x) { gMoteur.param(i, x); }
JNI(jboolean, note)(JNIEnv*, jobject, jint n, jboolean on, jfloat force) { return gMoteur.note(n, on, force); }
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
