package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.log.SleepLog;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SleepService {

    private final List<SleepLog> logs = new ArrayList<>();

    public void addSleep(SleepLog log) {
        logs.add(log);
    }

    // Tidur dihitung pada tanggal bangun
    public double getTotalHours(LocalDate date) {
        return logs.stream()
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