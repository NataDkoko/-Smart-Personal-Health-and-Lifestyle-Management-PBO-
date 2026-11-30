package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.log.SleepLog;
import com.kelompok.healthapp.repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SleepService {

    private final List<SleepLog> logs;
    private final Repository<SleepLog> repo;

    public SleepService() {
        this(null);
    }

    public SleepService(Repository<SleepLog> repo) {
        this.repo = repo;
        this.logs = (repo == null) ? new ArrayList<>() : new ArrayList<>(repo.findAll());
    }

    public void addSleep(SleepLog log) {
        logs.add(log);
        if (repo != null) {
            repo.save(log);
        }
    }

    // Tidur dihitung pada tanggal bangun
    public double getTotalHours(LocalDate date) {
        return logs.stream()
                .filter(l -> l.getWakeTime().toLocalDate().equals(date))
                .mapToDouble(SleepLog::getDurationHours)
                .sum();
    }

    public double getTotalHours(String userId, LocalDate date) {
        return logs.stream()
                .filter(l -> Objects.equals(l.getUserId(), userId))
                .filter(l -> l.getWakeTime().toLocalDate().equals(date))
                .mapToDouble(SleepLog::getDurationHours)
                .sum();
    }

    public String assess(double hours) {
        if (hours < 7) return "Kurang";
        if (hours <= 9) return "Cukup";
        return "Berlebih";
    }
}