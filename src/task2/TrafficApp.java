package task2;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Лабораторна робота №7. Завдання 2 (об'єкти варіанта 5).
 *  - BaseAI реалізує Runnable і працює зі спільною синхронізованою колекцією;
 *  - TruckAI: вантажні автомобілі їдуть до цілі в лівій верхній чверті;
 *  - CarAI: легкові автомобілі їдуть до цілі в правій нижній чверті;
 *  - малювання в EDT, доступ до колекції - synchronized;
 *  - «Пауза» / «Продовжити» окремо для кожного потоку (прапорець + wait()/notifyAll());
 *  - JComboBox для зміни пріоритету потоків.
 */
public class TrafficApp {

    private static final int START_COUNT = 5;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TrafficApp::createAndShow);
    }

    private static void createAndShow() {
        List<Vehicle> vehicles = Collections.synchronizedList(new ArrayList<>());
        CityPanel city = new CityPanel(vehicles);

        TruckAI trucks = new TruckAI(vehicles, city);
        CarAI cars = new CarAI(vehicles, city);

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBorder(BorderFactory.createTitledBorder("Панель керування"));
        controls.add(controlRow("Вантажівки", trucks));
        controls.add(Box.createVerticalStrut(2));
        controls.add(controlRow("Легковики", cars));

        JFrame frame = new JFrame("Лаб. 7 - Вантажні та легкові автомобілі");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(city, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // об'єкти створюємо після появи вікна, коли відомий розмір області
        trucks.spawn(START_COUNT);
        cars.spawn(START_COUNT);
        trucks.start();
        cars.start();

        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                trucks.stop();
                cars.stop();
            }
        });
    }

    /** Рядок керування одним потоком. */
    private static JPanel controlRow(String title, BaseAI ai) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));

        JLabel name = new JLabel(title + ":");
        name.setPreferredSize(new java.awt.Dimension(85, 20));

        JButton add = new JButton("Додати 3");
        JButton pause = new JButton("Пауза");
        JButton resume = new JButton("Продовжити");
        resume.setEnabled(false);

        String[] names = {"MIN_PRIORITY", "NORM_PRIORITY", "MAX_PRIORITY"};
        int[] values = {Thread.MIN_PRIORITY, Thread.NORM_PRIORITY, Thread.MAX_PRIORITY};
        JComboBox<String> priority = new JComboBox<>(names);
        priority.setSelectedIndex(1);

        JLabel info = new JLabel();

        add.addActionListener(e -> ai.spawn(3));
        pause.addActionListener(e -> {
            ai.pause();
            pause.setEnabled(false);
            resume.setEnabled(true);
        });
        resume.addActionListener(e -> {
            ai.resume();
            resume.setEnabled(false);
            pause.setEnabled(true);
        });
        priority.addActionListener(e -> ai.setPriority(values[priority.getSelectedIndex()]));

        // інформація про потік (Swing Timer виконується в EDT)
        new Timer(300, e -> {
            int[] c = ai.counts();
            info.setText(String.format("у русі %d з %d  |  %s, пріоритет %d",
                    c[1], c[0], ai.getState(), ai.getPriority()));
        }).start();

        row.add(name);
        row.add(add);
        row.add(pause);
        row.add(resume);
        row.add(new JLabel("Пріоритет:"));
        row.add(priority);
        row.add(info);
        return row;
    }
}
