package task1;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Галявина - область симуляції. Містить спільну потокобезпечну колекцію кроликів
 * (CopyOnWriteArrayList) і малює їх у потоці EDT.
 */
public class MeadowPanel extends JPanel {

    private final List<Bunny> bunnies = new CopyOnWriteArrayList<>();

    private volatile int fieldWidth;
    private volatile int fieldHeight;

    public MeadowPanel(int width, int height) {
        fieldWidth = width;
        fieldHeight = height;
        setPreferredSize(new Dimension(width, height));
        setBackground(new Color(120, 170, 90));
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fieldWidth = getWidth();
                fieldHeight = getHeight();
            }
        });
    }

    public List<Bunny> getBunnies() {
        return bunnies;
    }

    public int getFieldWidth() {
        return fieldWidth;
    }

    public int getFieldHeight() {
        return fieldHeight;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Bunny b : bunnies) {
            drawBunny(g2, b.getType(), b.snapshot());
        }
        g2.dispose();
    }

    /** Кролик (вигляд зверху), повернутий у напрямку руху. */
    private static void drawBunny(Graphics2D g, Bunny.Type type, double[] s) {
        boolean albino = type == Bunny.Type.ALBINO;
        Color fur = albino ? Color.WHITE : new Color(125, 125, 130);
        Color ear = albino ? new Color(255, 190, 205) : new Color(170, 150, 150);
        Color eye = albino ? new Color(220, 0, 0) : Color.BLACK;

        AffineTransform old = g.getTransform();
        g.translate(s[0], s[1]);
        g.rotate(s[2]);                                  // голова дивиться вперед по ходу руху

        g.setStroke(new BasicStroke(1.2f));
        // вуха (лежать уздовж спини)
        g.setColor(fur);
        g.fill(new Ellipse2D.Double(-4, -9, 16, 5));
        g.fill(new Ellipse2D.Double(-4, 4, 16, 5));
        g.setColor(ear);
        g.fill(new Ellipse2D.Double(-2, -8, 12, 3));
        g.fill(new Ellipse2D.Double(-2, 5, 12, 3));
        // тулуб
        g.setColor(fur);
        Ellipse2D body = new Ellipse2D.Double(-16, -9, 24, 18);
        g.fill(body);
        g.setColor(Color.DARK_GRAY);
        g.draw(body);
        // голова
        Ellipse2D head = new Ellipse2D.Double(5, -6, 13, 12);
        g.setColor(fur);
        g.fill(head);
        g.setColor(Color.DARK_GRAY);
        g.draw(head);
        // очі
        g.setColor(eye);
        g.fill(new Ellipse2D.Double(12, -4, 3, 3));
        g.fill(new Ellipse2D.Double(12, 1, 3, 3));
        // хвостик
        g.setColor(new Color(245, 245, 245));
        g.fill(new Ellipse2D.Double(-20, -3, 7, 7));

        g.setTransform(old);
    }
}
