package IHM;

import javax.swing.*;
import java.awt.*;

public class FrameGrid extends Redondance {

    JButton b1, b2, b3, b4, b5, b6,b7;

    FrameGrid() {

        this.setTitle("Grid");
        this.setSize(400, 300);


        this.setLayout(new GridLayout(2,4));

        b1 = new JButton("Button 1");
        b2 = new JButton("Button 2");
        b3 = new JButton("Button 3");
        b4 = new JButton("Button 4");
        b5 = new JButton("Button 5");
        b6 = new JButton("Button 6");
        b7 = new JButton("Button 7");

        this.add(b1);
        this.add(b2);
        this.add(b3);
        this.add(b4);
        this.add(b5);
        this.add(b6);
        this.add(b7);


        this.setVisible(true);
    }

    public static void main(String[] args) {
        new FrameGrid();
    }
}
