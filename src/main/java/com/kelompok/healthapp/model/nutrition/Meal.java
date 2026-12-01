package com.kelompok.healthapp.model.nutrition;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class Meal {

    private String id;
    private MealType type;
    private String userId;
    private LocalDate date;
    private List<FoodItem> foods = new ArrayList<>(); // composition

    public Meal(MealType type) {
        this(type, LocalDate.now());
    }

    public Meal(MealType type, LocalDate date) {
        this.id = UUID.randomUUID().toString();
        this.type = type;
        this.date = date;
    }

    // FoodItem dibuat DI DALAM Meal, itulah composition
    public void addFood(String name, double caloriesPerPortion, double portions) {
        foods.add(new FoodItem(name, caloriesPerPortion, portions));
    }

    public double getTotalCalories() {
        return foods.stream().mapToDouble(FoodItem::getTotalCalories).sum();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public MealType getType() { return type; }
    public LocalDate getDate() { return date; }
    public List<FoodItem> getFoods() { return new ArrayList<>(foods); }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}