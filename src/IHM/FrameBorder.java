package IHM;

import javax.swing.*;
import java.awt.*;

public class FrameBorder extends Redondance {

    JButton b1, b2, b3, b4, b5, valider, quitter;

    FrameBorder() {
        this.setTitle("Border");
        this.setSize(800, 600);
        this.setLayout(new BorderLayout());

        b1 = new JButton("Button 1");
        b2 = new JButton("Button 2");
        b3 = new JButton("Button 3");
        b4 = new JButton("Button 4");
        b5 = new JButton("Button 5");

        Dimension size = new Dimension(100, 50);
        b1.setPreferredSize(size);
        b2.setPreferredSize(size);
        b3.setPreferredSize(size);
        b4.setPreferredSize(size);
        b5.setPreferredSize(size);

        // Border buttons
        this.add(b1, BorderLayout.NORTH);
        this.add(b3, BorderLayout.WEST);
        this.add(b4, BorderLayout.EAST);
        this.add(b5, BorderLayout.CENTER);

        valider = new JButton("Valider");
        quitter = new JButton("Quitter");

        JPanel p = new JPanel(new FlowLayout());
        p.add(valider);
        p.add(quitter);

        this.add(p, BorderLayout.SOUTH);

        this.setVisible(true);
    }

    public static void main(String[] args) {
        new FrameBorder();
    }
}
