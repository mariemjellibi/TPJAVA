package IHM;

import DataBase.DataBaseConnection;
import DataBase.ProfileDAO;
import DataBase.ProfileDAOImpl;
import Model.Profile;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.util.HashMap;

public class ProfileManager extends Redondance {

    JLabel lNom, lPrenom, lPseudo, lHelp;
    JTextField tNom, tPrenom, tPseudo;
    JButton save;

    JList<String> jl;
    DefaultListModel<String> model;
    JTabbedPane jtp;
    JSplitPane jsp;

    public ProfileManager() {

        this.setTitle("Profile Manager");
        this.setSize(700, 400);
        this.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());

        lNom = new JLabel("Nom:");
        tNom = new JTextField( 10);

        lPrenom = new JLabel("Prenom:");
        tPrenom = new JTextField(10);

        lPseudo = new JLabel("Pseudo:");
        tPseudo = new JTextField( 10);
        // Set placeholders initially
        tNom.setText("Enter name");
        tNom.setForeground(Color.GRAY);

        tPrenom.setText("Enter prenom");
        tPrenom.setForeground(Color.GRAY);

        tPseudo.setText("Enter pseudo");
        tPseudo.setForeground(Color.GRAY);


        PlaceholderListener placeholder = new PlaceholderListener(this);
        tNom.addFocusListener(placeholder);
        tPrenom.addFocusListener(placeholder);
        tPseudo.addFocusListener(placeholder);

        save = new JButton("Save");

        topPanel.add(lNom);
        topPanel.add(tNom);
        topPanel.add(lPrenom);
        topPanel.add(tPrenom);
        topPanel.add(lPseudo);
        topPanel.add(tPseudo);
        topPanel.add(save);

        model = new DefaultListModel<>();
        jl = new JList<>(model);
        JScrollPane listScroll = new JScrollPane(jl);

        // TABS
        jtp = new JTabbedPane();
        jtp.addTab("T1", new JPanel());
        jtp.addTab("T2", new JPanel());

        jl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2) {
                    String ps = jl.getSelectedValue();
                    if (ps != null) {
                        FormPanel form = new FormPanel(ps);
                        jtp.addTab(ps, form);
                        jtp.setSelectedComponent(form);
                    }
                }

                if (e.getButton() == MouseEvent.BUTTON3) {
                    MyPopUpMenu popup = new MyPopUpMenu(ProfileManager.this);
                    popup.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });

        jsp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, jtp);
        jsp.setDividerLocation(200);

        lHelp = new JLabel("Help");

        this.add(topPanel, BorderLayout.NORTH);
        this.add(jsp, BorderLayout.CENTER);
        this.add(lHelp, BorderLayout.SOUTH);

        lNom.setOpaque(true);
        lPrenom.setOpaque(true);
        lPseudo.setOpaque(true);

        lNom.setBackground(Color.LIGHT_GRAY);
        lPrenom.setBackground(Color.LIGHT_GRAY);
        lPseudo.setBackground(Color.LIGHT_GRAY);

        lNom.addMouseListener(new EcouteurLable(this));
        lPrenom.addMouseListener(new EcouteurLable(this));
        lPseudo.addMouseListener(new EcouteurLable(this));

        tNom.addMouseListener(new EcouteurTextField(this, "Nom: minimum 3 characters"));
        tPrenom.addMouseListener(new EcouteurTextField(this, "Prenom: minimum 3 characters"));
        tPseudo.addMouseListener(new EcouteurTextField(this, "Pseudo: choose a nickname"));


        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String nom = tNom.getText().trim();
                String prenom = tPrenom.getText().trim();
                String pseudo = tPseudo.getText().trim();


                if (!nom.isEmpty() &&
                        !prenom.isEmpty() &&
                        !pseudo.isEmpty() &&
                        tNom.getForeground() != Color.GRAY &&
                        tPrenom.getForeground() != Color.GRAY &&
                        tPseudo.getForeground() != Color.GRAY) {

                    try (Connection conn = DataBaseConnection.makeConnection()) {

                        ProfileDAO dao = new ProfileDAOImpl(conn);

                        if (dao.findByPseudo(pseudo) == null) {

                            HashMap<String, Integer> languages = new HashMap<>();
                            languages.put("Java", 3);

                            Profile p = new Profile(nom, prenom, pseudo, 1, 2024, languages);

                            if (dao.insertProfile(p) > 0) {
                                model.addElement(pseudo);
                            }


                            tNom.setText("Enter name");
                            tNom.setForeground(Color.GRAY);

                            tPrenom.setText("Enter prenom");
                            tPrenom.setForeground(Color.GRAY);

                            tPseudo.setText("Enter pseudo");
                            tPseudo.setForeground(Color.GRAY);

                        } else {
                            JOptionPane.showMessageDialog(
                                    ProfileManager.this,
                                    "User with this pseudo already exists",
                                    "Duplicate pseudo",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                } else {
                    JOptionPane.showMessageDialog(
                            ProfileManager.this,
                            "Please fill all the fields",
                            "Empty fields",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        this.setVisible(true);
    }

    public static void main(String[] args) {
        new ProfileManager();
    }
}
