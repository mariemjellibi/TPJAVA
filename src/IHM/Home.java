package IHM;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Home extends JFrame {

    private JMenuBar menuBar;
    private JMenu menuTp1, menuTp2;
    private JMenuItem itemFlow, itemGrid, itemBorder, itemCV, itemProfile;
    private JDesktopPane desktop;

    public Home() {

        setTitle("Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        initMenu();
        initDesktop();

        setVisible(true);
    }

    private void initMenu() {

        menuBar = new JMenuBar();

        menuTp1 = new JMenu("Layouts");
        menuTp2 = new JMenu("Applications");

        itemFlow = new JMenuItem("Flow Layout");
        itemGrid = new JMenuItem("Grid Layout");
        itemBorder = new JMenuItem("Border Layout");
        itemCV = new JMenuItem("CV");
        itemProfile = new JMenuItem("Profile Manager");

        menuTp1.add(itemFlow);
        menuTp1.add(itemGrid);
        menuTp1.add(itemBorder);

        menuTp2.add(itemCV);
        menuTp2.addSeparator();
        menuTp2.add(itemProfile);

        menuBar.add(menuTp1);
        menuBar.add(menuTp2);

        setJMenuBar(menuBar);

        MenuListener listener = new MenuListener();

        itemFlow.addActionListener(listener);
        itemGrid.addActionListener(listener);
        itemBorder.addActionListener(listener);
        itemCV.addActionListener(listener);
        itemProfile.addActionListener(listener);
    }

    private void initDesktop() {
        desktop = new JDesktopPane();
        desktop.setBackground(new Color(230, 230, 250));
        setContentPane(desktop);
    }

    private void openInternalFrame(JInternalFrame frame) {

        // Prevent opening same window twice
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (f.getClass().equals(frame.getClass())) {
                try {
                    f.setSelected(true);
                } catch (Exception ignored) {}
                return;
            }
        }

        desktop.add(frame);

        // Center internal frame
        Dimension desktopSize = desktop.getSize();
        Dimension frameSize = frame.getSize();

        frame.setLocation(
                (desktopSize.width - frameSize.width) / 2,
                (desktopSize.height - frameSize.height) / 2
        );

        frame.setVisible(true);
    }

    class MenuListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {

            JInternalFrame frame = null;

            if (e.getSource() == itemFlow) {
                frame = new FrameFlow();
            }
            else if (e.getSource() == itemGrid) {
                frame = new FrameGrid();
            }
            else if (e.getSource() == itemBorder) {
                frame = new FrameBorder();
            }
            else if (e.getSource() == itemCV) {
                frame = new CV();
            }
            else if (e.getSource() == itemProfile) {
                frame = new ProfileManager();
            }

            if (frame != null) {
                openInternalFrame(frame);
            }
        }
    }

    public static void main(String[] args) {
        new Home();
    }
}