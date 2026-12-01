package com.kelompok.healthapp.ui.fx;

import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.model.activity.Activity;
import com.kelompok.healthapp.model.log.SleepLog;
import com.kelompok.healthapp.model.log.WaterLog;
import com.kelompok.healthapp.model.nutrition.Meal;
import com.kelompok.healthapp.repository.JsonRepository;
import com.kelompok.healthapp.repository.Repository;
import com.kelompok.healthapp.service.ActivityService;
import com.kelompok.healthapp.service.CalorieCalculator;
import com.kelompok.healthapp.service.GoalService;
import com.kelompok.healthapp.service.HydrationService;
import com.kelompok.healthapp.service.MifflinStJeorCalculator;
import com.kelompok.healthapp.service.NutritionService;
import com.kelompok.healthapp.service.SleepService;

public class AppContext {

    private final Repository<User> userRepo =
            new JsonRepository<>("data/users.json", User.class, User::getId);
    private final CalorieCalculator calculator = new MifflinStJeorCalculator();
    private final GoalService goalService = new GoalService(userRepo, calculator);

    private final ActivityService activityService = new ActivityService(
            new JsonRepository<>("data/activities.json", Activity.class, Activity::getId));
    private final NutritionService nutritionService = new NutritionService(
            new JsonRepository<>("data/meals.json", Meal.class, Meal::getId));
    private final HydrationService hydrationService = new HydrationService(
            new JsonRepository<>("data/water_logs.json", WaterLog.class, WaterLog::getId));
    private final SleepService sleepService = new SleepService(
            new JsonRepository<>("data/sleep_logs.json", SleepLog.class, SleepLog::getId));

    private User currentUser;

    public Repository<User> getUserRepo() { return userRepo; }
    public CalorieCalculator getCalculator() { return calculator; }
    public GoalService getGoalService() { return goalService; }
    public ActivityService getActivityService() { return activityService; }
    public NutritionService getNutritionService() { return nutritionService; }
    public HydrationService getHydrationService() { return hydrationService; }
    public SleepService getSleepService() { return sleepService; }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User currentUser) { this.currentUser = currentUser; }
}