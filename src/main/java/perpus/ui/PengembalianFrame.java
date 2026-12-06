package perpus.ui;

import perpus.Session;
import perpus.service.Service;
import perpus.util.Sql;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

/** Pengembalian + denda & kerusakan (fase 4 flowchart). */
public class PengembalianFrame extends BaseFrame {
    private final JTextField cari = new JTextField(18), denda = new JTextField("0", 10);
    private final JComboBox<String> kondisi = new JComboBox<>(new String[]{"BAIK", "RUSAK", "HILANG"});
    private final javax.swing.table.DefaultTableModel model = Ui.model("No", "ID Anggota", "Anggota", "Judul", "Jatuh Tempo", "Telat (hari)");
    private final JTable table = new JTable(model);

    public PengembalianFrame(Session s) {
        super("Transaksi Pengembalian", 780, 460);
        setLayout(new BorderLayout());
        var top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        var btnCari = new JButton("Cari");
        top.add(new JLabel("Cari anggota/judul/no:")); top.add(cari); top.add(btnCari);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        var bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        var proses = new JButton("Proses");
        bottom.add(new JLabel("Kondisi:")); bottom.add(kondisi);
        bottom.add(new JLabel("Denda rusak/ganti rugi hilang (Rp):")); bottom.add(denda); bottom.add(proses);
        add(bottom, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> load()); cari.addActionListener(e -> load());
        proses.addActionListener(e -> {
            Integer id = Ui.selectedId(table, "Pilih peminjaman di tabel dulu.", this);
            if (id == null) return;
            try {
                int nominal = Ui.toInt(denda.getText(), "Denda");
                String k = (String) kondisi.getSelectedItem();
                if ("HILANG".equals(k)) { Service.laporHilang(id, nominal, s.idAkun()); Ui.info(this, "Dicatat hilang. Denda ganti rugi Rp" + nominal + "."); }
                else Ui.info(this, Service.kembalikan(id, "RUSAK".equals(k), nominal, s.idAkun()));
                denda.setText("0"); load();
            } catch (Exception ex) { Ui.error(this, ex); }
        });
        load();
    }

    private void load() {
        try {
            String k = "%" + cari.getText().trim() + "%";
            Ui.fill(model, Sql.rows("""
                SELECT p.id_peminjaman, a.id_anggota, a.nama_anggota, b.judul, p.tgl_harus_kembali,
                       GREATEST(DATEDIFF(?, p.tgl_harus_kembali), 0)
                FROM peminjaman p JOIN anggota a ON a.id_anggota=p.id_anggota JOIN buku b ON b.id_buku=p.id_buku
                WHERE p.status IN ('DIPINJAM','DIPERPANJANG')
                  AND (a.nama_anggota LIKE ? OR b.judul LIKE ? OR CAST(p.id_peminjaman AS CHAR) LIKE ?)
                ORDER BY p.tgl_harus_kembali""", LocalDate.now(), k, k, k));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
}
