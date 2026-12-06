package perpus.service;

/** Pelanggaran aturan bisnis (pesan aman ditampilkan ke pengguna). */
public class AturanException extends Exception {
    public AturanException(String msg) { super(msg); }
}
