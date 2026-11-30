package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.nutrition.Meal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NutritionService {

    private final List<Meal> meals = new ArrayList<>();

    public void addMeal(Meal meal) {
        meals.add(meal);
    }

    public List<Meal> getByDate(LocalDate date) {
        return meals.stream()
                .filter(m -> m.getDate().equals(date))
                .toList();
    }

    public double getTotalCaloriesIn(LocalDate date) {
        return getByDate(date).stream()
                .mapToDouble(Meal::getTotalCalories)
                .sum();
    }
}