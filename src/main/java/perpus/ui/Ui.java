package perpus.ui;

import perpus.service.AturanException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

final class Ui {
    private Ui() {}

    static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(null, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }
    static void fill(DefaultTableModel m, List<Object[]> rows) {
        m.setRowCount(0);
        rows.forEach(m::addRow);
    }
    static void error(Component parent, Exception e) {
        if (e instanceof AturanException) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Tidak bisa diproses", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(parent, "Kesalahan: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
    static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }
    static int toInt(String s, String nama) throws AturanException {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { throw new AturanException(nama + " harus berupa angka."); }
    }
    static String req(String s, String nama) throws AturanException {
        if (s == null || s.isBlank()) throw new AturanException(nama + " wajib diisi.");
        return s.trim();
    }
    /** Baris form: label di kiri, komponen di kanan (GridBagLayout, bukan setBounds seperti di modul). */
    static void row(JPanel p, int y, String label, JComponent c) {
        var g = new GridBagConstraints();
        g.gridy = y; g.insets = new Insets(3, 5, 3, 5); g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; p.add(new JLabel(label), g);
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; p.add(c, g);
    }
    static JPanel buttons(JButton... b) {
        var p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (var x : b) p.add(x);
        return p;
    }
    static Integer selectedId(JTable t, String pesan, Component parent) {
        int r = t.getSelectedRow();
        if (r < 0) { info(parent, pesan); return null; }
        return ((Number) t.getValueAt(r, 0)).intValue();
    }
}
