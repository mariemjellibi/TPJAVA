package IHM;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.awt.print.*;
import java.util.List;

public class CV extends Redondance {

    JTextField tf_nom = new JTextField(20);
    JTextField tf_prenom = new JTextField(20);

    JRadioButton choix_h = new JRadioButton("Homme");
    JRadioButton choix_F = new JRadioButton("Femme");
    ButtonGroup sexGroup = new ButtonGroup();

    String[] languesArr = {"Français", "Anglais", "Espagnol", "Allemand", "Arabe"};
    JList<String> languesList = new JList<>(languesArr);

    String[] competencesArr = {"Débutant", "Intermédiaire", "Avancé", "Expert"};
    JComboBox<String> competencesCombo = new JComboBox<>(competencesArr);

    JSpinner experienceSpinner = new JSpinner(new SpinnerNumberModel(0,0,50,1));

    JButton btn_valider = new JButton("Valider");
    JButton btn_quitter = new JButton("Quitter");
    JButton btn_choisirPhoto = new JButton("Choisir photo");
    JButton btn_choisirCouleur = new JButton("Choisir couleur");

    JLabel photoPreview = new JLabel("Aucune photo");

    File selectedPhoto = null;
    Color selectedColor = Color.WHITE;

    public CV() {
        setTitle("Curriculum Vitae");
        setSize(600, 750);
        setLayout(new FlowLayout(FlowLayout.LEFT, 20, 10));
        getContentPane().setBackground(selectedColor);

        // === Title ===
        JLabel title = new JLabel("Curriculum Vitae");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        title.setPreferredSize(new Dimension(550, 40));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);
        add(Box.createRigidArea(new Dimension(0,20)));

        // === Name ===
        add(createRow("Nom:", tf_nom));
        add(createRow("Prénom:", tf_prenom));
        add(Box.createRigidArea(new Dimension(0,10)));

        // === Gender ===
        sexGroup.add(choix_h); sexGroup.add(choix_F);
        Box genderBox = Box.createHorizontalBox();
        genderBox.add(choix_h); genderBox.add(Box.createRigidArea(new Dimension(10,0))); genderBox.add(choix_F);
        add(createRow("Sexe:", genderBox));
        add(Box.createRigidArea(new Dimension(0,10)));

        // === Languages ===
        languesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollLangues = new JScrollPane(languesList);
        scrollLangues.setPreferredSize(new Dimension(200,80));
        add(createRow("Langues:", scrollLangues));
        add(Box.createRigidArea(new Dimension(0,10)));

        // === Competence ===
        add(createRow("Niveau:", competencesCombo));
        add(Box.createRigidArea(new Dimension(0,10)));

        // === Experience ===
        add(createRow("Années d'expérience:", experienceSpinner));
        add(Box.createRigidArea(new Dimension(0,10)));

        // === Photo ===
        btn_choisirPhoto.addActionListener(e -> choosePhoto());
        add(createRow("Photo:", btn_choisirPhoto));
        add(photoPreview);
        add(Box.createRigidArea(new Dimension(0,10)));

        // === Color chooser ===
        btn_choisirCouleur.addActionListener(e -> chooseColor());
        add(createRow("Couleur fond:", btn_choisirCouleur));
        add(Box.createRigidArea(new Dimension(0,20)));

        // === Buttons ===
        btn_quitter.addActionListener(e -> System.exit(0));
        btn_valider.addActionListener(e -> generatePDF());
        add(btn_valider); add(btn_quitter);

        setVisible(true);
    }

    private Box createRow(String labelText, Component comp){
        Box box = Box.createHorizontalBox();
        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(150,25));
        box.add(label);
        box.add(comp);
        return box;
    }

    private void choosePhoto(){
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                return f.isDirectory() ||
                        f.getName().toLowerCase().endsWith(".jpg") ||
                        f.getName().toLowerCase().endsWith(".jpeg") ||
                        f.getName().toLowerCase().endsWith(".png") ||
                        f.getName().toLowerCase().endsWith(".gif");
            }
            public String getDescription() { return "Images (*.jpg, *.jpeg, *.png, *.gif)"; }
        });
        int res = fileChooser.showOpenDialog(this);
        if(res == JFileChooser.APPROVE_OPTION){
            selectedPhoto = fileChooser.getSelectedFile();
            ImageIcon icon = new ImageIcon(selectedPhoto.getPath());
            Image img = icon.getImage().getScaledInstance(100,100, Image.SCALE_SMOOTH);
            photoPreview.setIcon(new ImageIcon(img));
            photoPreview.setText("");
        }
    }

    private void chooseColor(){
        Color color = JColorChooser.showDialog(this, "Choisir couleur de fond", selectedColor);
        if(color != null){
            selectedColor = color;
            getContentPane().setBackground(selectedColor);
            repaint();
        }
    }

    private void generatePDF(){
        try {
            // Prepare the CV content
            JTextPane textPane = new JTextPane();
            textPane.setContentType("text/plain");
            textPane.setBackground(selectedColor);
            textPane.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

            String sexe = choix_h.isSelected() ? "Homme" : choix_F.isSelected() ? "Femme" : "Non spécifié";
            List<String> langs = languesList.getSelectedValuesList();
            StringBuilder langText = new StringBuilder();
            for(String l : langs) langText.append(l).append(", ");

            StringBuilder cvText = new StringBuilder();
            cvText.append("Curriculum Vitae\n\n");
            cvText.append("Nom: ").append(tf_nom.getText()).append("\n");
            cvText.append("Prénom: ").append(tf_prenom.getText()).append("\n");
            cvText.append("Sexe: ").append(sexe).append("\n");
            cvText.append("Langues: ").append(langText).append("\n");
            cvText.append("Niveau: ").append(competencesCombo.getSelectedItem()).append("\n");
            cvText.append("Expérience: ").append(experienceSpinner.getValue()).append(" ans\n");
            if(selectedPhoto != null){
                cvText.append("Photo: ").append(selectedPhoto.getAbsolutePath()).append("\n");
            }

            textPane.setText(cvText.toString());

            // Print dialog (can choose Save as PDF)
            boolean complete = textPane.print();
            if(complete){
                JOptionPane.showMessageDialog(this, "PDF généré avec succès !");
            } else {
                JOptionPane.showMessageDialog(this, "PDF annulé.");
            }

        } catch(Exception ex){ ex.printStackTrace();}
    }


    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new CV());
    }
}
