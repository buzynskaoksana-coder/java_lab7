package task2;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;

/** Легковий автомобіль: заокруглений корпус з лобовим склом. */
public class Car extends Vehicle {

    public Car(double x, double y, double targetX, double targetY, boolean parked) {
        super(x, y, targetX, targetY, parked);
    }

    @Override
    public void draw(Graphics2D g) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.rotate(heading);
        g.setColor(Color.BLACK);
        g.fillRect(-9, -8, 5, 2);
        g.fillRect(-9, 6, 5, 2);
        g.fillRect(4, -8, 5, 2);
        g.fillRect(4, 6, 5, 2);
        g.setColor(new Color(200, 30, 45));
        g.fillRoundRect(-12, -6, 24, 12, 7, 7);
        g.setColor(new Color(170, 220, 255));
        g.fillRect(2, -4, 4, 8);                 // лобове скло
        g.fillRect(-8, -4, 3, 8);                // заднє скло
        g.setColor(new Color(90, 0, 10));
        g.drawRoundRect(-12, -6, 24, 12, 7, 7);
        g.setTransform(old);
    }
}
