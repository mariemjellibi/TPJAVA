package IHM;

import LesThreads.Animation;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Home extends JFrame {

    private JMenuBar menuBar;
    private JMenu menuLayouts, menuApps;
    private JMenuItem itemFlow, itemGrid, itemBorder, itemCV, itemProfile , itemAnima;
    private JDesktopPane desktop;
    private JLabel clockLabel;

    private int clockX = 400;
    private int clockY = 300;
    private int dx = 3;
    private int dy = 3;

    public Home() {
        setTitle("Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initDesktop();
        initMenu();
        initClock();

        setVisible(true);
    }

    private void initDesktop() {
        desktop = new JDesktopPane();
        desktop.setBackground(new Color(230, 245, 255));
        setContentPane(desktop);
    }

    private void initMenu() {
        menuBar = new JMenuBar();
        menuBar.setBackground(new Color(20, 50, 80));

        Font menuFont = new Font("Segoe UI", Font.BOLD, 16);

        menuLayouts = new JMenu("Layouts");
        menuLayouts.setForeground(Color.WHITE);
        menuLayouts.setFont(menuFont);

        itemFlow  = new JMenuItem("Flow Layout");
        itemGrid  = new JMenuItem("Grid Layout");
        itemBorder = new JMenuItem("Border Layout");

        for (JMenuItem item : new JMenuItem[]{itemFlow, itemGrid, itemBorder})
            item.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        menuLayouts.add(itemFlow);
        menuLayouts.add(itemGrid);
        menuLayouts.add(itemBorder);

        menuApps = new JMenu("Applications");
        menuApps.setForeground(Color.WHITE);
        menuApps.setFont(menuFont);

        itemAnima = new JMenuItem("Animation");
        itemCV = new JMenuItem("CV");
        itemProfile = new JMenuItem("Profile Manager");

        for (JMenuItem item : new JMenuItem[]{itemAnima, itemCV, itemProfile})
            item.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        menuApps.add(itemAnima);
        menuApps.addSeparator();
        menuApps.add(itemCV);
        menuApps.addSeparator();
        menuApps.add(itemProfile);

        menuBar.add(menuLayouts);
        menuBar.add(Box.createHorizontalStrut(20));
        menuBar.add(menuApps);

        setJMenuBar(menuBar);

        MenuListener listener = new MenuListener();
        itemFlow.addActionListener(listener);
        itemGrid.addActionListener(listener);
        itemBorder.addActionListener(listener);
        itemAnima.addActionListener(listener);  // ← THIS WAS MISSING!
        itemCV.addActionListener(listener);
        itemProfile.addActionListener(listener);
    }

    private void initClock() {
        clockLabel = new JLabel("", SwingConstants.CENTER);
        clockLabel.setFont(new Font("Arial", Font.BOLD, 40));
        clockLabel.setForeground(new Color(200, 30, 30));
        clockLabel.setSize(200, 60);
        clockLabel.setLocation(clockX, clockY);
        desktop.add(clockLabel, Integer.MIN_VALUE);

        Thread clockThread = new Thread(() -> {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
            while (true) {
                final int nx = clockX + dx;
                final int ny = clockY + dy;
                SwingUtilities.invokeLater(() -> {
                    clockLabel.setText(sdf.format(new Date()));
                    clockLabel.setLocation(nx, ny);
                });
                clockX = nx;
                clockY = ny;
                if (clockX <= 0 || clockX >= desktop.getWidth()  - clockLabel.getWidth())  dx = -dx;
                if (clockY <= 0 || clockY >= desktop.getHeight() - clockLabel.getHeight()) dy = -dy;
                try { Thread.sleep(33); } catch (InterruptedException ignored) {}
            }
        });
        clockThread.setDaemon(true);
        clockThread.start();
    }

    private void openInternalFrame(JInternalFrame frame) {
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (f.getClass().equals(frame.getClass())) {
                try { f.setSelected(true); } catch (Exception ignored) {}
                return;
            }
        }
        desktop.add(frame);
        frame.setLocation(
                (desktop.getWidth()  - frame.getWidth())  / 2,
                (desktop.getHeight() - frame.getHeight()) / 2
        );
        frame.setVisible(true);
        try { frame.setSelected(true); } catch (Exception ignored) {}
    }

    class MenuListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JInternalFrame frame = null;
            if      (e.getSource() == itemFlow)    frame = new FrameFlow();
            else if (e.getSource() == itemGrid)    frame = new FrameGrid();
            else if (e.getSource() == itemBorder)  frame = new FrameBorder();
            else if (e.getSource() == itemAnima)   frame = new Animation();  // ← THIS IS NOW CALLED
            else if (e.getSource() == itemCV)      frame = new CV();
            else if (e.getSource() == itemProfile) frame = new ProfileManager();
            if (frame != null) openInternalFrame(frame);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Home::new);
    }
}