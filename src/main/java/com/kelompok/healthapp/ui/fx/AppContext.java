package com.kelompok.healthapp.ui.fx;

import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.model.activity.Activity;
import com.kelompok.healthapp.model.log.SleepLog;
import com.kelompok.healthapp.model.log.WaterLog;
import com.kelompok.healthapp.model.nutrition.Meal;
import com.kelompok.healthapp.repository.JdbcActivityRepository;
import com.kelompok.healthapp.repository.JdbcMealRepository;
import com.kelompok.healthapp.repository.JdbcSleepLogRepository;
import com.kelompok.healthapp.repository.JdbcUserRepository;
import com.kelompok.healthapp.repository.JdbcWaterLogRepository;
import com.kelompok.healthapp.repository.Repository;
import com.kelompok.healthapp.service.ActivityService;
import com.kelompok.healthapp.service.CalorieCalculator;
import com.kelompok.healthapp.service.DailySummaryService;
import com.kelompok.healthapp.service.GoalService;
import com.kelompok.healthapp.service.HydrationService;
import com.kelompok.healthapp.service.MifflinStJeorCalculator;
import com.kelompok.healthapp.service.NutritionService;
import com.kelompok.healthapp.service.SleepService;
import com.kelompok.healthapp.service.recommendation.RecommendationEngine;

public class AppContext {

    // ---------- penyimpanan (MySQL) ----------
    private final Repository<User> userRepo = new JdbcUserRepository();
    private final Repository<Activity> activityRepo = new JdbcActivityRepository();
    private final Repository<Meal> mealRepo = new JdbcMealRepository();
    private final Repository<WaterLog> waterRepo = new JdbcWaterLogRepository();
    private final Repository<SleepLog> sleepRepo = new JdbcSleepLogRepository();

    // ---------- service ----------
    private final CalorieCalculator calculator = new MifflinStJeorCalculator();
    private final GoalService goalService = new GoalService(userRepo, calculator);
    private final ActivityService activityService = new ActivityService(activityRepo);
    private final NutritionService nutritionService = new NutritionService(mealRepo);
    private final HydrationService hydrationService = new HydrationService(waterRepo);
    private final SleepService sleepService = new SleepService(sleepRepo);
    private final DailySummaryService summaryService = new DailySummaryService(
            goalService, activityService, nutritionService, hydrationService, sleepService);
    private final RecommendationEngine recommendationEngine =
            new RecommendationEngine(goalService, summaryService);

    private User currentUser;

    public Repository<User> getUserRepo() { return userRepo; }
    public Repository<Activity> getActivityRepo() { return activityRepo; }
    public Repository<Meal> getMealRepo() { return mealRepo; }
    public Repository<WaterLog> getWaterRepo() { return waterRepo; }
    public Repository<SleepLog> getSleepRepo() { return sleepRepo; }
    public CalorieCalculator getCalculator() { return calculator; }
    public GoalService getGoalService() { return goalService; }
    public ActivityService getActivityService() { return activityService; }
    public NutritionService getNutritionService() { return nutritionService; }
    public HydrationService getHydrationService() { return hydrationService; }
    public SleepService getSleepService() { return sleepService; }
    public RecommendationEngine getRecommendationEngine() { return recommendationEngine; }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User currentUser) { this.currentUser = currentUser; }
}
