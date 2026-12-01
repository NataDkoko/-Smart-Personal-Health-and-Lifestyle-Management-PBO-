package com.kelompok.healthapp.model.activity;

import com.kelompok.healthapp.exception.InvalidInputException;
import java.time.LocalDate;
import java.util.UUID;

public abstract class Activity {

    private String id;
    private String name;
    private String userId;
    private int durationMinutes;
    private LocalDate date;

    // Constructor 1: tanggal otomatis hari ini
    public Activity(String name, int durationMinutes) {
        this(name, durationMinutes, LocalDate.now());
    }

    // Constructor 2 (overloading): tanggal ditentukan sendiri
    public Activity(String name, int durationMinutes, LocalDate date) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        setDurationMinutes(durationMinutes); // lewat setter agar divalidasi
        this.date = date;
    }

    // Method abstract: WAJIB diisi oleh setiap subclass (polymorphism)
    public abstract double calculateCaloriesBurned(double weightKg);

    // Pembantu untuk subclass
    protected double hitungKalori(double met, double weightKg) {
        if (weightKg <= 0) {
            throw new InvalidInputException("Berat badan harus lebih dari 0");
        }
        double hours = durationMinutes / 60.0;
        return met * weightKg * hours;
    }

    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0) {
            throw new InvalidInputException("Durasi aktivitas harus lebih dari 0");
        }
        this.durationMinutes = durationMinutes;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public int getDurationMinutes() { return durationMinutes; }
    public LocalDate getDate() { return date; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}