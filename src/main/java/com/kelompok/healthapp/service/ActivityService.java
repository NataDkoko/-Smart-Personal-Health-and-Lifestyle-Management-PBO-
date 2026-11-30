package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.activity.Activity;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ActivityService {

    private final List<Activity> activities = new ArrayList<>();

    public void addActivity(Activity activity) {
        activities.add(activity);
    }

    public List<Activity> getByDate(LocalDate date) {
        return activities.stream()
                .filter(a -> a.getDate().equals(date))
                .toList();
    }

    public double getTotalCaloriesBurned(LocalDate date, double weightKg) {
        return getByDate(date).stream()
                .mapToDouble(a -> a.calculateCaloriesBurned(weightKg))
                .sum();
    }
}