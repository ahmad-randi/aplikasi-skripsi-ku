/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Metadata;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import koneksi.Koneksi;

/**
 *
 * @author Randi
 */
public class FrmRuleAturan extends javax.swing.JFrame {
    
    private void _styleTable(JTable tbl) {
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                lbl.setBackground(new Color(51, 255, 153));
                lbl.setForeground(Color.BLACK);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Color.GRAY));
                return lbl;
            }
        };

        TableColumnModel colModel = tbl.getColumnModel();
        for (int i = 0; i < colModel.getColumnCount(); i++) {
            colModel.getColumn(i).setHeaderRenderer(headerRenderer);
        }

        tbl.setShowGrid(true);
        tbl.setGridColor(Color.GRAY);
        tbl.setIntercellSpacing(new Dimension(1, 1));
        tbl.setRowHeight(22);
    }
    
    private void _loadCheckBoxGejala() {
        try {
            Connection con = Koneksi.getKoneksi();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM gejala");

            jPanelLoadGejala.removeAll(); 
            jPanelLoadGejala.setLayout(new BoxLayout(jPanelLoadGejala, BoxLayout.Y_AXIS));

            while (rs.next()) {
                String kode = rs.getString("kode_gejala");
                String deskripsi = rs.getString("deskripsi_gejala");

                JCheckBox checkBox = new JCheckBox(kode + " - " + deskripsi);
                checkBox.setName(kode); 
                checkBox.setActionCommand(kode); // ✅ wajib untuk dikenali saat klik tabel
                jPanelLoadGejala.add(checkBox);
            }

            jPanelLoadGejala.revalidate();
            jPanelLoadGejala.repaint();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal load gejala: " + e.getMessage());
        }
    }
    
    private void _loadDataKerusakan() {
        try {
            Connection con = Koneksi.getKoneksi();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM kerusakan ORDER BY kode_kerusakan ASC");

            t_comboBoxKerusakan.removeAllItems();
            t_comboBoxKerusakan.addItem("-- Pilih Kerusakan --");

            while (rs.next()) {
                String kode = rs.getString("kode_kerusakan");
                String nama = rs.getString("nama_kerusakan");
                t_comboBoxKerusakan.addItem(kode + " - " + nama);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal load kerusakan: " + e.getMessage());
        }
    }
    
    private String _generateKodeRule() {
        String kodeBaru = "R001";
        try {
            Connection con = Koneksi.getKoneksi();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT kode_rule FROM rule ORDER BY kode_rule DESC LIMIT 1");

            if (rs.next()) {
                String kodeLama = rs.getString("kode_rule");
                int nomor = Integer.parseInt(kodeLama.substring(1));
                nomor++;
                kodeBaru = "R" + String.format("%03d", nomor);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal generate kode rule: " + e.getMessage());
        }
        return kodeBaru;
    }
    
    private void _refresh() {
        t_comboBoxKerusakan.setSelectedIndex(0);
        t_kodeRule.setText(_generateKodeRule());

        for (Component comp : jPanelLoadGejala.getComponents()) {
            if (comp instanceof JCheckBox) {
                ((JCheckBox) comp).setSelected(false);
            }
        }
    }
    
    private void _tabelRule() {
        DefaultTableModel tb = new DefaultTableModel();
        tb.addColumn("Kode Rule");
        tb.addColumn("Kode Gejala");
        tb.addColumn("Deskripsi Gejala");
        tb.addColumn("Kode Kerusakan");
        tb.addColumn("Nama Kerusakan");

        try {
            Connection con = Koneksi.getKoneksi();
            Statement st = con.createStatement();
            String sql = "SELECT r.kode_rule, g.kode_gejala, g.deskripsi_gejala, k.kode_kerusakan, k.nama_kerusakan " +
                         "FROM rule r " +
                         "JOIN gejala g ON r.kode_gejala = g.kode_gejala " +
                         "JOIN kerusakan k ON r.kode_kerusakan = k.kode_kerusakan " +
                         "ORDER BY r.kode_rule ASC";

            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                tb.addRow(new Object[]{
                    rs.getString("kode_rule"),
                    rs.getString("kode_gejala"),
                    rs.getString("deskripsi_gejala"),
                    rs.getString("kode_kerusakan"),
                    rs.getString("nama_kerusakan")
                });
            }

            tblRule.setModel(tb);
            _styleTable(tblRule);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal menampilkan data rule: " + e.getMessage());
        }
    }
    
    private void _btnSimpanRule() {
        String kodeKerusakan = t_comboBoxKerusakan.getSelectedItem().toString().split(" - ")[0];
        try {
            Connection con = Koneksi.getKoneksi();
            String sql = "INSERT INTO rule (kode_rule, kode_gejala, kode_kerusakan) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);

            for (Component comp : jPanelLoadGejala.getComponents()) {
                if (comp instanceof JCheckBox) {
                    JCheckBox cb = (JCheckBox) comp;
                    if (cb.isSelected()) {
                        pst.setString(1, _generateKodeRule());
                        pst.setString(2, cb.getActionCommand());
                        pst.setString(3, kodeKerusakan);
                        pst.addBatch();
                    }
                }
            }

            pst.executeBatch();
            JOptionPane.showMessageDialog(null, "Data rule berhasil disimpan.");
            _refresh();
            _tabelRule();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal simpan rule: " + e.getMessage());
        }
    }

    private void _btnUbahRule() {
        String kodeRule = t_kodeRule.getText().trim();
        String kodeKerusakan = t_comboBoxKerusakan.getSelectedItem().toString().split(" - ")[0];

        try {
            Connection con = Koneksi.getKoneksi();
            Statement st = con.createStatement();
            st.executeUpdate("DELETE FROM rule WHERE kode_rule = '" + kodeRule + "'");

            String sql = "INSERT INTO rule (kode_rule, kode_gejala, kode_kerusakan) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);

            for (Component comp : jPanelLoadGejala.getComponents()) {
                if (comp instanceof JCheckBox) {
                    JCheckBox cb = (JCheckBox) comp;
                    if (cb.isSelected()) {
                        pst.setString(1, kodeRule);
                        pst.setString(2, cb.getActionCommand());
                        pst.setString(3, kodeKerusakan);
                        pst.addBatch();
                    }
                }
            }

            pst.executeBatch();
            JOptionPane.showMessageDialog(null, "Data rule berhasil diubah.");
            _refresh();
            _tabelRule();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal ubah rule: " + e.getMessage());
        }
    }

    private void _btnHapusRule() {
        String kodeRule = t_kodeRule.getText().trim();
        if (kodeRule.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Pilih data dari tabel terlebih dahulu.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null, "Yakin ingin menghapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = Koneksi.getKoneksi();
                Statement st = con.createStatement();
                st.executeUpdate("DELETE FROM rule WHERE kode_rule = '" + kodeRule + "'");
                JOptionPane.showMessageDialog(null, "Data berhasil dihapus.");
                _refresh();
                _tabelRule();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Gagal hapus rule: " + e.getMessage());
            }
        }
    }

    private void _clickTabelDataRule() {
        int row = tblRule.getSelectedRow();
        if (row == -1) return;

        String kodeRule = tblRule.getValueAt(row, 0).toString();
        String kodeKerusakan = tblRule.getValueAt(row, 3).toString();

        t_kodeRule.setText(kodeRule);

        for (int i = 0; i < t_comboBoxKerusakan.getItemCount(); i++) {
            String item = t_comboBoxKerusakan.getItemAt(i);
            if (item.startsWith(kodeKerusakan)) {
                t_comboBoxKerusakan.setSelectedIndex(i);
                break;
            }
        }

        for (Component comp : jPanelLoadGejala.getComponents()) {
            if (comp instanceof JCheckBox) {
                ((JCheckBox) comp).setSelected(false);
            }
        }

        try {
            Connection con = Koneksi.getKoneksi();
            PreparedStatement pst = con.prepareStatement("SELECT kode_gejala FROM rule WHERE kode_rule = ?");
            pst.setString(1, kodeRule);
            ResultSet rs = pst.executeQuery();

            List<String> listGejala = new ArrayList<String>();
            while (rs.next()) {
                listGejala.add(rs.getString("kode_gejala"));
            }

            for (Component comp : jPanelLoadGejala.getComponents()) {
                if (comp instanceof JCheckBox) {
                    JCheckBox cb = (JCheckBox) comp;
                    if (listGejala.contains(cb.getActionCommand())) {
                        cb.setSelected(true);
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat data rule: " + e.getMessage());
        }
    }

    private void __CariRule(String keyword) {
        DefaultTableModel tb = new DefaultTableModel();
        tb.addColumn("Kode Rule");
        tb.addColumn("Kode Gejala");
        tb.addColumn("Deskripsi Gejala");
        tb.addColumn("Kode Kerusakan");
        tb.addColumn("Nama Kerusakan");

        try {
            Connection con = Koneksi.getKoneksi();
            String sql = "SELECT r.kode_rule, g.kode_gejala, g.deskripsi_gejala, k.kode_kerusakan, k.nama_kerusakan " +
                         "FROM rule r " +
                         "JOIN gejala g ON r.kode_gejala = g.kode_gejala " +
                         "JOIN kerusakan k ON r.kode_kerusakan = k.kode_kerusakan " +
                         "WHERE r.kode_rule LIKE ? OR g.deskripsi_gejala LIKE ? OR k.nama_kerusakan LIKE ?";

            PreparedStatement pst = con.prepareStatement(sql);
            String cari = "%" + keyword.trim() + "%";
            pst.setString(1, cari);
            pst.setString(2, cari);
            pst.setString(3, cari);

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                tb.addRow(new Object[]{
                    rs.getString("kode_rule"),
                    rs.getString("kode_gejala"),
                    rs.getString("deskripsi_gejala"),
                    rs.getString("kode_kerusakan"),
                    rs.getString("nama_kerusakan")
                });
            }

            tblRule.setModel(tb);
            _styleTable(tblRule);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal mencari rule: " + e.getMessage());
        }
    }

    /**
     * Creates new form FrmRuleAturan
     */
    public FrmRuleAturan() {
        initComponents();
        _loadCheckBoxGejala();
        _generateKodeRule();
        _loadDataKerusakan();
        _tabelRule();
        _refresh();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanelLoadGejala = new javax.swing.JPanel();
        t_comboBoxKerusakan = new javax.swing.JComboBox<>();
        t_kodeRule = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblRule = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        t_cari = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 204));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "FORM RULE / ATURAN DIAGNOSA (FORWARD)", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Rockwell", 0, 18))); // NOI18N

        jPanel2.setBackground(new java.awt.Color(153, 204, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "PILIH GEJALA DAN KERUSAKAN", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Rockwell", 0, 16))); // NOI18N

        jPanelLoadGejala.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanelLoadGejalaLayout = new javax.swing.GroupLayout(jPanelLoadGejala);
        jPanelLoadGejala.setLayout(jPanelLoadGejalaLayout);
        jPanelLoadGejalaLayout.setHorizontalGroup(
            jPanelLoadGejalaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 391, Short.MAX_VALUE)
        );
        jPanelLoadGejalaLayout.setVerticalGroup(
            jPanelLoadGejalaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 335, Short.MAX_VALUE)
        );

        jScrollPane1.setViewportView(jPanelLoadGejala);

        t_comboBoxKerusakan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "== PILIH KERUSAKAN ==" }));

        t_kodeRule.setEditable(false);

        jLabel1.setFont(new java.awt.Font("Rockwell", 0, 14)); // NOI18N
        jLabel1.setText("Kode Rule");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(t_kodeRule, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(t_comboBoxKerusakan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 13, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(t_comboBoxKerusakan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(t_kodeRule, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 291, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jPanel3.setBackground(new java.awt.Color(153, 204, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "TABEL DATA RULE (FORWARD)", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Rockwell", 0, 16))); // NOI18N

        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

        tblRule.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblRule.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblRuleMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblRule);

        jLabel2.setFont(new java.awt.Font("Rockwell", 0, 14)); // NOI18N
        jLabel2.setText("Cari");

        t_cari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                t_cariKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(t_cari)))
                .addContainerGap(9, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(10, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(t_cari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(153, 204, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Action", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Rockwell", 0, 16))); // NOI18N

        jButton1.setBackground(new java.awt.Color(102, 255, 102));
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/save.png"))); // NOI18N
        jButton1.setText("Simpan");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(0, 153, 153));
        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/update.png"))); // NOI18N
        jButton2.setText("Ubah");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setBackground(new java.awt.Color(255, 102, 102));
        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/delete.png"))); // NOI18N
        jButton3.setText("Hapus");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setBackground(new java.awt.Color(102, 255, 204));
        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/refresh.png"))); // NOI18N
        jButton4.setText("Bersihkan");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void tblRuleMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRuleMouseClicked
        // TODO add your handling code here:
        String keyword = t_cari.getText();
        __CariRule(keyword);
    }//GEN-LAST:event_tblRuleMouseClicked

    private void t_cariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_t_cariKeyReleased
        // TODO add your handling code here:
        _clickTabelDataRule();
    }//GEN-LAST:event_t_cariKeyReleased

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        _btnSimpanRule();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        _btnUbahRule();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        _btnHapusRule();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        _refresh();
    }//GEN-LAST:event_jButton4ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(FrmRuleAturan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FrmRuleAturan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FrmRuleAturan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FrmRuleAturan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmRuleAturan().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanelLoadGejala;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextField t_cari;
    private javax.swing.JComboBox<String> t_comboBoxKerusakan;
    private javax.swing.JTextField t_kodeRule;
    private javax.swing.JTable tblRule;
    // End of variables declaration//GEN-END:variables
}
