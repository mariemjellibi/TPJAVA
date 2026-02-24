package Adapter;

import DataBase.EtudiantImplementation;

import javax.swing.table.AbstractTableModel;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;

public class EtudiantTableModel extends AbstractTableModel {

    private List<Object[]> data = new ArrayList<>();
    private ResultSetMetaData rsmd;
    private int columnCount;
    private EtudiantImplementation imp;

    public EtudiantTableModel(ResultSet rs, EtudiantImplementation imp) {
        this.imp = imp;

        try {
            rsmd = rs.getMetaData();
            columnCount = rsmd.getColumnCount();

            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                data.add(row);
            }

            rs.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columnCount;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return data.get(rowIndex)[columnIndex];
    }

    @Override
    public String getColumnName(int column) {
        try {
            return rsmd.getColumnName(column + 1);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return getColumnName(columnIndex).equalsIgnoreCase("moyenne");
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {

        try {
            double newMoyenne = Double.parseDouble(aValue+"");

            String  cin = data.get(rowIndex)[0]+"";
            String nom = data.get(rowIndex)[1].toString();
            String prenom = data.get(rowIndex)[2].toString();

            imp.modifEtudiant(cin, nom, prenom, newMoyenne);

            data.get(rowIndex)[columnIndex] = newMoyenne;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ajouterEtudiant(String cin, String nom, String prenom, double moyenne) {

        imp.insertEtudiant(cin, nom, prenom, moyenne);

        Object[] newRow = {cin, nom, prenom, moyenne};
        data.add(newRow);

        fireTableRowsInserted(data.size() - 1, data.size() - 1);
    }
    public void supprimerEtudiant(String cin) {
        try {
            imp.deleteEtudiant(cin);//delete from the database

            int cinCol = -1;
            for (int i = 0; i < columnCount; i++)
                if (rsmd.getColumnName(i + 1).equalsIgnoreCase("cin")) { cinCol = i; break; }

            if (cinCol == -1) return;


            for (int i = 0; i < data.size(); i++) {
                if (data.get(i)[cinCol].toString().equals(cin)) {
                    data.remove(i);
                    fireTableRowsDeleted(i, i);
                    break;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    }
