package GUI;

import BUS.AccountBUS;
import DTO.AccountDTO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginGUI extends JFrame {

    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton;
    private AccountBUS accountBUS;

    public LoginGUI() {
        accountBUS = new AccountBUS();
        setTitle("Login - MiniStore");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        initUI();

        setVisible(true);
    }

    private void initUI() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Padding
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("SYSTEM LOGIN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Username:"), gbc);

        userField = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 1;
        add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Password:"), gbc);

        passField = new JPasswordField(15);
        gbc.gridx = 1; gbc.gridy = 2;
        add(passField, gbc);

        loginButton = new JButton("LOGIN");
        loginButton.setBackground(new Color(46, 204, 113));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE; // Don't stretch button
        add(loginButton, gbc);

        loginButton.addActionListener((ActionEvent e) -> {
            performLogin();
        });
        getRootPane().setDefaultButton(loginButton);
    }

    private void performLogin() {
        String user = userField.getText();
        String pass = new String(passField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password!");
            return;
        }

        String result = accountBUS.checkLogin(user, pass);

        switch (result) {
            case "SUCCESS":
                AccountDTO loggedInUser = accountBUS.getAccount(user);

                JOptionPane.showMessageDialog(this, "Welcome back, " + loggedInUser.getFull_name());

                new MainDashboard(loggedInUser).setVisible(true);
                this.dispose();
                break;

            case "Account Locked":
                JOptionPane.showMessageDialog(this, "Your account has been locked. Contact Admin.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                break;

            case "Wrong Password":
                JOptionPane.showMessageDialog(this, "Incorrect Password!", "Error", JOptionPane.ERROR_MESSAGE);
                passField.setText("");
                passField.requestFocus();
                break;

            case "User not found":
                JOptionPane.showMessageDialog(this, "Username does not exist.", "Error", JOptionPane.ERROR_MESSAGE);
                userField.selectAll();
                break;
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {}

        SwingUtilities.invokeLater(() -> new LoginGUI());
    }
}