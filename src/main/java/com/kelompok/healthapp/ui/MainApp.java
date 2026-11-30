package com.kelompok.healthapp.ui;

import com.kelompok.healthapp.exception.DataNotFoundException;
import com.kelompok.healthapp.exception.GoalNotSetException;
import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.exception.StorageException;
import com.kelompok.healthapp.model.ActivityLevel;
import com.kelompok.healthapp.model.BmiCategory;
import com.kelompok.healthapp.model.Gender;
import com.kelompok.healthapp.model.HealthProfile;
import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.model.activity.Activity;
import com.kelompok.healthapp.model.activity.CardioActivity;
import com.kelompok.healthapp.model.activity.FlexibilityActivity;
import com.kelompok.healthapp.model.activity.StrengthActivity;
import com.kelompok.healthapp.model.goal.GainWeightGoal;
import com.kelompok.healthapp.model.goal.Goal;
import com.kelompok.healthapp.model.goal.LoseWeightGoal;
import com.kelompok.healthapp.model.goal.MaintainWeightGoal;
import com.kelompok.healthapp.model.log.SleepLog;
import com.kelompok.healthapp.model.log.WaterLog;
import com.kelompok.healthapp.model.nutrition.Meal;
import com.kelompok.healthapp.model.nutrition.MealType;
import com.kelompok.healthapp.repository.JsonRepository;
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
import com.kelompok.healthapp.util.ValidationUtil;

import java.util.function.Function;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class MainApp {

    private final Scanner scanner = new Scanner(System.in);

    // ---------- penyimpanan & service ----------
    private final Repository<User> userRepo =
            new JsonRepository<>("data/users.json", User.class, User::getId);
    private final CalorieCalculator calculator = new MifflinStJeorCalculator();
    private final GoalService goalService = new GoalService(userRepo, calculator);

    private final Repository<Activity> activityRepo =
            new JsonRepository<>("data/activities.json", Activity.class, Activity::getId);
    private final Repository<Meal> mealRepo =
            new JsonRepository<>("data/meals.json", Meal.class, Meal::getId);
    private final Repository<WaterLog> waterRepo =
            new JsonRepository<>("data/water_logs.json", WaterLog.class, WaterLog::getId);
    private final Repository<SleepLog> sleepRepo =
            new JsonRepository<>("data/sleep_logs.json", SleepLog.class, SleepLog::getId);

    private final ActivityService activityService = new ActivityService(activityRepo);
    private final NutritionService nutritionService = new NutritionService(mealRepo);
    private final HydrationService hydrationService = new HydrationService(waterRepo);
    private final SleepService sleepService = new SleepService(sleepRepo);
    private final DailySummaryService summaryService = new DailySummaryService(
            goalService, activityService, nutritionService, hydrationService, sleepService);
    private final RecommendationEngine recommendationEngine =
            new RecommendationEngine(goalService, summaryService);
    private final DashboardMenu dashboard =
            new DashboardMenu(summaryService, recommendationEngine);

    private User currentUser; // user yang sedang dipakai

    public static void main(String[] args) {
        new MainApp().run();
    }

    public void run() {
        System.out.println("=== SMART PERSONAL HEALTH & LIFESTYLE ===");
        boolean running = true;
        while (running) {
            showMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> registerUser();
                    case "2" -> selectUser();
                    case "3" -> showProfile();
                    case "4" -> setGoal();
                    case "5" -> showGoal();
                    case "6" -> updateProfile();
                    case "7" -> deleteUser();
                    case "8" -> addActivity();
                    case "9" -> addMeal();
                    case "10" -> addWater();
                    case "11" -> addSleep();
                    case "12" -> showTodayTracking();
                    case "13" -> { requireUser(); dashboard.showSummary(currentUser); }
                    case "14" -> { requireUser(); dashboard.showRecommendations(currentUser); }
                    case "0" -> running = false;
                    default -> System.out.println("Pilihan tidak valid.");
                }
            } catch (InvalidInputException e) {
                System.out.println("Input salah: " + e.getMessage());
            } catch (DataNotFoundException e) {
                System.out.println("Data tidak ditemukan: " + e.getMessage());
            } catch (StorageException e) {
                System.out.println("Gagal akses penyimpanan: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Terjadi kesalahan: " + e.getMessage());
            }
        }
        System.out.println("Terima kasih, sampai jumpa!");
    }

    private void showMenu() {
        System.out.println();
        System.out.println("User aktif: " + (currentUser == null ? "(belum ada)" : currentUser.getName()));
        System.out.println("1. Daftar user baru");
        System.out.println("2. Pilih user");
        System.out.println("3. Lihat profil & kalori");
        System.out.println("4. Tetapkan target");
        System.out.println("5. Lihat target & kebutuhan kalori");
        System.out.println("6. Ubah profil / berat badan");
        System.out.println("7. Hapus user");
        System.out.println("8. Catat aktivitas fisik");
        System.out.println("9. Catat makanan");
        System.out.println("10. Catat air minum");
        System.out.println("11. Catat tidur");
        System.out.println("12. Ringkasan tracking hari ini");
        System.out.println("13. Ringkasan harian (dashboard)");
        System.out.println("14. Rekomendasi kebiasaan sehat");
        System.out.println("0. Keluar");
        System.out.print("Pilih: ");
    }

    // ==================== USER & PROFIL ====================

    private void registerUser() {
        System.out.print("Nama: ");
        String name = scanner.nextLine();
        int age = readInt("Umur: ");
        Gender gender = readGender();
        double height = readDouble("Tinggi (cm): ");
        double weight = readDouble("Berat (kg): ");
        ActivityLevel level = readActivityLevel();

        HealthProfile profile = new HealthProfile(age, gender, height, weight, level);
        User user = new User(name, profile);
        userRepo.save(user);
        currentUser = user;
        System.out.println("User berhasil didaftarkan dan dipilih: " + user.getName());
    }

    private void selectUser() {
        List<User> users = userRepo.findAll();
        if (users.isEmpty()) {
            System.out.println("Belum ada user. Daftar dulu (menu 1).");
            return;
        }
        for (int i = 0; i < users.size(); i++) {
            System.out.println((i + 1) + ". " + users.get(i).getName());
        }
        int idx = readInt("Pilih nomor user: ");
        if (idx < 1 || idx > users.size()) {
            throw new InvalidInputException("Nomor user tidak ada");
        }
        currentUser = userRepo.getById(users.get(idx - 1).getId());
        System.out.println("User aktif: " + currentUser.getName());
    }

    private void showProfile() {
        requireUser();
        HealthProfile p = currentUser.getProfile();
        double bmi = calculator.calculateBmi(p.getWeightKg(), p.getHeightCm());
        BmiCategory cat = calculator.getBmiCategory(bmi);
        double bmr = calculator.calculateBmr(p.getWeightKg(), p.getHeightCm(), p.getAge(), p.getGender());
        double tdee = calculator.calculateTdee(bmr, p.getActivityLevel());

        System.out.println("--- Profil " + currentUser.getName() + " ---");
        System.out.printf("Umur     : %d tahun%n", p.getAge());
        System.out.println("Gender   : " + p.getGender());
        System.out.printf("Tinggi   : %.1f cm%n", p.getHeightCm());
        System.out.printf("Berat    : %.1f kg%n", p.getWeightKg());
        System.out.printf("BMI      : %.1f (%s)%n", bmi, cat.getLabel());
        System.out.printf("BMR      : %.0f kkal%n", bmr);
        System.out.printf("TDEE     : %.0f kkal/hari%n", tdee);
    }

    private void updateProfile() {
        requireUser();
        HealthProfile p = currentUser.getProfile();
        System.out.println("Kosongkan (Enter) kalau tidak ingin mengubah.");

        System.out.print("Berat baru (kg) [sekarang " + p.getWeightKg() + "]: ");
        String w = scanner.nextLine().trim();
        Double newWeight = w.isEmpty() ? null : parseDouble(w);

        System.out.print("Tinggi baru (cm) [sekarang " + p.getHeightCm() + "]: ");
        String h = scanner.nextLine().trim();
        Double newHeight = h.isEmpty() ? null : parseDouble(h);

        // validasi dulu, baru ubah (supaya tidak setengah berubah)
        if (newWeight != null) {
            ValidationUtil.requirePositive(newWeight, "Berat badan");
        }
        if (newHeight != null) {
            ValidationUtil.requirePositive(newHeight, "Tinggi badan");
        }
        if (newWeight != null) {
            p.setWeightKg(newWeight);
        }
        if (newHeight != null) {
            p.setHeightCm(newHeight);
        }

        userRepo.save(currentUser);
        System.out.println("Profil berhasil diperbarui.");
    }

    private void deleteUser() {
        requireUser();
        System.out.print("Yakin hapus user " + currentUser.getName() + "? (y/n): ");
        String answer = scanner.nextLine().trim();
        if (answer.equalsIgnoreCase("y")) {
            // TODO: hapus juga log user lewat deleteByUser di tiap service
            userRepo.delete(currentUser.getId());
            System.out.println("User dihapus.");
            currentUser = null;
        } else {
            System.out.println("Dibatalkan.");
        }
    }   
    private void deleteUser() {
        requireUser();
        System.out.print("Yakin hapus user " + currentUser.getName()
                + " beserta semua datanya? (y/n): ");
        String answer = scanner.nextLine().trim();
        if (answer.equalsIgnoreCase("y")) {
            String uid = currentUser.getId();
            deleteLogsOf(activityRepo, Activity::getId, Activity::getUserId, uid);
            deleteLogsOf(mealRepo, Meal::getId, Meal::getUserId, uid);
            deleteLogsOf(waterRepo, WaterLog::getId, WaterLog::getUserId, uid);
            deleteLogsOf(sleepRepo, SleepLog::getId, SleepLog::getUserId, uid);
            userRepo.delete(uid);
            System.out.println("User dan semua datanya dihapus.");
            currentUser = null;
        } else {
            System.out.println("Dibatalkan.");
        }
    }

    // ==================== TARGET ====================

    private void setGoal() {
        requireUser();
        System.out.println("Jenis target:");
        System.out.println("1. Turun berat badan");
        System.out.println("2. Naik berat badan");
        System.out.println("3. Jaga berat badan");
        int type = readInt("Pilih nomor: ");
        double targetWeight = readDouble("Target berat (kg): ");

        Goal goal;
        switch (type) {
            case 1 -> goal = new LoseWeightGoal(targetWeight);
            case 2 -> goal = new GainWeightGoal(targetWeight);
            case 3 -> goal = new MaintainWeightGoal(targetWeight);
            default -> throw new InvalidInputException("Pilih 1, 2, atau 3");
        }
        goalService.setGoal(currentUser, goal);
        System.out.println("Target disimpan: " + goal.getDescription());
    }

    private void showGoal() {
        requireUser();
        try {
            Goal goal = goalService.getGoal(currentUser);
            double diff = goalService.getWeightDifference(currentUser);
            System.out.println("--- Target " + currentUser.getName() + " ---");
            System.out.println("Jenis target     : " + goal.getDescription());
            System.out.printf("Target berat     : %.1f kg%n", goal.getTargetWeightKg());
            System.out.printf("Selisih berat    : %.1f kg%n", diff);
            System.out.printf("TDEE             : %.0f kkal/hari%n", goalService.getTdee(currentUser));
            System.out.printf("Target kalori    : %.0f kkal/hari%n",
                    goalService.getDailyCalorieTarget(currentUser));
        } catch (GoalNotSetException e) {
            System.out.println(e.getMessage());
        }
    }

    // ==================== TRACKING ====================

    private void addActivity() {
        requireUser();
        System.out.println("Jenis aktivitas:");
        System.out.println("1. Cardio");
        System.out.println("2. Strength");
        System.out.println("3. Flexibility");
        int type = readInt("Pilih nomor: ");
        System.out.print("Nama aktivitas: ");
        String name = scanner.nextLine().trim();
        int minutes = readInt("Durasi (menit): ");

        Activity activity;
        switch (type) {
            case 1 -> activity = new CardioActivity(name, minutes);
            case 2 -> activity = new StrengthActivity(name, minutes);
            case 3 -> activity = new FlexibilityActivity(name, minutes);
            default -> throw new InvalidInputException("Pilih 1, 2, atau 3");
        }
        activity.setUserId(currentUser.getId());
        activityService.addActivity(activity);
        double burned = activity.calculateCaloriesBurned(currentUser.getProfile().getWeightKg());
        System.out.printf("Tercatat. Kalori terbakar: %.0f kkal%n", burned);
    }

    private void addMeal() {
        requireUser();
        MealType[] types = MealType.values();
        System.out.println("Waktu makan:");
        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + types[i]);
        }
        int idx = readInt("Pilih nomor: ");
        if (idx < 1 || idx > types.length) {
            throw new InvalidInputException("Nomor tidak ada");
        }
        Meal meal = new Meal(types[idx - 1]);

        boolean more = true;
        while (more) {
            System.out.print("Nama makanan: ");
            String name = scanner.nextLine().trim();
            double cal = readDouble("Kalori per porsi: ");
            double portions = readDouble("Jumlah porsi: ");
            meal.addFood(name, cal, portions);

            System.out.print("Tambah makanan lagi? (y/n): ");
            more = scanner.nextLine().trim().equalsIgnoreCase("y");
        }
        meal.setUserId(currentUser.getId());
        nutritionService.addMeal(meal);
        System.out.printf("Tercatat. Total kalori: %.0f kkal%n", meal.getTotalCalories());
    }

    private void addWater() {
        requireUser();
        int ml = readInt("Volume air (ml): ");
        WaterLog log = new WaterLog(ml);
        log.setUserId(currentUser.getId());
        hydrationService.addWater(log);

        String uid = currentUser.getId();
        double weight = currentUser.getProfile().getWeightKg();
        System.out.printf("Tercatat. Progres hari ini: %d ml dari %.0f ml (%.0f%%)%n",
                hydrationService.getTotalMl(uid, LocalDate.now()),
                hydrationService.getTarget(weight),
                hydrationService.getProgressPercent(uid, LocalDate.now(), weight));
    }

    private void addSleep() {
        requireUser();
        LocalTime sleep = readTime("Jam tidur (HH:mm, contoh 23:00): ");
        LocalTime wake = readTime("Jam bangun (HH:mm, contoh 06:30): ");

        if (sleep.equals(wake)) {
            throw new InvalidInputException("Jam tidur dan jam bangun tidak boleh sama");
        }

        LocalDate today = LocalDate.now();
        LocalDateTime wakeTime = LocalDateTime.of(today, wake);
        LocalDateTime sleepTime = LocalDateTime.of(today, sleep);
        if (sleep.isAfter(wake)) {
            sleepTime = sleepTime.minusDays(1); // tidur malam sebelumnya
        }
        SleepLog log = new SleepLog(sleepTime, wakeTime);
        log.setUserId(currentUser.getId());
        sleepService.addSleep(log);
        System.out.printf("Tercatat. Durasi: %.1f jam (%s)%n",
                log.getDurationHours(), sleepService.assess(log.getDurationHours()));
    }

    private void showTodayTracking() {
        requireUser();
        String uid = currentUser.getId();
        LocalDate today = LocalDate.now();
        double weight = currentUser.getProfile().getWeightKg();
        double sleepHours = sleepService.getTotalHours(uid, today);

        System.out.println("--- Ringkasan " + today + " ---");
        System.out.printf("Kalori masuk    : %.0f kkal%n", nutritionService.getTotalCaloriesIn(uid, today));
        System.out.printf("Kalori terbakar : %.0f kkal%n",
                activityService.getTotalCaloriesBurned(uid, today, weight));
        System.out.printf("Air             : %d ml (%.0f%% dari target)%n",
                hydrationService.getTotalMl(uid, today),
                hydrationService.getProgressPercent(uid, today, weight));
        System.out.printf("Tidur           : %.1f jam (%s)%n",
                sleepHours, sleepService.assess(sleepHours));
    }

    // ==================== HELPER ====================

    private <T> void deleteLogsOf(Repository<T> repo, Function<T, String> idGetter,
                                  Function<T, String> userIdGetter, String userId) {
        for (T item : repo.findAll()) {
            if (userId.equals(userIdGetter.apply(item))) {
                repo.delete(idGetter.apply(item));
            }
        }
    }
    private void requireUser() {
        if (currentUser == null) {
            throw new InvalidInputException("Pilih atau daftar user dulu");
        }
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Harus berupa angka bulat");
        }
    }

    private double readDouble(String prompt) {
        System.out.print(prompt);
        return parseDouble(scanner.nextLine().trim());
    }

    private double parseDouble(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Harus berupa angka");
        }
    }

    private LocalTime readTime(String prompt) {
        System.out.print(prompt);
        try {
            return LocalTime.parse(scanner.nextLine().trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Format jam harus HH:mm, contoh 06:30");
        }
    }

    private Gender readGender() {
        System.out.print("Jenis kelamin (1=Pria, 2=Wanita): ");
        String s = scanner.nextLine().trim();
        if (s.equals("1")) return Gender.MALE;
        if (s.equals("2")) return Gender.FEMALE;
        throw new InvalidInputException("Pilih 1 atau 2");
    }

    private ActivityLevel readActivityLevel() {
        ActivityLevel[] levels = ActivityLevel.values();
        System.out.println("Level aktivitas:");
        for (int i = 0; i < levels.length; i++) {
            System.out.println((i + 1) + ". " + levels[i]);
        }
        int idx = readInt("Pilih nomor: ");
        if (idx < 1 || idx > levels.length) {
            throw new InvalidInputException("Nomor level tidak ada");
        }
        return levels[idx - 1];
    }
}