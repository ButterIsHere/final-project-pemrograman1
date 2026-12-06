package perpus.service;

import perpus.util.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Operasi transaksi. Tiap method = 1 transaksi DB (semua berhasil atau di-rollback). */
public final class Service {
    private Service() {}

    @FunctionalInterface private interface Tx<T> { T run(Connection c) throws Exception; }

    private static <T> T tx(Tx<T> body) throws Exception {
        try (Connection c = Db.open()) {
            c.setAutoCommit(false);
            try { T r = body.run(c); c.commit(); return r; }
            catch (Exception e) { c.rollback(); throw e; }
        }
    }

    private static void log(Connection c, int idPjm, Integer petugas, String ket, String sebelum, String sesudah) throws SQLException {
        Sql.update(c, "INSERT INTO log_peminjaman (id_peminjaman,id_petugas,keterangan,status_sebelumnya,status_sesudahnya) VALUES (?,?,?,?,?)",
                idPjm, petugas, ket, sebelum, sesudah);
    }

    private static void cekBolehTransaksi(Connection c, int idAnggota) throws Exception {
        Object st = Sql.scalar(c, "SELECT status FROM anggota WHERE id_anggota=?", idAnggota);
        if (st == null) throw new AturanException("Anggota tidak ditemukan.");
        if (!"AKTIF".equals(st.toString())) throw new AturanException("Anggota tidak aktif.");
        if (Sql.count(c, "SELECT COUNT(*) FROM blacklist WHERE id_anggota=? AND status_aktif=1", idAnggota) > 0)
            throw new AturanException("Anggota sedang di-blacklist.");
        if (Sql.count(c, """
                SELECT COUNT(*) FROM denda d JOIN peminjaman p ON p.id_peminjaman=d.id_peminjaman
                WHERE p.id_anggota=? AND d.status_pembayaran='BELUM_LUNAS'""", idAnggota) > 0)
            throw new AturanException("Masih ada denda belum lunas. Lunasi dulu.");
    }

    public static int pinjam(int idAnggota, int idBuku, int idPetugas) throws Exception {
        return tx(c -> {
            cekBolehTransaksi(c, idAnggota);
            if (Sql.count(c, "SELECT COUNT(*) FROM peminjaman WHERE id_anggota=? AND status IN ('DIPINJAM','DIPERPANJANG')", idAnggota)
                    >= Aturan.MAKS_BUKU_AKTIF)
                throw new AturanException("Batas pinjam " + Aturan.MAKS_BUKU_AKTIF + " buku aktif tercapai.");
            Object sisa = Sql.scalar(c, "SELECT jumlah_tersedia FROM buku WHERE id_buku=? FOR UPDATE", idBuku);
            if (sisa == null) throw new AturanException("Buku tidak ditemukan.");
            if (((Number) sisa).intValue() <= 0) throw new AturanException("Stok buku habis.");
            LocalDate hari = LocalDate.now();
            int id = Sql.insert(c, "INSERT INTO peminjaman (id_anggota,id_buku,id_petugas,tgl_pinjam,tgl_harus_kembali,status) VALUES (?,?,?,?,?,'DIPINJAM')",
                    idAnggota, idBuku, idPetugas, hari, hari.plusDays(Aturan.LAMA_PINJAM_HARI));
            Sql.update(c, "UPDATE buku SET jumlah_tersedia=jumlah_tersedia-1 WHERE id_buku=?", idBuku);
            log(c, id, idPetugas, "Peminjaman dibuat", null, "DIPINJAM");
            return id;
        });
    }

    /** @return ringkasan untuk ditampilkan (termasuk denda bila ada). */
    public static String kembalikan(int idPjm, boolean rusak, int dendaRusak, int idPetugas) throws Exception {
        return tx(c -> {
            var r = Sql.rows(c, "SELECT status, tgl_harus_kembali, id_buku FROM peminjaman WHERE id_peminjaman=? FOR UPDATE", idPjm);
            if (r.isEmpty()) throw new AturanException("No. peminjaman tidak ditemukan.");
            String status = r.get(0)[0].toString();
            if (!status.equals("DIPINJAM") && !status.equals("DIPERPANJANG"))
                throw new AturanException("Peminjaman ini sudah selesai (" + status + ").");
            LocalDate jatuhTempo = ((java.sql.Date) r.get(0)[1]).toLocalDate();
            int idBuku = ((Number) r.get(0)[2]).intValue();
            LocalDate hari = LocalDate.now();
            long telat = Math.max(0, ChronoUnit.DAYS.between(jatuhTempo, hari));
            StringBuilder sb = new StringBuilder("Buku dikembalikan.");
            if (telat > 0) {
                int denda = (int) telat * Aturan.DENDA_TERLAMBAT_PER_HARI;
                Sql.insert(c, "INSERT INTO denda (id_peminjaman,jenis,jumlah_denda) VALUES (?,'TERLAMBAT',?)", idPjm, denda);
                sb.append("\nTerlambat ").append(telat).append(" hari, denda Rp").append(denda).append('.');
            }
            if (rusak) {
                if (dendaRusak <= 0) throw new AturanException("Isi nominal denda kerusakan (> 0).");
                Sql.insert(c, "INSERT INTO denda (id_peminjaman,jenis,jumlah_denda) VALUES (?,'RUSAK',?)", idPjm, dendaRusak);
                sb.append("\nBuku rusak, denda Rp").append(dendaRusak).append('.');
            }
            Sql.update(c, "UPDATE peminjaman SET status='DIKEMBALIKAN', tgl_kembali=?, kondisi_kembali=? WHERE id_peminjaman=?",
                    hari, rusak ? "RUSAK" : "BAIK", idPjm);
            Sql.update(c, "UPDATE buku SET jumlah_tersedia=jumlah_tersedia+1 WHERE id_buku=?", idBuku);
            log(c, idPjm, idPetugas, "Dikembalikan, kondisi " + (rusak ? "rusak" : "baik"), status, "DIKEMBALIKAN");
            return sb.toString();
        });
    }

    public static void laporHilang(int idPjm, int dendaHilang, int idPetugas) throws Exception {
        tx(c -> {
            if (dendaHilang <= 0) throw new AturanException("Isi nominal ganti rugi (> 0).");
            var r = Sql.rows(c, "SELECT status, id_buku FROM peminjaman WHERE id_peminjaman=? FOR UPDATE", idPjm);
            if (r.isEmpty()) throw new AturanException("No. peminjaman tidak ditemukan.");
            String status = r.get(0)[0].toString();
            if (!status.equals("DIPINJAM") && !status.equals("DIPERPANJANG"))
                throw new AturanException("Peminjaman ini sudah selesai (" + status + ").");
            int idBuku = ((Number) r.get(0)[1]).intValue();
            Sql.insert(c, "INSERT INTO denda (id_peminjaman,jenis,jumlah_denda) VALUES (?,'HILANG',?)", idPjm, dendaHilang);
            Sql.update(c, "UPDATE peminjaman SET status='HILANG' WHERE id_peminjaman=?", idPjm);
            // stok tersedia sudah berkurang saat dipinjam; total copy ikut berkurang karena fisik hilang
            Sql.update(c, "UPDATE buku SET jumlah_copy=jumlah_copy-1 WHERE id_buku=?", idBuku);
            log(c, idPjm, idPetugas, "Dilaporkan hilang", status, "HILANG");
            return null;
        });
    }

    /** @param idAnggotaPemilik bila tidak null, peminjaman harus milik anggota ini (dipakai saat anggota memperpanjang sendiri). */
    public static LocalDate perpanjang(int idPjm, Integer idAnggotaPemilik, Integer idPetugas) throws Exception {
        return tx(c -> {
            var r = Sql.rows(c, "SELECT status, tgl_harus_kembali, id_anggota FROM peminjaman WHERE id_peminjaman=? FOR UPDATE", idPjm);
            if (r.isEmpty()) throw new AturanException("No. peminjaman tidak ditemukan.");
            String status = r.get(0)[0].toString();
            LocalDate jatuhTempo = ((java.sql.Date) r.get(0)[1]).toLocalDate();
            int idAnggota = ((Number) r.get(0)[2]).intValue();
            if (idAnggotaPemilik != null && idAnggotaPemilik != idAnggota)
                throw new AturanException("Peminjaman ini bukan milik Anda.");
            if (!status.equals("DIPINJAM") && !status.equals("DIPERPANJANG"))
                throw new AturanException("Peminjaman ini sudah selesai.");
            if (jatuhTempo.isBefore(LocalDate.now()))
                throw new AturanException("Sudah lewat jatuh tempo, tidak bisa diperpanjang. Kembalikan buku.");
            if (Sql.count(c, "SELECT COUNT(*) FROM perpanjangan WHERE id_peminjaman=?", idPjm) >= Aturan.MAKS_PERPANJANGAN)
                throw new AturanException("Batas perpanjangan " + Aturan.MAKS_PERPANJANGAN + "x tercapai.");
            cekBolehTransaksi(c, idAnggota);
            LocalDate baru = jatuhTempo.plusDays(Aturan.DURASI_PERPANJANGAN_HARI);
            int idPerp = Sql.insert(c, "INSERT INTO perpanjangan (id_peminjaman,tgl_perpanjangan,durasi_hari,tgl_baru_kembali) VALUES (?,?,?,?)",
                    idPjm, LocalDate.now(), Aturan.DURASI_PERPANJANGAN_HARI, baru);
            Sql.update(c, "UPDATE peminjaman SET tgl_harus_kembali=?, status='DIPERPANJANG' WHERE id_peminjaman=?", baru, idPjm);
            Sql.update(c, "INSERT INTO log_perpanjangan (id_perpanjangan,keterangan) VALUES (?,?)", idPerp, "Diperpanjang sampai " + baru);
            log(c, idPjm, idPetugas, "Diperpanjang sampai " + baru, status, "DIPERPANJANG");
            return baru;
        });
    }

    public static void bayarDenda(int idDenda) throws Exception {
        tx(c -> {
            int n = Sql.update(c, "UPDATE denda SET status_pembayaran='LUNAS', tgl_bayar=? WHERE id_denda=? AND status_pembayaran='BELUM_LUNAS'",
                    LocalDate.now(), idDenda);
            if (n == 0) throw new AturanException("Denda tidak ditemukan atau sudah lunas.");
            return null;
        });
    }

    public static void blacklist(int idAnggota, String alasan) throws Exception {
        tx(c -> {
            if (Sql.count(c, "SELECT COUNT(*) FROM anggota WHERE id_anggota=?", idAnggota) == 0)
                throw new AturanException("Anggota tidak ditemukan.");
            if (Sql.count(c, "SELECT COUNT(*) FROM blacklist WHERE id_anggota=? AND status_aktif=1", idAnggota) > 0)
                throw new AturanException("Anggota sudah di-blacklist.");
            Sql.insert(c, "INSERT INTO blacklist (id_anggota,tgl_blacklist,alasan) VALUES (?,?,?)", idAnggota, LocalDate.now(), alasan);
            return null;
        });
    }

    public static void cabutBlacklist(int idBlacklist) throws Exception {
        tx(c -> { Sql.update(c, "UPDATE blacklist SET status_aktif=0 WHERE id_blacklist=?", idBlacklist); return null; });
    }

    /** Dipakai layar Daftar (anggota mendaftar sendiri): buat anggota + akun dalam satu transaksi. */
    public static void daftarAnggota(String nama, String telp, String email, String alamat, String username, char[] pw) throws Exception {
        tx(c -> {
            if (Sql.count(c, "SELECT COUNT(*) FROM akun WHERE username=?", username) > 0)
                throw new AturanException("Username sudah dipakai.");
            int idA = Sql.insert(c, "INSERT INTO anggota (nama_anggota,no_telepon,email,alamat,tgl_daftar) VALUES (?,?,?,?,?)",
                    nama, telp, email.isBlank() ? null : email, alamat, LocalDate.now());
            Sql.insert(c, "INSERT INTO akun (username,password_hash,nama,role,id_anggota) VALUES (?,?,?,'ANGGOTA',?)",
                    username, Passwords.hash(pw), nama, idA);
            return null;
        });
    }
}
