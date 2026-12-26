# Panduan Penggunaan Habit Tracker

Dokumen ini menjelaskan cara menggunakan fitur-fitur utama pada **Habit Tracker** (baik versi Windows `HabitBox.exe` maupun versi Android).

---

## 1. Mengelola Kebiasaan Harian (`Daily Habits`)
- **Mencentang Kebiasaan**: Klik kotak tanggal di bawah `W1`–`W5` untuk menandai selesai/belum pada tanggal tersebut.
- **Mengganti Bulan**: Gunakan tombol `<` dan `>` di bagian header untuk berpindah bulan. Jumlah hari (`28/29/30/31`) akan menyesuaikan kalender secara otomatis.
- **Menambah Kebiasaan**: Klik tombol **`+ Kebiasaan`** (Desktop) atau **`+ Tambah`** (Android), ketik nama kebiasaan, lalu klik **Simpan**.
- **Edit / Hapus**: Klik ikon **`✎`** untuk mengubah nama atau **`✕`** untuk menghapus kebiasaan.

## 2. Mengisi Catatan & Jadwal Kebiasaan
Klik **nama kebiasaan** (misalnya *Olahraga*) untuk membuka halaman/jendela **Detail & Catatan**:
1. **Catatan Permanen**: Isi catatan yang ingin selalu muncul setiap hari (misalnya *"Pemanasan 5 menit"*). Catatan ini tidak akan hilang kecuali Anda menekan **Hapus Catatan Permanen** atau mengosongkannya.
2. **Jadwal Harian Berulang (`Senin` – `Minggu`)**: Pilih hari (misalnya `Senin`), lalu isi jadwalnya (misalnya *"Upper body"*). Minggu depan pada hari Senin, catatan ini tetap muncul otomatis.
3. **Catatan Khusus Tanggal**: Isi catatan yang hanya berlaku untuk tanggal hari ini saja.

## 3. Tugas Mingguan (`Weekly Tasks`)
- Gunakan bagian **TUGAS MINGGUAN** di bagian bawah untuk tugas-tugas yang tidak dilakukan setiap hari (misal *Rapikan meja kerja*, *Bersihkan kamar*).
- Klik kotak di sebelah kiri tugas untuk mencoret/menyelesaikannya.

## 4. Sistem Motivasi Sehat (XP & Streak Freeze)
- **XP & Level**: Setiap kali mencentang kebiasaan, Anda memperoleh `+10 XP` dan berpeluang mendapat bonus kejutan (`+5` / `+15 XP`).
- **Streak Freeze (`❄ Freeze`)**: Jika Anda sedang sakit atau berhalangan, aktifkan **Freeze** di bar atas untuk melindungi streak hari itu tanpa stres.
- **Titik Berhenti Alami**: Ketika semua kebiasaan hari ini sudah dicentang, aplikasi akan memberi tahu bahwa target hari ini sudah selesai sehingga Anda bisa beristirahat.

## 5. Lokasi Penyimpanan Data
- **Windows (`HabitBox.exe`)**: Tersimpan otomatis di `%APPDATA%\SimpleHabitTracker\tracker_v2.json` dan `profile.json`.
- **Android**: Tersimpan lokal di perangkat menggunakan Room Database (`habitbox.db`) dan `SharedPreferences`.
