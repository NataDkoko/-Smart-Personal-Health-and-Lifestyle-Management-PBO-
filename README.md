# D03 – Smart Personal Health and Lifestyle Management
**UAS Pemrograman Berorientasi Objek 2026 – Universitas Siliwangi**
Fokus dokumen ini: **perencanaan coding** (laporan & PPT menyusul).

---

## 1. Ringkasan Project

Aplikasi pengelolaan pola hidup sehat yang mencakup **aktivitas fisik, pola makan, konsumsi air, waktu istirahat (tidur), estimasi kebutuhan kalori, dan rekomendasi kebiasaan sehat berdasarkan target pengguna**.

| Item | Keputusan (bisa diubah kelompok) |
|---|---|
| Bahasa | Java 17 |
| Build tool | Maven |
| Tipe aplikasi | Desktop (JavaFX atau Swing; kalau mepet waktu: CLI menu dulu, GUI belakangan) |
| Penyimpanan | File JSON (Gson) lewat Repository pattern *(alternatif: SQLite/JDBC)* |
| Testing | JUnit 5 (min. 10 skenario) |
| Version control | Git + GitHub, branching per fitur |

---

## 2. Kebutuhan (draft untuk OOA, sekalian jadi acuan coding)

### Fungsional (min. 8)
| ID | Kebutuhan |
|---|---|
| FR-01 | Pengguna dapat mendaftar/membuat profil (nama, umur, jenis kelamin, tinggi, berat, level aktivitas) |
| FR-02 | Sistem menghitung BMI dan kategori BMI |
| FR-03 | Sistem menghitung BMR & estimasi kebutuhan kalori harian (TDEE) |
| FR-04 | Pengguna dapat menetapkan target (turun berat, naik berat, jaga berat) |
| FR-05 | Pengguna dapat mencatat aktivitas fisik (jenis, durasi) dan sistem menghitung kalori terbakar |
| FR-06 | Pengguna dapat mencatat makanan yang dikonsumsi dan sistem menghitung kalori masuk |
| FR-07 | Pengguna dapat mencatat konsumsi air dan melihat progres terhadap target harian |
| FR-08 | Pengguna dapat mencatat jam tidur/bangun dan sistem menilai kualitas istirahat |
| FR-09 | Sistem menampilkan ringkasan harian (kalori masuk vs keluar, air, tidur) |
| FR-10 | Sistem memberikan rekomendasi kebiasaan sehat sesuai target & kondisi hari itu |
| FR-11 | Data tersimpan permanen dan dapat dimuat ulang saat aplikasi dibuka |

### Non-Fungsional (min. 3)
| ID | Kebutuhan |
|---|---|
| NFR-01 | *Usability* – menu/antarmuka mudah dipakai, maks. 3 klik untuk input log |
| NFR-02 | *Reliability* – input tidak valid ditangani exception, aplikasi tidak crash |
| NFR-03 | *Maintainability* – kode modular per package, mudah ditambah jenis aktivitas/target baru |
| NFR-04 | *Persistence* – data tidak hilang setelah aplikasi ditutup |

### Aturan Bisnis (contoh)
- BMR memakai rumus **Mifflin-St Jeor**.
- Target air harian = **berat badan (kg) × 33 ml**.
- Tidur ideal dewasa **7–9 jam**.
- Target turun berat = TDEE − 500 kkal; naik berat = TDEE + 500 kkal; jaga = TDEE.
- Durasi aktivitas, porsi makanan, dan volume air harus > 0.

---

## 3. Rancangan Kelas (acuan Design Class Diagram)

### Struktur package
```
src/main/java/com/kelompok/healthapp/
├── model/
│   ├── User.java
│   ├── HealthProfile.java
│   ├── activity/   Activity (abstract), CardioActivity, StrengthActivity, FlexibilityActivity
│   ├── nutrition/  FoodItem, Meal, MealType (enum)
│   ├── log/        WaterLog, SleepLog
│   ├── goal/       Goal (abstract), LoseWeightGoal, GainWeightGoal, MaintainWeightGoal
│   └── enums       Gender, ActivityLevel, BmiCategory
├── service/
│   ├── CalorieCalculator (interface) + MifflinStJeorCalculator
│   ├── ActivityService, NutritionService, HydrationService, SleepService
│   ├── GoalService, DailySummaryService
│   └── recommendation/ Recommendation (interface), CalorieRecommendation,
│                       HydrationRecommendation, SleepRecommendation, ActivityRecommendation,
│                       RecommendationEngine
├── repository/   Repository<T> (interface), JsonRepository<T>
├── exception/    InvalidInputException, DataNotFoundException, GoalNotSetException, StorageException
├── ui/           MainApp, + screen/menu per fitur
└── util/         DateUtil, ValidationUtil
```

### Penerapan konsep PBO (checklist untuk dosen)
| Konsep | Penerapan |
|---|---|
| **Encapsulation** | Semua atribut `private` + getter/setter dengan validasi (mis. `setWeight()` menolak ≤ 0) |
| **Inheritance** | `Activity` → `Cardio/Strength/FlexibilityActivity`; `Goal` → `LoseWeight/GainWeight/MaintainWeightGoal` |
| **Polymorphism** | `activity.calculateCaloriesBurned()` & `goal.getTargetCalories(tdee)` beda perilaku tiap subclass; `Recommendation.generate()` dipanggil lewat tipe interface |
| **Abstraction** | `abstract class Activity`, `abstract class Goal`, `interface CalorieCalculator`, `interface Recommendation`, `interface Repository<T>` |
| **Constructor** | Constructor berparameter + overloading pada model |
| **Association** | `User` – `HealthProfile`, `Meal` – `User` |
| **Aggregation** | `User` memiliki daftar log (`List<Activity>`, `List<WaterLog>`, dst.) |
| **Composition** | `Meal` terdiri dari `FoodItem` (FoodItem tidak berdiri sendiri di luar Meal) |
| **Collection** | `ArrayList`, `HashMap` (mis. `Map<LocalDate, DailyLog>`), `Stream` |
| **Exception Handling** | Custom exception + `try-catch` di layer UI, `try-with-resources` di repository |

---

## 4. Rencana Penyimpanan Data
```
data/
├── users.json
├── activities.json
├── meals.json
├── water_logs.json
└── sleep_logs.json
```
`Repository<T>` punya method: `save(T)`, `findAll()`, `findById(id)`, `delete(id)`. Implementasi `JsonRepository<T>` membaca/menulis file di atas.

---

## 5. Skenario Pengujian (min. 10)
| No | Skenario | Hasil yang diharapkan | PIC |
|---|---|---|---|
| T01 | Hitung BMI berat 70 kg, tinggi 170 cm | 24.2 – Normal | Anggota 3 |
| T02 | Hitung BMR pria/wanita (Mifflin-St Jeor) | Sesuai perhitungan manual | Anggota 3 |
| T03 | Set tinggi/berat ≤ 0 | `InvalidInputException` | Anggota 1 |
| T04 | Simpan lalu muat ulang user dari JSON | Data identik | Anggota 1 |
| T05 | Load data saat file belum ada | List kosong, tidak crash | Anggota 1 |
| T06 | Kalori terbakar Cardio vs Strength (durasi sama) | Nilai berbeda (polymorphism) | Anggota 2 |
| T07 | Input durasi aktivitas negatif | `InvalidInputException` | Anggota 2 |
| T08 | Total kalori makanan dalam satu `Meal` | Penjumlahan semua `FoodItem` | Anggota 2 |
| T09 | Progres air 1.500 ml dari target 2.310 ml | ±65% | Anggota 2 |
| T10 | Tidur 5 jam | Kategori "Kurang" + rekomendasi tidur | Anggota 3 |
| T11 | Target turun berat | Kalori target = TDEE − 500 | Anggota 3 |
| T12 | Rekomendasi tanpa target diset | `GoalNotSetException` | Anggota 3 |

---

## 6. Pembagian Tugas Coding (3 Anggota)

> Prinsip: **tiap anggota pegang modul/package sendiri** → minim konflik merge, commit-nya jelas milik siapa, dan beban seimbang.

### 👤 Anggota 1 – Core, Data & Integrasi
**Package:** `model` (User, HealthProfile, enum), `repository`, `exception`, `util`, `ui/MainApp`

| # | Tugas | Contoh commit |
|---|---|---|
| 1 | Inisialisasi project Maven, struktur package, `.gitignore`, README | `chore: init maven project and package structure` |
| 2 | Enum `Gender`, `ActivityLevel`, `BmiCategory` | `feat(model): add core enums` |
| 3 | Class `User` & `HealthProfile` (encapsulation + validasi + constructor) | `feat(model): add User and HealthProfile` |
| 4 | Semua custom exception | `feat(exception): add custom exceptions` |
| 5 | `ValidationUtil`, `DateUtil` | `feat(util): add validation and date utils` |
| 6 | Interface `Repository<T>` + `JsonRepository<T>` | `feat(repo): implement JSON repository` |
| 7 | `MainApp` (menu utama/navigasi) & registrasi profil user | `feat(ui): add main menu and user registration` |
| 8 | Integrasi semua modul + bug fixing akhir | `fix: integrate modules and resolve conflicts` |
| 9 | Unit test T03, T04, T05 | `test: add repository and validation tests` |

### 👤 Anggota 2 – Tracking (Aktivitas, Makanan, Air, Tidur)
**Package:** `model/activity`, `model/nutrition`, `model/log`, `service` (Activity/Nutrition/Hydration/Sleep), UI fiturnya

| # | Tugas | Contoh commit |
|---|---|---|
| 1 | `abstract Activity` + `CardioActivity`, `StrengthActivity`, `FlexibilityActivity` | `feat(activity): add Activity hierarchy` |
| 2 | `ActivityService` (catat, hitung total kalori terbakar harian) | `feat(service): add ActivityService` |
| 3 | `FoodItem`, `Meal` (composition), `MealType` | `feat(nutrition): add FoodItem and Meal` |
| 4 | `NutritionService` (catat makanan, total kalori masuk) | `feat(service): add NutritionService` |
| 5 | `WaterLog` + `HydrationService` (target & progres air) | `feat(hydration): add water tracking` |
| 6 | `SleepLog` + `SleepService` (durasi & kualitas tidur) | `feat(sleep): add sleep tracking` |
| 7 | UI/menu untuk input aktivitas, makanan, air, tidur | `feat(ui): add tracking screens` |
| 8 | Unit test T06, T07, T08, T09 | `test: add tracking service tests` |

### 👤 Anggota 3 – Logika Bisnis, Target & Rekomendasi
**Package:** `service/CalorieCalculator`, `model/goal`, `service/recommendation`, `GoalService`, `DailySummaryService`, UI dashboard

| # | Tugas | Contoh commit |
|---|---|---|
| 1 | Interface `CalorieCalculator` + `MifflinStJeorCalculator` (BMR, TDEE) | `feat(calc): add BMR and TDEE calculator` |
| 2 | Perhitungan BMI + kategori | `feat(calc): add BMI calculation` |
| 3 | `abstract Goal` + 3 subclass (Lose/Gain/Maintain) | `feat(goal): add Goal hierarchy` |
| 4 | `GoalService` (set & ambil target user) | `feat(service): add GoalService` |
| 5 | Interface `Recommendation` + 4 implementasi | `feat(reco): add recommendation strategies` |
| 6 | `RecommendationEngine` (kumpulkan & urutkan prioritas rekomendasi) | `feat(reco): add recommendation engine` |
| 7 | `DailySummaryService` (kalori net, progres air, tidur) | `feat(service): add daily summary` |
| 8 | UI target, dashboard ringkasan & rekomendasi | `feat(ui): add goal and dashboard screens` |
| 9 | Unit test T01, T02, T10, T11, T12 | `test: add calculator and recommendation tests` |

### Ketergantungan antar anggota
```
Anggota 1 (model User + enum + repository)  ──►  dipakai Anggota 2 & 3
Anggota 3 (CalorieCalculator)               ──►  dipakai DailySummary
Anggota 2 (service tracking)                ──►  dipakai Anggota 3 (summary & rekomendasi)
```
👉 **Anggota 1 harus push dulu** `User`, enum, dan `Repository` (hari pertama) supaya yang lain bisa mulai. Sebelum itu, Anggota 2 & 3 bisa mulai dari class yang tidak bergantung (Activity, Goal, Calculator).

---

## 7. Aturan Git (biar commit rapi & adil)

- Branch: `main` (stabil), `dev` (integrasi), `feature/<nama-fitur>` per tugas.
- **Dilarang push langsung ke `main`** → lewat Pull Request, minimal di-review 1 anggota lain.
- Format commit (Conventional Commits): `feat:`, `fix:`, `test:`, `refactor:`, `docs:`, `chore:`.
- **Commit kecil & sering** (1 tugas kecil = 1 commit), jangan satu commit raksasa.
- Pakai email Git yang sama dengan akun GitHub masing-masing supaya terhitung.
- Target minimal: **±15 commit per anggota**.

---

## 8. Timeline (deadline 6 Des 2026, 23:50)

| Tanggal | Target |
|---|---|
| **30 Nov** | Setup repo + project Maven; A1 push `User`, enum, exception; A2 mulai `Activity`; A3 mulai `Calculator`/`Goal` |
| **1 Des** | A1: Repository + util; A2: Meal/FoodItem + service; A3: GoalService |
| **2 Des** | A2: Water & Sleep; A3: Recommendation; A1: MainApp |
| **3 Des** | Semua UI per modul selesai; integrasi ke `dev` |
| **4 Des** | Unit test (min. 10) + bug fixing; **code freeze** |
| **5 Des** | Rekam video demo (maks. 5 menit); mulai laporan & PPT |
| **6 Des** | Finalisasi, rename `.rar`, submit sebelum 23:50 |

> ⚠️ Waktu sangat mepet (±6 hari), jadi **prioritaskan versi CLI/menu sederhana yang jalan dulu**, GUI hanya jika waktu cukup.

---

## 9. Definition of Done (checklist coding)
- [ ] Aplikasi bisa dijalankan tanpa error
- [ ] Encapsulation, Inheritance, Polymorphism, Abstraction terlihat jelas di kode
- [ ] Association, Aggregation, Composition diterapkan
- [ ] Exception Handling & Collection dipakai
- [ ] Minimal 6 kelas relevan (rencana ini: 25+ kelas)
- [ ] Data tersimpan & termuat kembali
- [ ] ≥ 10 skenario pengujian lulus
- [ ] Commit tiap anggota merata
- [ ] README berisi cara menjalankan + link repo
