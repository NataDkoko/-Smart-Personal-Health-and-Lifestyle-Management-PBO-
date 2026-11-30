package com.kelompok.healthapp.model.nutrition;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NutritionTest {

    @Test // T08
    void totalKaloriMealAdalahPenjumlahanSemuaFoodItem() {
        Meal meal = new Meal(MealType.LUNCH);
        meal.addFood("Nasi", 200, 1.5);   // 300
        meal.addFood("Ayam", 250, 1);     // 250
        assertEquals(550.0, meal.getTotalCalories(), 0.01);
    }
}