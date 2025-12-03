/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Panel;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
/**
 *
 * @author Randi
 */
public class PanelDash extends JPanel{
    private Image image;
    public PanelDash() {
    image = new ImageIcon(getClass().getResource("dashboard.jpg")).getImage();
        }

        @Override
        protected void paintComponent(Graphics grphcs) {
            super.paintComponent(grphcs);

            Graphics2D gd = (Graphics2D) grphcs.create();
            gd.drawImage(image, 0, 0, getWidth(), getHeight(), null);
            gd.dispose();
    }
}
