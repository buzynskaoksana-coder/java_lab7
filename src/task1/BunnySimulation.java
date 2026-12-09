package task1;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Random;

/**
 * Лабораторна робота №7. Завдання 1, варіант 4.
 * Два окремі потоки (на основі інтерфейсу Runnable):
 *  1) звичайні кролики - хаотичний рух зі швидкістю V, зміна напрямку кожні N секунд;
 *  2) кролики-альбіноси - рух уздовж осі X від краю до краю зі швидкістю V.
 */
public class BunnySimulation {

    public static final double V = 90;        // швидкість, пікселів за секунду
    public static final int N = 3;            // період зміни напрямку, секунд
    public static final int FRAME_MS = 16;    // ~60 кадрів за секунду

    private static final int COMMON_COUNT = 7;
    private static final int ALBINO_COUNT = 3;
    private static final int WIDTH = 760;
    private static final int HEIGHT = 460;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BunnySimulation::createAndShow);
    }

    private static void createAndShow() {
        MeadowPanel meadow = new MeadowPanel(WIDTH, HEIGHT);
        Random rnd = new Random();

        for (int i = 0; i < COMMON_COUNT; i++) {
            Bunny b = new Bunny(Bunny.Type.COMMON,
                    30 + rnd.nextInt(WIDTH - 60), 30 + rnd.nextInt(HEIGHT - 60), 0, 0);
            b.setDirection(rnd.nextDouble() * 2 * Math.PI, V);
            meadow.getBunnies().add(b);
        }
        for (int i = 0; i < ALBINO_COUNT; i++) {
            double y = HEIGHT * (i + 1) / (ALBINO_COUNT + 1.0);
            double vx = rnd.nextBoolean() ? V : -V;
            meadow.getBunnies().add(new Bunny(Bunny.Type.ALBINO, 30 + rnd.nextInt(WIDTH - 60), y, vx, 0));
        }

        JLabel legend = new JLabel(String.format(
                "Сірі кролики: хаотичний рух, зміна напрямку кожні %d с   |   "
                        + "Білі кролики-альбіноси: рух уздовж осі X   |   V = %.0f пікс/с", N, V));
        legend.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JFrame frame = new JFrame("Лаб. 7 - Кролики на галявині");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(legend, BorderLayout.NORTH);
        frame.add(meadow, BorderLayout.CENTER);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // два окремі потоки керування рухом
        Thread commonThread = new Thread(new CommonBunniesTask(meadow), "common-bunnies");
        Thread albinoThread = new Thread(new AlbinoBunniesTask(meadow), "albino-bunnies");
        commonThread.setDaemon(true);
        albinoThread.setDaemon(true);
        commonThread.start();
        albinoThread.start();

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                commonThread.interrupt();
                albinoThread.interrupt();
            }
        });
    }
}
