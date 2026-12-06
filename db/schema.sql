-- Skema Perpustakaan - MySQL 8.4 LTS (juga jalan di 9.x).
-- Nama tabel/kolom SENGAJA huruf kecil semua: MySQL di Linux/Docker membedakan huruf besar-kecil
-- nama tabel, sedangkan di Windows/Laragon tidak. Huruf kecil semua = aman di kedua OS.
CREATE DATABASE IF NOT EXISTS perpustakaan CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE perpustakaan;

CREATE TABLE IF NOT EXISTS anggota (
  id_anggota    INT AUTO_INCREMENT PRIMARY KEY,
  nama_anggota  VARCHAR(100) NOT NULL,
  no_telepon    VARCHAR(20),
  email         VARCHAR(100) UNIQUE,
  alamat        VARCHAR(255),
  tgl_daftar    DATE NOT NULL,
  status        ENUM('AKTIF','NONAKTIF') NOT NULL DEFAULT 'AKTIF'
) ENGINE=InnoDB;

-- Akun login (pengganti TbUser di modul). ANGGOTA terhubung ke tabel anggota.
CREATE TABLE IF NOT EXISTS akun (
  id_akun        INT AUTO_INCREMENT PRIMARY KEY,
  username       VARCHAR(30) NOT NULL UNIQUE,
  password_hash  VARCHAR(255) NOT NULL,
  nama           VARCHAR(100) NOT NULL,
  role           ENUM('ADMIN','PETUGAS','ANGGOTA') NOT NULL,
  id_anggota     INT NULL UNIQUE,
  aktif          TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_akun_anggota FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS buku (
  id_buku          INT AUTO_INCREMENT PRIMARY KEY,
  judul            VARCHAR(200) NOT NULL,
  pengarang        VARCHAR(100),
  penerbit         VARCHAR(100),
  tahun_terbit     SMALLINT,
  jumlah_copy      INT NOT NULL DEFAULT 1,
  jumlah_tersedia  INT NOT NULL DEFAULT 1,
  CONSTRAINT ck_buku_stok CHECK (jumlah_tersedia >= 0 AND jumlah_tersedia <= jumlah_copy)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS peminjaman (
  id_peminjaman      INT AUTO_INCREMENT PRIMARY KEY,   -- = No_Peminjaman
  id_anggota         INT NOT NULL,
  id_buku            INT NOT NULL,
  id_petugas         INT NOT NULL,
  tgl_pinjam         DATE NOT NULL,
  tgl_harus_kembali  DATE NOT NULL,
  tgl_kembali        DATE NULL,
  kondisi_kembali    ENUM('BAIK','RUSAK') NULL,
  status             ENUM('DIPINJAM','DIPERPANJANG','DIKEMBALIKAN','HILANG') NOT NULL DEFAULT 'DIPINJAM',
  CONSTRAINT fk_pjm_anggota FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota),
  CONSTRAINT fk_pjm_buku    FOREIGN KEY (id_buku)    REFERENCES buku(id_buku),
  CONSTRAINT fk_pjm_petugas FOREIGN KEY (id_petugas) REFERENCES akun(id_akun),
  INDEX idx_pjm_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS log_peminjaman (
  id_log_peminjaman  INT AUTO_INCREMENT PRIMARY KEY,
  id_peminjaman      INT NOT NULL,
  id_petugas         INT NULL,
  tgl_aksi           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  keterangan         VARCHAR(255),
  status_sebelumnya  VARCHAR(20),
  status_sesudahnya  VARCHAR(20),
  CONSTRAINT fk_logpjm FOREIGN KEY (id_peminjaman) REFERENCES peminjaman(id_peminjaman)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS perpanjangan (
  id_perpanjangan    INT AUTO_INCREMENT PRIMARY KEY,   -- = No_Perpanjangan
  id_peminjaman      INT NOT NULL,
  tgl_perpanjangan   DATE NOT NULL,
  durasi_hari        INT NOT NULL,
  tgl_baru_kembali   DATE NOT NULL,
  CONSTRAINT fk_perp_pjm FOREIGN KEY (id_peminjaman) REFERENCES peminjaman(id_peminjaman)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS log_perpanjangan (
  id_log_perpanjangan INT AUTO_INCREMENT PRIMARY KEY,
  id_perpanjangan     INT NOT NULL,
  tgl_aksi            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  keterangan          VARCHAR(255),
  CONSTRAINT fk_logperp FOREIGN KEY (id_perpanjangan) REFERENCES perpanjangan(id_perpanjangan)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS denda (
  id_denda           INT AUTO_INCREMENT PRIMARY KEY,
  id_peminjaman      INT NOT NULL,
  jenis              ENUM('TERLAMBAT','RUSAK','HILANG') NOT NULL,
  jumlah_denda       INT NOT NULL,                      -- rupiah
  tgl_bayar          DATE NULL,
  status_pembayaran  ENUM('BELUM_LUNAS','LUNAS') NOT NULL DEFAULT 'BELUM_LUNAS',
  CONSTRAINT fk_denda_pjm FOREIGN KEY (id_peminjaman) REFERENCES peminjaman(id_peminjaman)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS blacklist (
  id_blacklist   INT AUTO_INCREMENT PRIMARY KEY,
  id_anggota     INT NOT NULL,
  tgl_blacklist  DATE NOT NULL,
  alasan         VARCHAR(255),
  status_aktif   TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_bl_anggota FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota)
) ENGINE=InnoDB;
