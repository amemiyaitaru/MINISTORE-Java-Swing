package GUI;

import BUS.ProductBUS;
import DTO.ProductsDTO;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;

public class ProductGUI extends JFrame {

    private ProductBUS productBUS;

    // UI Components
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtBarcode, txtName, txtQty, txtPrice, txtImgPath;
    private JTextField txtSearch; // NEW
    private JLabel lblImagePreview;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnChooseImg, btnSearch; // NEW

    public ProductGUI() {
        productBUS = new ProductBUS();

        setTitle("Product Management");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initTable();
        initForm();
        loadDataToTable(productBUS.getList());

        setVisible(true);
    }

    // TABLE
    private void initTable() {
        JPanel leftPanel = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (Name):"));
        txtSearch = new JTextField(15);
        btnSearch = new JButton("Find");
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText();
            ArrayList<ProductsDTO> result = productBUS.searchProduct(keyword);
            loadDataToTable(result);
        });
        txtSearch.addActionListener(e -> btnSearch.doClick());

        leftPanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Barcode", "Product Name", "Qty", "Price", "Image"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(30);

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
        leftPanel.setPreferredSize(new Dimension(650, 0));

        add(leftPanel, BorderLayout.CENTER);
    }

    // FORM
    private void initForm() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(245, 245, 245));
        formPanel.setPreferredSize(new Dimension(400, 0));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel title = new JLabel("Product Details");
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
        formPanel.add(new JLabel("Barcode:"), gbc);
        gbc.gridx = 1;
        txtBarcode = new JTextField(15);
        formPanel.add(txtBarcode, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        txtName = new JTextField(15);
        formPanel.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        txtQty = new JTextField(15);
        formPanel.add(txtQty, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Price ($):"), gbc);
        gbc.gridx = 1;
        txtPrice = new JTextField(15);
        formPanel.add(txtPrice, gbc);

        gbc.gridx = 0; gbc.gridy++;
        formPanel.add(new JLabel("Image:"), gbc);
        gbc.gridx = 1;
        JPanel imgPanel = new JPanel(new BorderLayout());
        txtImgPath = new JTextField();
        txtImgPath.setEditable(false);
        btnChooseImg = new JButton("...");
        btnChooseImg.setPreferredSize(new Dimension(30, 20));
        imgPanel.add(txtImgPath, BorderLayout.CENTER);
        imgPanel.add(btnChooseImg, BorderLayout.EAST);
        formPanel.add(imgPanel, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        lblImagePreview = new JLabel("No Image", SwingConstants.CENTER);
        lblImagePreview.setPreferredSize(new Dimension(150, 150));
        lblImagePreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(lblImagePreview, gbc);

        gbc.gridy++; gbc.insets = new Insets(20, 5, 5, 5);
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 5, 5));

        btnAdd = new JButton("Add");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);

        btnUpdate = new JButton("Update");
        btnUpdate.setBackground(new Color(52, 152, 219));
        btnUpdate.setForeground(Color.WHITE);

        btnDelete = new JButton("Delete");
        btnDelete.setBackground(new Color(231, 76, 60));
        btnDelete.setForeground(Color.WHITE);

        btnClear = new JButton("Clear");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.EAST);

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearForm());
        btnChooseImg.addActionListener(e -> chooseImage());
    }

    // LOGIC
    private void loadDataToTable(ArrayList<ProductsDTO> list) {
        tableModel.setRowCount(0);

        for (ProductsDTO p : list) {
            tableModel.addRow(new Object[]{
                    p.getProduct_id(),
                    p.getBarcode(),
                    p.getName(),
                    p.getQuantity(),
                    p.getPrice(),
                    p.getImg_path()
            });
        }
    }

    private void fillFormFromTable(int row) {
        txtId.setText(tableModel.getValueAt(row, 0).toString());
        txtBarcode.setText(tableModel.getValueAt(row, 1).toString());
        txtName.setText(tableModel.getValueAt(row, 2).toString());
        txtQty.setText(tableModel.getValueAt(row, 3).toString());
        txtPrice.setText(tableModel.getValueAt(row, 4).toString());

        Object imgObj = tableModel.getValueAt(row, 5);
        String path = (imgObj != null) ? imgObj.toString() : "";
        txtImgPath.setText(path);


        if (!path.isEmpty()) {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            lblImagePreview.setIcon(new ImageIcon(img));
            lblImagePreview.setText("");
        } else {
            lblImagePreview.setIcon(null);
            lblImagePreview.setText("No Image");
        }
    }

    private void addProduct() {
        try {
            ProductsDTO p = new ProductsDTO();
            p.setBarcode(txtBarcode.getText());
            p.setName(txtName.getText());
            p.setQuantity(Integer.parseInt(txtQty.getText()));
            p.setPrice(Double.parseDouble(txtPrice.getText()));
            p.setImg_path(txtImgPath.getText());

            String result = productBUS.addProduct(p);
            JOptionPane.showMessageDialog(this, result);

            if (result.equals("SUCCESS")) {
                loadDataToTable(productBUS.getList());
                clearForm();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price and Quantity must be numbers!");
        }
    }

    private void updateProduct() {
        if (txtId.getText().isEmpty()) return;

        try {
            ProductsDTO p = new ProductsDTO();
            p.setProduct_id(Integer.parseInt(txtId.getText()));
            p.setBarcode(txtBarcode.getText());
            p.setName(txtName.getText());
            p.setQuantity(Integer.parseInt(txtQty.getText()));
            p.setPrice(Double.parseDouble(txtPrice.getText()));
            p.setImg_path(txtImgPath.getText());

            String result = productBUS.updateProduct(p);
            JOptionPane.showMessageDialog(this, result);

            if (result.equals("SUCCESS")) loadDataToTable(productBUS.getList());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price and Quantity must be numbers!");
        }
    }

    private void deleteProduct() {
        if (txtId.getText().isEmpty()) return;

        int confirm = JOptionPane.showConfirmDialog(this, "Delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(txtId.getText());
            String result = productBUS.deleteProduct(id);
            JOptionPane.showMessageDialog(this, result);
            if (result.equals("SUCCESS")) {
                loadDataToTable(productBUS.getList());
                clearForm();
            }
        }
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Images", "jpg", "png", "gif");
        chooser.setFileFilter(filter);

        int returnVal = chooser.showOpenDialog(this);
        if(returnVal == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            txtImgPath.setText(file.getAbsolutePath());

            // Preview
            ImageIcon icon = new ImageIcon(file.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            lblImagePreview.setIcon(new ImageIcon(img));
            lblImagePreview.setText("");
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtBarcode.setText("");
        txtName.setText("");
        txtQty.setText("");
        txtPrice.setText("");
        txtImgPath.setText("");
        lblImagePreview.setIcon(null);
        lblImagePreview.setText("No Image");
        table.clearSelection();
    }
}