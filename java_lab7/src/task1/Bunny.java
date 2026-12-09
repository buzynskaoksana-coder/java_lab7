package task1;

/**
 * Кролик. Координати та швидкість змінює робочий потік, а читає потік EDT,
 * тому всі методи, що працюють зі станом, синхронізовані (монітор - сам об'єкт).
 */
public class Bunny {

    public enum Type { COMMON, ALBINO }

    public static final double RADIUS = 14;    // "розмір" кролика для перевірки меж

    private final Type type;
    private double x, y;        // центр, пікселі
    private double vx, vy;      // швидкість, пікселі за секунду

    public Bunny(Type type, double x, double y, double vx, double vy) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    public Type getType() {
        return type;
    }

    /** Новий напрямок руху з модулем швидкості speed. */
    public synchronized void setDirection(double angle, double speed) {
        vx = speed * Math.cos(angle);
        vy = speed * Math.sin(angle);
    }

    /**
     * Переміщення за час dt з відбиванням від меж поля width x height.
     * Для альбіноса vy = 0, тому він рухається лише вздовж осі X і розвертається біля країв.
     */
    public synchronized void update(double dt, int width, int height) {
        x += vx * dt;
        y += vy * dt;
        if (x < RADIUS)          { x = RADIUS;          vx = Math.abs(vx); }
        if (x > width - RADIUS)  { x = width - RADIUS;  vx = -Math.abs(vx); }
        if (y < RADIUS)          { y = RADIUS;          vy = Math.abs(vy); }
        if (y > height - RADIUS) { y = height - RADIUS; vy = -Math.abs(vy); }
    }

    /** Узгоджений знімок стану для малювання: {x, y, кут напрямку}. */
    public synchronized double[] snapshot() {
        return new double[]{x, y, Math.atan2(vy, vx)};
    }
}
