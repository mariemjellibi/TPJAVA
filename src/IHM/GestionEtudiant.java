package IHM;

import Adapter.EtudiantTableModel;
import DataBase.DataBaseConnection;
import DataBase.EtudiantImplementation;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.ResultSet;

public class GestionEtudiant extends JFrame {

    private JTable table;
    private EtudiantTableModel model;
    private JTextField searchField;

    public GestionEtudiant() {

        setTitle("Gestion Etudiant");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        try {
            String requete = "SELECT * FROM etudiant";

            Connection conn = DataBaseConnection.makeConnection();
            EtudiantImplementation et = new EtudiantImplementation(conn);
            ResultSet rs = et.selectEtudiant(requete);

            model = new EtudiantTableModel(rs, et);
            table = new JTable(model);

            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (e.isPopupTrigger()) {
                        int row = table.rowAtPoint(e.getPoint());
                        if (row < 0) return;

                        table.setRowSelectionInterval(row, row);

                        JPopupMenu popup = new JPopupMenu();
                        JMenuItem delete = new JMenuItem("Supprimer");

                        delete.addActionListener(ev -> {
                            int cinCol = -1;
                            for (int i = 0; i < model.getColumnCount(); i++) {
                                if (model.getColumnName(i).equalsIgnoreCase("cin")) {
                                    cinCol = i;
                                    break;
                                }
                            }
                            if (cinCol == -1) return;

                            String cin = table.getValueAt(row, cinCol).toString();
                            model.supprimerEtudiant(cin);
                        });

                        popup.add(delete);
                        popup.show(table, e.getX(), e.getY());
                    }
                }
            });

            add(new JScrollPane(table), BorderLayout.CENTER);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data");
        }

        
        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Recherche: "));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        add(searchPanel, BorderLayout.SOUTH);

        TableRowSorter<EtudiantTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = searchField.getText();
                if (text.length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });


        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Ajouter Etudiant"));

        JTextField tNom = new JTextField();
        JTextField tPrenom = new JTextField();
        JTextField tCin = new JTextField();
        JTextField tMoyenne = new JTextField();

        JButton btnAjouter = new JButton("Ajouter");

        formPanel.add(new JLabel("Nom"));
        formPanel.add(new JLabel("Prenom"));
        formPanel.add(new JLabel("CIN"));
        formPanel.add(new JLabel("Moyenne"));

        formPanel.add(tNom);
        formPanel.add(tPrenom);
        formPanel.add(tCin);
        formPanel.add(tMoyenne);

        formPanel.add(new JLabel(""));
        formPanel.add(btnAjouter);

        add(formPanel, BorderLayout.NORTH);

        btnAjouter.addActionListener(e -> {
            try {
                String cin = tCin.getText();
                String nom = tNom.getText();
                String prenom = tPrenom.getText();
                double moyenne = Double.parseDouble(tMoyenne.getText());

                model.ajouterEtudiant(cin, nom, prenom, moyenne);

                tCin.setText("");
                tNom.setText("");
                tPrenom.setText("");
                tMoyenne.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input");
            }
        });
    }

    public static void main(String[] args) {
        new GestionEtudiant().setVisible(true);
    }
}