# Cara Menjalankan Sistem Perpustakaan (Windows)

## Kebutuhan
- **JDK 27** (https://jdk.java.net/). Tambahkan folder `bin`-nya ke `PATH`.
- **Laragon** dengan **MySQL 8.4** (pilih MySQL, bukan MariaDB): https://laragon.org
- Driver MySQL sudah disertakan di folder `lib\`. Tidak perlu memasang apa pun lagi (tanpa Maven).

Cek di Command Prompt baru:
```
javac -version
```
Harus menampilkan versi 27.

## 1. Database

1. Buka Laragon, klik **Start All**.
2. Klik **Terminal**, pindah ke folder proyek, lalu jalankan:
```
cd /d C:\laragon\www\perpustakaan
mysql -uroot < db\schema.sql
mysql -uroot < db\seed.sql
```
(Ganti path sesuai lokasi proyek. Jalankan `seed.sql` hanya sekali.)

## 2. Jalankan

Klik dua kali **`run.bat`**.

Run pertama membuat `db.properties` lalu berhenti. Buka berkas itu dan pastikan:
```
db.user=root
db.password=
```
(Password Laragon biasanya kosong.) Klik dua kali `run.bat` lagi. Skrip meng-compile kode otomatis, lalu aplikasi terbuka.

Compile ulang setelah kode diubah: `run.bat --build`.

## 3. Login
`admin` / `admin123`

## Menjalankan manual (tanpa run.bat)
Dari folder proyek:
```
mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac --release 27 -encoding UTF-8 -d out @sources.txt
java -cp "out;lib\*" perpus.App
```

## Masalah umum
| Pesan | Solusi |
|---|---|
| `Java terdeteksi versi N` | JDK aktif bukan 27. Periksa `JAVA_HOME` dan `PATH` |
| `JDK tidak ditemukan` | Pasang JDK (bukan JRE), tambahkan `bin` ke `PATH`, buka terminal baru |
| `Driver tidak ada di lib\` | Letakkan `mysql-connector-j-9.7.0.jar` di folder `lib\` |
| `No suitable driver` | Jalankan lewat `run.bat`, atau pastikan `-cp "out;lib\*"` |
| `Unknown database 'perpustakaan'` | Jalankan `schema.sql` (langkah 1) |
| `Access denied for user 'root'` | Isi `db.password` di `db.properties` sesuai password MySQL Laragon |
| `Communications link failure` | MySQL di Laragon belum Start |
