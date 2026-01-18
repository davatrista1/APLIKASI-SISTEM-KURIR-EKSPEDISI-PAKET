import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class ManajemenPaketTerpadu extends JFrame {

    // --- TEMA EKSPEDISI (LOGISTICS THEME) ---
    private final Color COL_PRIMARY = new Color(28, 49, 94);       // Navy Blue (Professional)
    private final Color COL_SECONDARY = new Color(226, 88, 34);    // Cargo Orange (Accent)
    private final Color COL_BG_APP = new Color(236, 240, 241);     // Light Concrete Grey
    private final Color COL_TEXT_HEADER = Color.WHITE;
    private final Color COL_TABLE_HEADER = new Color(44, 62, 80);  // Darker Navy for Table Header

    private final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 24);
    private final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    private final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 13);

    private final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    // --- Components ---
    private JTextField txtResi, txtPengirim, txtPenerima, txtBerat;
    private JTextField txtHargaBarang, txtP, txtL, txtT, txtSearch;
    private JTextArea txtAlamat;
    private JComboBox<String> cbArmada, cbZona, cbJenis;
    private JRadioButton rbReguler, rbExpress;

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    private JLabel lblKapasitas, lblPendapatan;
    private JProgressBar progressKapasitas;

    // --- Data ---
    private ArrayList<Paket> listPaket = new ArrayList<>();
    private double maxKapasitas = 20.0; // Default Motor
    private double currentBerat = 0.0;
    private double currentOmset = 0.0;

    public ManajemenPaketTerpadu() {
        setupFrame();
        setupUI();
    }

    private void setupFrame() {
        setTitle("Sistem Ekspedisi Kargo Express v4.2");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COL_BG_APP);
        setLayout(new BorderLayout(0, 0));
    }

    private void setupUI() {
        // 1. Header Section
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COL_PRIMARY);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel logoIcon = new JLabel("📦 ");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        logoIcon.setForeground(COL_SECONDARY);

        JLabel title = new JLabel("EXPRESS CARGO LOGISTICS");
        title.setFont(new Font("Impact", Font.PLAIN, 28));
        title.setForeground(COL_TEXT_HEADER);

        JLabel subtitle = new JLabel("   Sistem Manajemen Pengiriman & Manifest Barang");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(200, 200, 200));

        JPanel titleBlock = new JPanel(new BorderLayout());
        titleBlock.setOpaque(false);
        titleBlock.add(title, BorderLayout.NORTH);
        titleBlock.add(subtitle, BorderLayout.CENTER);

        headerPanel.add(logoIcon, BorderLayout.WEST);
        headerPanel.add(titleBlock, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Main Content
        JPanel mainContent = new JPanel(new GridLayout(1, 2, 20, 20));
        mainContent.setOpaque(false);
        mainContent.setBorder(new EmptyBorder(20, 30, 30, 30));

        mainContent.add(createInputCard());
        mainContent.add(createMonitorCard());

        add(mainContent, BorderLayout.CENTER);
    }

    // ===========================
    // PANEL INPUT (KIRI)
    // ===========================
    private JPanel createInputCard() {
        RoundPanel card = new RoundPanel();
        card.setBackgroundColor(Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Header Kartu
        JLabel cardTitle = new JLabel("FORMULIR PENGIRIMAN");
        cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        cardTitle.setForeground(COL_PRIMARY);
        cardTitle.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, COL_SECONDARY));

        JPanel titlePnl = new JPanel(new BorderLayout());
        titlePnl.setBackground(Color.WHITE);
        titlePnl.add(cardTitle, BorderLayout.NORTH);
        titlePnl.setBorder(new EmptyBorder(0,0,15,0));
        card.add(titlePnl, BorderLayout.NORTH);

        // Form Container
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;
        int y = 0;

        // --- Baris 1: Armada (UPDATE: ADA MOTOR) ---
        gbc.gridy = y++; gbc.gridwidth = 2; gbc.gridx = 0;
        formGrid.add(styledLabel("Pilih Armada"), gbc);

        gbc.gridy = y++;
        // Menambahkan opsi Motor
        cbArmada = styledCombo(new String[]{
                "Motor (Max 20kg)",
                "Mobil Van (Max 150kg)",
                "Truk Box (Max 500kg)"
        });
        cbArmada.addActionListener(e -> updateArmada());
        formGrid.add(cbArmada, gbc);

        // --- Baris 2: Resi ---
        gbc.gridy = y++;
        formGrid.add(styledLabel("Nomor Resi (Manifest)"), gbc);

        gbc.gridy = y++;
        txtResi = styledTextField();
        formGrid.add(txtResi, gbc);

        // --- Baris 3: Pengirim & Penerima ---
        gbc.gridy = y++; gbc.gridwidth = 1;
        gbc.gridx = 0; formGrid.add(styledLabel("Pengirim"), gbc);
        gbc.gridx = 1; formGrid.add(styledLabel("Penerima"), gbc);

        gbc.gridy = y++;
        gbc.gridx = 0; txtPengirim = styledTextField(); formGrid.add(txtPengirim, gbc);
        gbc.gridx = 1; txtPenerima = styledTextField(); formGrid.add(txtPenerima, gbc);

        // --- Baris 4: ALAMAT ---
        gbc.gridy = y++; gbc.gridx = 0; gbc.gridwidth = 2;
        formGrid.add(styledLabel("Alamat Tujuan Lengkap"), gbc);

        gbc.gridy = y++;
        txtAlamat = new JTextArea(3, 20);
        txtAlamat.setFont(FONT_INPUT);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        JScrollPane scrollAlamat = new JScrollPane(txtAlamat);
        scrollAlamat.setBorder(new LineBorder(new Color(180, 180, 180), 1));
        formGrid.add(scrollAlamat, gbc);

        // --- Baris 5: Zona & Berat ---
        gbc.gridy = y++; gbc.gridwidth = 1;
        gbc.gridx = 0; formGrid.add(styledLabel("Zona Kirim"), gbc);
        gbc.gridx = 1; formGrid.add(styledLabel("Berat (kg)"), gbc);

        gbc.gridy = y++;
        gbc.gridx = 0;
        cbZona = styledCombo(new String[]{"Zona Kota", "Luar Kota", "Luar Pulau"});
        formGrid.add(cbZona, gbc);
        gbc.gridx = 1;
        txtBerat = styledTextField(); formGrid.add(txtBerat, gbc);

        // --- Separator ---
        gbc.gridy = y++; gbc.gridx = 0; gbc.gridwidth = 2;
        JSeparator sep = new JSeparator(); sep.setForeground(Color.LIGHT_GRAY);
        formGrid.add(sep, gbc);

        // --- Baris 6: Kategori ---
        gbc.gridy = y++;
        formGrid.add(styledLabel("Kategori Paket"), gbc);

        gbc.gridy = y++;
        cbJenis = styledCombo(new String[]{"Makanan", "Elektronik", "Furniture"});
        cbJenis.addActionListener(e -> updateInputVisibility());
        formGrid.add(cbJenis, gbc);

        // --- Baris 7: Detail Khusus ---
        gbc.gridy = y++;
        JPanel extraPanel = new JPanel(new GridLayout(2, 2, 10, 5));
        extraPanel.setOpaque(false);
        extraPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Detail Tambahan", 0, 0, FONT_LABEL, COL_PRIMARY));

        txtHargaBarang = styledTextField();
        txtP = styledTextField(); txtL = styledTextField(); txtT = styledTextField();

        extraPanel.add(new JLabel("Asuransi (Rp):")); extraPanel.add(txtHargaBarang);
        extraPanel.add(new JLabel("Dimensi (PxLxT):"));
        JPanel dimPanel = new JPanel(new GridLayout(1,3,2,0)); dimPanel.setOpaque(false);
        dimPanel.add(txtP); dimPanel.add(txtL); dimPanel.add(txtT);
        extraPanel.add(dimPanel);

        formGrid.add(extraPanel, gbc);

        // --- Baris 8: Tombol & Layanan ---
        gbc.gridy = y++;
        JPanel actionPanel = new JPanel(new BorderLayout());
        actionPanel.setOpaque(false);

        // Radio Button
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        radioPanel.setOpaque(false);
        rbReguler = new JRadioButton("REG", true); rbReguler.setOpaque(false); rbReguler.setFont(FONT_INPUT);
        rbExpress = new JRadioButton("YES (Next Day)"); rbExpress.setOpaque(false); rbExpress.setForeground(COL_SECONDARY); rbExpress.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ButtonGroup bg = new ButtonGroup(); bg.add(rbReguler); bg.add(rbExpress);
        radioPanel.add(rbReguler); radioPanel.add(rbExpress);

        actionPanel.add(radioPanel, BorderLayout.WEST);

        // Tombol Submit
        RoundButton btnAdd = new RoundButton("INPUT DATA", COL_SECONDARY, Color.WHITE);
        btnAdd.setPreferredSize(new Dimension(120, 40));
        btnAdd.addActionListener(e -> aksiTambah());
        actionPanel.add(btnAdd, BorderLayout.EAST);

        formGrid.add(actionPanel, gbc);

        JScrollPane scrollForm = new JScrollPane(formGrid);
        scrollForm.setBorder(null);
        scrollForm.getVerticalScrollBar().setUnitIncrement(16);
        card.add(scrollForm, BorderLayout.CENTER);

        updateInputVisibility();
        return card;
    }

    // ===========================
    // PANEL MONITOR (KANAN)
    // ===========================
    private JPanel createMonitorCard() {
        RoundPanel card = new RoundPanel();
        card.setBackgroundColor(Color.WHITE);
        card.setLayout(new BorderLayout(0, 15));
        card.setBorder(new EmptyBorder(20, 25, 20, 25));

        // --- Header Stats ---
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 0, 10));
        statsPanel.setOpaque(false);

        JPanel capHeader = new JPanel(new BorderLayout()); capHeader.setOpaque(false);
        lblKapasitas = new JLabel("Kapasitas Muatan: 0 / 20 kg"); // Default Motor
        lblKapasitas.setFont(FONT_LABEL);
        capHeader.add(lblKapasitas, BorderLayout.WEST);

        progressKapasitas = new JProgressBar(0, 100);
        progressKapasitas.setPreferredSize(new Dimension(100, 20));
        progressKapasitas.setForeground(COL_PRIMARY);
        progressKapasitas.setBackground(new Color(220,220,220));
        progressKapasitas.setStringPainted(true);

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        JLabel searchIcon = new JLabel("CARI RESI:");
        searchIcon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtSearch = styledTextField();
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            void filter() {
                String text = txtSearch.getText();
                if (text.trim().length() == 0) rowSorter.setRowFilter(null);
                else rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });
        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        statsPanel.add(capHeader);
        statsPanel.add(progressKapasitas);
        statsPanel.add(searchPanel);

        card.add(statsPanel, BorderLayout.NORTH);

        // --- Table ---
        String[] cols = {"Resi", "Jenis", "Berat", "Layanan", "Status", "Biaya"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);

        // --- STYLING TABLE HEADER (PERBAIKAN VISIBILITAS) ---
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(new Color(255, 243, 224));
        table.setSelectionForeground(Color.BLACK);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setReorderingAllowed(false);

        // Custom Renderer untuk Header agar Warna Navy Muncul
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(COL_TABLE_HEADER);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        headerRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.GRAY));

        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // Rata Kanan Angka Isi Tabel
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        JScrollPane scrollTable = new JScrollPane(table);
        scrollTable.getViewport().setBackground(Color.WHITE);
        card.add(scrollTable, BorderLayout.CENTER);

        // --- Footer ---
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 0, 0, 0));

        lblPendapatan = new JLabel("Rp 0,-");
        lblPendapatan.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblPendapatan.setForeground(COL_SECONDARY);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnGroup.setOpaque(false);

        RoundButton btnPrint = new RoundButton("CETAK MANIFEST", COL_PRIMARY, Color.WHITE);
        btnPrint.addActionListener(e -> aksiCetak());

        RoundButton btnDel = new RoundButton("HAPUS", Color.RED, Color.WHITE);
        btnDel.addActionListener(e -> aksiHapus());

        btnGroup.add(btnPrint);
        btnGroup.add(btnDel);

        JPanel totalPanel = new JPanel(new GridLayout(2,1));
        totalPanel.setOpaque(false);
        JLabel lblTotTitle = new JLabel("TOTAL PENDAPATAN");
        lblTotTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTotTitle.setForeground(Color.GRAY);
        totalPanel.add(lblTotTitle);
        totalPanel.add(lblPendapatan);

        footer.add(totalPanel, BorderLayout.WEST);
        footer.add(btnGroup, BorderLayout.EAST);

        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    // ===========================
    // HELPERS & LOGIC
    // ===========================

    private JTextField styledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_INPUT);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 180, 180), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(new Color(60, 60, 60));
        return l;
    }

    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(FONT_INPUT);
        cb.setBackground(Color.WHITE);
        return cb;
    }

    // --- LOGIC METHODS ---
    private void updateArmada() {
        // UPDATE LOGIC: Index 0=Motor, 1=Van, 2=Truk
        int idx = cbArmada.getSelectedIndex();
        if (idx == 0) maxKapasitas = 20.0;
        else if (idx == 1) maxKapasitas = 150.0;
        else maxKapasitas = 500.0;

        refreshUI();
    }

    private void updateInputVisibility() {
        String jenis = (String) cbJenis.getSelectedItem();
        txtHargaBarang.setEnabled(false); txtHargaBarang.setBackground(new Color(240,240,240));
        txtP.setEnabled(false); txtL.setEnabled(false); txtT.setEnabled(false);

        if ("Elektronik".equals(jenis)) {
            txtHargaBarang.setEnabled(true); txtHargaBarang.setBackground(Color.WHITE);
        } else if ("Furniture".equals(jenis)) {
            txtP.setEnabled(true); txtL.setEnabled(true); txtT.setEnabled(true);
        }
    }

    private void aksiTambah() {
        try {
            if (txtResi.getText().isEmpty() || txtBerat.getText().isEmpty())
                throw new Exception("Nomor Resi dan Berat wajib diisi.");

            String resi = txtResi.getText();
            String zona = (String) cbZona.getSelectedItem();
            double berat = Double.parseDouble(txtBerat.getText());
            boolean isReguler = rbReguler.isSelected();
            String jenis = (String) cbJenis.getSelectedItem();

            Paket p = null;
            if ("Makanan".equals(jenis)) {
                p = new PaketMakanan(resi, zona, berat, isReguler);
            } else if ("Elektronik".equals(jenis)) {
                if(txtHargaBarang.getText().isEmpty()) throw new Exception("Isi nilai asuransi.");
                double harga = Double.parseDouble(txtHargaBarang.getText());
                p = new PaketElektronik(resi, zona, berat, isReguler, harga);
            } else if ("Furniture".equals(jenis)) {
                if(txtP.getText().isEmpty()) throw new Exception("Isi dimensi PxLxT.");
                double dp = Double.parseDouble(txtP.getText());
                double dl = Double.parseDouble(txtL.getText());
                double dt = Double.parseDouble(txtT.getText());
                p = new PaketFurniture(resi, zona, berat, isReguler, dp, dl, dt);
            }

            if (currentBerat + p.getBerat() > maxKapasitas) {
                JOptionPane.showMessageDialog(this, "OVERLOAD! Kapasitas armada tidak mencukupi.", "Peringatan Muatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            listPaket.add(p);
            refreshUI();
            resetForm();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Input angka tidak valid!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapus() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int modelRow = table.convertRowIndexToModel(row);
            listPaket.remove(modelRow);
            refreshUI();
        } else {
            JOptionPane.showMessageDialog(this, "Pilih item di tabel untuk dihapus.");
        }
    }

    private void aksiCetak() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item untuk cetak manifest.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        Paket p = listPaket.get(modelRow);
        String filename = "Manifest_" + p.getResi() + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("======================================\n");
            writer.write("       EXPRESS CARGO LOGISTICS        \n");
            writer.write("======================================\n");
            writer.write("No Resi    : " + p.getResi() + "\n");
            writer.write("Tanggal    : " + java.time.LocalDate.now() + "\n");
            writer.write("Jenis      : " + p.getJenis() + "\n");
            writer.write("Tujuan     : " + p.getZona() + "\n");
            writer.write("Layanan    : " + p.getLayanan() + "\n");
            writer.write("Berat      : " + p.getBerat() + " kg\n");
            writer.write("Status     : " + p.getStatus() + "\n");
            writer.write("--------------------------------------\n");
            writer.write("TOTAL BIAYA: " + CURRENCY.format(p.hitungOngkir()) + "\n");
            writer.write("======================================\n");
            JOptionPane.showMessageDialog(this, "Manifest tercetak: " + filename);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak.");
        }
    }

    private void refreshUI() {
        tableModel.setRowCount(0);
        currentBerat = 0;
        currentOmset = 0;

        for (Paket p : listPaket) {
            currentBerat += p.getBerat();
            double ongkir = p.hitungOngkir();
            currentOmset += ongkir;
            tableModel.addRow(new Object[]{
                    p.getResi(), p.getJenis(), p.getBerat(), p.getLayanan(), p.getStatus(), CURRENCY.format(ongkir)
            });
        }

        lblKapasitas.setText("Kapasitas: " + String.format("%.1f", currentBerat) + " / " + String.format("%.0f", maxKapasitas) + " kg");
        int progress = (int)((currentBerat/maxKapasitas)*100);
        progressKapasitas.setValue(Math.min(progress, 100));

        if(progress > 90) progressKapasitas.setForeground(Color.RED);
        else progressKapasitas.setForeground(COL_PRIMARY);

        lblPendapatan.setText(CURRENCY.format(currentOmset));
    }

    private void resetForm() {
        txtResi.setText(""); txtPengirim.setText(""); txtPenerima.setText("");
        txtAlamat.setText(""); txtBerat.setText(""); txtHargaBarang.setText("");
        txtP.setText(""); txtL.setText(""); txtT.setText("");
        txtResi.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e){}
            new ManajemenPaketTerpadu().setVisible(true);
        });
    }
}