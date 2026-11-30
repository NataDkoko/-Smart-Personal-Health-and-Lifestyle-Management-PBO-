package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.activity.Activity;
import com.kelompok.healthapp.repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ActivityService {

    private final List<Activity> activities;
    private final Repository<Activity> repo; // boleh null (hanya di memori)

    public ActivityService() {
        this(null);
    }

    public ActivityService(Repository<Activity> repo) {
        this.repo = repo;
        this.activities = (repo == null) ? new ArrayList<>() : new ArrayList<>(repo.findAll());
    }

    public void addActivity(Activity activity) {
        activities.add(activity);
        if (repo != null) {
            repo.save(activity);
        }
    }

    public List<Activity> getByDate(LocalDate date) {
        return activities.stream()
                .filter(a -> a.getDate().equals(date))
                .toList();
    }

    public List<Activity> getByDate(String userId, LocalDate date) {
        return activities.stream()
                .filter(a -> Objects.equals(a.getUserId(), userId))
                .filter(a -> a.getDate().equals(date))
                .toList();
    }

    public double getTotalCaloriesBurned(LocalDate date, double weightKg) {
        return getByDate(date).stream()
                .mapToDouble(a -> a.calculateCaloriesBurned(weightKg))
                .sum();
    }

    public double getTotalCaloriesBurned(String userId, LocalDate date, double weightKg) {
        return getByDate(userId, date).stream()
                .mapToDouble(a -> a.calculateCaloriesBurned(weightKg))
                .sum();
    }
}