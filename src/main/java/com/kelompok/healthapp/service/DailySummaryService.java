package com.kelompok.healthapp.service;

import com.kelompok.healthapp.exception.GoalNotSetException;
import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.model.goal.Goal;

import java.time.LocalDate;

public class DailySummaryService {

    private final GoalService goalService;
    private final ActivityService activityService;
    private final NutritionService nutritionService;
    private final HydrationService hydrationService;
    private final SleepService sleepService;

    public DailySummaryService(GoalService goalService,
                               ActivityService activityService,
                               NutritionService nutritionService,
                               HydrationService hydrationService,
                               SleepService sleepService) {
        this.goalService = goalService;
        this.activityService = activityService;
        this.nutritionService = nutritionService;
        this.hydrationService = hydrationService;
        this.sleepService = sleepService;
    }

    public DailySummary summarize(User user, LocalDate date) {
        String uid = user.getId();
        double weight = user.getProfile().getWeightKg();

        Goal goal = null;
        double calorieTarget;
        try {
            goal = goalService.getGoal(user);
            calorieTarget = goalService.getDailyCalorieTarget(user);
        } catch (GoalNotSetException e) {
            calorieTarget = goalService.getTdee(user); // tanpa target: pakai TDEE
        }

        return new DailySummary(
                date,
                nutritionService.getTotalCaloriesIn(uid, date),
                activityService.getTotalCaloriesBurned(uid, date, weight),
                calorieTarget,
                hydrationService.getTotalMl(uid, date),
                hydrationService.getTarget(weight),
                hydrationService.getProgressPercent(uid, date, weight),
                sleepService.getTotalHours(uid, date),
                goal);
    }
}