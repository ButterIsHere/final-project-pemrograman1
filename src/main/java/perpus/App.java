package perpus;

import perpus.ui.LoginDialog;
import perpus.ui.MainFrame;
import perpus.util.*;
import javax.swing.*;

public final class App {
    private App() {}

    public static void main(String[] args) {
        // Seluruh GUI dibuat di Event Dispatch Thread (di modul dibuat langsung di main - kurang tepat).
        SwingUtilities.invokeLater(App::start);
    }

    private static void start() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        try {
            buatAdminAwal();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, """
                Tidak bisa terhubung ke database.
                Cek: MySQL menyala? db.properties benar? schema.sql sudah dijalankan?

                Detail: %s""".formatted(ex.getMessage()), "Koneksi gagal", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        tampilkanLogin();
    }

    private static void tampilkanLogin() {
        var dlg = new LoginDialog(null);
        dlg.setVisible(true);                 // modal: lanjut setelah dialog ditutup
        Session s = dlg.getResult();
        if (s == null) { System.exit(0); return; }
        var main = new MainFrame(s);
        main.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { if (main.isLogout()) tampilkanLogin(); }
        });
        main.setVisible(true);
    }

    /** Saat tabel akun masih kosong: buat admin/admin123 (SEGERA ganti/buat akun lain). */
    private static void buatAdminAwal() throws Exception {
        try (var c = Db.open()) {
            if (Sql.count(c, "SELECT COUNT(*) FROM akun") == 0) {
                Sql.insert(c, "INSERT INTO akun (username,password_hash,nama,role) VALUES ('admin',?,'Administrator','ADMIN')",
                        Passwords.hash("admin123".toCharArray()));
                JOptionPane.showMessageDialog(null, "Akun awal dibuat:\nusername: admin\npassword: admin123\nSegera buat akun staf lain.");
            }
        }
    }
}
