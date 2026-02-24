package IHM;

import javax.swing.*;
import java.awt.*;

public class FrameFlow extends Redondance {

    JButton b1, b2, b3, b4, b5, b6;
JButton button;
    FrameFlow() {

        this.setTitle("Flow");
        this.setSize(400, 300);


        this.setLayout(new FlowLayout());
        for(int i=0;i<7;i++){
            button=new JButton("Button"+i);
            this.add(button);
        }






        this.setVisible(true);
    }

    public static void main(String[] args) {
        new FrameFlow();
    }
}
