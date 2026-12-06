# Aplikasi Perpustakaan Desktop (Java 27 + Swing + MySQL)

> **Cara menjalankan cepat:** lihat [docs/CARA-RUNNING.md](docs/CARA-RUNNING.md). Ringkasnya: siapkan database di Laragon, lalu klik dua kali `run.bat`.


Tugas akhir Pemrograman I. GUI Swing (MDI seperti modul 17-19), JDBC ke MySQL, dikompilasi dengan JDK saja (tanpa Maven).

## Versi yang WAJIB sama di seluruh anggota
| Komponen | Versi | Catatan |
|---|---|---|
| JDK | **27** (Temurin/OpenJDK) | Java 27 = rilis non-LTS (Sept 2026), dukungan ~6 bulan. Cukup untuk tugas ini. |
| MySQL | **8.4 LTS** | Pastikan **MySQL, bukan MariaDB** (Laragon membawa keduanya). |
| Connector/J | 9.7.0 | Jar di folder `lib/` (satu-satunya library eksternal). |

## Setup Windows + Laragon (4 anggota)
1. Install JDK 27: `winget install EclipseAdoptium.Temurin.27.JDK` (atur `JAVA_HOME` bila perlu). Cek: `java -version`.
2. Laragon: menu **MySQL > Version** pilih `mysql-8.4` (bukan MariaDB), lalu **Start All**.
3. Buka terminal Laragon / HeidiSQL, jalankan:
   ```
   mysql -u root < db/schema.sql
   mysql -u root < db/seed.sql
   ```
   (password root Laragon default kosong).
4. Salin `db.properties.example` menjadi `db.properties` (user `root`, password kosong).
5. Jalankan: `run.bat` (Windows) / `./run.sh` (Linux) (atau Run `perpus.App` dari IDE).

## Setup Arch Linux + Docker (Anda)
```bash
sudo pacman -S jdk-openjdk docker docker-compose   # pastikan versi JDK = 27: java -version
sudo systemctl enable --now docker && sudo usermod -aG docker $USER   # lalu login ulang
cp .env.example .env
docker compose up -d          # MySQL 8.4 + schema.sql + seed.sql otomatis dimuat saat pertama kali
cp db.properties.example db.properties   # ubah db.password=root
./run.sh
```
- Jangan pakai `jre-openjdk-headless` (tidak punya Swing/AWT). Pakai `jdk-openjdk` atau `jre-openjdk`.
- Bila jdk-openjdk di repo belum 27: pakai `jdk-temurin` (AUR) dan `archlinux-java set`.
- Reset database Docker: `docker compose down -v && docker compose up -d`.

## Login awal
Pertama kali dijalankan, aplikasi membuat `admin` / `admin123`. Anggota bisa mendaftar sendiri lewat tombol **Daftar**.

## Aturan kerja tim (supaya database tidak beda-beda)
- Setiap orang punya database lokal sendiri; **sumber kebenaran skema = `db/schema.sql` di Git**. Ubah struktur tabel? Edit file itu, commit, lalu semua orang jalankan ulang (hapus DB lalu import lagi).
- Jangan commit `db.properties` (sudah di `.gitignore`).
- Nama tabel/kolom huruf kecil semua (MySQL Linux membedakan huruf besar-kecil, Windows tidak).
- Pakai hanya JDK 27 dan **tanpa NetBeans GUI Builder (.form)** - file .form sering bentrok saat merge. GUI di proyek ini ditulis dengan kode.

## Pembagian kode (usulan 5 orang)
`service/Service.java` (aturan transaksi) | `ui/BukuFrame`, `AnggotaFrame` | `ui/PeminjamanFrame`, `PengembalianFrame` | `ui/PerpanjanganFrame`, `DendaFrame` | `ui/LoginDialog`, `AkunFrame`, `BlacklistFrame`, laporan/UI polish.

Lihat `docs/CATATAN-REVISI.md` untuk koreksi ERD / use case / flowchart dan perubahan dari modul.
