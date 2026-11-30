package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.log.WaterLog;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HydrationService {

    private static final double ML_PER_KG = 33;

    private final List<WaterLog> logs = new ArrayList<>();

    public void addWater(WaterLog log) {
        logs.add(log);
    }

    public int getTotalMl(LocalDate date) {
        return logs.stream()
                .filter(l -> l.getDate().equals(date))
                .mapToInt(WaterLog::getVolumeMl)
                .sum();
    }

    public double getTarget(double weightKg) {
        return weightKg * ML_PER_KG;
    }

    public double getProgressPercent(LocalDate date, double weightKg) {
        return getTotalMl(date) / getTarget(weightKg) * 100;
    }
}