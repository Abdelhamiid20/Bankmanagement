package bank.gui;

import bank.dao.UserSession;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class MainFrame extends JFrame {

    private final UserSession session;
    private final String currentUser;
    private Point mouseClickPoint;

    // --- PANNEAUX ---
    private DashboardPanel dashboard;
    private ClientPanel clientPanel;
    private ClientsManagementPanel adminClientsPanel; 
    private AccountPanel accountPanel;
    private TransactionPanel transactionPanel; // Fusion de History et Transaction
    private LogPanel logPanel;
    private ProfilePanel profilePanel;
    private AdminBillsManager adminBillsPanel; 
    private BillsPanel billsPanel;

    private JPanel mainContent;
    private CardLayout cardLayout;
    private JPanel sidebar;
    private NavItem activeNavItem;

    public MainFrame(UserSession session) {
        this.session = session;
        this.currentUser = session.getUsername();

        setUndecorated(true);
        setSize(1350, 880);
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, 1350, 880, 35, 35));
        setBackground(new Color(0, 0, 0, 0)); 

        initComponents();
        makeDraggable();
        setVisible(true);
    }

    private void initComponents() {
        // --- CONTENEUR PRINCIPAL (Gradient background) ---
        JPanel mainContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(20, 20, 24), 
                                                    getWidth(), getHeight(), new Color(32, 32, 42));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 35, 35);
                g2d.dispose();
            }
        };
        mainContainer.setLayout(new BorderLayout());
        mainContainer.setOpaque(false);

        // --- SIDEBAR ---
        sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(10, 10, 15, 180)); 
                g2.fillRoundRect(15, 15, getWidth() - 30, getHeight() - 30, 30, 30);
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(320, 0)); 
        sidebar.setOpaque(false);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(50, 25, 40, 25));

        // Logo & Role
        JLabel brand = new JLabel("HMITTY BANK");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 26));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel roleStatus = new JLabel(session.getRole().toUpperCase() + " • " + currentUser);
        roleStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        roleStatus.setForeground(new Color(155, 89, 182));
        roleStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(roleStatus);
        sidebar.add(Box.createVerticalStrut(40));

        // --- NAVIGATION ---
        boolean isAdmin = "ADMIN".equalsIgnoreCase(session.getRole());

        if (isAdmin) {
            addSectionLabel("ADMINISTRATION");
            addNav(new NavItem("Dashboard", "🏠", "DASHBOARD"));
            addNav(new NavItem("Manage Clients", "👥", "MANAGE_CLIENTS"));
            addNav(new NavItem("Manage Services", "⚙️", "BILL_ADMIN"));
            addNav(new NavItem("System Logs", "📜", "LOGS"));
            
            sidebar.add(Box.createVerticalStrut(20));
            addSectionLabel("MY PERSONAL SPACE");
            addNav(new NavItem("My Accounts", "💳", "ACCOUNTS"));
            addNav(new NavItem("Transactions", "🔄", "TRANSACTIONS"));
            addNav(new NavItem("Bills", "🧾", "BILLS"));
        } else {
            addSectionLabel("MAIN MENU");
            addNav(new NavItem("My Wallet", "💼", "CLIENTS"));
            addNav(new NavItem("Accounts", "💳", "ACCOUNTS"));
            addNav(new NavItem("History", "🔄", "TRANSACTIONS"));
            addNav(new NavItem("Bills & Services", "🧾", "BILLS"));
        }
        
        sidebar.add(Box.createVerticalStrut(10));
        addNav(new NavItem("Profile Settings", "👤", "PROFILE"));
        sidebar.add(Box.createVerticalGlue());

        // Logout
        NavItem logoutBtn = new NavItem("Logout", "🚪", null);
        logoutBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        sidebar.add(logoutBtn);

        // --- ZONE DE CONTENU (CARDLAYOUT) ---
        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        mainContent.setOpaque(false);
        mainContent.setBorder(new EmptyBorder(10, 10, 20, 20));

        // Initialisation des Panels
        dashboard = new DashboardPanel(isAdmin, session);
        adminClientsPanel = new ClientsManagementPanel();
        clientPanel = new ClientPanel(isAdmin, session); 
        accountPanel = new AccountPanel(isAdmin, session);
        transactionPanel = new TransactionPanel(session); // Utilisation du panel fusionné
        logPanel = new LogPanel(isAdmin);
        profilePanel = new ProfilePanel(session);
        adminBillsPanel = new AdminBillsManager();
        billsPanel = new BillsPanel(session);

        mainContent.add(dashboard, "DASHBOARD");
        mainContent.add(adminClientsPanel, "MANAGE_CLIENTS");
        mainContent.add(clientPanel, "CLIENTS");
        mainContent.add(accountPanel, "ACCOUNTS");
        mainContent.add(transactionPanel, "TRANSACTIONS");
        mainContent.add(logPanel, "LOGS");
        mainContent.add(profilePanel, "PROFILE");
        mainContent.add(adminBillsPanel, "BILL_ADMIN");
        mainContent.add(billsPanel, "BILLS");

        // --- TOP BAR ---
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(20, 0, 0, 40));

        JLabel exitBtn = new JLabel("✕");
        exitBtn.setFont(new Font("Arial", Font.BOLD, 22));
        exitBtn.setForeground(new Color(255, 255, 255, 100));
        exitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exitBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { System.exit(0); }
        });
        topBar.add(exitBtn);

        mainContainer.add(sidebar, BorderLayout.WEST);
        mainContainer.add(topBar, BorderLayout.NORTH);
        mainContainer.add(mainContent, BorderLayout.CENTER);

        // Default view
        cardLayout.show(mainContent, isAdmin ? "DASHBOARD" : "CLIENTS");

        setContentPane(mainContainer);
    }

    private void addSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(new Color(100, 100, 120));
        label.setBorder(new EmptyBorder(0, 15, 5, 0));
        sidebar.add(label);
    }

    private void addNav(NavItem item) {
        sidebar.add(item);
        sidebar.add(Box.createVerticalStrut(8));
        if (activeNavItem == null && item.cardName != null) {
            setActiveNavItem(item);
        }
    }

    private void setActiveNavItem(NavItem item) {
        if (activeNavItem != null) activeNavItem.setActive(false);
        activeNavItem = item;
        activeNavItem.setActive(true);
    }

    private class NavItem extends JPanel {
        private final String cardName;
        private final JLabel iconLabel;
        private final JLabel textLabel;
        private boolean isHovered = false;
        private boolean isActive = false;

        public NavItem(String text, String icon, String cardName) {
            this.cardName = cardName;
            setLayout(new FlowLayout(FlowLayout.LEFT, 25, 13));
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            Dimension d = new Dimension(270, 52);
            setPreferredSize(d);
            setMaximumSize(d);

            iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
            iconLabel.setForeground(new Color(180, 180, 180));

            textLabel = new JLabel(text);
            textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            textLabel.setForeground(new Color(180, 180, 180));

            add(iconLabel);
            add(textLabel);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { isHovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { isHovered = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) {
                    if (NavItem.this.cardName != null) {
                        cardLayout.show(mainContent, NavItem.this.cardName);
                        setActiveNavItem(NavItem.this);
                        triggerRefresh(NavItem.this.cardName);
                    }
                }
            });
        }

        private void triggerRefresh(String name) {
            if (name == null) return;
            switch (name) {
                case "DASHBOARD": if(dashboard != null) dashboard.refreshStats(); break;
                case "MANAGE_CLIENTS": if(adminClientsPanel != null) adminClientsPanel.refreshData(); break;
                case "ACCOUNTS": if(accountPanel != null) accountPanel.refreshTable(); break;
                case "TRANSACTIONS": if(transactionPanel != null) transactionPanel.loadData(); break; // Corrigé
                case "CLIENTS": if(clientPanel != null) clientPanel.refreshData(); break;
                case "LOGS": if(logPanel != null) logPanel.refreshLogs(); break;
                case "BILL_ADMIN": if(adminBillsPanel != null) adminBillsPanel.loadData(); break;
                case "BILLS": if(billsPanel != null) billsPanel.loadData(); break;
            }
        }

        public void setActive(boolean active) {
            this.isActive = active;
            Color color = active ? Color.WHITE : new Color(180, 180, 180);
            iconLabel.setForeground(color);
            textLabel.setForeground(color);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isActive) {
                g2.setColor(new Color(155, 89, 182, 40)); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(new Color(155, 89, 182));
                g2.fillRoundRect(0, 12, 5, getHeight() - 24, 5, 5);
            } else if (isHovered) {
                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
            g2.dispose();
        }
    }

    private void makeDraggable() {
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { mouseClickPoint = e.getPoint(); }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point curr = e.getLocationOnScreen();
                setLocation(curr.x - mouseClickPoint.x, curr.y - mouseClickPoint.y);
            }
        });
    }
}