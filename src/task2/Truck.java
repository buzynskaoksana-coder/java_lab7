package task2;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;

/** Вантажний автомобіль: кабіна + кузов, повернутий у напрямку руху. */
public class Truck extends Vehicle {

    public Truck(double x, double y, double targetX, double targetY, boolean parked) {
        super(x, y, targetX, targetY, parked);
    }

    @Override
    public void draw(Graphics2D g) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.rotate(heading);
        // колеса
        g.setColor(Color.BLACK);
        g.fillRect(-15, -10, 7, 3);
        g.fillRect(-15, 7, 7, 3);
        g.fillRect(8, -10, 6, 3);
        g.fillRect(8, 7, 6, 3);
        // кузов
        g.setColor(new Color(40, 110, 60));
        g.fillRect(-18, -8, 24, 16);
        // кабіна
        g.setColor(new Color(230, 140, 20));
        g.fillRect(7, -7, 10, 14);
        g.setColor(new Color(170, 220, 255));
        g.fillRect(14, -5, 3, 10);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(-18, -8, 24, 16);
        g.drawRect(7, -7, 10, 14);
        g.setTransform(old);
    }
}
