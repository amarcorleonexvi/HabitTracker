# Habit Tracker (Android & Windows Desktop)

Aplikasi **Habit Tracker** yang simpel, bersih, dan ramah perhatian (*healthy attention design*) dengan tampilan tabel checklist pastel seperti template spreadsheet, tersedia untuk **Android (Kotlin + Jetpack Compose + Room + Glance)** dan **Windows Desktop (`HabitBox.exe`)**.

## Fitur Utama

1. **Kalender Asli & Tabel Kebiasaan Harian (`Daily Habits`)**
   - Jumlah tanggal otomatis mengikuti kalender bulan & tahun yang dipilih (**28, 29, 30, atau 31 hari**), lengkap dengan inisial hari (`S, S, R, K, J, S, M`).
   - Terbagi ke dalam **Week 1 – Week 4/5** dengan warna pastel berbeda dan progress bar per kebiasaan.
   - Grafik **Daily Progress** dan lingkaran persentase **Overall Progress** serta **Weekly Progress**.

2. **Tugas Mingguan (`Weekly Tasks`)**
   - Checklist tugas mingguan yang ringkas dan terpisah dari kebiasaan harian.

3. **CRUD Simpel & Mudah Dipahami**
   - Tambah kebiasaan/tugas hanya dengan mengisi nama.
   - Edit (`✎`) dan Hapus (`✕`) langsung dari baris daftar dengan dialog konfirmasi.

4. **Sistem Catatan 3 Lapis (Klik Nama Kebiasaan)**
   - **Catatan Permanen**: Selalu muncul setiap hari dan hanya berubah/terhapus jika dihapus langsung oleh user.
   - **Jadwal Harian Berulang (`Senin` – `Minggu`)**: Jadwal rutin per hari (misal *Senin: Upper body*, *Selasa: Lower body*) yang otomatis berulang di minggu berikutnya.
   - **Catatan Khusus Tanggal**: Catatan yang hanya berlaku pada tanggal tersebut.

5. **Sistem Motivasi Sehat (Tanpa *Infinite Scroll*)**
   - **XP & Level**: Setiap check-in memberi `+10 XP` dan sesekali bonus kejutan (`+5` / `+15 XP`).
   - **Streak & Streak Freeze (`❄ Freeze`)**: Menjaga *streak* harian sekaligus memberi perlindungan saat berhalangan.
   - **Titik Berhenti Alami**: Menampilkan status selesai ketika seluruh target hari ini terpenuhi.

## Struktur File Penting

- **Windows Desktop (`.exe`)**:
  - `HabitBox.exe` — Aplikasi desktop siap pakai (langsung double-click).
  - `desktop/HabitBox.cs` — Source code C# WinForms.
- **Android (`Kotlin + Jetpack Compose`)**:
  - `app/src/main/java/com/habitbox/app/ui/screens/HabitHomeScreen.kt` — Layar utama kalender & daftar tugas.
  - `app/src/main/java/com/habitbox/app/ui/screens/HabitDetailScreen.kt` — Detail kebiasaan & 3 jenis catatan.
  - `app/src/main/java/com/habitbox/app/data/HabitNotesStore.kt` — Penyimpanan catatan permanen, jadwal mingguan, dan harian.
  - `app/src/main/java/com/habitbox/app/data/GamificationStore.kt` — Sistem XP, bonus, dan *Streak Freeze*.
  - `.github/workflows/build-apk.yml` — Workflow GitHub Actions untuk build `app-debug.apk`.

## Cara Menjalankan

### Windows Desktop
Langsung jalankan **`HabitBox.exe`** di folder root proyek (`C:\Projects\HabitTracker\HabitBox.exe`).

### Android (`.apk` via GitHub Actions)
1. Push perubahan ke repository GitHub:
   ```powershell
   git add .
   git commit -m "Update habit tracker"
   git push
   ```
2. Buka tab **Actions** di GitHub -> tunggu workflow **Build Android APK** selesai -> download **`HabitBox-debug-apk`** di bagian **Artifacts**.

Untuk panduan penggunaan lebih lengkap, lihat [PANDUAN.md](PANDUAN.md).
