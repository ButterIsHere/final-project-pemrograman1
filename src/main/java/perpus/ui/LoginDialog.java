package perpus.ui;

import perpus.Session;
import perpus.service.Service;
import perpus.util.Passwords;
import perpus.util.Sql;
import javax.swing.*;
import java.awt.*;

/** Login + Daftar (use case "Daftar / Login"). Hasil login diambil lewat getResult(). */
public class LoginDialog extends JDialog {
    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);
    private Session result;

    public LoginDialog(Frame owner) {
        super(owner, "Login Perpustakaan", true);
        var form = new JPanel(new GridBagLayout());
        Ui.row(form, 0, "Username", username); Ui.row(form, 1, "Password", password);
        var login = new JButton("Login"); var daftar = new JButton("Daftar anggota baru"); var keluar = new JButton("Keluar");
        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER); add(Ui.buttons(login, daftar, keluar), BorderLayout.SOUTH);
        getRootPane().setDefaultButton(login);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack(); setLocationRelativeTo(null);

        login.addActionListener(e -> doLogin());
        daftar.addActionListener(e -> daftar());
        keluar.addActionListener(e -> dispose());
    }

    public Session getResult() { return result; }

    private void doLogin() {
        try {
            var r = Sql.rows("SELECT id_akun,password_hash,nama,role,id_anggota,aktif FROM akun WHERE username=?", username.getText().trim());
            char[] pw = password.getPassword();
            boolean ok = !r.isEmpty() && Passwords.verify(pw, (String) r.get(0)[1]);
            java.util.Arrays.fill(pw, '\0');
            // pesan sama untuk username salah / password salah (tidak membocorkan username mana yang ada)
            if (!ok || !Boolean.TRUE.equals(r.get(0)[5])) { Ui.error(this, new perpus.service.AturanException("Username atau password salah, atau akun nonaktif.")); return; }
            var x = r.get(0);
            result = new Session(((Number) x[0]).intValue(), username.getText().trim(), (String) x[2], (String) x[3],
                    x[4] == null ? null : ((Number) x[4]).intValue());
            dispose();
        } catch (Exception ex) { Ui.error(this, ex); }
    }

    private void daftar() {
        var nama = new JTextField(18); var telp = new JTextField(); var email = new JTextField(); var alamat = new JTextField();
        var user = new JTextField(); var pw = new JPasswordField();
        var p = new JPanel(new GridBagLayout());
        Ui.row(p, 0, "Nama", nama); Ui.row(p, 1, "No. telepon", telp); Ui.row(p, 2, "Email", email); Ui.row(p, 3, "Alamat", alamat);
        Ui.row(p, 4, "Username", user); Ui.row(p, 5, "Password (min 6)", pw);
        if (JOptionPane.showConfirmDialog(this, p, "Daftar Anggota", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            if (pw.getPassword().length < 6) throw new perpus.service.AturanException("Password minimal 6 karakter.");
            Service.daftarAnggota(Ui.req(nama.getText(), "Nama"), telp.getText().trim(), email.getText().trim(), alamat.getText().trim(),
                    Ui.req(user.getText(), "Username"), pw.getPassword());
            Ui.info(this, "Pendaftaran berhasil. Silakan login.");
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) { Ui.error(this, new Exception("Email sudah terdaftar."));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
}
