package IHM;

import DataBase.DataBaseConnection;
import DataBase.ProfileDAO;
import DataBase.ProfileDAOImpl;
import Model.Profile;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Set;

public class FormPanel extends JPanel {

    String ps;
    HashMap<String, Integer> languages;

    JLabel lb_nom, lb_langue, lb_cycle, lb_annee;
    JButton btn_add, btn_save, btn_close;
    JPanel north_panel, form_panel, south_panel, langue_panel, cycle_panel, annee_panel, first_panel;
    JComboBox<String> combo_cycle;
    JRadioButton rb1, rb2, rb3;
    ButtonGroup radio_group;
    Profile profile;

    // Balanced pastel color palette
    private final Color BG_COLOR = new Color(248, 250, 252); // Soft gray-blue
    private final Color CARD_COLOR = new Color(255, 255, 255);
    private final Color PASTEL_BLUE = new Color(173, 216, 230);
    private final Color PASTEL_BLUE_DARK = new Color(135, 206, 235);
    private final Color PASTEL_MINT = new Color(204, 229, 204);
    private final Color PASTEL_LAVENDER = new Color(230, 230, 250);
    private final Color PASTEL_PEACH = new Color(255, 218, 185);
    private final Color PASTEL_PINK = new Color(255, 228, 225);
    private final Color SUCCESS_MINT = new Color(144, 238, 144);
    private final Color WARNING_PEACH = new Color(255, 218, 185);
    private final Color DANGER_PINK = new Color(255, 200, 200);
    private final Color TEXT_PRIMARY = new Color(51, 51, 71);
    private final Color TEXT_SECONDARY = new Color(102, 102, 117);
    private final Color BORDER_COLOR = new Color(220, 220, 235);

    public FormPanel(String ps) {
        this.ps = ps;
        this.setLayout(new BorderLayout());
        this.setBackground(BG_COLOR);

        // Load profile from database
        try (Connection conn = DataBaseConnection.makeConnection()) {
            ProfileDAO dao = new ProfileDAOImpl(conn);
            profile = dao.findByPseudo(ps);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (profile == null) {
            JOptionPane.showMessageDialog(this, "Profile not found", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        languages = profile.getLanguages();

        // === Header Panel ===
        north_panel = createHeaderPanel();
        this.add(north_panel, BorderLayout.NORTH);

        // === Main Form Panel with ScrollPane ===
        form_panel = createMainFormPanel();

        // Wrap form_panel in a JScrollPane to handle overflow
        JScrollPane mainScrollPane = new JScrollPane(form_panel);
        mainScrollPane.setBorder(null);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        this.add(mainScrollPane, BorderLayout.CENTER);

        // === Footer Panel ===
        south_panel = createFooterPanel();
        this.add(south_panel, BorderLayout.SOUTH);

        btn_save.addActionListener(e -> saveProfile());
        btn_close.addActionListener(e -> closePanel());
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PASTEL_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);

        lb_nom = new JLabel("Bonjour, " + profile.getNom() + " " + profile.getPrenom() + "!");
        lb_nom.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lb_nom.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Gérez vos préférences d'apprentissage et suivez vos progrès");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_SECONDARY);

        textPanel.add(lb_nom);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }

    private JPanel createMainFormPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        // === Languages Section ===
        JPanel languagesCard = createLanguagesCard();
        mainPanel.add(languagesCard);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // === Cycle Section ===
        JPanel cycleCard = createCycleCard();
        mainPanel.add(cycleCard);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // === Year Section ===
        JPanel yearCard = createYearCard();
        mainPanel.add(yearCard);

        return mainPanel;
    }

    private JPanel createLanguagesCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        // Card Header - Mint Green
        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setBackground(PASTEL_MINT);
        cardHeader.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Langues de Programmation");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);

        btn_add = createIconButton("+ Ajouter", PASTEL_BLUE);
        btn_add.setForeground(TEXT_PRIMARY);

        cardHeader.add(titleLabel, BorderLayout.WEST);
        cardHeader.add(btn_add, BorderLayout.EAST);

        card.add(cardHeader, BorderLayout.NORTH);

        // Languages List Panel with ScrollPane
        langue_panel = new JPanel();
        langue_panel.setLayout(new BoxLayout(langue_panel, BoxLayout.Y_AXIS));
        langue_panel.setBackground(CARD_COLOR);

        // Load existing languages
        Set<String> languageKeys = languages.keySet();
        if (languageKeys.isEmpty()) {
            addEmptyStateMessage();
        } else {
            for (String s : languageKeys) {
                addLanguageRow(s, languages.get(s));
            }
        }

        JScrollPane scrollPane = new JScrollPane(langue_panel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(CARD_COLOR);
        scrollPane.setPreferredSize(new Dimension(400, 220));
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        card.add(scrollPane, BorderLayout.CENTER);

        btn_add.addActionListener(e -> {
            String new_language = JOptionPane.showInputDialog(this,
                    "Entrez le nom du langage:",
                    "Ajouter un langage",
                    JOptionPane.QUESTION_MESSAGE);
            if (new_language != null && !new_language.trim().isEmpty()) {
                String lang = new_language.trim();
                if (!languages.containsKey(lang)) {
                    languages.put(lang, 1);
                    if (langue_panel.getComponentCount() == 1 &&
                            langue_panel.getComponent(0) instanceof JLabel &&
                            ((JLabel)langue_panel.getComponent(0)).getText().contains("Aucun")) {
                        langue_panel.removeAll();
                    }
                    addLanguageRow(lang, 1);
                    langue_panel.revalidate();
                    langue_panel.repaint();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Ce langage existe déjà!",
                            "Doublon",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        return card;
    }

    private void addEmptyStateMessage() {
        JPanel emptyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 30));
        emptyPanel.setBackground(CARD_COLOR);
        JLabel emptyLabel = new JLabel("Aucun langage ajouté. Cliquez sur '+' pour ajouter!");
        emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        emptyLabel.setForeground(TEXT_SECONDARY);
        emptyPanel.add(emptyLabel);
        langue_panel.add(emptyPanel);
    }

    private void addLanguageRow(String lang, int level) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(CARD_COLOR);
        row.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 10, 12, 10)
        ));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftPanel.setBackground(CARD_COLOR);

        JLabel iconLabel = new JLabel(getLanguageIcon(lang));
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel lbl = new JLabel(lang);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(TEXT_PRIMARY);

        leftPanel.add(iconLabel);
        leftPanel.add(lbl);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(CARD_COLOR);

        JLabel levelLabel = new JLabel("Niveau:");
        levelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        levelLabel.setForeground(TEXT_SECONDARY);

        JSpinner sp = new JSpinner(new SpinnerNumberModel(level, 1, 5, 1));
        sp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sp.setPreferredSize(new Dimension(70, 32));

        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) sp.getEditor();
        editor.getTextField().setHorizontalAlignment(JTextField.CENTER);
        editor.getTextField().setBackground(CARD_COLOR);
        editor.getTextField().setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        JLabel starsLabel = new JLabel(getStars(level));
        starsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        rightPanel.add(levelLabel);
        rightPanel.add(sp);
        rightPanel.add(starsLabel);

        row.add(leftPanel, BorderLayout.WEST);
        row.add(rightPanel, BorderLayout.EAST);

        langue_panel.add(row);

        sp.addChangeListener(e -> {
            int newLevel = (Integer) sp.getValue();
            languages.put(lang, newLevel);
            starsLabel.setText(getStars(newLevel));
        });
    }

    private String getLanguageIcon(String lang) {
        String lowerLang = lang.toLowerCase();
        if (lowerLang.contains("java")) return "☕";
        if (lowerLang.contains("python")) return "🐍";
        if (lowerLang.contains("javascript") || lowerLang.contains("js")) return "📜";
        if (lowerLang.contains("c++") || lowerLang.contains("cpp")) return "⚡";
        if (lowerLang.contains("c#")) return "🎯";
        if (lowerLang.contains("php")) return "🐘";
        if (lowerLang.contains("ruby")) return "💎";
        if (lowerLang.contains("swift")) return "🕊️";
        if (lowerLang.contains("kotlin")) return "📱";
        return "💻";
    }

    private String getStars(int level) {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < level; i++) {
            stars.append("★");
        }
        for (int i = level; i < 5; i++) {
            stars.append("☆");
        }
        return stars.toString();
    }

    private JPanel createCycleCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        // Card Header - Lavender
        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setBackground(PASTEL_LAVENDER);
        cardHeader.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Cycle Académique");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);

        cardHeader.add(titleLabel, BorderLayout.WEST);
        card.add(cardHeader, BorderLayout.NORTH);

        JPanel content = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 25));
        content.setBackground(CARD_COLOR);

        combo_cycle = new JComboBox<>();
        combo_cycle.addItem("1er Cycle (Licence)");
        combo_cycle.addItem("2ème Cycle (Master)");
        combo_cycle.setSelectedIndex(profile.getCycle() - 1);
        combo_cycle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo_cycle.setBackground(CARD_COLOR);
        combo_cycle.setForeground(TEXT_PRIMARY);
        combo_cycle.setPreferredSize(new Dimension(200, 38));
        combo_cycle.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));

        content.add(combo_cycle);
        card.add(content, BorderLayout.CENTER);

        combo_cycle.addActionListener(e -> {
            rb3.setVisible(combo_cycle.getSelectedIndex() == 1);
            if (combo_cycle.getSelectedIndex() == 0 && rb3.isSelected()) {
                rb1.setSelected(true);
            }
        });

        return card;
    }

    private JPanel createYearCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        // Card Header - Peach
        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setBackground(PASTEL_PEACH);
        cardHeader.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Année d'Étude");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);

        cardHeader.add(titleLabel, BorderLayout.WEST);
        card.add(cardHeader, BorderLayout.NORTH);

        JPanel content = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 25));
        content.setBackground(CARD_COLOR);

        radio_group = new ButtonGroup();

        rb1 = createStyledRadioButton("1ère Année");
        rb2 = createStyledRadioButton("2ème Année");
        rb3 = createStyledRadioButton("3ème Année");
        rb3.setVisible(profile.getCycle() == 2);

        rb1.setSelected(profile.getAnnee() == 1);
        rb2.setSelected(profile.getAnnee() == 2);
        rb3.setSelected(profile.getAnnee() == 3);

        content.add(rb1);
        content.add(rb2);
        content.add(rb3);

        card.add(content, BorderLayout.CENTER);

        return card;
    }

    private JRadioButton createStyledRadioButton(String text) {
        JRadioButton rb = new JRadioButton(text);
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rb.setBackground(CARD_COLOR);
        rb.setForeground(TEXT_PRIMARY);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        radio_group.add(rb);

        rb.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                rb.setForeground(PASTEL_BLUE_DARK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                rb.setForeground(TEXT_PRIMARY);
            }
        });

        return rb;
    }

    private JButton createIconButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        footer.setBackground(BG_COLOR);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));

        btn_save = createActionButton("Enregistrer", PASTEL_MINT);
        btn_close = createActionButton("Fermer", PASTEL_PINK);

        footer.add(btn_save);
        footer.add(btn_close);

        return footer;
    }

    private JButton createActionButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });

        return btn;
    }

    private void saveProfile() {
        int year = rb1.isSelected() ? 1 : rb2.isSelected() ? 2 : rb3.isSelected() ? 3 : 0;
        int cycle = combo_cycle.getSelectedIndex() + 1;

        if (cycle >= 1 && year >= 1) {
            profile.setLanguages(languages);
            profile.setAnnee(year);
            profile.setCycle(cycle);

            try (Connection conn = DataBaseConnection.makeConnection()) {
                ProfileDAOImpl dao = new ProfileDAOImpl(conn);
                dao.updateProfileWithLanguages(profile);
                JOptionPane.showMessageDialog(this,
                        "Profile saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Error saving profile: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please select both cycle and year!",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void closePanel() {
        int sel = JOptionPane.showConfirmDialog(this,
                "Unsaved changes may be lost.\nAre you sure you want to close?",
                "Confirm Close",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (sel == JOptionPane.YES_OPTION) {
            Container parent = this.getParent();
            while (parent != null && !(parent instanceof JTabbedPane)) parent = parent.getParent();
            if (parent != null) ((JTabbedPane) parent).remove(this);
        }
    }
}