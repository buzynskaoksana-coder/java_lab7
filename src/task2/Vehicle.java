package task2;

import java.awt.Graphics2D;

/**
 * Базовий клас транспортного засобу.
 * (x, y) - поточне положення, (targetX, targetY) - цільова точка.
 * Поля змінюються лише під монітором спільної колекції.
 */
public abstract class Vehicle {

    double x, y;
    final double targetX, targetY;
    double heading;          // кут напрямку руху, рад (для малювання)
    boolean parked;          // true - об'єкт досяг цілі (або з'явився в зоні) і стоїть

    protected Vehicle(double x, double y, double targetX, double targetY, boolean parked) {
        this.x = x;
        this.y = y;
        this.targetX = targetX;
        this.targetY = targetY;
        this.parked = parked;
        this.heading = Math.atan2(targetY - y, targetX - x);
    }

    public boolean isParked() {
        return parked;
    }

    /** Малювання (лише в потоці EDT). */
    public abstract void draw(Graphics2D g);
}
