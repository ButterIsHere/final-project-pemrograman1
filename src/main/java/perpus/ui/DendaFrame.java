package perpus.ui;

import perpus.service.Service;
import perpus.util.Sql;
import javax.swing.*;
import java.awt.*;

public class DendaFrame extends BaseFrame {
    private final JCheckBox hanyaBelum = new JCheckBox("Hanya belum lunas", true);
    private final javax.swing.table.DefaultTableModel model = Ui.model("ID", "No Pinjam", "Anggota", "Jenis", "Jumlah (Rp)", "Status", "Tgl Bayar");
    private final JTable table = new JTable(model);

    public DendaFrame() {
        super("Denda & Kerusakan", 760, 420);
        setLayout(new BorderLayout());
        var top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        var bayar = new JButton("Tandai Lunas");
        top.add(hanyaBelum); top.add(bayar);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        hanyaBelum.addActionListener(e -> load());
        bayar.addActionListener(e -> {
            Integer id = Ui.selectedId(table, "Pilih denda di tabel dulu.", this);
            if (id == null) return;
            try { Service.bayarDenda(id); load(); } catch (Exception ex) { Ui.error(this, ex); }
        });
        load();
    }

    private void load() {
        try {
            String sql = """
                SELECT d.id_denda, d.id_peminjaman, a.nama_anggota, d.jenis, d.jumlah_denda, d.status_pembayaran, d.tgl_bayar
                FROM denda d JOIN peminjaman p ON p.id_peminjaman=d.id_peminjaman JOIN anggota a ON a.id_anggota=p.id_anggota""";
            Ui.fill(model, Sql.rows(sql + (hanyaBelum.isSelected() ? " WHERE d.status_pembayaran='BELUM_LUNAS'" : "") + " ORDER BY d.id_denda DESC"));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
}
