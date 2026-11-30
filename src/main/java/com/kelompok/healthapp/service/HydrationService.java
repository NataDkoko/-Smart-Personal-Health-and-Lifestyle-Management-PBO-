package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.log.WaterLog;
import com.kelompok.healthapp.repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class HydrationService {

    private static final double ML_PER_KG = 33;

    private final List<WaterLog> logs;
    private final Repository<WaterLog> repo;

    public HydrationService() {
        this(null);
    }

    public HydrationService(Repository<WaterLog> repo) {
        this.repo = repo;
        this.logs = (repo == null) ? new ArrayList<>() : new ArrayList<>(repo.findAll());
    }

    public void addWater(WaterLog log) {
        logs.add(log);
        if (repo != null) {
            repo.save(log);
        }
    }

    public int getTotalMl(LocalDate date) {
        return logs.stream()
                .filter(l -> l.getDate().equals(date))
                .mapToInt(WaterLog::getVolumeMl)
                .sum();
    }

    public int getTotalMl(String userId, LocalDate date) {
        return logs.stream()
                .filter(l -> Objects.equals(l.getUserId(), userId))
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

    public double getProgressPercent(String userId, LocalDate date, double weightKg) {
        return getTotalMl(userId, date) / getTarget(weightKg) * 100;
    }
        public void deleteByUser(String userId) {
        List<WaterLog> mine = logs.stream()
                .filter(l -> Objects.equals(l.getUserId(), userId))
                .toList();
        for (WaterLog l : mine) {
            if (repo != null) {
                repo.delete(l.getId());
            }
        }
        logs.removeAll(mine);
    }
}