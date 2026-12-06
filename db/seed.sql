-- Data contoh (opsional). Akun admin dibuat otomatis oleh aplikasi saat pertama kali dijalankan.
USE perpustakaan;
INSERT INTO buku (judul, pengarang, penerbit, tahun_terbit, jumlah_copy, jumlah_tersedia) VALUES
 ('Pemrograman Java Dasar','Bambang Hariyanto','Informatika',2007,3,3),
 ('Panduan Mudah Mengenal Bahasa Java','Eko Priyo Utomo','Yrama Widya',2009,2,2),
 ('Pemrograman Database Java & MySQL','Supriyatno','Mediakita',2010,2,2),
 ('Basis Data','Fathansyah','Informatika',2015,4,4);
INSERT INTO anggota (nama_anggota,no_telepon,email,alamat,tgl_daftar) VALUES
 ('Budi Santoso','081200000001','budi@example.com','Pamulang',CURDATE()),
 ('Siti Aminah','081200000002','siti@example.com','Ciputat',CURDATE());
