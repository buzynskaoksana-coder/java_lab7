package task1;

/**
 * Задача другого потоку: кролики-альбіноси рухаються вздовж осі X
 * від одного краю області до іншого зі швидкістю V і розвертаються біля меж.
 * Потік зупиняється через interrupt().
 */
public class AlbinoBunniesTask implements Runnable {

    private final MeadowPanel meadow;

    public AlbinoBunniesTask(MeadowPanel meadow) {
        this.meadow = meadow;
    }

    @Override
    public void run() {
        long previous = System.nanoTime();
        while (!Thread.currentThread().isInterrupted()) {
            long now = System.nanoTime();
            double dt = (now - previous) / 1e9;
            previous = now;

            for (Bunny b : meadow.getBunnies()) {
                if (b.getType() == Bunny.Type.ALBINO) {
                    // швидкість альбіноса має лише складову X, тому рух - уздовж осі X
                    b.update(dt, meadow.getFieldWidth(), meadow.getFieldHeight());
                }
            }

            meadow.repaint();
            try {
                Thread.sleep(BunnySimulation.FRAME_MS);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
