# Catatan revisi desain & penyesuaian modul

## A. Temuan pada gambar (perlu diputuskan kelompok)

### ERD
1. **Tidak ada tabel/kolom untuk login.** Use case punya Daftar/Login (Anggota & Petugas) tetapi ERD tidak punya password/akun/role. -> ditambah tabel `akun` (username, password_hash, role ADMIN/PETUGAS/ANGGOTA).
2. **`Peminjaman` tidak punya `Tgl_Kembali`** (tanggal kembali sebenarnya) padahal dibutuhkan untuk hitung denda. Tambahan: `tgl_kembali`, `kondisi_kembali`, `id_petugas`.
3. **`Perpanjangan.Id_Anggota` berlebihan dan tanpa garis relasi** di gambar (anggota sudah diketahui lewat Peminjaman). -> dihapus.
4. **`Denda` tidak punya jenis.** Use case "Denda & Kerusakan" butuh `jenis` (TERLAMBAT/RUSAK/HILANG). -> ditambah.
5. **`Buku` hanya `Jumlah_Copy`**; flowchart "Stok tersedia?" butuh stok yang tersedia. -> ditambah `jumlah_tersedia` (dijaga CHECK 0..jumlah_copy).
6. **History/Log Perpanjangan redundan**: tabel `Perpanjangan` sendiri sudah berupa riwayat. Tetap dibuat sesuai gambar, tetapi boleh dibuang jika dosen tidak mewajibkan.
7. Tipe data: tanggal = `DATE`, status = `ENUM`, denda = `INT` rupiah. Penamaan dibuat `snake_case` huruf kecil.
8. Satu baris `Peminjaman` = satu buku (cocok dengan loop "Pinjam lagi?" yang mencetak bukti per buku). Cukup untuk tugas; kalau ingin satu transaksi banyak buku perlu tabel detail.

### Use case
1. **Petugas tidak terhubung ke Search**, padahal petugas harus mencari buku/anggota. Hubungkan.
2. **Tidak ada use case Kelola Buku, Kelola Anggota, Blacklist, Kelola Akun** - padahal ERD punya datanya. Tambahkan.
3. "Daftar / Login" digabung: pisahkan **Login** (semua) dan **Daftar anggota** (di app ini: anggota mendaftar sendiri, petugas juga bisa mendaftarkan).
4. Peran perlu tegas: di desktop app yang realistis, **Peminjaman & Pengembalian dilakukan Petugas**; Anggota: cari buku, lihat pinjaman sendiri, ajukan perpanjangan. Gambar saat ini menggaris Anggota ke Peminjaman/Pengembalian.
5. "Petugas / Admin" digabung; di aplikasi dipisah: ADMIN (akun staf, blacklist) dan PETUGAS (transaksi). Gambarkan atau gabungkan secara sadar.
6. Opsional: «include» Cek Blacklist/Denda pada Peminjaman; «extend» Hitung Denda pada Pengembalian.

### Flowchart
1. **Booking/antrian + notifikasi muncul 3x (fase 1 dan 4) tetapi tidak ada di ERD maupun use case.** Pilih: (a) hapus dari flowchart (disarankan, hemat waktu) atau (b) tambah tabel `reservasi` + use case. Versi starter ini tanpa booking.
2. **Fase 3 "Ada biaya? / Bayar biaya" untuk perpanjangan**: tidak ada kolom biaya di ERD. Hapus diamond ini (perpanjangan gratis, seperti di starter) atau tambah kolom `biaya`.
3. **Fase 3 loop "Pantau lagi" tanpa batas** - tulis aturan di "Boleh diperpanjang?": belum lewat jatuh tempo, maks N kali, tidak ada denda belum lunas, tidak blacklist (di starter N = 2).
4. **Fase 2 loop "Pinjam lagi?" kembali ke "Scan kartu anggota"**; seharusnya kembali ke scan barcode buku saja (anggota sudah teridentifikasi).
5. **Fase 2 "Syarat terpenuhi?" hanya menyebut "lunasi tunggakan"**; sebutkan semua syarat: anggota aktif, tidak blacklist, tidak ada denda belum lunas, batas buku aktif, stok > 0.
6. **Fase 4: denda diasumsikan langsung dibayar.** `Denda.Status_Pembayaran` menunjukkan bisa belum bayar. Tambah cabang "Dibayar sekarang?" -> tidak: status BELUM_LUNAS dan anggota diblokir pinjam (sesuai aturan di atas).
7. **Blacklist tidak pernah dibuat di flowchart.** Tentukan pemicunya (di starter: manual oleh Admin).
8. "Update status buku -> tersedia" tidak berlaku untuk buku **hilang** (stok copy berkurang). Di starter ditangani.
9. "Scan barcode": ERD tidak punya barcode per eksemplar. Di desktop tanpa scanner, input ID manual (starter).

## B. Penyesuaian dari modul ke Java 27

| Di modul | Masalah | Di proyek ini |
|---|---|---|
| `com.mysql.jdbc.Driver`, `mysql-connector-java-5.1.14`, salin jar ke `jre\lib\ext` | Driver lama dihapus; mekanisme `lib\ext` hilang sejak Java 9 | `com.mysql.cj.jdbc.Driver` otomatis terdaftar; Connector/J 9.7.0 (jar di `lib/`) |
| `Class.forName(...)` | Tidak perlu sejak JDBC 4 | dihapus |
| SQL digabung string (`"... '"+Txt.getText()+"'"`) | **SQL injection**, error bila ada tanda `'` | `PreparedStatement` (`util/Sql`) |
| `rset.first()` pada ResultSet default | ResultSet forward-only -> exception | hanya `next()` |
| Koneksi dibuka berulang & tidak ditutup | Kebocoran koneksi | `try-with-resources` |
| Password SHA-256 tanpa salt, `StringBuffer`, `getBytes()` | Lemah / charset implisit | PBKDF2 + salt (`util/Passwords`), `HexFormat` |
| Hak akses di-XOR di string 20 karakter | Rumit & tidak aman | kolom `role` + menu per role |
| `setLayout(null)` + `setBounds` | Rapuh di layar/OS berbeda | `GridBagLayout`/`BorderLayout` |
| GUI dibuat langsung di `main` | Bukan di Event Dispatch Thread | `SwingUtilities.invokeLater` |
| Inner class anonim, `Toolkit` untuk pusatkan jendela | Verbose | lambda, `setLocationRelativeTo(null)` |
| `java.util.Date` + `SimpleDateFormat` | Lama | `java.time.LocalDate` |
| `operatorDipilih == "+"` (modul 17) | Bandingkan String dengan `==` -> bug | gunakan `.equals()` |
| Applet disebut di modul 17 | **Applet API dihapus di Java 26** (JEP 504) | tidak dipakai |
| Nomor nota = tanggal+urut dari `MAX+1` | Rawan bentrok | `AUTO_INCREMENT` |
| Stok dikurangi tanpa transaksi | Data tidak konsisten bila gagal di tengah | satu transaksi + `SELECT ... FOR UPDATE` |

Catatan zona waktu: tanggal dihitung di Java (`LocalDate.now()`), bukan `CURDATE()`, karena MySQL di Docker (UTC) dan Laragon (WIB) bisa berbeda hari.

## C. ERD hasil revisi
```mermaid
erDiagram
  anggota ||--o{ peminjaman : meminjam
  buku ||--o{ peminjaman : dipinjam
  akun ||--o{ peminjaman : melayani
  anggota ||--o| akun : punya
  peminjaman ||--o{ log_peminjaman : dicatat
  peminjaman ||--o{ perpanjangan : diperpanjang
  perpanjangan ||--o{ log_perpanjangan : dicatat
  peminjaman ||--o{ denda : menimbulkan
  anggota ||--o{ blacklist : terkena
```
