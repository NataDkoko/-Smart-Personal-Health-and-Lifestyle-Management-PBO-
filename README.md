# Smart Personal Health and Lifestyle Management

**UAS Pemrograman Berorientasi Objek 2026 - Universitas Siliwangi**
Tema: D03 - Smart Personal Health and Lifestyle Management

Aplikasi CLI untuk mengelola pola hidup sehat: profil pengguna, BMI, BMR dan TDEE,
target berat badan, pencatatan aktivitas fisik, makanan, air minum, dan tidur,
ringkasan harian, serta rekomendasi kebiasaan sehat.

## Teknologi
- Java 17
- Maven
- Gson (penyimpanan JSON)
- JUnit 5 (pengujian)

## Cara Menjalankan
1. Pastikan JDK 17 terpasang.
2. Clone repository, lalu buka foldernya di VS Code atau IntelliJ IDEA.
3. Tunggu Maven selesai memuat dependency.
4. Buka `src/main/java/com/kelompok/healthapp/ui/MainApp.java`.
5. Klik **Run** di atas method `main`.

Menjalankan test: buka panel **Testing** lalu **Run Tests**, atau `mvn test` jika Maven terpasang.

Data tersimpan otomatis di folder `data/` (dibuat saat pertama kali menyimpan).

## Menu Aplikasi
| No | Menu |
|---|---|
| 1-2 | Daftar user baru, pilih user |
| 3 | Lihat profil, BMI, BMR, TDEE |
| 4-5 | Tetapkan dan lihat target |
| 6-7 | Ubah profil, hapus user beserta datanya |
| 8-11 | Catat aktivitas, makanan, air, tidur |
| 12 | Ringkasan tracking hari ini |
| 13 | Dashboard ringkasan harian |
| 14 | Rekomendasi kebiasaan sehat |

## Struktur Package
```
com.kelompok.healthapp
├── model/       User, HealthProfile, enum, activity, nutrition, log, goal
├── service/     kalkulator, service tracking, ringkasan, recommendation
├── repository/  Repository, JsonRepository, GsonFactory, adapter
├── exception/   custom exception
├── ui/          MainApp, DashboardMenu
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