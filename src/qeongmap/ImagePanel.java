/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package qeongmap;

import javax.swing.*;
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;

/**
 *
 * @author bobby - WWW.BOBBYAKYONG.COM
 */
public class ImagePanel extends JPanel {
        private BufferedImage image;

        public ImagePanel(BufferedImage image) {
            this.image = image;
        }

        // Override paintComponent untuk menggambar gambar
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g); // Panggil super untuk menjaga komponen lain tetap digambar
            if (image != null) {
                g.drawImage(image, 0, 0, this); // Gambar gambar di koordinat (0,0)
            }
        }
    }
