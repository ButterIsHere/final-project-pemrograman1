package perpus.ui;

import perpus.service.Service;
import perpus.util.Sql;
import javax.swing.*;
import java.awt.*;

public class BlacklistFrame extends BaseFrame {
    private final JTextField idAnggota = new JTextField(6), alasan = new JTextField(24);
    private final javax.swing.table.DefaultTableModel model = Ui.model("ID", "ID Anggota", "Nama", "Tanggal", "Alasan", "Aktif");
    private final JTable table = new JTable(model);

    public BlacklistFrame() {
        super("Blacklist Anggota", 760, 420);
        setLayout(new BorderLayout());
        var top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        var tambah = new JButton("Blacklist"); var cabut = new JButton("Cabut blacklist terpilih");
        top.add(new JLabel("ID Anggota:")); top.add(idAnggota); top.add(new JLabel("Alasan:")); top.add(alasan); top.add(tambah); top.add(cabut);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        tambah.addActionListener(e -> {
            try { Service.blacklist(Ui.toInt(idAnggota.getText(), "ID Anggota"), Ui.req(alasan.getText(), "Alasan")); alasan.setText(""); load(); }
            catch (Exception ex) { Ui.error(this, ex); }
        });
        cabut.addActionListener(e -> {
            Integer id = Ui.selectedId(table, "Pilih baris di tabel dulu.", this);
            if (id == null) return;
            try { Service.cabutBlacklist(id); load(); } catch (Exception ex) { Ui.error(this, ex); }
        });
        load();
    }

    private void load() {
        try {
            Ui.fill(model, Sql.rows("""
                SELECT b.id_blacklist, a.id_anggota, a.nama_anggota, b.tgl_blacklist, b.alasan, IF(b.status_aktif=1,'Ya','Tidak')
                FROM blacklist b JOIN anggota a ON a.id_anggota=b.id_anggota ORDER BY b.id_blacklist DESC"""));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
}
