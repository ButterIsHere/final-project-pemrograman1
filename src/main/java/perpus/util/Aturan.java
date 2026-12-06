package perpus.util;

/** Aturan bisnis - ubah di sini bila dosen/kelompok menetapkan angka lain. */
public final class Aturan {
    private Aturan() {}
    public static final int LAMA_PINJAM_HARI = 7;
    public static final int MAKS_BUKU_AKTIF = 3;
    public static final int MAKS_PERPANJANGAN = 2;
    public static final int DURASI_PERPANJANGAN_HARI = 7;
    public static final int DENDA_TERLAMBAT_PER_HARI = 1_000;   // rupiah
}
