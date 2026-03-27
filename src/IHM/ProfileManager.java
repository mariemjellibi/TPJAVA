package IHM;

import DataBase.DataBaseConnection;
import DataBase.ProfileDAO;
import DataBase.ProfileDAOImpl;
import Model.Profile;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.util.HashMap;
import java.util.List;

public class ProfileManager extends Redondance {

    JLabel lNom, lPrenom, lPseudo, lHelp;
    JTextField tNom, tPrenom, tPseudo;
    JButton save;

    JList<String> jl;
    DefaultListModel<String> model;
    JTabbedPane jtp;
    JSplitPane jsp;

    // 🎨 Pastel Blue color palette
    private final Color BG_COLOR = new Color(240, 248, 255);
    private final Color CARD_COLOR = new Color(255, 255, 255);
    private final Color PASTEL_BLUE = new Color(173, 216, 230);
    private final Color PASTEL_BLUE_DARK = new Color(135, 206, 235);
    private final Color PASTEL_BLUE_LIGHT = new Color(191, 223, 255);
    private final Color TEXT_PRIMARY = new Color(51, 51, 71);
    private final Color TEXT_SECONDARY = new Color(102, 102, 117);
    private final Color BORDER_COLOR = new Color(200, 218, 235);
    private final Color PRIMARY_HOVER = new Color(100, 180, 210);

    Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
    Font labelFont = new Font("Segoe UI", Font.BOLD, 12);

    public ProfileManager() {
        // Initialize JFrame properly
        setTitle("Profile Manager");
        setSize(900, 600);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 🌟 TOP PANEL
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        topPanel.setBackground(PASTEL_BLUE);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
        ));

        lNom = createStyledLabel("Nom");
        tNom = createStyledTextField("Enter your name...");
        lPrenom = createStyledLabel("Prenom");
        tPrenom = createStyledTextField("Enter your surname...");
        lPseudo = createStyledLabel("Pseudo");
        tPseudo = createStyledTextField("Enter your pseudo...");

        save = createStyledButton("Save Profile", PASTEL_BLUE_DARK);
        save.setPreferredSize(new Dimension(120, 38));

        topPanel.add(lNom);
        topPanel.add(tNom);
        topPanel.add(lPrenom);
        topPanel.add(tPrenom);
        topPanel.add(lPseudo);
        topPanel.add(tPseudo);
        topPanel.add(save);

        // 📋 LIST
        model = new DefaultListModel<>();
        loadPseudosFromDB();

        jl = new JList<>(model);
        jl.setFont(fieldFont);
        jl.setBackground(CARD_COLOR);
        jl.setForeground(TEXT_PRIMARY);
        jl.setSelectionBackground(PASTEL_BLUE_LIGHT);
        jl.setSelectionForeground(TEXT_PRIMARY);
        jl.setFixedCellHeight(45);
        jl.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        jl.setCellRenderer(new StyledListCellRenderer());

        JScrollPane listScroll = new JScrollPane(jl);
        listScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        listScroll.getViewport().setBackground(CARD_COLOR);
        listScroll.setPreferredSize(new Dimension(250, 0));

        // List header with count
        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setBackground(PASTEL_BLUE);
        listHeader.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel headerLabel = new JLabel("📋 Available Profiles");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerLabel.setForeground(TEXT_PRIMARY);
        JLabel countLabel = new JLabel(model.size() + " profiles");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        countLabel.setForeground(TEXT_SECONDARY);
        listHeader.add(headerLabel, BorderLayout.WEST);
        listHeader.add(countLabel, BorderLayout.EAST);

        // Update count when model changes
        model.addListDataListener(new javax.swing.event.ListDataListener() {
            public void intervalAdded(javax.swing.event.ListDataEvent e) {
                SwingUtilities.invokeLater(() -> countLabel.setText(model.size() + " profiles"));
            }
            public void intervalRemoved(javax.swing.event.ListDataEvent e) {
                SwingUtilities.invokeLater(() -> countLabel.setText(model.size() + " profiles"));
            }
            public void contentsChanged(javax.swing.event.ListDataEvent e) {
                SwingUtilities.invokeLater(() -> countLabel.setText(model.size() + " profiles"));
            }
        });

        JPanel listContainer = new JPanel(new BorderLayout());
        listContainer.setBackground(BG_COLOR);
        listContainer.add(listHeader, BorderLayout.NORTH);
        listContainer.add(listScroll, BorderLayout.CENTER);

        // 📑 TABS
        jtp = new JTabbedPane();
        jtp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        jtp.setBackground(CARD_COLOR);
        jtp.setForeground(TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected", PASTEL_BLUE_LIGHT);

        // 🖱️ INTERACTIONS - FIXED Close Tab functionality
        jl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int index = jl.locationToIndex(e.getPoint());
                if (index < 0) return;
                String ps = jl.getModel().getElementAt(index);

                if (e.getClickCount() == 2) {
                    FormPanel form = new FormPanel(ps);
                    int tabIndex = jtp.indexOfTab(ps);
                    if (tabIndex == -1) {
                        jtp.addTab(ps, createStyledTabIcon(), form);
                    }
                    jtp.setSelectedComponent(form);
                }

                if (SwingUtilities.isRightMouseButton(e)) {
                    showContextMenu(e, ps);
                }
            }
        });

        jsp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listContainer, jtp);
        jsp.setDividerLocation(280);
        jsp.setBorder(null);
        jsp.setDividerSize(5);
        jsp.setBackground(BG_COLOR);

        // 💡 HELP LABEL
        lHelp = new JLabel("Double click to edit • Right click for options");
        lHelp.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lHelp.setForeground(TEXT_SECONDARY);
        lHelp.setHorizontalAlignment(SwingConstants.CENTER);
        lHelp.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 0, 12, 0)
        ));

        add(topPanel, BorderLayout.NORTH);
        add(jsp, BorderLayout.CENTER);
        add(lHelp, BorderLayout.SOUTH);

        save.addActionListener(e -> saveProfile());

        setVisible(true);
    }

    private JLabel createStyledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(labelFont);
        l.setForeground(TEXT_PRIMARY);
        l.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        return l;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField t = new JTextField(12);
        t.setFont(fieldFont);
        t.setForeground(TEXT_SECONDARY);
        t.setBackground(CARD_COLOR);
        t.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        t.setPreferredSize(new Dimension(140, 38));
        t.setText(placeholder);

        t.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (t.getText().equals(placeholder)) {
                    t.setText("");
                    t.setForeground(TEXT_PRIMARY);
                }
                t.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(PASTEL_BLUE_DARK, 2, true),
                        BorderFactory.createEmptyBorder(7, 9, 7, 9)
                ));
            }
            public void focusLost(FocusEvent e) {
                if (t.getText().isEmpty()) {
                    t.setText(placeholder);
                    t.setForeground(TEXT_SECONDARY);
                }
                t.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER_COLOR, 1, true),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
            }
        });

        return t;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(PRIMARY_HOVER);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    private Icon createStyledTabIcon() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(PASTEL_BLUE_DARK);
                g2d.fillOval(x + 2, y + 4, 8, 8);
            }
            @Override
            public int getIconWidth() { return 12; }
            @Override
            public int getIconHeight() { return 12; }
        };
    }

    private void showContextMenu(MouseEvent e, String pseudo) {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // FIXED: Close Tab functionality
        JMenuItem closeTabItem = new JMenuItem("Close Tab");
        closeTabItem.setFont(fieldFont);
        closeTabItem.setForeground(TEXT_PRIMARY);
        closeTabItem.addActionListener(ae -> {
            int idx = jtp.indexOfTab(pseudo);
            if (idx != -1) {
                jtp.remove(idx);
            }
        });

        JMenuItem deleteDBItem = new JMenuItem("Delete from Database");
        deleteDBItem.setFont(fieldFont);
        deleteDBItem.setForeground(new Color(200, 100, 100));
        deleteDBItem.addActionListener(ae -> {
            int confirm = JOptionPane.showConfirmDialog(
                    ProfileManager.this,
                    "Are you sure you want to delete '" + pseudo + "' from database?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DataBaseConnection.makeConnection()) {
                    ProfileDAO dao = new ProfileDAOImpl(conn);
                    dao.deleteProfile(pseudo);
                    model.removeElement(pseudo);
                    int idx = jtp.indexOfTab(pseudo);
                    if (idx != -1) {
                        jtp.remove(idx);
                    }

                    JOptionPane.showMessageDialog(ProfileManager.this,
                            "Profile deleted successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(ProfileManager.this,
                            "Error deleting profile",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        popup.add(closeTabItem);
        popup.add(new JSeparator());
        popup.add(deleteDBItem);
        popup.show(jl, e.getX(), e.getY());
    }

    private void saveProfile() {
        String nom = tNom.getText().trim();
        String prenom = tPrenom.getText().trim();
        String pseudo = tPseudo.getText().trim();

        if (!nom.isEmpty() && !prenom.isEmpty() && !pseudo.isEmpty() &&
                !nom.equals("Enter your name...") &&
                !prenom.equals("Enter your surname...") &&
                !pseudo.equals("Enter your pseudo...")) {

            try (Connection conn = DataBaseConnection.makeConnection()) {
                ProfileDAO dao = new ProfileDAOImpl(conn);
                if (dao.findByPseudo(pseudo) == null) {
                    HashMap<String, Integer> languages = new HashMap<>();
                    languages.put("Java", 3);
                    Profile p = new Profile(nom, prenom, pseudo, 1, 2024, languages);
                    if (dao.insertProfile(p) > 0) {
                        model.addElement(pseudo);
                        tNom.setText("Enter your name...");
                        tPrenom.setText("Enter your surname...");
                        tPseudo.setText("Enter your pseudo...");
                        tNom.setForeground(TEXT_SECONDARY);
                        tPrenom.setForeground(TEXT_SECONDARY);
                        tPseudo.setForeground(TEXT_SECONDARY);

                        JOptionPane.showMessageDialog(this,
                                "Profile created successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Pseudo already exists!",
                            "Duplicate",
                            JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Error: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please fill all fields!",
                    "Incomplete",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadPseudosFromDB() {
        try (Connection conn = DataBaseConnection.makeConnection()) {
            ProfileDAO dao = new ProfileDAOImpl(conn);
            List<Profile> profiles = dao.findAll();
            for (Profile p : profiles) {
                model.addElement(p.getPseudo());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    class StyledListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setOpaque(true);
            label.setBorder(new EmptyBorder(12, 15, 12, 15));
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));

            if (!isSelected) {
                label.setBackground(index % 2 == 0 ? new Color(245, 250, 255) : CARD_COLOR);
                label.setForeground(TEXT_PRIMARY);
            } else {
                label.setBackground(PASTEL_BLUE_LIGHT);
                label.setForeground(TEXT_PRIMARY);
            }

            // Simple bullet point
            label.setIcon(new Icon() {
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setColor(isSelected ? TEXT_PRIMARY : PASTEL_BLUE_DARK);
                    g2d.fillOval(x, y + 3, 8, 8);
                }
                @Override
                public int getIconWidth() { return 15; }
                @Override
                public int getIconHeight() { return 15; }
            });

            return label;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProfileManager());
    }
}