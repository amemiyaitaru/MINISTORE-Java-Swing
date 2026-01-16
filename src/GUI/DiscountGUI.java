package GUI;

import BUS.DiscountBUS;
import DTO.DiscountDTO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.util.ArrayList;

public class DiscountGUI extends JFrame {

    private DiscountBUS discountBUS;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtCode, txtName, txtPercent, txtStart, txtEnd;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;

    public DiscountGUI() {
        discountBUS = new DiscountBUS();
        setTitle("Discount Management");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initTable();
        initForm();
        loadData();
        setVisible(true);
    }

    // TABLE
    private void initTable() {
        String[] cols = {"ID", "Code", "Name", "%", "Start Date", "End Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) fillForm(row);
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // FORM
    private void initForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(350, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        panel.add(new JLabel("ID (Auto):"), gbc);
        gbc.gridx = 1;
        txtId = new JTextField(); txtId.setEditable(false);
        panel.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Code (Barcode):"), gbc);
        gbc.gridx = 1;
        txtCode = new JTextField(15);
        panel.add(txtCode, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        txtName = new JTextField(15);
        panel.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Percent (%):"), gbc);
        gbc.gridx = 1;
        txtPercent = new JTextField(15);
        panel.add(txtPercent, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Start (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        txtStart = new JTextField(15);
        panel.add(txtStart, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("End (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        txtEnd = new JTextField(15);
        panel.add(txtEnd, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel();
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");

        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnClear);
        panel.add(btnPanel, gbc);
        add(panel, BorderLayout.EAST);

        btnAdd.addActionListener(e -> addDiscount());
        btnUpdate.addActionListener(e -> updateDiscount());
        btnDelete.addActionListener(e -> deleteDiscount());
        btnClear.addActionListener(e -> clearForm());
    }

    private void loadData() {
        tableModel.setRowCount(0);
        for (DiscountDTO d : discountBUS.getList()) {
            tableModel.addRow(new Object[]{d.getDiscountId(), d.getCode(), d.getName(), d.getPercentage(), d.getStartDate(), d.getEndDate()});
        }
    }

    private void fillForm(int row) {
        txtId.setText(tableModel.getValueAt(row, 0).toString());
        txtCode.setText(tableModel.getValueAt(row, 1).toString());
        txtName.setText(tableModel.getValueAt(row, 2).toString());
        txtPercent.setText(tableModel.getValueAt(row, 3).toString());
        txtStart.setText(tableModel.getValueAt(row, 4).toString());
        txtEnd.setText(tableModel.getValueAt(row, 5).toString());
    }

    private void addDiscount() {
        try {
            DiscountDTO d = new DiscountDTO();
            d.setCode(txtCode.getText());
            d.setName(txtName.getText());
            d.setPercentage(Double.parseDouble(txtPercent.getText()));
            d.setStartDate(Date.valueOf(txtStart.getText()));
            d.setEndDate(Date.valueOf(txtEnd.getText()));

            String res = discountBUS.addDiscount(d);
            JOptionPane.showMessageDialog(this, res);
            if (res.equals("SUCCESS")) {
                loadData();
                clearForm();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid Data! Check Date format (YYYY-MM-DD) or Numbers.");
        }
    }

    private void updateDiscount() {
        if (txtId.getText().isEmpty()) return;
        try {
            DiscountDTO d = new DiscountDTO();
            d.setDiscountId(Integer.parseInt(txtId.getText()));
            d.setCode(txtCode.getText());
            d.setName(txtName.getText());
            d.setPercentage(Double.parseDouble(txtPercent.getText()));
            d.setStartDate(Date.valueOf(txtStart.getText()));
            d.setEndDate(Date.valueOf(txtEnd.getText()));

            String res = discountBUS.updateDiscount(d);
            JOptionPane.showMessageDialog(this, res);
            if (res.equals("SUCCESS")) loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid Data!");
        }
    }

    private void deleteDiscount() {
        if (txtId.getText().isEmpty()) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Delete?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String res = discountBUS.deleteDiscount(Integer.parseInt(txtId.getText()));
            JOptionPane.showMessageDialog(this, res);
            if (res.equals("SUCCESS")) { loadData(); clearForm(); }
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtCode.setText("");
        txtName.setText("");
        txtPercent.setText("");
        txtStart.setText("");
        txtEnd.setText("");
        table.clearSelection();
    }
}