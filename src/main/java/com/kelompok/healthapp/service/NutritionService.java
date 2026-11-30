package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.nutrition.Meal;
import com.kelompok.healthapp.repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class NutritionService {

    private final List<Meal> meals;
    private final Repository<Meal> repo;

    public NutritionService() {
        this(null);
    }

    public NutritionService(Repository<Meal> repo) {
        this.repo = repo;
        this.meals = (repo == null) ? new ArrayList<>() : new ArrayList<>(repo.findAll());
    }

    public void addMeal(Meal meal) {
        meals.add(meal);
        if (repo != null) {
            repo.save(meal);
        }
    }

    public List<Meal> getByDate(LocalDate date) {
        return meals.stream()
                .filter(m -> m.getDate().equals(date))
                .toList();
    }

    public double getTotalCaloriesIn(LocalDate date) {
        return getByDate(date).stream().mapToDouble(Meal::getTotalCalories).sum();
    }

    public double getTotalCaloriesIn(String userId, LocalDate date) {
        return meals.stream()
                .filter(m -> Objects.equals(m.getUserId(), userId))
                .filter(m -> m.getDate().equals(date))
                .mapToDouble(Meal::getTotalCalories)
                .sum();
    }
}