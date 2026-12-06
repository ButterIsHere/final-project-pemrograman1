package perpus.ui;

import perpus.Session;
import perpus.service.Service;
import perpus.util.Sql;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

/** Transaksi peminjaman oleh petugas di meja sirkulasi (fase 2 flowchart). */
public class PeminjamanFrame extends BaseFrame {
    private final JTextField idAnggota = new JTextField(8), idBuku = new JTextField(8);
    private final javax.swing.table.DefaultTableModel model = Ui.model("No", "Judul", "Pinjam", "Jatuh Tempo", "Status");
    private final JTable table = new JTable(model);

    public PeminjamanFrame(Session s) {
        super("Transaksi Peminjaman", 720, 420);
        setLayout(new BorderLayout());
        var top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        var pinjam = new JButton("Pinjam"); var lihat = new JButton("Lihat pinjaman anggota");
        top.add(new JLabel("ID Anggota:")); top.add(idAnggota);
        top.add(new JLabel("ID Buku:")); top.add(idBuku);
        top.add(pinjam); top.add(lihat);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel(" Aturan: maks. 3 buku aktif, 7 hari, tidak boleh blacklist / ada denda belum lunas."), BorderLayout.SOUTH);

        lihat.addActionListener(e -> load());
        pinjam.addActionListener(e -> {
            try {
                int a = Ui.toInt(idAnggota.getText(), "ID Anggota"), b = Ui.toInt(idBuku.getText(), "ID Buku");
                int no = Service.pinjam(a, b, s.idAkun());
                Ui.info(this, "Peminjaman berhasil. No. " + no + "\nJatuh tempo: " + LocalDate.now().plusDays(perpus.util.Aturan.LAMA_PINJAM_HARI));
                idBuku.setText(""); load();
            } catch (Exception ex) { Ui.error(this, ex); }
        });
    }

    private void load() {
        try {
            int a = Ui.toInt(idAnggota.getText(), "ID Anggota");
            Ui.fill(model, Sql.rows("""
                SELECT p.id_peminjaman, b.judul, p.tgl_pinjam, p.tgl_harus_kembali, p.status
                FROM peminjaman p JOIN buku b ON b.id_buku=p.id_buku
                WHERE p.id_anggota=? AND p.status IN ('DIPINJAM','DIPERPANJANG') ORDER BY p.id_peminjaman DESC""", a));
        } catch (Exception ex) { Ui.error(this, ex); }
    }
}
