package task2;

import javax.swing.JComponent;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Random;

/**
 * Абстрактний клас BaseAI (реалізує Runnable) - базова поведінка об'єктів
 * як окремого потоку виконання. Працює зі спільною колекцією vehicles
 * (Collections.synchronizedList; усі обходи - у synchronized (vehicles)).
 *
 * Спадкоємці задають свою цільову зону і створюють об'єкти свого виду.
 * Пауза: керуючий прапорець paused + wait()/notifyAll() на моніторі this.
 */
public abstract class BaseAI implements Runnable {

    public static final double V = 70;           // швидкість, пікселів за секунду
    private static final int STEP_MS = 25;       // крок симуляції (~40 оновлень за секунду)

    protected final List<Vehicle> vehicles;      // спільна колекція
    protected final Random random = new Random();
    private final JComponent canvas;
    private final String name;

    private Thread thread;
    private volatile boolean running = true;
    private boolean paused;                      // захищено монітором this

    protected BaseAI(String name, List<Vehicle> vehicles, JComponent canvas) {
        this.name = name;
        this.vehicles = vehicles;
        this.canvas = canvas;
    }

    // ---------- методи, які реалізують спадкоємці ----------

    /** Чи керує цей потік даним об'єктом. */
    protected abstract boolean owns(Vehicle v);

    /** Цільова зона для поточного розміру області. */
    protected abstract Rectangle2D targetZone(double width, double height);

    /** Створення об'єкта свого виду. */
    protected abstract Vehicle create(double x, double y, double tx, double ty, boolean parked);

    /** Алгоритм переміщення об'єкта за час dt. */
    protected abstract void move(Vehicle v, double dt);

    // ---------- спільна логіка ----------

    /** Рух по прямій зі швидкістю V до цільової точки; на цілі об'єкт зупиняється. */
    protected void driveToTarget(Vehicle v, double dt) {
        if (v.parked) {
            return;
        }
        double dx = v.targetX - v.x;
        double dy = v.targetY - v.y;
        double distance = Math.hypot(dx, dy);
        double step = V * dt;
        if (distance <= step) {
            v.x = v.targetX;
            v.y = v.targetY;
            v.parked = true;
        } else {
            v.x += dx / distance * step;
            v.y += dy / distance * step;
            v.heading = Math.atan2(dy, dx);
        }
    }

    /**
     * Поява нових об'єктів у випадкових точках області.
     * Ціль - випадкова точка в зоні потоку. Якщо об'єкт одразу з'явився
     * в цій зоні, він залишається нерухомим.
     */
    public void spawn(int count) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        Rectangle2D zone = targetZone(w, h);
        double m = 20;
        for (int i = 0; i < count; i++) {
            double x = m + random.nextDouble() * (w - 2 * m);
            double y = m + random.nextDouble() * (h - 2 * m);
            double tx = zone.getX() + m + random.nextDouble() * (zone.getWidth() - 2 * m);
            double ty = zone.getY() + m + random.nextDouble() * (zone.getHeight() - 2 * m);
            boolean insideZone = zone.contains(x, y);
            vehicles.add(create(x, y, tx, ty, insideZone));   // synchronizedList.add - потокобезпечно
        }
        canvas.repaint();
    }

    @Override
    public void run() {
        long previous = System.nanoTime();
        while (running) {
            try {
                synchronized (this) {
                    while (paused) {
                        wait();                          // потік чекає на notifyAll()
                        previous = System.nanoTime();
                    }
                }
                long now = System.nanoTime();
                double dt = Math.min((now - previous) / 1e9, 0.1);
                previous = now;

                synchronized (vehicles) {
                    for (Vehicle v : vehicles) {
                        if (owns(v)) {
                            move(v, dt);
                        }
                    }
                }
                canvas.repaint();
                Thread.sleep(STEP_MS);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public void start() {
        thread = new Thread(this, name);
        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY);    // інакше успадкується пріоритет EDT (6)
        thread.start();
    }

    public synchronized void pause() {
        paused = true;
    }

    public synchronized void resume() {
        paused = false;
        notifyAll();
    }

    public void stop() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    public void setPriority(int priority) {
        thread.setPriority(priority);
    }

    public int getPriority() {
        return thread.getPriority();
    }

    public Thread.State getState() {
        return thread.getState();
    }

    public String getName() {
        return name;
    }

    /** Кількість об'єктів цього виду: {усього, у русі}. */
    public int[] counts() {
        int total = 0, moving = 0;
        synchronized (vehicles) {
            for (Vehicle v : vehicles) {
                if (owns(v)) {
                    total++;
                    if (!v.parked) moving++;
                }
            }
        }
        return new int[]{total, moving};
    }
}
