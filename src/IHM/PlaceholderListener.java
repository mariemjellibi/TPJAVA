package IHM;

import java.awt.*;
import java.awt.event.*;
import javax.swing.JTextField;

public class PlaceholderListener extends FocusAdapter {

    private ProfileManager pm;

    public PlaceholderListener(ProfileManager pm) {
        this.pm = pm;
    }

    @Override
    public void focusGained(FocusEvent e) {
        JTextField field = (JTextField) e.getSource();
        if (field.getForeground() == Color.GRAY) {
            field.setText("");
            field.setForeground(Color.BLACK);
        }
    }

    @Override
    public void focusLost(FocusEvent e) {
        JTextField field = (JTextField) e.getSource();

        if (field.getText().trim().isEmpty()) {
            field.setText(getPlaceholder(field));
            field.setForeground(Color.GRAY);
        }
    }

    private String getPlaceholder(JTextField field) {
        if (field == pm.tNom) return "Enter name";
        if (field == pm.tPrenom) return "Enter prenom";
        if (field == pm.tPseudo) return "Enter pseudo";
        return "";
    }
}