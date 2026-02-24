package IHM;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;

public class EcouteurLable extends MouseAdapter {

    ProfileManager pm;

    public EcouteurLable(ProfileManager pm) {
        this.pm = pm;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        JLabel l = (JLabel) e.getSource();
        l.setBackground(Color.CYAN);
    }

    @Override
    public void mouseExited(MouseEvent e) {
        JLabel l = (JLabel) e.getSource();
        l.setBackground(null);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        JLabel l = (JLabel) e.getSource();
        l.setBackground(Color.YELLOW);
    }
}
