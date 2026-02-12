package bank.gui;

import bank.dao.UserDAO;
import bank.model.Client;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ClientsManagementPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> sorter;
    private final UserDAO clientDAO = new UserDAO(); 

    public ClientsManagementPanel() {
        setLayout(new BorderLayout(0, 25));
        setOpaque(false);
        setBorder(new EmptyBorder(30, 40, 30, 40));
        initUI();
        refreshData(); 
    }

    private void initUI() {
        // --- TOP PANEL: TITRE & RECHERCHE ---
        JPanel topPanel = new JPanel(new BorderLayout(20, 10));
        topPanel.setOpaque(false);

        JLabel title = new JLabel("Clients Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        topPanel.add(title, BorderLayout.WEST);

        searchField = new JTextField();
        styleSearchField(searchField);
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                String text = searchField.getText();
                if (text.trim().isEmpty()) sorter.setRowFilter(null);
                else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });
        
        JPanel sc = new JPanel(new FlowLayout(FlowLayout.RIGHT)); 
        sc.setOpaque(false);
        JLabel searchIcon = new JLabel("🔍 ");
        searchIcon.setForeground(Color.WHITE);
        sc.add(searchIcon); 
        sc.add(searchField);
        topPanel.add(sc, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // --- TABLE (CENTRE) ---
        model = new DefaultTableModel(new String[]{"ID", "Username", "Full Name", "Email", "Phone"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        styleTable(table);

        // Double-clic pour éditer
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) handleEdit();
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setOpaque(false); 
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70)));
        add(sp, BorderLayout.CENTER);

        // --- ACTION PANEL (SUD) ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        actionPanel.setOpaque(false);

        JButton btnDelete = new JButton("Delete Selection");
        JButton btnEdit = new JButton("Edit Client");
        JButton btnAdd = new JButton("+ Add Client");
        
        styleButton(btnDelete, new Color(231, 76, 60)); 
        styleButton(btnEdit, new Color(52, 152, 219));   
        styleButton(btnAdd, new Color(46, 204, 113));    

        btnDelete.addActionListener(e -> handleDelete());
        btnEdit.addActionListener(e -> handleEdit());
        btnAdd.addActionListener(e -> handleAdd());

        actionPanel.add(btnDelete);
        actionPanel.add(btnEdit);
        actionPanel.add(btnAdd);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private void handleAdd() {
        Window parent = SwingUtilities.getWindowAncestor(this);
        Frame frame = (parent instanceof Frame) ? (Frame)parent : null;
        ClientFormDialog dialog = new ClientFormDialog(frame, clientDAO, null);
        dialog.setVisible(true);
        if (dialog.isSucceeded()) refreshData();
    }

    private void handleEdit() {
        int row = table.getSelectedRow();
        if (row != -1) {
            int modelRow = table.convertRowIndexToModel(row);
            int id = (int) model.getValueAt(modelRow, 0);
            Client clientToEdit = clientDAO.getClientById(id);
            
            if (clientToEdit != null) {
                Window parent = SwingUtilities.getWindowAncestor(this);
                Frame frame = (parent instanceof Frame) ? (Frame)parent : null;
                ClientFormDialog dialog = new ClientFormDialog(frame, clientDAO, clientToEdit);
                dialog.setVisible(true);
                if (dialog.isSucceeded()) {
                    refreshData();
                    JOptionPane.showMessageDialog(this, "Client updated successfully!");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a client to edit.");
        }
    }

    private void handleDelete() {
        int[] selectedRows = table.getSelectedRows();

        if (selectedRows.length > 0) {
            String message = (selectedRows.length == 1) 
                ? "Are you sure you want to delete this client?" 
                : "Are you sure you want to delete these " + selectedRows.length + " clients?";

            int confirm = JOptionPane.showConfirmDialog(this, 
                message + "\nThis action is irreversible and deletes all associated accounts.", 
                "Confirm Bulk Deletion", 
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                
            if (confirm == JOptionPane.YES_OPTION) {
                int successCount = 0;
                for (int row : selectedRows) {
                    int modelRow = table.convertRowIndexToModel(row);
                    int id = (int) model.getValueAt(modelRow, 0);
                    if (clientDAO.deleteClient(id)) {
                        successCount++;
                    }
                }
                refreshData();
                JOptionPane.showMessageDialog(this, successCount + " client(s) deleted successfully.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select one or more clients to delete.");
        }
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            model.setRowCount(0);
            List<Client> clients = clientDAO.getAllClients(); 
            for (Client c : clients) {
                model.addRow(new Object[]{
                    c.getId(), 
                    c.getUsername(), 
                    c.getFirstName() + " " + c.getLastName(), 
                    c.getEmail(),
                    c.getPhone()
                });
            }
        });
    }

    private void styleSearchField(JTextField f) {
        f.setPreferredSize(new Dimension(200, 30));
        f.setBackground(new Color(40, 40, 50));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 90)));
    }

    private void styleTable(JTable t) {
        t.setRowHeight(40);
        t.setOpaque(false);
        t.setBackground(new Color(40, 40, 50));
        t.setForeground(Color.WHITE);
        t.setSelectionBackground(new Color(155, 89, 182, 100));
        t.setSelectionForeground(Color.WHITE);
        t.setShowGrid(false);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        t.getTableHeader().setBackground(new Color(30, 30, 35));
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        t.getTableHeader().setBorder(null);

        // Activation de la sélection multiple
        t.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    }

    private void styleButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(150, 35));
    }
}