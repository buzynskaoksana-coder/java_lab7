package task1;

import java.util.Random;

/**
 * Задача першого потоку: звичайні кролики рухаються хаотично зі швидкістю V
 * і кожні N секунд випадково змінюють напрямок руху.
 * Потік зупиняється через interrupt().
 */
public class CommonBunniesTask implements Runnable {

    private final MeadowPanel meadow;
    private final Random random = new Random();

    public CommonBunniesTask(MeadowPanel meadow) {
        this.meadow = meadow;
    }

    @Override
    public void run() {
        long previous = System.nanoTime();
        long lastTurn = previous;
        long turnPeriod = BunnySimulation.N * 1_000_000_000L;

        while (!Thread.currentThread().isInterrupted()) {
            long now = System.nanoTime();
            double dt = (now - previous) / 1e9;          // час між кадрами, с
            previous = now;

            boolean turn = now - lastTurn >= turnPeriod;
            if (turn) {
                lastTurn = now;
            }

            for (Bunny b : meadow.getBunnies()) {
                if (b.getType() != Bunny.Type.COMMON) {
                    continue;
                }
                if (turn) {
                    b.setDirection(random.nextDouble() * 2 * Math.PI, BunnySimulation.V);
                }
                b.update(dt, meadow.getFieldWidth(), meadow.getFieldHeight());
            }

            meadow.repaint();                            // перемальовування виконає EDT
            try {
                Thread.sleep(BunnySimulation.FRAME_MS);
            } catch (InterruptedException e) {
                return;                                  // запит на зупинку
            }
        }
    }
}
