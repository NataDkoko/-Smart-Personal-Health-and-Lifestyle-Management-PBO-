package com.kelompok.healthapp.model.log;

import com.kelompok.healthapp.exception.InvalidInputException;
import java.time.LocalDate;
import java.util.UUID;

public class WaterLog {

    private String id;
    private int volumeMl;
    private String userId;
    private LocalDate date;

    public WaterLog(int volumeMl) {
        this(volumeMl, LocalDate.now());
    }

    public WaterLog(int volumeMl, LocalDate date) {
        this.id = UUID.randomUUID().toString();
        setVolumeMl(volumeMl);
        this.date = date;
    }

    public void setVolumeMl(int volumeMl) {
        if (volumeMl <= 0) {
            throw new InvalidInputException("Volume air harus lebih dari 0");
        }
        this.volumeMl = volumeMl;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getVolumeMl() { return volumeMl; }
    public LocalDate getDate() { return date; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}