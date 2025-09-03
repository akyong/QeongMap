/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package qeongmap;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.net.URI;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import java.awt.Desktop;
import java.net.URISyntaxException;

/**
 *
 * @author bobby
 */
public class MainForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainForm.class.getName());
    private File selectedFile;
    
    // Daftar 25 warna yang akan digunakan dalam gambar
    private final Color[] palette = new Color[]{
        Color.BLACK, Color.WHITE, Color.RED, Color.GREEN, Color.BLUE,
        Color.CYAN, Color.MAGENTA, Color.YELLOW, Color.GRAY, new Color(255, 165, 0), 
        new Color(0, 255, 0), new Color(0, 0, 255), new Color(255, 0, 255), new Color(255, 255, 0),
        new Color(128, 0, 0), new Color(0, 128, 0), new Color(0, 0, 128), new Color(128, 128, 0),
        new Color(0, 128, 128), new Color(128, 0, 128), new Color(64, 64, 64), new Color(192, 192, 192),
        new Color(255, 192, 203), new Color(0, 0, 0), new Color(0, 255, 255), new Color(128, 128, 128)
    };
    
    /**
     * Creates new form MainForm
     */
    public MainForm() {
        initComponents();
        setTitle("Image Converter");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        jButton3.setVisible(false);
//        setLayout(new FlowLayout());
//        setLayout(new GridBagLayout());
        
         jButton1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Pilih file gambar menggunakan JFileChooser
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png", "bmp"));
                int returnValue = fileChooser.showOpenDialog(null);
                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    selectedFile = fileChooser.getSelectedFile();
                    jLabel1.setText("Selected File: " + selectedFile.getAbsolutePath());
                }
            }
        });
    }
     // Menemukan warna yang paling mendekati dari palet 25 warna
    private Color getClosestColor(Color targetColor) {
        Color closestColor = null;
        int minDistance = Integer.MAX_VALUE;

        for (Color c : palette) {
            int distance = getColorDistance(targetColor, c);
            if (distance < minDistance) {
                minDistance = distance;
                closestColor = c;
            }
        }

        return closestColor;
    }

     // Menghitung jarak antara dua warna (berdasarkan rumus Euclidean di ruang warna RGB)
    private int getColorDistance(Color c1, Color c2) {
        int rDiff = c1.getRed() - c2.getRed();
        int gDiff = c1.getGreen() - c2.getGreen();
        int bDiff = c1.getBlue() - c2.getBlue();
        return rDiff * rDiff + gDiff * gDiff + bDiff * bDiff;
    }

    
    public String testABC(File selectedFile, int newWidth, String outputFileName){
        
         if (selectedFile != null) {
            try {
               
                // Baca gambar
                BufferedImage img = ImageIO.read(selectedFile);

                // Menghitung rasio aspek
                int originalWidth = img.getWidth();
                int originalHeight = img.getHeight();
                double aspectRatio = (double) originalHeight / (double) originalWidth;

                // Tentukan tinggi baru berdasarkan lebar 144px dan rasio aspek
//                int newWidth = 144;
                int newHeight = (int) (newWidth * aspectRatio);

                 // Ubah ukuran gambar menjadi 144px lebar, tinggi disesuaikan
                Image scaledImage = img.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
                BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = resizedImage.createGraphics();
                g2d.drawImage(scaledImage, 0, 0, null);
                g2d.dispose();

                // Terapkan quantization dengan 25 warna
                BufferedImage quantizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);

                for (int y = 0; y < newHeight; y++) {
                    for (int x = 0; x < newWidth; x++) {
                        Color pixelColor = new Color(resizedImage.getRGB(x, y));
                        Color closestColor = getClosestColor(pixelColor);
                        quantizedImage.setRGB(x, y, closestColor.getRGB());
                    }
                }

                // Simpan gambar sebagai BMP
                String outputFile = selectedFile.getParent() + File.separator + outputFileName+".bmp";
                ImageIO.write(quantizedImage, "BMP", new File(outputFile));
                System.out.println("Konversi selesai! File disimpan di: " + outputFile);
                return outputFile;

            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Terjadi kesalahan saat memproses gambar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(null, "Pilih file gambar terlebih dahulu!", "Error", JOptionPane.WARNING_MESSAGE);
        }
        return null;
    }

     private void loadImage(BufferedImage image) {
         ImagePanel imagePanel = new ImagePanel(image); // Membuat panel gambar
         this.add(imagePanel, BorderLayout.CENTER); // Menambah panel gambar ke mainPanel
         // Memaksa layout untuk digambar ulang
         this.revalidate();
         imagePanel.show();
    }
    
    public void viewImage(File selectedFile, int newWidth){
        if (selectedFile != null) {
            try {
                
                // Baca gambar
                BufferedImage img = ImageIO.read(selectedFile);

                // Menghitung rasio aspek
                int originalWidth = img.getWidth();
                int originalHeight = img.getHeight();
                double aspectRatio = (double) originalHeight / (double) originalWidth;

                // Tentukan tinggi baru berdasarkan lebar 144px dan rasio aspek
//                int newWidth = 144;
                int newHeight = (int) (newWidth * aspectRatio);

                 // Ubah ukuran gambar menjadi 144px lebar, tinggi disesuaikan
                Image scaledImage = img.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
                BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = resizedImage.createGraphics();
                g2d.drawImage(scaledImage, 0, 0, null);
                g2d.dispose();

                // Terapkan quantization dengan 25 warna
                BufferedImage quantizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);

                for (int y = 0; y < newHeight; y++) {
                    for (int x = 0; x < newWidth; x++) {
                        Color pixelColor = new Color(resizedImage.getRGB(x, y));
                        Color closestColor = getClosestColor(pixelColor);
                        quantizedImage.setRGB(x, y, closestColor.getRGB());
                    }
                }

                loadImage(quantizedImage);

            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Terjadi kesalahan saat memproses gambar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(null, "Pilih file gambar terlebih dahulu!", "Error", JOptionPane.WARNING_MESSAGE);
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton3 = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        jMenuItem2 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Qeong Map");
        setMinimumSize(new java.awt.Dimension(750, 500));
        setModalExclusionType(java.awt.Dialog.ModalExclusionType.TOOLKIT_EXCLUDE);

        jButton1.setText("Select File");
        jButton1.setToolTipText("Pilih file yang ingin diubah");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jLabel1.setText("File: ");

        jButton2.setText("Process");
        jButton2.setToolTipText("GASKAN!");
        jButton2.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel2.setText("Output File Name :");

        jLabel3.setText("Size :");

        jTextField1.setText("converted_file");
        jTextField1.setToolTipText("Nama File yang dihasilkan");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "60 Pixels", "72 Pixels", "84 Pixels" }));

        jButton3.setText("jButton3");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jMenu1.setText("File");

        jMenuItem1.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_Q, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        jMenuItem1.setText("Exit");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem1);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("About");

        jMenuItem2.setText("Author");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem2);

        jMenuBar1.add(jMenu2);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton3)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addGap(31, 31, 31)
                        .addComponent(jLabel1))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel2)
                                .addComponent(jLabel3))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jTextField1, javax.swing.GroupLayout.DEFAULT_SIZE, 133, Short.MAX_VALUE)
                                .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addContainerGap(608, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(48, 48, 48)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jButton1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addComponent(jButton3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(171, Short.MAX_VALUE))
        );

        setSize(new java.awt.Dimension(895, 423));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        int selectedSize = jComboBox1.getSelectedIndex();
        int widthBMP;

        switch (selectedSize) {
            case 0:
                widthBMP = 60;
                break;
            case 1:
                widthBMP = 72;
                break;
            case 2:
                widthBMP = 84;
                break;
            default:
                widthBMP = 60;
        }
        System.out.println("size bmp is " + widthBMP);
        
        if(selectedFile != null){
            String returner = testABC(selectedFile, widthBMP, jTextField1.getText());
            String custommessage = String.format("Konversi selesai! File disimpan di: %s",returner);
            JOptionPane.showMessageDialog(null,custommessage, "Information", JOptionPane.INFORMATION_MESSAGE);
        }
        else{
            JOptionPane.showMessageDialog(null, "Pilih file gambar terlebih dahulu!", "Error", JOptionPane.WARNING_MESSAGE);
        }
        
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        // TODO add your handling code here:
        if(Desktop.isDesktopSupported())
        {
            try {
                Desktop.getDesktop().browse(new URI("http://www.bobbyakyong.com"));
            } catch (URISyntaxException ex) {
                System.getLogger(MainForm.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            } catch (IOException ex) {
                System.getLogger(MainForm.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
         int selectedSize = jComboBox1.getSelectedIndex();
        int widthBMP;

        switch (selectedSize) {
            case 0:
                widthBMP = 60;
                break;
            case 1:
                widthBMP = 72;
                break;
            case 2:
                widthBMP = 84;
                break;
            default:
                widthBMP = 60;
        }
   
        viewImage(selectedFile, widthBMP);
        // Menampilkan JFrame
       
    }//GEN-LAST:event_jButton3ActionPerformed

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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MainForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
