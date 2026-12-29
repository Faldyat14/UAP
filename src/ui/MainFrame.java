package ui;

import model.AlatOutdoor;
import model.TransaksiSewa;
import service.RentalService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;

public class MainFrame extends JFrame {
    private static final Color PRIMARY = new Color(34, 87, 122);
    private static final Color PRIMARY_DARK = new Color(20, 45, 68);
    private static final Color PRIMARY_HOVER = new Color(46, 108, 148);
    private static final Color ACCENT = new Color(42, 157, 143);
    private static final Color DANGER = new Color(192, 57, 43);
    private static final Color BG_LIGHT = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(220, 227, 235);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private final RentalService service = new RentalService();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final ArrayList<JButton> navButtons = new ArrayList<>();

    private JLabel lblTotalJenis, lblTotalStok, lblSedangDisewa, lblTotalPendapatan;
    private JTable tblAlat, tblHistory;
    private DefaultTableModel modelAlat, modelHistory;
    private JTextField txtSearch, txtId, txtNama, txtTarif, txtStok;
    private JComboBox<String> cmbSort, cmbKategori, cmbKondisi;
    private JTextField txtKodeSewa, txtIdAlatSewa, txtPenyewa, txtTglPinjam, txtTglKembali;

    public MainFrame() {
        setTitle("Sistem Manajemen Penyewaan Alat Outdoor & Camping");
        setSize(1120, 700);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        contentPanel.add(createDashboardPanel(), "DASHBOARD");
        contentPanel.add(createListDataPanel(), "LIST");
        contentPanel.add(createFormPanel(), "FORM");
        contentPanel.add(createHistoryPanel(), "HISTORY");
        add(contentPanel, BorderLayout.CENTER);

        setActiveNav(0);
        refreshAll();
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(235, 0));
        side.setBackground(PRIMARY_DARK);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(28, 18, 22, 18));

        JLabel title = new JLabel("OUTDOOR RENTAL");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("UAP Pemrograman Lanjut");
        sub.setForeground(new Color(175, 200, 220));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(55, 85, 110));

        side.add(title);
        side.add(Box.createVerticalStrut(4));
        side.add(sub);
        side.add(Box.createVerticalStrut(18));
        side.add(sep);
        side.add(Box.createVerticalStrut(20));

        String[][] menus = {
                {"Dashboard", "DASHBOARD"},
                {"List Data Alat", "LIST"},
                {"Form Input & Sewa", "FORM"},
                {"Laporan / History", "HISTORY"}
        };
        for (int i = 0; i < menus.length; i++) {
            JButton btn = navButton(menus[i][0], menus[i][1], i);
            navButtons.add(btn);
            side.add(btn);
            side.add(Box.createVerticalStrut(10));
        }

        side.add(Box.createVerticalGlue());
        JLabel foot = new JLabel("Penyimpanan: data/*.csv");
        foot.setForeground(new Color(148, 175, 198));
        foot.setFont(new Font("SansSerif", Font.PLAIN, 11));
        side.add(foot);
        return side;
    }

    private JButton navButton(String text, String card, int idx) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 14, 0, 14));
        btn.setBackground(PRIMARY_DARK);
        btn.setForeground(new Color(220, 232, 242));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            setActiveNav(idx);
            refreshAll();
            cardLayout.show(contentPanel, card);
        });
        return btn;
    }

    private void setActiveNav(int activeIndex) {
        for (int i = 0; i < navButtons.size(); i++) {
            JButton b = navButtons.get(i);
            if (i == activeIndex) {
                b.setBackground(PRIMARY_HOVER);
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(PRIMARY_DARK);
                b.setForeground(new Color(200, 218, 232));
            }
        }
    }

    private JPanel createDashboardPanel() {
        JPanel p = new JPanel(new BorderLayout(20, 20));
        p.setBackground(BG_LIGHT);
        p.setBorder(new EmptyBorder(28, 30, 28, 30));

        JPanel headPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        headPanel.setOpaque(false);
        JLabel header = new JLabel("Dashboard Ringkasan");
        header.setFont(new Font("SansSerif", Font.BOLD, 26));
        header.setForeground(PRIMARY_DARK);
        JLabel desc = new JLabel("Pantau stok alat outdoor, transaksi aktif, dan total pendapatan secara real-time.");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        desc.setForeground(TEXT_MUTED);
        headPanel.add(header);
        headPanel.add(desc);
        p.add(headPanel, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setOpaque(false);

        lblTotalJenis = new JLabel("0");
        lblTotalStok = new JLabel("0");
        lblSedangDisewa = new JLabel("0");
        lblTotalPendapatan = new JLabel("Rp0");

        cards.add(statCard("Total Jenis Alat", "Kategori terdaftar di katalog", lblTotalJenis, PRIMARY));
        cards.add(statCard("Total Stok Tersedia", "Unit siap disewa hari ini", lblTotalStok, ACCENT));
        cards.add(statCard("Sedang Disewa", "Transaksi berstatus aktif", lblSedangDisewa, new Color(217, 119, 6)));
        cards.add(statCard("Total Pendapatan", "Akumulasi sewa & denda", lblTotalPendapatan, new Color(22, 128, 60)));

        p.add(cards, BorderLayout.CENTER);
        return p;
    }

    private JPanel statCard(String title, String subtitle, JLabel valLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        new LineBorder(CARD_BORDER, 1),
                        new EmptyBorder(22, 24, 22, 24)
                )
        ));

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 2));
        top.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 15));
        t.setForeground(PRIMARY_DARK);
        JLabel st = new JLabel(subtitle);
        st.setFont(new Font("SansSerif", Font.PLAIN, 12));
        st.setForeground(TEXT_MUTED);
        top.add(t);
        top.add(st);

        valLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        valLabel.setForeground(accent);

        card.add(top, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createListDataPanel() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(BG_LIGHT);
        p.setBorder(new EmptyBorder(24, 26, 24, 26));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        JLabel title = new JLabel("Katalog Alat Outdoor");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(PRIMARY_DARK);
        top.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));

        txtSearch = new JTextField(18);
        cmbSort = new JComboBox<>(new String[]{"Nama (A-Z)", "Tarif Termurah", "Tarif Termahal", "Stok Terbanyak"});
        JButton btnFilter = styledButton("Cari / Urutkan", PRIMARY, Color.WHITE);
        JButton btnEdit = styledButton("Edit Terpilih", ACCENT, Color.WHITE);
        JButton btnHapus = styledButton("Hapus Alat", DANGER, Color.WHITE);

        btnFilter.addActionListener(e -> loadTableAlat());
        btnEdit.addActionListener(e -> kirimTerpilihKeForm());
        btnHapus.addActionListener(e -> hapusAlatTerpilih());

        controls.add(new JLabel("Cari:"));
        controls.add(txtSearch);
        controls.add(new JLabel("Urutkan:"));
        controls.add(cmbSort);
        controls.add(btnFilter);
        controls.add(btnEdit);
        controls.add(btnHapus);
        top.add(controls, BorderLayout.CENTER);

        modelAlat = new DefaultTableModel(new String[]{"ID", "Nama Alat", "Kategori", "Tarif/Hari", "Stok", "Kondisi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAlat = new JTable(modelAlat);
        styleTable(tblAlat);

        JScrollPane sp = new JScrollPane(tblAlat);
        sp.setBorder(new LineBorder(CARD_BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);

        p.add(top, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JPanel createFormPanel() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(BG_LIGHT);
        p.setBorder(new EmptyBorder(24, 26, 24, 26));

        JLabel title = new JLabel("Form Input Alat & Transaksi Sewa");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(PRIMARY_DARK);
        p.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 20, 0));
        grid.setOpaque(false);

        JPanel formAlat = new JPanel(new GridBagLayout());
        formAlat.setBackground(Color.WHITE);
        formAlat.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1),
                new EmptyBorder(20, 22, 20, 22)
        ));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 6, 8, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        JLabel subAlat = new JLabel("Tambah / Edit Data Alat");
        subAlat.setFont(new Font("SansSerif", Font.BOLD, 16));
        subAlat.setForeground(PRIMARY_DARK);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        formAlat.add(subAlat, g);

        txtId = new JTextField(15);
        txtNama = new JTextField(15);
        cmbKategori = new JComboBox<>(new String[]{"Tenda", "Tas Carrier", "Sleeping Bag", "Alat Masak", "Penerangan"});
        txtTarif = new JTextField(15);
        txtStok = new JTextField(15);
        cmbKondisi = new JComboBox<>(new String[]{"Baik", "Perlu Perawatan", "Rusak Ringan"});

        addRow(formAlat, g, 1, "ID Alat", txtId);
        addRow(formAlat, g, 2, "Nama Alat", txtNama);
        addRow(formAlat, g, 3, "Kategori", cmbKategori);
        addRow(formAlat, g, 4, "Tarif / Hari (Rp)", txtTarif);
        addRow(formAlat, g, 5, "Stok Unit", txtStok);
        addRow(formAlat, g, 6, "Kondisi", cmbKondisi);

        JPanel btnAlatPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btnAlatPanel.setOpaque(false);
        JButton btnTambah = styledButton("Simpan Baru", PRIMARY, Color.WHITE);
        JButton btnUpdate = styledButton("Update Data", ACCENT, Color.WHITE);
        btnTambah.addActionListener(e -> simpanAlatBaru());
        btnUpdate.addActionListener(e -> updateDataAlat());
        btnAlatPanel.add(btnTambah);
        btnAlatPanel.add(btnUpdate);

        g.gridx = 0; g.gridy = 7; g.gridwidth = 2;
        formAlat.add(btnAlatPanel, g);

        JPanel formSewa = new JPanel(new GridBagLayout());
        formSewa.setBackground(Color.WHITE);
        formSewa.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1),
                new EmptyBorder(20, 22, 20, 22)
        ));
        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(8, 6, 8, 6);
        g2.fill = GridBagConstraints.HORIZONTAL;
        g2.weightx = 1.0;

        JLabel subSewa = new JLabel("Buat Transaksi Sewa Baru");
        subSewa.setFont(new Font("SansSerif", Font.BOLD, 16));
        subSewa.setForeground(PRIMARY_DARK);
        g2.gridx = 0; g2.gridy = 0; g2.gridwidth = 2;
        formSewa.add(subSewa, g2);

        txtKodeSewa = new JTextField("SW-" + (int)(Math.random() * 900 + 100), 15);
        txtIdAlatSewa = new JTextField(15);
        txtPenyewa = new JTextField(15);
        txtTglPinjam = new JTextField(LocalDate.now().toString(), 15);
        txtTglKembali = new JTextField(LocalDate.now().plusDays(2).toString(), 15);

        addRow(formSewa, g2, 1, "Kode Sewa", txtKodeSewa);
        addRow(formSewa, g2, 2, "ID Alat", txtIdAlatSewa);
        addRow(formSewa, g2, 3, "Nama Penyewa", txtPenyewa);
        addRow(formSewa, g2, 4, "Tgl Pinjam (YYYY-MM-DD)", txtTglPinjam);
        addRow(formSewa, g2, 5, "Tgl Kembali (YYYY-MM-DD)", txtTglKembali);

        JButton btnSewa = styledButton("Proses Transaksi Sewa", ACCENT, Color.WHITE);
        btnSewa.addActionListener(e -> prosesSewa());
        g2.gridx = 0; g2.gridy = 6; g2.gridwidth = 2;
        formSewa.add(btnSewa, g2);

        grid.add(formAlat);
        grid.add(formSewa);
        p.add(grid, BorderLayout.CENTER);
        return p;
    }

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridwidth = 1;
        g.weightx = 0.38;
        g.gridx = 0; g.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(new Color(51, 65, 85));
        panel.add(lbl, g);

        g.weightx = 0.62;
        g.gridx = 1;
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panel.add(field, g);
    }

    private JPanel createHistoryPanel() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(BG_LIGHT);
        p.setBorder(new EmptyBorder(24, 26, 24, 26));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Laporan & Riwayat Transaksi Sewa");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(PRIMARY_DARK);
        JButton btnKembali = styledButton("Proses Pengembalian Terpilih", PRIMARY, Color.WHITE);
        btnKembali.addActionListener(e -> prosesPengembalian());

        top.add(title, BorderLayout.WEST);
        top.add(btnKembali, BorderLayout.EAST);

        modelHistory = new DefaultTableModel(
                new String[]{"Kode", "ID Alat", "Nama Alat", "Penyewa", "Pinjam", "Kembali", "Denda", "Total", "Status"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHistory = new JTable(modelHistory);
        styleTable(tblHistory);

        JScrollPane sp = new JScrollPane(tblHistory);
        sp.setBorder(new LineBorder(CARD_BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);

        p.add(top, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setGridColor(new Color(235, 240, 245));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(PRIMARY_DARK);
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setBackground(PRIMARY_DARK);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 34));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    private void refreshAll() {
        lblTotalJenis.setText(String.valueOf(service.getTotalJenisAlat()));
        lblTotalStok.setText(String.valueOf(service.getTotalStokTersedia()));
        lblSedangDisewa.setText(String.valueOf(service.getJumlahSedangDisewa()));
        lblTotalPendapatan.setText(rupiah.format(service.getTotalPendapatan()));
        loadTableAlat();
        loadTableHistory();
    }

    private void loadTableAlat() {
        modelAlat.setRowCount(0);
        String kw = txtSearch != null ? txtSearch.getText() : "";
        String sort = cmbSort != null ? (String) cmbSort.getSelectedItem() : "Nama (A-Z)";
        ArrayList<AlatOutdoor> list = service.searchAndSortAlat(kw, sort);
        for (AlatOutdoor a : list) {
            modelAlat.addRow(new Object[]{
                    a.getId(), a.getNama(), a.getKategori(), rupiah.format(a.getTarifHarian()), a.getStok(), a.getKondisi()
            });
        }
    }

    private void loadTableHistory() {
        modelHistory.setRowCount(0);
        for (TransaksiSewa t : service.getDaftarTransaksi()) {
            modelHistory.addRow(new Object[]{
                    t.getKode(), t.getIdAlat(), t.getNamaAlat(), t.getPenyewa(),
                    t.getTglPinjam(), t.getTglKembali(), rupiah.format(t.getDenda()),
                    rupiah.format(t.getTotal()), t.getStatus()
            });
        }
    }

    private void simpanAlatBaru() {
        try {
            String id = txtId.getText().trim();
            String nama = txtNama.getText().trim();
            if (id.isEmpty() || nama.isEmpty()) throw new IllegalArgumentException("ID dan Nama Alat wajib diisi.");
            double tarif = Double.parseDouble(txtTarif.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());
            if (tarif < 0 || stok < 0) throw new IllegalArgumentException("Tarif dan stok tidak boleh negatif.");

            service.tambahAlat(new AlatOutdoor(
                    id, nama, (String) cmbKategori.getSelectedItem(), tarif, stok, (String) cmbKondisi.getSelectedItem()
            ));
            refreshAll();
            JOptionPane.showMessageDialog(this, "Alat berhasil ditambahkan dan disimpan ke CSV!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tarif dan Stok harus berupa angka valid!", "Error Input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Simpan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDataAlat() {
        try {
            String id = txtId.getText().trim();
            String nama = txtNama.getText().trim();
            double tarif = Double.parseDouble(txtTarif.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());

            service.updateAlat(new AlatOutdoor(
                    id, nama, (String) cmbKategori.getSelectedItem(), tarif, stok, (String) cmbKondisi.getSelectedItem()
            ));
            refreshAll();
            JOptionPane.showMessageDialog(this, "Data alat berhasil diperbarui!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Update", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kirimTerpilihKeForm() {
        int row = tblAlat.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris alat terlebih dahulu.");
            return;
        }
        String id = String.valueOf(modelAlat.getValueAt(row, 0));
        AlatOutdoor a = service.findAlatById(id);
        if (a != null) {
            txtId.setText(a.getId());
            txtNama.setText(a.getNama());
            cmbKategori.setSelectedItem(a.getKategori());
            txtTarif.setText(String.valueOf(a.getTarifHarian()));
            txtStok.setText(String.valueOf(a.getStok()));
            cmbKondisi.setSelectedItem(a.getKondisi());
            txtIdAlatSewa.setText(a.getId());
            setActiveNav(2);
            cardLayout.show(contentPanel, "FORM");
        }
    }

    private void hapusAlatTerpilih() {
        int row = tblAlat.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris alat yang ingin dihapus.");
            return;
        }
        String id = String.valueOf(modelAlat.getValueAt(row, 0));
        int ok = JOptionPane.showConfirmDialog(this, "Hapus alat " + id + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                service.hapusAlat(id);
                refreshAll();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Hapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void prosesSewa() {
        try {
            String kode = txtKodeSewa.getText().trim();
            String idAlat = txtIdAlatSewa.getText().trim();
            String penyewa = txtPenyewa.getText().trim();
            if (kode.isEmpty() || idAlat.isEmpty() || penyewa.isEmpty()) {
                throw new IllegalArgumentException("Semua field transaksi wajib diisi.");
            }
            LocalDate pinjam = LocalDate.parse(txtTglPinjam.getText().trim());
            LocalDate kembali = LocalDate.parse(txtTglKembali.getText().trim());
            TransaksiSewa trx = service.buatTransaksiSewa(kode, idAlat, penyewa, pinjam, kembali);
            txtKodeSewa.setText("SW-" + (int)(Math.random() * 900 + 100));
            refreshAll();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil! Total: " + rupiah.format(trx.getTotal()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Transaksi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesPengembalian() {
        int row = tblHistory.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang akan dikembalikan.");
            return;
        }
        String kode = String.valueOf(modelHistory.getValueAt(row, 0));
        try {
            service.kembalikanAlat(kode, LocalDate.now());
            refreshAll();
            JOptionPane.showMessageDialog(this, "Alat berhasil dikembalikan (denda dihitung otomatis jika telat).");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Pengembalian", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
