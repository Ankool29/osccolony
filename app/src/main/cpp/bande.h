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
