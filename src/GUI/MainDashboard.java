package GUI;

import DTO.AccountDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainDashboard extends JFrame {

    private AccountDTO currentUser;
    private JPanel contentPanel;
    private JPanel sideMenu;

    // Colors
    private final Color MENU_BG = new Color(44, 62, 80);        // Dark Blue-Grey
    private final Color CONTENT_BG = new Color(236, 240, 241);  // Light Grey
    private final Color HOVER_COLOR = new Color(52, 73, 94);    // Lighter Blue-Grey
    private final Color ACCENT_COLOR = new Color(52, 152, 219); // Bright Blue

    public MainDashboard(AccountDTO user) {
        this.currentUser = user;

        setTitle("MiniStore Management System");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // SIDEBAR
        initSidebar();

        // MAIN
        contentPanel = new JPanel(new CardLayout());
        contentPanel.setBackground(CONTENT_BG);

        contentPanel.add(createWelcomeScreen(), "WELCOME");

        add(contentPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private void initSidebar() {
        sideMenu = new JPanel();
        sideMenu.setLayout(new BoxLayout(sideMenu, BoxLayout.Y_AXIS));
        sideMenu.setBackground(MENU_BG);
        sideMenu.setPreferredSize(new Dimension(250, 0));
        sideMenu.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel userIcon = new JLabel("👤");
        userIcon.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        userIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        userIcon.setForeground(Color.WHITE);

        JLabel lblUser = new JLabel(currentUser.getFull_name());
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblUser.setForeground(Color.WHITE);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblRole = new JLabel(currentUser.getRole().toUpperCase());
        lblRole.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblRole.setForeground(new Color(189, 195, 199)); // Greyish
        lblRole.setAlignmentX(Component.CENTER_ALIGNMENT);

        sideMenu.add(userIcon);
        sideMenu.add(Box.createVerticalStrut(10));
        sideMenu.add(lblUser);
        sideMenu.add(lblRole);
        sideMenu.add(Box.createVerticalStrut(30)); // Spacer

        addMenuButton("🏚️  Dashboard", e -> switchScreen("WELCOME"));
        addMenuButton("📃  Point of Sale", e -> openPOS());
        addMenuButton("📦  Products", e -> openProductManager());
        addMenuButton("⌚  Sales History", e -> openHistory());
        addMenuButton("🏷️️  Discounts", e -> new DiscountGUI());

        if (currentUser.getRole().equalsIgnoreCase("admin")) {
            sideMenu.add(Box.createVerticalStrut(10));
            JLabel adminHeader = new JLabel("ADMIN TOOLS");
            adminHeader.setForeground(Color.GRAY);
            adminHeader.setFont(new Font("Segoe UI", Font.BOLD, 10));
            adminHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
            sideMenu.add(adminHeader);
            sideMenu.add(Box.createVerticalStrut(5));

            addMenuButton("👥  Employees", e -> openEmployeeManager());
        }

        sideMenu.add(Box.createVerticalGlue());

        JButton btnLogout = createStyledButton("🚪  Logout");
        btnLogout.setBackground(new Color(192, 57, 43)); // Red
        btnLogout.addActionListener(e -> logout());
        sideMenu.add(btnLogout);

        add(sideMenu, BorderLayout.WEST);
    }

    private void addMenuButton(String text, java.awt.event.ActionListener action) {
        JButton btn = createStyledButton(text);
        btn.addActionListener(action);
        sideMenu.add(btn);
        sideMenu.add(Box.createVerticalStrut(10)); // Spacing between buttons
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(MENU_BG);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if(!btn.getText().contains("Logout")) btn.setBackground(HOVER_COLOR);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if(!btn.getText().contains("Logout")) btn.setBackground(MENU_BG);
            }
        });

        return btn;
    }


    private JPanel createWelcomeScreen() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(CONTENT_BG);

        JLabel title = new JLabel("Welcome to MiniStore System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(MENU_BG);

        p.add(title);
        return p;
    }

    private void switchScreen(String cardName) {
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, cardName);
    }

    private void openPOS() {
        new SalesGUI(currentUser).setVisible(true);
    }

    private void openProductManager() {
        new ProductGUI().setVisible(true);
    }

    private void openHistory() {
        new HistoryGUI().setVisible(true);
    }

    private void openEmployeeManager() {
        new AccountManagerGUI(currentUser).setVisible(true);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginGUI().setVisible(true);
            this.dispose();
        }
    }
}