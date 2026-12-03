# Smart Personal Health and Lifestyle Management

**UAS Pemrograman Berorientasi Objek 2026 - Universitas Siliwangi**
Tema: D03 - Smart Personal Health and Lifestyle Management

Aplikasi desktop JavaFX untuk mengelola pola hidup sehat: profil pengguna, BMI, BMR dan TDEE,
target berat badan, pencatatan aktivitas fisik, makanan, air minum, dan tidur,
ringkasan harian, serta rekomendasi kebiasaan sehat.

## Teknologi
- Java 17
- JavaFX 21
- Maven
- MySQL / JDBC
- Gson
- AtlantaFX
- Ikonli
- JUnit 5
- Surefire (JUnit test runner)

## Cara Menjalankan
1. Pastikan JDK 17 terpasang.
2. Pasang dan jalankan MySQL melalui Laragon atau instalasi MySQL lainnya.
3. Jalankan seluruh perintah SQL pada `database/schema.sql` untuk membuat database `healthapp` beserta tabelnya.
4. Pastikan koneksi database di `src/main/java/com/kelompok/healthapp/repository/DatabaseConnection.java` sesuai dengan MySQL yang digunakan:
   - Host: `localhost`
   - Port: `3306`
   - Database: `healthapp`
   - User: `root`
   - Password: kosong secara default
5. Clone repository, lalu buka foldernya di VS Code atau IntelliJ IDEA.
6. Tunggu Maven selesai memuat dependency.
7. Jalankan aplikasi melalui Maven:

```bash
mvn javafx:run
```

Atau jalankan class `com.kelompok.healthapp.ui.fx.Launcher` dengan konfigurasi JavaFX dari IDE.

Menjalankan test:

```bash
mvn test
```

Data pengguna dan tracking disimpan otomatis ke MySQL pada database `healthapp`.

## Fitur Aplikasi
| Fitur | Fungsi |
|---|---|
| Login dan registrasi | Membuat pengguna baru dan memilih pengguna aktif |
| Profil | Melihat serta mengubah profil, BMI, BMR, dan TDEE |
| Target | Menetapkan dan melihat target berat badan |
| Aktivitas | Mencatat aktivitas fisik |
| Nutrisi | Mencatat makanan dan kebutuhan kalori |
| Air minum | Mencatat intake air harian |
| Tidur | Mencatat waktu tidur dan bangun |
| Ringkasan | Menampilkan ringkasan tracking harian |
| Dashboard | Menampilkan ringkasan kesehatan secara visual |
| Rekomendasi | Memberikan rekomendasi kebiasaan sehat |

## Struktur Package
```
com.kelompok.healthapp
├── model/       User, HealthProfile, enum, activity, nutrition, log, goal
├── service/     kalkulator, service tracking, ringkasan, recommendation
├── repository/  Repository, JDBC repository, JsonRepository, GsonFactory, adapter
├── exception/   custom exception
├── ui/          JavaFX, DashboardMenu, Login, Registrasi, serta halaman fitur
└── util/        ValidationUtil, DateUtil
```

## Konsep PBO yang Diterapkan
| Konsep | Contoh |
|---|---|
| Encapsulation | Atribut private + setter dengan validasi (`HealthProfile`) |
| Inheritance | `Activity` -> Cardio/Strength/Flexibility; `Goal` -> Lose/Gain/Maintain |
| Polymorphism | `calculateCaloriesBurned()`, `Recommendation.generate()` |
| Abstraction | `Activity`, `Goal`, `CalorieCalculator`, `Recommendation`, `Repository<T>` |
| Constructor | Constructor berparameter dan overloading (`User`) |
| Association / Aggregation / Composition | `User`-`HealthProfile`, log per user, `Meal`-`FoodItem` |
| Collection | `List`, `Optional`, Stream |
| Exception Handling | Custom exception, try-catch di UI, try-with-resources di repository |

## Anggota Kelompok
| Anggota | NIM | Peran |
|---|---|---|
| Reisya Heryadi | 257006111002 | Core, data, dan integrasi |
| Salma Fauziah | 257006111020 | Tracking (aktivitas, makanan, air, tidur) |
| Aldi Muhammad Fardhan | 25700611016 | Logika bisnis, target, dan rekomendasi |

## Repository
https://github.com/NataDkoko/-Smart-Personal-Health-and-Lifestyle-Management-PBO-