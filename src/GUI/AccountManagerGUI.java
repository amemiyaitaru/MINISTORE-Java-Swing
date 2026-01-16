package GUI;

import BUS.AccountBUS;
import DTO.AccountDTO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class AccountManagerGUI extends JFrame {

    private AccountBUS accountBUS;
    private AccountDTO currentUser;

    // UI Components
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtUsername, txtPassword, txtFullname, txtEmail, txtId;
    private JTextField txtSearch; // NEW
    private JComboBox<String> cbRole, cbStatus;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch; // NEW

    public AccountManagerGUI(AccountDTO currentUser) {
        this.currentUser = currentUser;
        this.accountBUS = new AccountBUS();

        setTitle("Admin: Employee Management");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initTable();
        initForm();

        loadDataToTable(accountBUS.getList());

        setVisible(true);
    }

    // TABLE
    private void initTable() {
        JPanel leftPanel = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (User/Name):"));
        txtSearch = new JTextField(15);
        btnSearch = new JButton("Find");
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText();
            ArrayList<AccountDTO> result = accountBUS.searchAccount(keyword);
            loadDataToTable(result);
        });
        txtSearch.addActionListener(e -> btnSearch.doClick());

        leftPanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Username", "Full Name", "Role", "Email", "Status"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    fillFormFromTable(row);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        leftPanel.add(scrollPane, BorderLayout.CENTER);

        leftPanel.setPreferredSize(new Dimension(600, 0));
        add(leftPanel, BorderLayout.CENTER);
    }

    // FORM
    private void initForm() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(240, 240, 240));
        formPanel.setPreferredSize(new Dimension(380, 0));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel title = new JLabel("Employee Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridwidth = 2;
        formPanel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        formPanel.add(new JLabel("ID (Auto):"), gbc);
        gbc.gridx = 1;
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(15);
        formPanel.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        txtPassword = new JTextField(15); // Show as plain text for admin to edit easily
        formPanel.add(txtPassword, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        txtFullname = new JTextField(15);
        formPanel.add(txtFullname, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(15);
        formPanel.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        cbRole = new JComboBox<>(new String[]{"cashier", "admin"});
        formPanel.add(cbRole, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        cbStatus = new JComboBox<>(new String[]{"Active", "Locked"});
        formPanel.add(cbStatus, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2; gbc.insets = new Insets(20, 5, 5, 5);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 5, 5));

        btnAdd = new JButton("Add New");
        btnAdd.setBackground(new Color(46, 204, 113)); // Green
        btnAdd.setForeground(Color.WHITE);

        btnUpdate = new JButton("Update Info");
        btnUpdate.setBackground(new Color(52, 152, 219)); // Blue
        btnUpdate.setForeground(Color.WHITE);

        btnDelete = new JButton("Delete / Lock");
        btnDelete.setBackground(new Color(231, 76, 60)); // Red
        btnDelete.setForeground(Color.WHITE);

        btnClear = new JButton("Clear Form");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.EAST);
        btnAdd.addActionListener(e -> addAccount());
        btnUpdate.addActionListener(e -> updateAccount());
        btnDelete.addActionListener(e -> deleteAccount());
        btnClear.addActionListener(e -> clearForm());
    }

    // LOGIC

    private void loadDataToTable(ArrayList<AccountDTO> list) {
        tableModel.setRowCount(0);

        for (AccountDTO acc : list) {
            tableModel.addRow(new Object[]{
                    acc.getId(),
                    acc.getUsername(),
                    acc.getFull_name(),
                    acc.getRole(),
                    acc.getEmail(),
                    acc.getStatus() == 1 ? "Active" : "Locked"
            });
        }
    }

    private void fillFormFromTable(int row) {
        txtId.setText(tableModel.getValueAt(row, 0).toString());
        txtUsername.setText(tableModel.getValueAt(row, 1).toString());
        txtFullname.setText(tableModel.getValueAt(row, 2).toString());
        cbRole.setSelectedItem(tableModel.getValueAt(row, 3).toString());
        txtEmail.setText(tableModel.getValueAt(row, 4).toString());

        String statusStr = tableModel.getValueAt(row, 5).toString();
        cbStatus.setSelectedItem(statusStr);

        AccountDTO acc = accountBUS.getAccount(txtUsername.getText());
        if(acc != null) txtPassword.setText(acc.getPassword());
    }

    private void addAccount() {
        AccountDTO newAcc = new AccountDTO();
        newAcc.setUsername(txtUsername.getText());
        newAcc.setPassword(txtPassword.getText());
        newAcc.setFull_name(txtFullname.getText());
        newAcc.setEmail(txtEmail.getText());
        newAcc.setRole(cbRole.getSelectedItem().toString());
        newAcc.setStatus(cbStatus.getSelectedItem().equals("Active") ? 1 : 0);

        String result = accountBUS.addAccount(newAcc);
        JOptionPane.showMessageDialog(this, result);

        if (result.equals("SUCCESS")) {
            loadDataToTable(accountBUS.getList());
            clearForm();
        }
    }

    private void updateAccount() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a user first!");
            return;
        }

        AccountDTO acc = new AccountDTO();
        acc.setId(Integer.parseInt(txtId.getText())); // Important: Needs ID to update
        acc.setUsername(txtUsername.getText()); // Usually username isn't editable, but passing it is fine
        acc.setPassword(txtPassword.getText());
        acc.setFull_name(txtFullname.getText());
        acc.setEmail(txtEmail.getText());
        acc.setRole(cbRole.getSelectedItem().toString());
        acc.setStatus(cbStatus.getSelectedItem().equals("Active") ? 1 : 0);

        String result = accountBUS.updateAccount(acc);
        JOptionPane.showMessageDialog(this, result);

        if (result.equals("SUCCESS")) {
            loadDataToTable(accountBUS.getList());
        }
    }

    private void deleteAccount() {
        if (txtId.getText().isEmpty()) return;

        int id = Integer.parseInt(txtId.getText());

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Warning", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String result = accountBUS.deleteAccount(id, currentUser.getId());
            JOptionPane.showMessageDialog(this, result);

            if (result.equals("SUCCESS")) {
                loadDataToTable(accountBUS.getList());
                clearForm();
            }
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtFullname.setText("");
        txtEmail.setText("");
        cbRole.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        table.clearSelection();
    }
}