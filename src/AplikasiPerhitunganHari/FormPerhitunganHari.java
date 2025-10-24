
package AplikasiPerhitunganHari;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.event.ChangeEvent;

public class FormPerhitunganHari extends javax.swing.JFrame {
    private LocalDate tanggalPertama = null;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormPerhitunganHari.class.getName());

    /**
     * Creates new form FormPerhitunganHari
     */
    public FormPerhitunganHari() {
        initComponents();
        setupInitialValues();
        setupListeners();
    }
    private void setupInitialValues() {
        // Set tahun saat ini
        int tahunSekarang = LocalDate.now().getYear();
    spnTahun.setValue(tahunSekarang);
    
    // Hilangkan pemisah ribuan (titik) di spinner tahun
    JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spnTahun, "#");
    spnTahun.setEditor(editor);
    
    // Set bulan saat ini
    int bulanSekarang = LocalDate.now().getMonthValue() - 1;
    cmbBulan.setSelectedIndex(bulanSekarang);
    
    // Set tampilan awal
    txtHasil.setText("Silakan pilih bulan dan tahun, lalu klik 'Hitung Jumlah Hari'");
    
    // Center form
    setLocationRelativeTo(null);
    }
    
    /**
     * Setup event listeners tambahan
     */
    private void setupListeners() {
        // Listener untuk perubahan spinner tahun
        spnTahun.addChangeListener((ChangeEvent e) -> {
            updateKalender();
        });
    }
    
    /**
     * Update kalender saat bulan/tahun berubah
     */
    private void updateKalender() {
        int bulan = cmbBulan.getSelectedIndex();
        int tahun = (Integer) spnTahun.getValue();
        
        Calendar cal = jCalendar.getCalendar();
        cal.set(Calendar.MONTH, bulan);
        cal.set(Calendar.YEAR, tahun);
        jCalendar.setCalendar(cal);
    }

    /**
     * Method untuk menghitung dan menampilkan informasi hari
     */
    private void hitungJumlahHari() {
        try {
            // Ambil input dari user
            int bulan = cmbBulan.getSelectedIndex() + 1; // +1 karena index mulai dari 0
            int tahun = (Integer) spnTahun.getValue();
            
            // Gunakan YearMonth untuk perhitungan
            YearMonth yearMonth = YearMonth.of(tahun, bulan);
            int jumlahHari = yearMonth.lengthOfMonth();
            
            // Ambil informasi hari pertama dan terakhir
            LocalDate hariPertama = yearMonth.atDay(1);
            LocalDate hariTerakhir = yearMonth.atEndOfMonth();
            
            // Format tanggal
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
            DateTimeFormatter formatterHari = DateTimeFormatter.ofPattern("EEEE");
            
            // Cek tahun kabisat
            boolean kabisat = yearMonth.isLeapYear();
            String infoKabisat = kabisat ? "YA (Tahun Kabisat)" : "TIDAK";
            
            // Nama bulan
            String namaBulan = cmbBulan.getSelectedItem().toString();
            
            // Tampilkan hasil
            StringBuilder hasil = new StringBuilder();
            hasil.append("========================================\n");
            hasil.append("   HASIL PERHITUNGAN HARI\n");
            hasil.append("========================================\n\n");
            hasil.append("Bulan          : ").append(namaBulan).append("\n");
            hasil.append("Tahun          : ").append(tahun).append("\n");
            hasil.append("Tahun Kabisat  : ").append(infoKabisat).append("\n\n");
            hasil.append("----------------------------------------\n");
            hasil.append("Jumlah Hari    : ").append(jumlahHari).append(" hari\n");
            hasil.append("----------------------------------------\n\n");
            hasil.append("Hari Pertama   :\n");
            hasil.append("  ").append(hariPertama.format(formatter)).append("\n");
            hasil.append("  (").append(hariPertama.format(formatterHari)).append(")\n\n");
            hasil.append("Hari Terakhir  :\n");
            hasil.append("  ").append(hariTerakhir.format(formatter)).append("\n");
            hasil.append("  (").append(hariTerakhir.format(formatterHari)).append(")\n\n");
            hasil.append("========================================\n");
            
            txtHasil.setText(hasil.toString());
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Method untuk menghitung selisih hari antara dua tanggal
     */
    private void hitungSelisihHari() {
        try {
            // Ambil tanggal dari kalender
            Calendar cal = jCalendar.getCalendar();
            LocalDate tanggalDipilih = LocalDate.of(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            );
            
            if (tanggalPertama == null) {
                // Simpan tanggal pertama
                tanggalPertama = tanggalDipilih;
                
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
                String pesan = "Tanggal pertama telah dipilih:\n" + 
                              tanggalPertama.format(formatter) + 
                              "\n\nSilakan pilih tanggal kedua dari kalender,\n" +
                              "lalu klik 'Hitung Selisih Hari' lagi.";
                
                txtHasil.setText(pesan);
                btnSelisih.setText("Pilih Tanggal Kedua");
                
            } else {
                // Hitung selisih dengan tanggal kedua
                LocalDate tanggalKedua = tanggalDipilih;
                
                // Hitung selisih hari
                long selisihHari = Math.abs(ChronoUnit.DAYS.between(tanggalPertama, tanggalKedua));
                long selisihMinggu = selisihHari / 7;
                long sisaHari = selisihHari % 7;
                
                // Format tanggal
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
                
                // Tampilkan hasil
                StringBuilder hasil = new StringBuilder();
                hasil.append("========================================\n");
                hasil.append("   HASIL PERHITUNGAN SELISIH HARI\n");
                hasil.append("========================================\n\n");
                hasil.append("Tanggal Pertama:\n");
                hasil.append("  ").append(tanggalPertama.format(formatter)).append("\n\n");
                hasil.append("Tanggal Kedua:\n");
                hasil.append("  ").append(tanggalKedua.format(formatter)).append("\n\n");
                hasil.append("----------------------------------------\n");
                hasil.append("Selisih Hari   : ").append(selisihHari).append(" hari\n");
                hasil.append("Atau           : ").append(selisihMinggu).append(" minggu ");
                hasil.append(sisaHari).append(" hari\n");
                hasil.append("----------------------------------------\n");
                hasil.append("========================================\n");
                
                txtHasil.setText(hasil.toString());
                
                // Reset untuk perhitungan berikutnya
                tanggalPertama = null;
                btnSelisih.setText("Hitung Selisih Hari");
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            tanggalPertama = null;
            btnSelisih.setText("Hitung Selisih Hari");
        }
    }
    
    /**
     * Method untuk reset form
     */
    private void resetForm() {
        // Reset ke nilai awal
        int tahunSekarang = LocalDate.now().getYear();
        int bulanSekarang = LocalDate.now().getMonthValue() - 1;
        
        spnTahun.setValue(tahunSekarang);
        cmbBulan.setSelectedIndex(bulanSekarang);
        
        // Reset kalender
        jCalendar.setCalendar(Calendar.getInstance());
        
        // Reset tanggal untuk selisih
        tanggalPertama = null;
        btnSelisih.setText("Hitung Selisih Hari");
        
        // Reset text area
        txtHasil.setText("Silakan pilih bulan dan tahun, lalu klik 'Hitung Jumlah Hari'");
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        lblBulan = new javax.swing.JLabel();
        cmbBulan = new javax.swing.JComboBox<>();
        lblTahun = new javax.swing.JLabel();
        spnTahun = new javax.swing.JSpinner();
        lblKalender = new javax.swing.JLabel();
        jCalendar = new com.toedter.calendar.JCalendar();
        btnHitung = new javax.swing.JButton();
        btnSelisih = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        panelHasil = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtHasil = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblJudul.setText("APLIKASI PERHITUNGAN HARI");

        lblBulan.setText("Pilih Bulan                 :");

        cmbBulan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Januari", "Februari ", "Maret ", "April ", "Mei ", "Juni ", "Juli", "Agustus", "September ", "Oktober ", "November", "Desember" }));

        lblTahun.setText("Masukkan Tahun       :");

        spnTahun.setMaximumSize(new java.awt.Dimension(1900, 1900));

        lblKalender.setText("Pilih dari Kalender    :");

        jCalendar.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                jCalendarPropertyChange(evt);
            }
        });

        btnHitung.setText("Hitung Jumlah Hari");
        btnHitung.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHitungActionPerformed(evt);
            }
        });

        btnSelisih.setText("Hitung Selisih Hari");
        btnSelisih.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelisihActionPerformed(evt);
            }
        });

        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        txtHasil.setEditable(false);
        txtHasil.setColumns(10);
        txtHasil.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        txtHasil.setRows(8);
        jScrollPane1.setViewportView(txtHasil);

        javax.swing.GroupLayout panelHasilLayout = new javax.swing.GroupLayout(panelHasil);
        panelHasil.setLayout(panelHasilLayout);
        panelHasilLayout.setHorizontalGroup(
            panelHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
        );
        panelHasilLayout.setVerticalGroup(
            panelHasilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelHasilLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jCalendar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addContainerGap())
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnHitung)
                                .addGap(36, 36, 36)
                                .addComponent(btnSelisih, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 49, Short.MAX_VALUE)
                                .addComponent(btnReset)
                                .addGap(41, 41, 41))))
                    .addComponent(lblKalender, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(panelHasil, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblJudul)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                            .addComponent(lblTahun)
                                            .addGap(18, 18, 18)
                                            .addComponent(spnTahun, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(lblBulan)
                                            .addGap(18, 18, 18)
                                            .addComponent(cmbBulan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul)
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBulan)
                    .addComponent(cmbBulan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTahun)
                    .addComponent(spnTahun, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 10, Short.MAX_VALUE)
                .addComponent(lblKalender)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jCalendar, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHitung, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSelisih, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset))
                .addGap(31, 31, 31)
                .addComponent(panelHasil, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnHitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHitungActionPerformed
    hitungJumlahHari();
    }//GEN-LAST:event_btnHitungActionPerformed

    private void btnSelisihActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelisihActionPerformed
    hitungSelisihHari();
    }//GEN-LAST:event_btnSelisihActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
    resetForm();
    }//GEN-LAST:event_btnResetActionPerformed

    private void jCalendarPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_jCalendarPropertyChange
    if ("calendar".equals(evt.getPropertyName())) {
            Calendar cal = jCalendar.getCalendar();
            cmbBulan.setSelectedIndex(cal.get(Calendar.MONTH));
            spnTahun.setValue(cal.get(Calendar.YEAR));
        }    // TODO add your handling code here:
    }//GEN-LAST:event_jCalendarPropertyChange

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
    /* Set the Nimbus look and feel */
    //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
    try {
        for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) {
                javax.swing.UIManager.setLookAndFeel(info.getClassName());
                break;
            }
        }
    } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
        logger.log(java.util.logging.Level.SEVERE, null, ex);
    }
    //</editor-fold>

    /* Create and display the form */
    java.awt.EventQueue.invokeLater(() -> {
        new FormPerhitunganHari().setVisible(true);
    });
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHitung;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSelisih;
    private javax.swing.JComboBox<String> cmbBulan;
    private com.toedter.calendar.JCalendar jCalendar;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBulan;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKalender;
    private javax.swing.JLabel lblTahun;
    private javax.swing.JPanel panelHasil;
    private javax.swing.JSpinner spnTahun;
    private javax.swing.JTextArea txtHasil;
    // End of variables declaration//GEN-END:variables
}
