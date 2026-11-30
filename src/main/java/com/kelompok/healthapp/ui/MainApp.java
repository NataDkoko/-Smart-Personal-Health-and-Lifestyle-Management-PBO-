package com.kelompok.healthapp.ui;

import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.ActivityLevel;
import com.kelompok.healthapp.model.BmiCategory;
import com.kelompok.healthapp.model.Gender;
import com.kelompok.healthapp.model.HealthProfile;
import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.repository.JsonRepository;
import com.kelompok.healthapp.repository.Repository;
import com.kelompok.healthapp.service.CalorieCalculator;
import com.kelompok.healthapp.service.MifflinStJeorCalculator;

import java.util.List;
import java.util.Scanner;

public class MainApp {

    private final Scanner scanner = new Scanner(System.in);
    private final Repository<User> userRepo =
            new JsonRepository<>("data/users.json", User.class, User::getId);
    private final CalorieCalculator calculator = new MifflinStJeorCalculator();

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
                    // TODO Anggota 2: menu aktivitas, makanan, air, tidur
                    // TODO Anggota 3: menu target, dashboard, rekomendasi
                    case "0" -> running = false;
                    default -> System.out.println("Pilihan tidak valid.");
                }
            } catch (InvalidInputException e) {
                System.out.println("Input salah: " + e.getMessage());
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
        System.out.println("0. Keluar");
        System.out.print("Pilih: ");
    }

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
        currentUser = users.get(idx - 1);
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

    // ---------- helper ----------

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
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Harus berupa angka");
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