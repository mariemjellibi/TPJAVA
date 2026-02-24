package IHM;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import Model.Profile;
public class MyPopUpMenu extends JPopupMenu {

    ProfileManager pm;
    JMenuItem modif, supp, supptS;

    public MyPopUpMenu(ProfileManager pm) {
        this.pm = pm;

        modif = new JMenuItem("Modifier");
        supp = new JMenuItem("Supprimer");
        supptS = new JMenuItem("Supprimer Tout");


        this.add(modif);
        this.add(supp);
        this.add(supptS);

        modif.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String oldPseudo = pm.jl.getSelectedValue();

                if (oldPseudo == null) {
                    JOptionPane.showMessageDialog(pm,
                            "Select a profile first",
                            "No selection",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String newPseudo = JOptionPane.showInputDialog(
                        pm,
                        "New pseudo:",
                        oldPseudo
                );

                if (newPseudo == null || newPseudo.trim().isEmpty())
                    return;

                if (DataProfile.searchByPseudo(newPseudo) != null) {
                    JOptionPane.showMessageDialog(pm,
                            "Pseudo already exists",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // get profile
                Profile p = DataProfile.searchByPseudo(oldPseudo);

                if (p != null) {
                    p.setPseudo(newPseudo); // update model

                    int index = pm.model.indexOf(oldPseudo);
                    pm.model.set(index, newPseudo); // update list

                    pm.jl.setSelectedIndex(index);
                }
            }
        });


        supp.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                int selectedIndex = pm.jl.getSelectedIndex();
                if (selectedIndex != -1) {
                    String selected = pm.model.getElementAt(selectedIndex);

                    pm.model.removeElementAt(selectedIndex);

                    int tabIndex = pm.jtp.indexOfTab(selected);
                    if (tabIndex != -1) {
                        pm.jtp.removeTabAt(tabIndex);
                    }
                } else {
                    JOptionPane.showMessageDialog(pm, "Veuillez sélectionner un profil à supprimer.");
                }
            }
        });

        supptS.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                pm.model.clear();
                pm.jtp.removeAll();
            }
        });
    }
}
