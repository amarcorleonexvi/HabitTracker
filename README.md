# HabitBox - Android Habit Tracker

Aplikasi Habit Tracker native Android (Kotlin + Jetpack Compose + Room + Jetpack Glance) yang menggabungkan tampilan **HabitBox Dark Mode** (kartu warna-warni dengan Heatmap, Bar Chart, Line Chart, serta halaman detail) dan **Home Screen Widgets**.

## Fitur Utama
1. **Tampilan Kartu Utama (Cards Mode)**:
   - **Heatmap Card**: Kotak kontribusi multi-minggu (seperti *Morning Exercise*, *Meditation*, *Guitar Practice*) dengan tombol check-in cepat.
   - **Bar Progress Card**: Grafik batang 14 hari untuk target numerik harian (seperti *Reading 0/20 pages*).
   - **Line Chart Card**: Grafik garis untuk progres harian (seperti *Drink Water 0 glasses*).
2. **Tampilan Dashboard Ringkas (Dashboard Mode)**:
   - Kartu **Completed today** dengan daftar habit selesai dan streak api (`🔥`).
   - Grid 2 kolom kartu ringkas dengan tombol `+` cepat.
   - Grafik batang bertumpuk **Streak** 7 hari terakhir.
3. **Halaman Detail Habit**:
   - Toggle **Week | Month**.
   - Interaktif: ketuk kotak heatmap untuk mengubah status hari sebelumnya.
   - 4 Kartu Statistik: **Current Streak**, **Time Since Started**, **Completions**, dan **Missed Days**.
   - Tombol **Adjust** untuk mengubah nama, warna, ikon, tipe grafik, target, atau menghapus habit.
4. **Android Home Screen Widgets (Jetpack Glance)**:
   - **Quick Habit Cards**: Menampilkan 2 habit teratas dengan tombol check-in langsung dari Home Screen.
   - **Completed Today**: Menampilkan ringkasan habit yang sudah selesai hari ini.

## Cara Membuka & Menjalankan
1. Buka **Android Studio** (versi terbaru, disarankan Ladybug / Meerkat atau lebih baru).
2. Pilih **Open** dan arahkan ke folder `C:\Projects\HabitTracker`.
3. Tunggu proses **Gradle Sync** selesai (Android Studio akan mengunduh Gradle & dependencies secara otomatis).
4. Pilih emulator Android atau hubungkan HP Android (minSdk 26 / Android 8.0+), lalu klik **Run (▶)**.
5. Untuk menambahkan widget ke Home Screen Android: tekan lama di layar utama emulator/HP -> **Widgets** -> cari **HabitBox**.
