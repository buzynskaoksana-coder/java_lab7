package task2;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.util.List;

/** Область симуляції: зони призначення та транспорт. Малювання - лише в EDT. */
public class CityPanel extends JPanel {

    private final List<Vehicle> vehicles;

    public CityPanel(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
        setPreferredSize(new Dimension(1000, 480));
        setBackground(new Color(225, 225, 220));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        // зони призначення
        g2.setColor(new Color(200, 230, 205));
        g2.fillRect(0, 0, w / 2, h / 2);
        g2.setColor(new Color(250, 215, 210));
        g2.fillRect(w / 2, h / 2, w - w / 2, h - h / 2);
        g2.setColor(Color.GRAY);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
        g2.drawString("Зона вантажівок", 8, 16);
        g2.drawString("Зона легковиків", w / 2 + 8, h / 2 + 16);

        BasicStroke dashed = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{3f, 5f}, 0f);

        synchronized (vehicles) {                         // потокобезпечний обхід колекції
            // шлях до цілі для тих, хто ще рухається
            g2.setStroke(dashed);
            g2.setColor(new Color(120, 120, 120));
            for (Vehicle v : vehicles) {
                if (!v.parked) {
                    g2.draw(new Line2D.Double(v.x, v.y, v.targetX, v.targetY));
                    g2.drawLine((int) v.targetX - 3, (int) v.targetY - 3, (int) v.targetX + 3, (int) v.targetY + 3);
                    g2.drawLine((int) v.targetX - 3, (int) v.targetY + 3, (int) v.targetX + 3, (int) v.targetY - 3);
                }
            }
            g2.setStroke(new BasicStroke(1f));
            for (Vehicle v : vehicles) {
                v.draw(g2);
            }
        }
        g2.dispose();
    }
}
