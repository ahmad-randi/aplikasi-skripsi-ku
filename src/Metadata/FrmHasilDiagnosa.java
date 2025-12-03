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
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import koneksi.Koneksi;

/**
 *
 * @author Randi
 */
public class FrmHasilDiagnosa extends javax.swing.JFrame {
    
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
    
    private void _tabelHasilDiagnosa() {
        DefaultTableModel tb = new DefaultTableModel();
        tb.addColumn("Kode Diagnosa");
        tb.addColumn("Kode Pelanggan");
        tb.addColumn("Nama Pelanggan");
        tb.addColumn("Kerusakan");
        tb.addColumn("Gejala");
        tb.addColumn("Solusi");

        try {
            Connection con = Koneksi.getKoneksi();
            String sql = "SELECT d.kode_diagnosa, d.kode_pelanggan, p.nama_pelanggan, " +
                         "d.nama_kerusakan, d.gejala, d.solusi " +
                         "FROM diagnosa d " +
                         "JOIN pelanggan p ON d.kode_pelanggan = p.kode_pelanggan " +
                         "ORDER BY d.kode_diagnosa ASC";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                tb.addRow(new Object[]{
                    rs.getString("kode_diagnosa"),
                    rs.getString("kode_pelanggan"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("nama_kerusakan"),
                    rs.getString("gejala"),
                    rs.getString("solusi")
                });
            }

            tblHasilDiagnosa.setModel(tb);
            _styleTable(tblHasilDiagnosa);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal menampilkan data diagnosa: " + e.getMessage());
        }
    }
    
    private void __CariHasilDiagnosa(String keyword) {
        DefaultTableModel tb = new DefaultTableModel();
        tb.addColumn("Kode Diagnosa");
        tb.addColumn("Kode Pelanggan");
        tb.addColumn("Nama Pelanggan");
        tb.addColumn("Kerusakan");
        tb.addColumn("Gejala");
        tb.addColumn("Solusi");

        try {
            Connection con = Koneksi.getKoneksi();
            String sql = "SELECT d.kode_diagnosa, d.kode_pelanggan, p.nama_pelanggan, " +
                         "d.nama_kerusakan, d.gejala, d.solusi " +
                         "FROM diagnosa d " +
                         "JOIN pelanggan p ON d.kode_pelanggan = p.kode_pelanggan " +
                         "WHERE d.kode_diagnosa LIKE ? OR d.kode_pelanggan LIKE ? " +
                         "OR p.nama_pelanggan LIKE ? OR d.nama_kerusakan LIKE ?";

            PreparedStatement pst = con.prepareStatement(sql);
            String cari = "%" + keyword.trim() + "%";
            pst.setString(1, cari);
            pst.setString(2, cari);
            pst.setString(3, cari);
            pst.setString(4, cari);

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                tb.addRow(new Object[]{
                    rs.getString("kode_diagnosa"),
                    rs.getString("kode_pelanggan"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("nama_kerusakan"),
                    rs.getString("gejala"),
                    rs.getString("solusi")
                });
            }

            tblHasilDiagnosa.setModel(tb);
            _styleTable(tblHasilDiagnosa);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal mencari hasil diagnosa: " + e.getMessage());
        }
    }

    /**
     * Creates new form FrmHasilDiagnosa
     */
    public FrmHasilDiagnosa() {
        initComponents();
        _tabelHasilDiagnosa();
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
        jLabel1 = new javax.swing.JLabel();
        t_cari = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblHasilDiagnosa = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 204));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "HASIL DIAGNOSIS KERUSAKAN", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Rockwell", 0, 18))); // NOI18N

        jLabel1.setFont(new java.awt.Font("Rockwell", 0, 14)); // NOI18N
        jLabel1.setText("Cari");

        t_cari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                t_cariKeyReleased(evt);
            }
        });

        tblHasilDiagnosa.setModel(new javax.swing.table.DefaultTableModel(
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
        tblHasilDiagnosa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHasilDiagnosaMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblHasilDiagnosa);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 978, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(t_cari)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(t_cari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 431, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void t_cariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_t_cariKeyReleased
        // TODO add your handling code here:
        String keyword = t_cari.getText();
        __CariHasilDiagnosa(keyword);
    }//GEN-LAST:event_t_cariKeyReleased

    private void tblHasilDiagnosaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHasilDiagnosaMouseClicked
        // TODO add your handling code here:
        int row = tblHasilDiagnosa.getSelectedRow();
        if (row != -1) {
            String kodeDiagnosa = tblHasilDiagnosa.getValueAt(row, 0).toString();
            String kodePelanggan = tblHasilDiagnosa.getValueAt(row, 1).toString();
            String namaPelanggan = tblHasilDiagnosa.getValueAt(row, 2).toString();
            String kerusakan = tblHasilDiagnosa.getValueAt(row, 3).toString();
            String gejala = tblHasilDiagnosa.getValueAt(row, 4).toString();
            String solusi = tblHasilDiagnosa.getValueAt(row, 5).toString();

            String detail = "Kode Diagnosa  : " + kodeDiagnosa + "\n"
                          + "Kode Pelanggan : " + kodePelanggan + "\n"
                          + "Nama Pelanggan : " + namaPelanggan + "\n"
                          + "Kerusakan      : " + kerusakan + "\n"
                          + "Gejala         : " + gejala + "\n"
                          + "Solusi         : " + solusi;

            JTextArea textArea = new JTextArea(detail);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));

            // Tombol custom
            Object[] options = {"Hapus", "Tutup"};

            int result = JOptionPane.showOptionDialog(null, scrollPane, "Detail Diagnosa",
                    JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[1]);

            // Jika tombol "Hapus" diklik
            if (result == JOptionPane.YES_OPTION) {
                try {
                    Connection con = Koneksi.getKoneksi();
                    String sql = "DELETE FROM diagnosa WHERE kode_diagnosa = ?";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setString(1, kodeDiagnosa);
                    int confirm = JOptionPane.showConfirmDialog(null, 
                        "Yakin ingin menghapus data ini?", 
                        "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

                    if (confirm == JOptionPane.YES_OPTION) {
                        ps.executeUpdate();
                        JOptionPane.showMessageDialog(null, "Data berhasil dihapus.");

                        // Refresh tabel
                        _tabelHasilDiagnosa();
                    }
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(null, "Gagal menghapus data: " + e.getMessage());
                }
            }
        }
    }//GEN-LAST:event_tblHasilDiagnosaMouseClicked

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
            java.util.logging.Logger.getLogger(FrmHasilDiagnosa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FrmHasilDiagnosa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FrmHasilDiagnosa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FrmHasilDiagnosa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmHasilDiagnosa().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField t_cari;
    private javax.swing.JTable tblHasilDiagnosa;
    // End of variables declaration//GEN-END:variables
}
