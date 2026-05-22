# Panduan Setup NetBeans — Sistem Manajemen Perpustakaan Digital Gacor404

Ikuti langkah berikut agar project memenuhi rubrik asisten lab (OOP, MVC, MySQL CRUD, Swing Layout Manager, Reporting).

---

## Langkah 1 — Siapkan MySQL

1. Pastikan **MySQL Server** dan **MySQL Workbench** sudah terinstall.
2. Buka MySQL Workbench → buat koneksi `Local instance MySQL`.
3. Menu **File → Open SQL Script** → pilih file:
   ```
   SistemManajemenPerpustakaanGacor404/sql/schema.sql
   ```
4. Klik ikon **Execute** (petir) untuk menjalankan script.
5. Pastikan database `perpustakaan_gacor404` dan tabel sudah terbentuk.

**Akun demo:**

| Username | Password   | Peran  |
|----------|------------|--------|
| admin    | admin123   | Admin  |
| ridho    | member123  | Member |
| budi     | member123  | Member |

---

## Langkah 2 — Buka Project di NetBeans

### Opsi A: Buka folder project yang sudah dibuat

1. Buka **Apache NetBeans**.
2. Menu **File → Open Project**.
3. Navigasi ke folder:
   ```
   Documents/PBO/SistemManajemenPerpustakaanGacor404
   ```
4. Centang project → klik **Open Project**.
5. Jika NetBeans meminta memperbaiki file build, klik **OK/Trust**.

### Opsi B: Buat project baru lalu salin file (jika asisten minta manual)

1. **File → New Project** → **Java with Ant** → **Java Application** → Next.
2. Project Name: `SistemManajemenPerpustakaanGacor404`
3. Centang **Create Main Class** → hapus centang atau ganti main class nanti menjadi `app.LibraryApp`.
4. Finish.
5. Di tab **Projects**, klik kanan **Source Packages** → **New → Java Package** → buat package:
   - `config`, `model`, `repository`, `controller`, `view`, `view.util`, `report`, `app`
6. Salin semua file `.java` dari folder `src` project ini ke package yang sesuai di NetBeans.
7. Klik kanan project → **Properties → Run** → Main Class: `app.LibraryApp`.

---

## Langkah 3 — Tambahkan MySQL Connector (JDBC Driver)

1. Download **MySQL Connector/J** (file JAR, misalnya `mysql-connector-j-8.3.0.jar`) dari situs MySQL.
2. Di NetBeans: klik kanan project → **Properties**.
3. Pilih **Libraries** → tab **Classpath** → **Add JAR/Folder**.
4. Pilih file `mysql-connector-j-xxx.jar` → OK.
5. Klik **OK** untuk menutup Properties.

Tanpa langkah ini, aplikasi akan error: *Driver MySQL tidak ditemukan*.

---

## Langkah 4 — Sesuaikan Koneksi Database

Buka file `src/config/DatabaseConnection.java` dan sesuaikan:

```java
private static final String USER = "root";      // username MySQL Anda
private static final String PASSWORD = "";      // password MySQL Anda
```

URL database default:
```
jdbc:mysql://localhost:3306/perpustakaan_gacor404
```

---

## Langkah 5 — Build & Run

1. Klik kanan project → **Clean and Build** (atau tombol palu 🔨).
2. Klik kanan project → **Run** (atau tombol play ▶).
3. Window **Login** akan muncul.
4. Login sebagai `admin` / `admin123` untuk dashboard admin, atau `ridho` / `member123` untuk dashboard member.

---

## Struktur Package (MVC + OOP)

```
src/
├── app/LibraryApp.java          → Main class
├── config/DatabaseConnection.java
├── model/                       → Model (Abstraction, Encapsulation, Inheritance)
├── repository/                  → Data access (Interface = Abstraction)
├── controller/                  → Controller (MVC)
├── view/                        → View (Swing + Layout Managers)
├── report/ReportGenerator.java  → Export TXT / CSV / PDF
└── view/util/UiStyles.java
```

---

## Checklist Rubrik Asisten Lab

| Komponen | Implementasi |
|----------|----------------|
| **Inheritance** | `Admin`, `Member` extends `User` |
| **Polymorphism** | `displayRole()` di-override; login route by `instanceof` |
| **Encapsulation** | Private fields + getter/setter + validasi di model |
| **Abstraction** | `User` abstract; interface `*Repository` |
| **MVC** | `view` / `controller` / `model` + `repository` |
| **MySQL CRUD** | Repository dengan `PreparedStatement` |
| **Swing Layout** | `BorderLayout`, `GridBagLayout`, `FlowLayout` — tanpa `setLayout(null)` |
| **Reporting** | Export transaksi: TXT, CSV, PDF (tab Log Transaksi, Admin) |

---

## Troubleshooting

| Masalah | Solusi |
|---------|--------|
| Gagal koneksi database | MySQL service harus running; cek user/password di `DatabaseConnection` |
| Driver tidak ditemukan | Tambahkan `mysql-connector-j` ke Libraries |
| Login selalu gagal | Pastikan `schema.sql` sudah di-import |
| Build error di NetBeans | **Clean and Build**; pastikan JDK 17+ dipilih di Project Properties |

---

## Upload ke GitHub (Pengumpulan)

1. Buat repository baru di GitHub.
2. Di folder project, jalankan:
   ```bash
   git init
   git add .
   git commit -m "Proyek akhir PBO - Perpustakaan Digital Gacor404"
   git remote add origin https://github.com/USERNAME/NAMA-REPO.git
   git push -u origin main
   ```
3. Kirim link repository minimal **1 minggu sebelum** demo akhir.
