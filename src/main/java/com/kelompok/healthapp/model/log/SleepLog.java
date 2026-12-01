package com.kelompok.healthapp.model.log;

import com.kelompok.healthapp.exception.InvalidInputException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public class SleepLog {

    private String id;
    private LocalDateTime sleepTime;
    private String userId;
    private LocalDateTime wakeTime;

    public SleepLog(LocalDateTime sleepTime, LocalDateTime wakeTime) {
        if (sleepTime == null || wakeTime == null) {
            throw new InvalidInputException("Waktu tidur dan bangun wajib diisi");
        }
        if (!wakeTime.isAfter(sleepTime)) {
            throw new InvalidInputException("Waktu bangun harus setelah waktu tidur");
        }
        this.id = UUID.randomUUID().toString();
        this.sleepTime = sleepTime;
        this.wakeTime = wakeTime;
    }

    public double getDurationHours() {
        return Duration.between(sleepTime, wakeTime).toMinutes() / 60.0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public LocalDateTime getSleepTime() { return sleepTime; }
    public LocalDateTime getWakeTime() { return wakeTime; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}