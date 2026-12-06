package perpus.ui;

import perpus.Session;
import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

/** Jendela utama MDI (JDesktopPane) seperti modul 17/18, menu mengikuti role (pengganti hak akses XOR di modul 19). */
public class MainFrame extends JFrame {
    private final JDesktopPane desktop = new JDesktopPane();
    private boolean logout;

    public MainFrame(Session s) {
        super("Aplikasi Perpustakaan - " + s.nama() + " (" + s.role() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
        setSize((int) (d.width * 0.75), (int) (d.height * 0.75));
        setLocationRelativeTo(null);
        setContentPane(desktop);

        var bar = new JMenuBar();
        if (s.isStaff()) {
            var master = new JMenu("Master Data");
            master.add(item("Buku", () -> new BukuFrame(false)));
            master.add(item("Anggota", AnggotaFrame::new));
            if (s.isAdmin()) { master.addSeparator(); master.add(item("Akun Staf", AkunFrame::new)); }
            var trx = new JMenu("Transaksi");
            trx.add(item("Peminjaman", () -> new PeminjamanFrame(s)));
            trx.add(item("Pengembalian", () -> new PengembalianFrame(s)));
            trx.add(item("Perpanjangan", () -> new PerpanjanganFrame(s)));
            var lain = new JMenu("Denda");
            lain.add(item("Denda & Kerusakan", DendaFrame::new));
            if (s.isAdmin()) lain.add(item("Blacklist", BlacklistFrame::new));
            var cari = new JMenu("Pencarian");
            cari.add(item("Cari Buku", () -> new BukuFrame(true)));
            bar.add(master); bar.add(trx); bar.add(lain); bar.add(cari);
        } else {
            var m = new JMenu("Perpustakaan");
            m.add(item("Katalog / Cari Buku", () -> new BukuFrame(true)));
            m.add(item("Pinjaman Saya", () -> new PerpanjanganFrame(s)));
            bar.add(m);
        }
        var app = new JMenu("Aplikasi");
        var out = new JMenuItem("Logout"); out.addActionListener(e -> { logout = true; dispose(); });
        var exit = new JMenuItem("Keluar"); exit.addActionListener(e -> System.exit(0));
        app.add(out); app.add(exit); bar.add(app);
        setJMenuBar(bar);
    }

    public boolean isLogout() { return logout; }

    private JMenuItem item(String text, Supplier<JInternalFrame> factory) {
        var mi = new JMenuItem(text);
        mi.addActionListener(e -> {
            JInternalFrame f = factory.get();
            desktop.add(f);
            int n = desktop.getAllFrames().length * 24;
            f.setLocation(n % 200, n % 200);
            f.setVisible(true);
            try { f.setSelected(true); } catch (java.beans.PropertyVetoException ignored) { }
        });
        return mi;
    }
}
