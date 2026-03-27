package IHM;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

public class CV extends JInternalFrame {

    JTextField tf_nom    = new JTextField(20);
    JTextField tf_prenom = new JTextField(20);

    JRadioButton choix_h = new JRadioButton("Homme");
    JRadioButton choix_F = new JRadioButton("Femme");
    ButtonGroup  sexGroup = new ButtonGroup();

    String[] languesArr = {"Français", "Anglais", "Espagnol", "Allemand", "Arabe"};
    JList<String> languesList = new JList<>(languesArr);

    String[] competencesArr = {"Débutant", "Intermédiaire", "Avancé", "Expert"};
    JComboBox<String> competencesCombo = new JComboBox<>(competencesArr);

    JSpinner experienceSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 50, 1));

    JButton btn_valider      = new JButton("Valider");
    JButton btn_quitter      = new JButton("Quitter");
    JButton btn_choisirPhoto  = new JButton("Choisir photo");
    JButton btn_choisirCouleur = new JButton("Couleur fond");

    JLabel photoPreview = new JLabel("Aucune photo", SwingConstants.CENTER);

    File  selectedPhoto = null;
    Color selectedColor = new Color(255, 245, 235);

    JPanel     mainPanel;
    JScrollPane mainScrollPane;

    private final Color PASTEL_ORANGE_HEADER = new Color(255, 190, 130);
    private final Color BUTTON_ORANGE        = new Color(255, 160,  80);
    private final Color BUTTON_RED           = new Color(255, 120, 100);
    private final Color TEXT_PRIMARY         = new Color( 80,  60,  40);
    private final Color BORDER_COLOR         = new Color(255, 210, 170);
    private final Color FIELD_BG             = new Color(255, 250, 245);

    public CV() {
        // ✅ resizable, closable, maximizable, iconifiable
        super("Curriculum Vitae", true, true, true, true);
        setSize(650, 750);
        // ✅ NO setVisible here — Home adds to desktop first
    }

    // ✅ Called by Swing AFTER the frame is added to the desktop
    @Override
    public void addNotify() {
        super.addNotify();
        if (getContentPane().getComponentCount() == 0) {
            getContentPane().setLayout(new BorderLayout());
            getContentPane().setBackground(selectedColor);
            buildUI();
        }
    }

    private void buildUI() {
        // --- Title panel ---
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(PASTEL_ORANGE_HEADER);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("📄 Curriculum Vitae", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        titlePanel.add(title, BorderLayout.CENTER);

        JLabel subtitle = new JLabel("Créez votre CV professionnel", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(255, 255, 255, 180));
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        getContentPane().add(titlePanel, BorderLayout.NORTH);

        // --- Form panel ---
        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(selectedColor);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        addField(mainPanel, gbc, row++, "👤 Nom:",    tf_nom);
        addField(mainPanel, gbc, row++, "📝 Prénom:", tf_prenom);

        sexGroup.add(choix_h);
        sexGroup.add(choix_F);
        choix_h.setBackground(selectedColor); choix_h.setForeground(TEXT_PRIMARY);
        choix_F.setBackground(selectedColor); choix_F.setForeground(TEXT_PRIMARY);
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        genderPanel.setBackground(selectedColor);
        genderPanel.add(choix_h);
        genderPanel.add(choix_F);
        addField(mainPanel, gbc, row++, "⚥ Sexe:", genderPanel);

        languesList.setVisibleRowCount(4);
        languesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollLangues = new JScrollPane(languesList);
        scrollLangues.setPreferredSize(new Dimension(250, 100));
        addField(mainPanel, gbc, row++, "🌐 Langues:", scrollLangues);

        addField(mainPanel, gbc, row++, "📊 Niveau:",             competencesCombo);
        addField(mainPanel, gbc, row++, "💼 Expérience (ans):",   experienceSpinner);

        btn_choisirPhoto.addActionListener(e -> choosePhoto());
        JPanel photoPanel = new JPanel(new BorderLayout(10, 10));
        photoPanel.setBackground(selectedColor);
        photoPreview.setPreferredSize(new Dimension(120, 120));
        photoPreview.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        photoPreview.setBackground(FIELD_BG);
        photoPreview.setOpaque(true);
        photoPanel.add(btn_choisirPhoto, BorderLayout.NORTH);
        photoPanel.add(photoPreview,     BorderLayout.CENTER);
        addField(mainPanel, gbc, row++, "🖼️ Photo:", photoPanel);

        btn_choisirCouleur.addActionListener(e -> chooseColor());
        addField(mainPanel, gbc, row++, "🎨 Couleur fond:", btn_choisirCouleur);

        // --- Buttons ---
        styleButton(btn_valider, BUTTON_ORANGE);
        styleButton(btn_quitter, BUTTON_RED);
        btn_valider.addActionListener(e -> generateCV());
        btn_quitter.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(selectedColor);
        buttonPanel.add(btn_valider);
        buttonPanel.add(btn_quitter);

        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 12, 12, 12);
        mainPanel.add(buttonPanel, gbc);

        mainScrollPane = new JScrollPane(mainPanel);
        mainScrollPane.setBorder(null);
        getContentPane().add(mainScrollPane, BorderLayout.CENTER);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String text, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_PRIMARY);
        panel.add(label, gbc);
        gbc.gridx = 1;
        panel.add(comp, gbc);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited (MouseEvent e) { btn.setBackground(bg); }
        });
    }

    private void choosePhoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                String n = f.getName().toLowerCase();
                return f.isDirectory() || n.endsWith(".jpg") || n.endsWith(".jpeg")
                        || n.endsWith(".png") || n.endsWith(".gif");
            }
            public String getDescription() { return "Images (*.jpg, *.jpeg, *.png, *.gif)"; }
        });
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedPhoto = fc.getSelectedFile();
            Image img = new ImageIcon(selectedPhoto.getPath())
                    .getImage().getScaledInstance(110, 110, Image.SCALE_SMOOTH);
            photoPreview.setIcon(new ImageIcon(img));
            photoPreview.setText("");
        }
    }

    private void chooseColor() {
        Color c = JColorChooser.showDialog(this, "Choisir couleur de fond", selectedColor);
        if (c != null) {
            selectedColor = c;
            updateBackgrounds(mainPanel, c);
            mainScrollPane.getViewport().setBackground(c);
            getContentPane().setBackground(c);
        }
    }

    private void updateBackgrounds(Container container, Color color) {
        container.setBackground(color);
        for (Component comp : container.getComponents()) {
            if (comp instanceof JButton) continue;
            if (comp instanceof Container) updateBackgrounds((Container) comp, color);
        }
        container.repaint();
    }

    private void generateCV() {
        try {
            String sexe = choix_h.isSelected() ? "Homme" : choix_F.isSelected() ? "Femme" : "Non spécifié";
            List<String> langs = languesList.getSelectedValuesList();
            String langText = langs.isEmpty() ? "Aucune" : String.join(", ", langs);

            String cvText = "=== CURRICULUM VITAE ===\n\n"
                    + "Nom: "        + tf_nom.getText()                   + "\n"
                    + "Prénom: "     + tf_prenom.getText()                 + "\n"
                    + "Sexe: "       + sexe                                + "\n"
                    + "Langues: "    + langText                            + "\n"
                    + "Niveau: "     + competencesCombo.getSelectedItem()  + "\n"
                    + "Expérience: " + experienceSpinner.getValue() + " ans\n"
                    + (selectedPhoto != null ? "Photo: " + selectedPhoto.getName() + "\n" : "");

            JTextPane tp = new JTextPane();
            tp.setContentType("text/plain");
            tp.setText(cvText);

            if (tp.print()) {
                JOptionPane.showMessageDialog(this, "✅ CV généré avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Impression annulée.", "Annulé", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Erreur lors de la génération du CV", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}