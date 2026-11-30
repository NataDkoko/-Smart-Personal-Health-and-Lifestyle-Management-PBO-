package com.kelompok.healthapp.model;

import com.kelompok.healthapp.util.ValidationUtil;

public class HealthProfile {
    private int age;
    private Gender gender;
    private double heightCm;
    private double weightKg;
    private ActivityLevel activityLevel;

    public HealthProfile(int age, Gender gender, double heightCm,
                         double weightKg, ActivityLevel activityLevel) {
        setAge(age);
        setGender(gender);
        setHeightCm(heightCm);
        setWeightKg(weightKg);
        setActivityLevel(activityLevel);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = ValidationUtil.requirePositive(age, "Umur");
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = ValidationUtil.requireNotNull(gender, "Jenis kelamin");
    }

    public double getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(double heightCm) {
        this.heightCm = ValidationUtil.requirePositive(heightCm, "Tinggi badan");
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = ValidationUtil.requirePositive(weightKg, "Berat badan");
    }

    public ActivityLevel getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(ActivityLevel activityLevel) {
        this.activityLevel = ValidationUtil.requireNotNull(activityLevel, "Level aktivitas");
    }
}