package task2;

import javax.swing.JComponent;
import java.awt.geom.Rectangle2D;
import java.util.List;

/**
 * Потік вантажних автомобілів: після появи рухаються по прямій зі швидкістю V
 * до випадкової цільової точки в лівій верхній чверті області
 * (прямокутник з кутом [0, 0] і розмірами w/2 x h/2).
 */
public class TruckAI extends BaseAI {

    public TruckAI(List<Vehicle> vehicles, JComponent canvas) {
        super("Потік вантажівок", vehicles, canvas);
    }

    @Override
    protected boolean owns(Vehicle v) {
        return v instanceof Truck;
    }

    @Override
    protected Rectangle2D targetZone(double w, double h) {
        return new Rectangle2D.Double(0, 0, w / 2, h / 2);
    }

    @Override
    protected Vehicle create(double x, double y, double tx, double ty, boolean parked) {
        return new Truck(x, y, tx, ty, parked);
    }

    @Override
    protected void move(Vehicle v, double dt) {
        driveToTarget(v, dt);
    }
}
