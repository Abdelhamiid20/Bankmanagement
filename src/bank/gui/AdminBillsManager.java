package bank.gui;

import bank.dao.BillDAO;
import bank.model.BillProvider;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class AdminBillsManager extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private final BillDAO billDAO = new BillDAO();
    
    // Champs du formulaire
    private JTextField txtName, txtCategory, txtIcon, txtDesc;
    private JButton btnEdit; 

    public AdminBillsManager() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(24, 24, 28));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initUI();
        setupSelectionListener(); 
        loadData();
    }

    private void initUI() {
        // --- TITRE ---
        JLabel title = new JLabel("HMITTY Services Manager (Admin)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        // --- TABLE (CENTRE) ---
        String[] columns = {"ID", "Name", "Category", "Icon Key", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.getTableHeader().setBackground(new Color(40, 40, 50));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(155, 89, 182, 100)); 
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- FORMULAIRE (EST) ---
        JPanel form = new JPanel(new GridLayout(12, 1, 5, 5));
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(250, 0));

        form.add(createLabel("Provider Name:"));
        txtName = createField();
        form.add(txtName);

        form.add(createLabel("Category:"));
        txtCategory = createField();
        form.add(txtCategory);

        form.add(createLabel("Icon Name (ex: wifi_icon):"));
        txtIcon = createField();
        form.add(txtIcon);

        form.add(createLabel("Description:"));
        txtDesc = createField();
        form.add(txtDesc);

        form.add(Box.createVerticalStrut(10));

        // BOUTON ADD
        JButton btnAdd = new JButton("Add Service");
        styleButton(btnAdd, new Color(46, 204, 113));
        btnAdd.addActionListener(e -> handleAdd());
        form.add(btnAdd);

        // BOUTON UPDATE
        btnEdit = new JButton("Update Service");
        styleButton(btnEdit, new Color(52, 152, 219)); 
        btnEdit.addActionListener(e -> handleUpdate()); 
        form.add(btnEdit);

        // BOUTON DELETE
        JButton btnDelete = new JButton("Delete Selected");
        styleButton(btnDelete, new Color(231, 76, 60));
        btnDelete.addActionListener(e -> handleDelete());
        form.add(btnDelete);

        add(form, BorderLayout.EAST);
    }

    private void setupSelectionListener() {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    txtName.setText(tableModel.getValueAt(row, 1).toString());
                    txtCategory.setText(tableModel.getValueAt(row, 2).toString());
                    txtIcon.setText(tableModel.getValueAt(row, 3).toString());
                    txtDesc.setText(tableModel.getValueAt(row, 4).toString());
                }
            }
        });
    }

    /**
     * Charge les services (fournisseurs) dans le tableau
     */
    public void loadData() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        
        // On récupère les fournisseurs pour les gérer
        List<BillProvider> providers = billDAO.getAllProviders(); 
        for (BillProvider p : providers) {
            tableModel.addRow(new Object[]{
                p.getId(), 
                p.getName(), 
                p.getCategory(), 
                p.getIconName(), 
                p.getDescription() 
            });
        }
    }

    private void handleAdd() {
        if (txtName.getText().trim().isEmpty() || txtCategory.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Category are required!", "HMITTY Admin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BillProvider newProvider = new BillProvider();
        newProvider.setName(txtName.getText().trim());
        newProvider.setCategory(txtCategory.getText().trim());
        newProvider.setIconName(txtIcon.getText().trim());
        newProvider.setDescription(txtDesc.getText().trim());

        if (billDAO.addProvider(newProvider)) {
            JOptionPane.showMessageDialog(this, "Service added successfully!");
            clearFields();
            loadData(); 
        }
    }

    private void handleUpdate() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a service to update.", "Update", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        
        BillProvider updated = new BillProvider();
        updated.setId(id);
        updated.setName(txtName.getText().trim());
        updated.setCategory(txtCategory.getText().trim());
        updated.setIconName(txtIcon.getText().trim());
        updated.setDescription(txtDesc.getText().trim());

        if (billDAO.updateProvider(updated)) {
            JOptionPane.showMessageDialog(this, "Service updated successfully!");
            clearFields();
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Error updating service.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this service?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (billDAO.deleteProvider(id)) {
                clearFields();
                loadData();
            }
        }
    }

    private void clearFields() {
        txtName.setText("");
        txtCategory.setText("");
        txtIcon.setText("");
        txtDesc.setText("");
        table.clearSelection();
    }

    private JLabel createLabel(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(new Color(180, 180, 190));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return l;
    }

    private JTextField createField() {
        JTextField f = new JTextField();
        f.setBackground(new Color(40, 40, 50));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return f;
    }

    private void styleButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }
}