package com.kelompok.healthapp.service;

import com.kelompok.healthapp.service.recommendation.RecommendationEngine;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecommendationTest {

    // goalService dan summaryService tidak dipakai oleh generate(DailySummary)
    private final RecommendationEngine engine = new RecommendationEngine(null, null);

    private DailySummary summary(double in, double burned, int water, double sleep) {
        double target = 2310;
        return new DailySummary(LocalDate.now(), in, burned, 2000,
                water, target, water / target * 100, sleep, null);
    }

    @Test
    void T10_tidur5Jam_adaSaranTidur() {
        List<String> tips = engine.generate(summary(2000, 300, 2310, 5));
        assertTrue(tips.stream().anyMatch(t -> t.contains("Kurang")));
    }

    @Test
    void semuaTargetTercapai_tidakAdaSaran() {
        List<String> tips = engine.generate(summary(2000, 300, 2400, 8));
        assertTrue(tips.isEmpty());
    }

    @Test
    void airKurang_adaSaranAir() {
        List<String> tips = engine.generate(summary(2000, 300, 500, 8));
        assertTrue(tips.stream().anyMatch(t -> t.contains("Air")));
    }

    @Test
    void saranDiurutkanSesuaiPrioritas() {
        // kalori belum dicatat (prioritas 1) harus muncul sebelum saran tidur (prioritas 3)
        List<String> tips = engine.generate(summary(0, 300, 2310, 5));
        assertTrue(tips.get(0).contains("makanan"));
    }
}