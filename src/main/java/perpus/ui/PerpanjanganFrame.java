package perpus.ui;

import perpus.Session;
import perpus.service.Service;
import perpus.util.Sql;
import javax.swing.*;
import java.awt.*;

/** Perpanjangan. Staf melihat semua pinjaman aktif; anggota hanya miliknya ("Pinjaman Saya"). */
public class PerpanjanganFrame extends BaseFrame {
    private final Session s;
    private final javax.swing.table.DefaultTableModel model = Ui.model("No", "Anggota", "Judul", "Jatuh Tempo", "Status", "Sudah diperpanjang");
    private final JTable table = new JTable(model);

    public PerpanjanganFrame(Session s) {
        super(s.isStaff() ? "Perpanjangan" : "Pinjaman Saya", 760, 420);
        this.s = s;
        setLayout(new BorderLayout());
        add(new JScrollPane(table), BorderLayout.CENTER);
        var perpanjang = new JButton("Perpanjang"); var segarkan = new JButton("Segarkan");
        add(Ui.buttons(perpanjang, segarkan), BorderLayout.SOUTH);
        segarkan.addActionListener(e -> load());
        perpanjang.addActionListener(e -> {
            Integer id = Ui.selectedId(table, "Pilih peminjaman di tabel dulu.", this);
            if (id == null) return;
            try {
                var baru = Service.perpanjang(id, s.isStaff() ? null : s.idAnggota(), s.isStaff() ? s.idAkun() : null);
                Ui.info(this, "Berhasil. Jatuh tempo baru: " + baru); load();
            } catch (Exception ex) { Ui.error(this, ex); }
        });
        load();
    }

    private void load() {
        try {
            String sql = """
                SELECT p.id_peminjaman, a.nama_anggota, b.judul, p.tgl_harus_kembali, p.status,
                       (SELECT COUNT(*) FROM perpanjangan x WHERE x.id_peminjaman=p.id_peminjaman)
                FROM peminjaman p JOIN anggota a ON a.id_anggota=p.id_anggota JOIN buku b ON b.id_buku=p.id_buku
                WHERE p.status IN ('DIPINJAM','DIPERPANJANG')""";
            Ui.fill(model, s.isStaff() ? Sql.rows(sql + " ORDER BY p.tgl_harus_kembali")
                                       : Sql.rows(sql + " AND p.id_anggota=? ORDER BY p.tgl_harus_kembali", s.idAnggota()));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
}
