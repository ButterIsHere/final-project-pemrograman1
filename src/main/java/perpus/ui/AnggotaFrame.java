package perpus.ui;

import perpus.util.Sql;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AnggotaFrame extends BaseFrame {
    private final JTextField id = new JTextField(), nama = new JTextField(), telp = new JTextField(),
            email = new JTextField(), alamat = new JTextField(), cari = new JTextField(20);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"AKTIF", "NONAKTIF"});
    private final javax.swing.table.DefaultTableModel model = Ui.model("ID", "Nama", "Telepon", "Email", "Alamat", "Tgl Daftar", "Status");
    private final JTable table = new JTable(model);

    public AnggotaFrame() {
        super("Master Data Anggota", 760, 520);
        setLayout(new BorderLayout());
        var top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        var btnCari = new JButton("Cari");
        top.add(new JLabel("Cari nama/email:")); top.add(cari); top.add(btnCari);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        id.setEditable(false);
        var form = new JPanel(new GridBagLayout());
        Ui.row(form, 0, "ID", id); Ui.row(form, 1, "Nama", nama); Ui.row(form, 2, "No. telepon", telp);
        Ui.row(form, 3, "Email", email); Ui.row(form, 4, "Alamat", alamat); Ui.row(form, 5, "Status", status);
        var simpan = new JButton("Simpan"); var hapus = new JButton("Hapus"); var baru = new JButton("Baru");
        var south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER); south.add(Ui.buttons(simpan, hapus, baru), BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> load()); cari.addActionListener(e -> load());
        simpan.addActionListener(e -> simpan()); hapus.addActionListener(e -> hapus()); baru.addActionListener(e -> clear());
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) pilih(); });
        load();
    }

    private String str(int r, int c) { Object o = table.getValueAt(r, c); return o == null ? "" : o.toString(); }
    private void pilih() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        id.setText(str(r, 0)); nama.setText(str(r, 1)); telp.setText(str(r, 2)); email.setText(str(r, 3));
        alamat.setText(str(r, 4)); status.setSelectedItem(str(r, 6));
    }
    private void clear() { id.setText(""); nama.setText(""); telp.setText(""); email.setText(""); alamat.setText(""); status.setSelectedIndex(0); table.clearSelection(); }
    private void load() {
        try {
            String k = "%" + cari.getText().trim() + "%";
            Ui.fill(model, Sql.rows("SELECT id_anggota,nama_anggota,no_telepon,email,alamat,tgl_daftar,status FROM anggota WHERE nama_anggota LIKE ? OR email LIKE ? ORDER BY nama_anggota", k, k));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
    private void simpan() {
        try {
            String n = Ui.req(nama.getText(), "Nama");
            String em = email.getText().isBlank() ? null : email.getText().trim();
            if (id.getText().isBlank()) {
                Sql.update("INSERT INTO anggota (nama_anggota,no_telepon,email,alamat,tgl_daftar,status) VALUES (?,?,?,?,?,?)",
                        n, telp.getText().trim(), em, alamat.getText().trim(), LocalDate.now(), status.getSelectedItem());
            } else {
                Sql.update("UPDATE anggota SET nama_anggota=?,no_telepon=?,email=?,alamat=?,status=? WHERE id_anggota=?",
                        n, telp.getText().trim(), em, alamat.getText().trim(), status.getSelectedItem(), Integer.parseInt(id.getText()));
            }
            clear(); load();
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) { Ui.error(this, new Exception("Email sudah dipakai anggota lain."));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
    private void hapus() {
        if (id.getText().isBlank()) { Ui.info(this, "Pilih anggota di tabel dulu."); return; }
        if (JOptionPane.showConfirmDialog(this, "Hapus anggota ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { Sql.update("DELETE FROM anggota WHERE id_anggota=?", Integer.parseInt(id.getText())); clear(); load(); }
        catch (java.sql.SQLIntegrityConstraintViolationException ex) { Ui.error(this, new Exception("Anggota punya riwayat/akun, tidak bisa dihapus. Ubah status menjadi NONAKTIF.")); }
        catch (Exception ex) { Ui.error(this, ex); }
    }
}
