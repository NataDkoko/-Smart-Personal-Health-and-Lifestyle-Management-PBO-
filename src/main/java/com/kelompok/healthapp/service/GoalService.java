package com.kelompok.healthapp.service;

import com.kelompok.healthapp.exception.GoalNotSetException;
import com.kelompok.healthapp.model.HealthProfile;
import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.model.goal.Goal;
import com.kelompok.healthapp.repository.Repository;

public class GoalService {

    private final Repository<User> userRepo;
    private final CalorieCalculator calculator;

    public GoalService(Repository<User> userRepo, CalorieCalculator calculator) {
        this.userRepo = userRepo;
        this.calculator = calculator;
    }

    // Simpan target ke user, lalu simpan user ke JSON
    public void setGoal(User user, Goal goal) {
        user.setGoal(goal);
        userRepo.save(user);
    }

    // Kalau belum ada target, lempar GoalNotSetException (T12)
    public Goal getGoal(User user) {
        if (!user.hasGoal()) {
            throw new GoalNotSetException("Target belum ditetapkan. Pilih menu target dulu.");
        }
        return user.getGoal();
    }

    public double getTdee(User user) {
        HealthProfile p = user.getProfile();
        double bmr = calculator.calculateBmr(
                p.getWeightKg(), p.getHeightCm(), p.getAge(), p.getGender());
        return calculator.calculateTdee(bmr, p.getActivityLevel());
    }

    // Polymorphism: hasilnya beda tergantung jenis Goal
    public double getDailyCalorieTarget(User user) {
        return getGoal(user).getTargetCalories(getTdee(user));
    }

    // Positif = masih harus turun, negatif = masih harus naik
    public double getWeightDifference(User user) {
        return user.getProfile().getWeightKg() - getGoal(user).getTargetWeightKg();
    }
}