# Catatan Rekonstruksi THE LAST ROOM — Tahap 1

## Prinsip perubahan

Rekonstruksi dilakukan dengan mempertahankan gameplay yang sudah berjalan. Pada tahap ini tidak ada perubahan terhadap peta empat ruangan, cerita, puzzle, kontrol keyboard, audio, aset gambar, inventory, atau tampilan permainan.

## Perubahan yang sudah diterapkan

1. Menambahkan `model.GameObject` sebagai abstract class dengan method abstrak `getBounds()`.
2. Mengubah `model.Character` menjadi turunan `GameObject`.
3. Mengubah `model.InteractableObject` menjadi turunan `GameObject`.
4. Menambahkan interface `model.Collidable` yang mendefinisikan `getBounds()` dan perilaku umum `intersects(Rectangle)`.
5. `Character` dan `InteractableObject` mengimplementasikan `Collidable` secara langsung.
6. Menambahkan JavaDoc pada abstraksi dan interface baru.
7. Mengubah target source dan bytecode proyek dari Java 21 ke Java 17 sesuai panduan PBO II.

## Alasan rancangan

Karakter dan objek interaktif sama-sama memiliki batas area di dunia permainan, sehingga keduanya dapat diperlakukan sebagai `GameObject`. Keduanya juga sama-sama memerlukan pemeriksaan collision, sehingga kontrak `Collidable` relevan untuk kedua kelas. Abstraksi ini tidak mengharuskan `GamePanel` mengubah alur gerak atau interaksi yang sudah ada.

## Pemeriksaan

- Build Ant `clean jar`: **BUILD SUCCESSFUL**.
- Versi bytecode kelas hasil build: **61 (Java 17)**.
- Pemeriksaan ini membuktikan source berhasil dikompilasi. Pengujian manual seluruh alur permainan tetap perlu dilakukan di komputer pengguna melalui NetBeans.

## Belum diselesaikan

Tahap 1 belum berarti seluruh panduan dosen terpenuhi. Pekerjaan berikutnya masih diperlukan:

- Polimorfisme yang benar-benar digunakan dalam pemrosesan koleksi objek.
- Generic collection `List` dan `Map`, serta pengurutan/penyaringan dengan `Comparator` atau lambda.
- Custom exception induk dan minimal tiga turunannya.
- Refactoring MVC dan design pattern yang beralasan.
- Game loop pada thread terpisah yang dapat dihentikan dengan aman.
- MySQL/JDBC/DAO untuk profil pemain dan leaderboard.
- Save/load permainan berbasis berkas.
- Dua tingkat kesulitan atau dua level.
- Minimal lima pengujian JUnit, dokumentasi, SQL, dan rilis JAR.

## Atribusi AI

AI digunakan untuk membantu merancang abstraksi `GameObject` dan `Collidable`, memperbarui deklarasi kelas `Character` dan `InteractableObject`, serta menyusun dokumentasi perubahan. Pemilik proyek tetap perlu memahami dan menguji kode sebelum dipresentasikan.


## Tahap 2 - Generic dan Collection

- Ditambahkan `GameObjectCollection<T extends GameObject>` sebagai koleksi generik.
- Koleksi menggunakan `Map<String, T>` untuk indeks objek berdasarkan nama dan `List<T>` sebagai snapshot berurutan.
- Pengurutan menggunakan `Comparator.comparing(...)` dan penyaringan menggunakan lambda `Predicate`.
- Room1 sampai Room4 mendaftarkan objek interaktif yang sudah ada ke koleksi generik; urutan asli tetap dipertahankan oleh `LinkedHashMap`.
- Getter daftar objek mengembalikan snapshot tidak dapat dimodifikasi agar daftar internal tidak diubah dari luar.
- Fitur, koordinat, deskripsi, dan alur permainan tidak diubah.

Catatan: tahap ini memerlukan uji jalannya permainan secara manual di NetBeans untuk memastikan seluruh interaksi empat ruangan tetap sama.


## Tahap 3 - Polimorfisme dan Custom Exception

- Ditambahkan `GameObjectCollisionService` untuk mencari objek yang berada dalam jarak interaksi.
- Layanan menerima koleksi bertipe generik dengan batas `T extends GameObject` dan menggunakan `getBounds()` dari kelas induk abstrak. Implementasi `getBounds()` milik objek aktual dipanggil secara polimorfik.
- Deteksi objek terdekat pada `GamePanel` dialihkan ke layanan tersebut dengan margin 35 piksel, sama seperti perilaku sebelumnya pada `InteractableObject.isNear`.
- Ditambahkan `GameException` sebagai induk exception buatan sendiri dan tiga turunan: `InvalidObjectKeyException`, `InvalidGameObjectException`, serta `InvalidCollisionAreaException`.
- `GameObjectCollection` sekarang menggunakan exception khusus ketika menerima kunci kosong atau objek null.
- Layanan collision menggunakan `InvalidCollisionAreaException` untuk argumen pemeriksaan yang tidak valid.
- Tidak ada penggunaan `instanceof` dalam pemrosesan koleksi objek.

Catatan: exception dibuat sebagai turunan `RuntimeException` agar pemanggil lama tidak perlu mengubah seluruh tanda tangan method; pesan tetap spesifik dan dapat ditangani oleh lapisan GUI. Build tidak menggantikan pengujian manual seluruh interaksi.

### Atribusi AI Tahap 3
AI membantu merancang `GameObjectCollisionService`, hierarki `GameException`, serta menghubungkan layanan pencarian objek dengan `GamePanel` dan validasi koleksi.
