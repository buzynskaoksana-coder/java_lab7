package task2;

import javax.swing.JComponent;
import java.awt.geom.Rectangle2D;
import java.util.List;

/**
 * Потік легкових автомобілів: після появи рухаються по прямій зі швидкістю V
 * до випадкової цільової точки в правій нижній чверті області
 * (прямокутник з кутом [w/2, h/2] і розмірами w/2 x h/2).
 */
public class CarAI extends BaseAI {

    public CarAI(List<Vehicle> vehicles, JComponent canvas) {
        super("Потік легковиків", vehicles, canvas);
    }

    @Override
    protected boolean owns(Vehicle v) {
        return v instanceof Car;
    }

    @Override
    protected Rectangle2D targetZone(double w, double h) {
        return new Rectangle2D.Double(w / 2, h / 2, w / 2, h / 2);
    }

    @Override
    protected Vehicle create(double x, double y, double tx, double ty, boolean parked) {
        return new Car(x, y, tx, ty, parked);
    }

    @Override
    protected void move(Vehicle v, double dt) {
        driveToTarget(v, dt);
    }
}
