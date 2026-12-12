# THE LAST ROOM — Sistem Save/Load Progress

Database sekarang dipakai untuk menyimpan perjalanan cerita, bukan leaderboard. Setiap slot menyimpan ruangan terakhir, posisi pemain, inventory, status pintu/generator, flag kejadian cerita, serta status objek yang sudah diperiksa.

## 1. Siapkan MySQL
1. Jalankan MySQL melalui XAMPP atau MySQL Server.
2. Buka phpMyAdmin atau MySQL Workbench.
3. Jalankan seluruh isi `database/the_last_room.sql`.

## 2. Tambahkan MySQL Connector/J
Di NetBeans: klik kanan project → Properties → Libraries → Add JAR/Folder → pilih `mysql-connector-j-*.jar`. Driver tidak disertakan di ZIP.

## 3. Konfigurasi koneksi
Default: `jdbc:mysql://localhost:3306/the_last_room`, user `root`, password kosong. Sesuaikan melalui environment variable `THELASTROOM_DB_URL`, `THELASTROOM_DB_USER`, `THELASTROOM_DB_PASSWORD`, atau properti JVM `thelastroom.db.url`, `thelastroom.db.user`, `thelastroom.db.password`. Jangan commit password ke GitHub.

## 4. Cara menggunakan save
1. Mulai permainan seperti biasa.
2. Tekan `ESC` untuk membuka menu pause.
3. Pilih `SIMPAN PROGRESS`, lalu masukkan nama slot.
4. Untuk melanjutkan save, tekan `ESC` lalu pilih `MUAT PROGRESS`.
5. Nama slot yang sama akan menimpa data slot tersebut. Nama slot berbeda membuat progress terpisah.

## 5. Data yang disimpan
- Ruangan aktif dan posisi X/Y karakter.
- Seluruh item di inventory.
- Status pintu keluar, pintu arsip, pintu final, dan generator.
- Flag jumpscare/kejadian tertentu agar tidak terpicu ulang setelah load.
- Status objek di empat ruangan yang sudah diperiksa.

## 6. Struktur data
- `player_profiles`: profil pemain lokal.
- `save_slots`: slot progress, data state, ruangan, dan waktu simpan.
- `database.DatabaseConnection`: pembuat koneksi JDBC.
- `dao.SaveSlotDAO`: operasi daftar, simpan/overwrite, dan hapus slot.
- `model.SaveSlot`: model satu slot save.

## 7. Catatan
Simpan dan muat progress membutuhkan MySQL aktif dan Connector/J terpasang. Fitur save/load diakses dari menu pause. Audio dan efek visual sesaat tidak disimpan karena akan dimulai kembali secara normal saat permainan dilanjutkan.
