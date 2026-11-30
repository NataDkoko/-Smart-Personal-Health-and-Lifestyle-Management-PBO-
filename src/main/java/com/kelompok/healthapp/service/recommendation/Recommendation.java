package com.kelompok.healthapp.service.recommendation;

import com.kelompok.healthapp.service.DailySummary;

import java.util.Optional;

public interface Recommendation {

    int getPriority();

    // kosong kalau tidak ada saran untuk aspek ini
    Optional<String> generate(DailySummary summary);
}