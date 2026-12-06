package perpus.ui;

import perpus.util.Sql;
import javax.swing.*;
import java.awt.*;

/** Master data buku + pencarian (use case "Search"). readOnly = tampilan katalog untuk anggota. */
public class BukuFrame extends BaseFrame {
    private final JTextField id = new JTextField(), judul = new JTextField(), pengarang = new JTextField(),
            penerbit = new JTextField(), tahun = new JTextField(), copy = new JTextField(), cari = new JTextField(20);
    private final javax.swing.table.DefaultTableModel model =
            Ui.model("ID", "Judul", "Pengarang", "Penerbit", "Tahun", "Copy", "Tersedia");
    private final JTable table = new JTable(model);

    public BukuFrame(boolean readOnly) {
        super(readOnly ? "Katalog Buku" : "Master Data Buku", 760, 520);
        setLayout(new BorderLayout());

        var top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        var btnCari = new JButton("Cari");
        top.add(new JLabel("Cari judul/pengarang:")); top.add(cari); top.add(btnCari);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        btnCari.addActionListener(e -> load());
        cari.addActionListener(e -> load());

        if (!readOnly) {
            id.setEditable(false);
            var form = new JPanel(new GridBagLayout());
            Ui.row(form, 0, "ID", id); Ui.row(form, 1, "Judul", judul); Ui.row(form, 2, "Pengarang", pengarang);
            Ui.row(form, 3, "Penerbit", penerbit); Ui.row(form, 4, "Tahun terbit", tahun); Ui.row(form, 5, "Jumlah copy", copy);
            var simpan = new JButton("Simpan"); var hapus = new JButton("Hapus"); var baru = new JButton("Baru");
            var south = new JPanel(new BorderLayout());
            south.add(form, BorderLayout.CENTER); south.add(Ui.buttons(simpan, hapus, baru), BorderLayout.SOUTH);
            add(south, BorderLayout.SOUTH);
            simpan.addActionListener(e -> simpan());
            hapus.addActionListener(e -> hapus());
            baru.addActionListener(e -> clear());
            table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) pilih(); });
        }
        load();
    }

    private void load() {
        try {
            String k = "%" + cari.getText().trim() + "%";
            Ui.fill(model, Sql.rows("SELECT id_buku,judul,pengarang,penerbit,tahun_terbit,jumlah_copy,jumlah_tersedia FROM buku WHERE judul LIKE ? OR pengarang LIKE ? ORDER BY judul", k, k));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
    private void pilih() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        id.setText(str(r, 0)); judul.setText(str(r, 1)); pengarang.setText(str(r, 2));
        penerbit.setText(str(r, 3)); tahun.setText(str(r, 4)); copy.setText(str(r, 5));
    }
    private String str(int r, int c) { Object o = table.getValueAt(r, c); return o == null ? "" : o.toString(); }
    private void clear() { id.setText(""); judul.setText(""); pengarang.setText(""); penerbit.setText(""); tahun.setText(""); copy.setText(""); table.clearSelection(); }

    private void simpan() {
        try {
            String j = Ui.req(judul.getText(), "Judul");
            int n = Ui.toInt(copy.getText(), "Jumlah copy");
            Integer th = tahun.getText().isBlank() ? null : Ui.toInt(tahun.getText(), "Tahun terbit");
            if (n < 1) throw new perpus.service.AturanException("Jumlah copy minimal 1.");
            if (id.getText().isBlank()) {
                Sql.update("INSERT INTO buku (judul,pengarang,penerbit,tahun_terbit,jumlah_copy,jumlah_tersedia) VALUES (?,?,?,?,?,?)",
                        j, pengarang.getText().trim(), penerbit.getText().trim(), th, n, n);
            } else {
                int idb = Integer.parseInt(id.getText());
                // urutan SET penting: jumlah_tersedia memakai jumlah_copy LAMA (MySQL mengevaluasi kiri ke kanan)
                Sql.update("UPDATE buku SET judul=?,pengarang=?,penerbit=?,tahun_terbit=?, jumlah_tersedia=jumlah_tersedia+(?-jumlah_copy), jumlah_copy=? WHERE id_buku=?",
                        j, pengarang.getText().trim(), penerbit.getText().trim(), th, n, n, idb);
            }
            clear(); load();
        } catch (java.sql.SQLException ex) {
            Ui.error(this, new Exception("Gagal menyimpan (jumlah copy tidak boleh lebih kecil dari buku yang sedang dipinjam): " + ex.getMessage()));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
    private void hapus() {
        if (id.getText().isBlank()) { Ui.info(this, "Pilih buku di tabel dulu."); return; }
        if (JOptionPane.showConfirmDialog(this, "Hapus buku ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { Sql.update("DELETE FROM buku WHERE id_buku=?", Integer.parseInt(id.getText())); clear(); load(); }
        catch (java.sql.SQLIntegrityConstraintViolationException ex) { Ui.error(this, new Exception("Buku masih punya riwayat peminjaman, tidak bisa dihapus.")); }
        catch (Exception ex) { Ui.error(this, ex); }
    }
}
