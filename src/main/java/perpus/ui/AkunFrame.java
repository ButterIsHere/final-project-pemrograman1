package perpus.ui;

import perpus.util.Passwords;
import perpus.util.Sql;
import javax.swing.*;
import java.awt.*;

/** Admin membuat akun staf (setara form User Account di modul 19, tetapi memakai kolom role). */
public class AkunFrame extends BaseFrame {
    private final JTextField username = new JTextField(), nama = new JTextField();
    private final JPasswordField pw = new JPasswordField();
    private final JComboBox<String> role = new JComboBox<>(new String[]{"PETUGAS", "ADMIN"});
    private final javax.swing.table.DefaultTableModel model = Ui.model("ID", "Username", "Nama", "Role", "Aktif");
    private final JTable table = new JTable(model);

    public AkunFrame() {
        super("Akun Staf", 600, 460);
        setLayout(new BorderLayout());
        add(new JScrollPane(table), BorderLayout.CENTER);
        var form = new JPanel(new GridBagLayout());
        Ui.row(form, 0, "Username", username); Ui.row(form, 1, "Nama", nama); Ui.row(form, 2, "Password", pw); Ui.row(form, 3, "Role", role);
        var buat = new JButton("Buat akun"); var toggle = new JButton("Aktif/Nonaktif terpilih");
        var south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER); south.add(Ui.buttons(buat, toggle), BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
        buat.addActionListener(e -> {
            try {
                String u = Ui.req(username.getText(), "Username"); String n = Ui.req(nama.getText(), "Nama");
                if (pw.getPassword().length < 6) throw new perpus.service.AturanException("Password minimal 6 karakter.");
                Sql.update("INSERT INTO akun (username,password_hash,nama,role) VALUES (?,?,?,?)", u, Passwords.hash(pw.getPassword()), n, role.getSelectedItem());
                username.setText(""); nama.setText(""); pw.setText(""); load();
            } catch (java.sql.SQLIntegrityConstraintViolationException ex) { Ui.error(this, new Exception("Username sudah dipakai."));
            } catch (Exception ex) { Ui.error(this, ex); }
        });
        toggle.addActionListener(e -> {
            Integer id = Ui.selectedId(table, "Pilih akun di tabel dulu.", this);
            if (id == null) return;
            try { Sql.update("UPDATE akun SET aktif = 1 - aktif WHERE id_akun=?", id); load(); } catch (Exception ex) { Ui.error(this, ex); }
        });
        load();
    }

    private void load() {
        try { Ui.fill(model, Sql.rows("SELECT id_akun,username,nama,role,IF(aktif=1,'Ya','Tidak') FROM akun WHERE role<>'ANGGOTA' ORDER BY id_akun")); }
        catch (Exception ex) { Ui.error(this, ex); }
    }
}
