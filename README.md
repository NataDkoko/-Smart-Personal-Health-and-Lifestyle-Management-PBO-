# Smart Personal Health and Lifestyle Management
**UAS Pemrograman Berorientasi Objek 2026 - Universitas Siliwangi**
Tema: D03 - Smart Personal Health and Lifestyle Management

Aplikasi pengelolaan pola hidup sehat: profil pengguna, BMI, BMR dan TDEE,
target berat badan, pencatatan aktivitas, makanan, air, tidur, serta rekomendasi kebiasaan sehat.

## Teknologi
- Java 17
- Maven
- Gson (penyimpanan JSON)
- JUnit 5 (pengujian)

## Cara Menjalankan
1. Pastikan JDK 17 terpasang.
2. Buka folder project di VS Code atau IntelliJ.
3. Buka file `src/main/java/com/kelompok/healthapp/ui/MainApp.java`.
4. Klik **Run** di atas method `main` (bukan tombol Code Runner).

Atau lewat terminal (jika Maven terpasang):
```
mvn compile
mvn test
```

Data tersimpan otomatis di folder `data/` (dibuat saat pertama kali menyimpan).

## Struktur Package

## Konsep PBO yang Diterapkan
Encapsulation, Inheritance, Polymorphism, Abstraction, Constructor (overloading),
Association, Aggregation, Composition, Collection, Exception Handling.

## Anggota Kelompok
| Anggota | Peran |
|---|---|
| Reisya Heryadi| Core, data, dan integrasi |
| Salma Fauziah | Tracking (aktivitas, makanan, air, tidur) |
| Aldi Muhammad Fardhan | Logika bisnis, target, dan rekomendasi |

## Repository
https://github.com/NataDkoko/-Smart-Personal-Health-and-Lifestyle-Management-PBO-