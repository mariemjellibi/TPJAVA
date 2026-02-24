package IHM;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JTextField;

public class EcouteurTextField extends MouseAdapter {

    ProfileManager pm;
    private String message;

    public EcouteurTextField(ProfileManager pm, String message) {
        this.pm = pm;
        this.message = message;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        pm.lHelp.setText(message);
    }

    @Override
    public void mouseExited(MouseEvent e) {
        pm.lHelp.setText("Help");
    }
}
