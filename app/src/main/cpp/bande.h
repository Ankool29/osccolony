#pragma once
// Enregistrement de la sortie : le fil audio copie dans un anneau, un autre fil le vide.
#include <algorithm>
#include <atomic>
#include <cstdint>

class Bande {
public:
    void enregistrer(bool oui) {
        if (oui) { lu.store(ecrit.load()); perdu.store(false); }
        actif.store(oui);
    }
    bool aDeborde() const { return perdu.load(); }
    int lire(float* t, int max) {
        const uint32_t l = lu.load(std::memory_order_relaxed);
        const int n = std::min<int>(max, ecrit.load(std::memory_order_acquire) - l);
        for (int i = 0; i < n; ++i) t[i] = b[(l + i) % TAILLE];
        lu.store(l + n, std::memory_order_release);
        return n;
    }
    void copier(const float* s, int n) {  // fil audio
        if (!actif.load(std::memory_order_relaxed)) return;
        const uint32_t e = ecrit.load(std::memory_order_relaxed);
        if (e - lu.load(std::memory_order_acquire) + n > TAILLE) { perdu.store(true); return; }
        for (int i = 0; i < n; ++i) b[(e + i) % TAILLE] = s[i];
        ecrit.store(e + n, std::memory_order_release);
    }

private:
    static constexpr uint32_t TAILLE = 1u << 19;  // plus de cinq secondes
    float b[TAILLE] = {};
    std::atomic<uint32_t> ecrit{0}, lu{0};
    std::atomic<bool> actif{false}, perdu{false};
};

/** Les dix dernières secondes jouées, toujours prêtes : on peut reprendre un son après coup. */
class Memoire {
public:
    void copier(const float* s, int n) {  // fil audio
        const uint64_t e = ecrit.load(std::memory_order_relaxed);
        for (int i = 0; i < n; ++i) b[(e + i) % TAILLE].store(s[i], std::memory_order_relaxed);
        ecrit.store(e + n, std::memory_order_release);
    }
    /** Copie au plus max valeurs, les plus récentes. Un peu de marge évite la zone que le fil audio réécrit. */
    int reprendre(float* t, int max) const {
        const uint64_t e = ecrit.load(std::memory_order_acquire);
        const int n = (int)std::min<uint64_t>(std::min<uint64_t>(e, TAILLE - 40000), max) / 2 * 2;
        for (int i = 0; i < n; ++i) t[i] = b[(e - n + i) % TAILLE].load(std::memory_order_relaxed);
        return n;
    }

private:
    static constexpr uint32_t TAILLE = 1u << 20;  // 10,9 s stéréo à 48 kHz
    std::atomic<float> b[TAILLE] = {};
    std::atomic<uint64_t> ecrit{0};
};
