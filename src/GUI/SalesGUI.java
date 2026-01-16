package GUI;

import BUS.DiscountBUS;
import BUS.ProductBUS;
import BUS.SalesBUS;
import DTO.AccountDTO;
import DTO.DiscountDTO;
import DTO.InvoiceDetailsDTO;
import DTO.ProductsDTO;
import Utils.VietQRGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SalesGUI extends JFrame {

    private AccountDTO currentUser;
    private ProductBUS productBUS = new ProductBUS();
    private SalesBUS salesBUS = new SalesBUS();
    private DiscountBUS discountBUS = new DiscountBUS();
    private ArrayList<InvoiceDetailsDTO> cart = new ArrayList<>();

    private double currentDiscountPercent = 0.0;

    // UI
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtBarcode;
    private JLabel lblTotal;
    private JLabel lblDiscountInfo;

    public SalesGUI(AccountDTO user) {
        this.currentUser = user;
        setTitle("Point of Sale - Cashier: " + user.getFull_name());
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initLeftPanel();
        initRightPanel();
        setVisible(true);
    }

    private void initLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        String[] cols = {"ID", "Product Name", "Price", "Qty", "Subtotal"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(panel, BorderLayout.CENTER);
    }

    private void initRightPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel lblScan = new JLabel("Scan Barcode / Discount:");
        lblScan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblScan, gbc);

        gbc.gridy++;
        txtBarcode = new JTextField(20);
        txtBarcode.setPreferredSize(new Dimension(0, 40));
        txtBarcode.addActionListener(e -> scanBarcode());
        panel.add(txtBarcode, gbc);

        gbc.gridy++;
        panel.add(Box.createVerticalStrut(50), gbc);

        JLabel lblTotalTitle = new JLabel("TOTAL DUE:");
        lblTotalTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(lblTotalTitle, gbc);

        gbc.gridy++;
        lblTotal = new JLabel("$0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTotal.setForeground(new Color(46, 204, 113));
        panel.add(lblTotal, gbc);

        gbc.gridy++;
        lblDiscountInfo = new JLabel("");
        lblDiscountInfo.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblDiscountInfo.setForeground(Color.RED);
        panel.add(lblDiscountInfo, gbc);

        gbc.gridy++;
        panel.add(Box.createVerticalStrut(20), gbc);

        JButton btnCheckout = new JButton("CHECKOUT");
        btnCheckout.setBackground(new Color(52, 152, 219));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnCheckout.setPreferredSize(new Dimension(0, 60));
        btnCheckout.addActionListener(e -> processCheckout());
        panel.add(btnCheckout, gbc);

        add(panel, BorderLayout.EAST);
        txtBarcode.requestFocus();
    }

    private void scanBarcode() {
        String code = txtBarcode.getText().trim();
        if(code.isEmpty()) return;

        DiscountDTO discount = discountBUS.getValidDiscount(code);
        if (discount != null) {
            applyGlobalDiscount(discount);
            txtBarcode.setText("");
            return;
        }

        ProductsDTO p = productBUS.getProductByBarcode(code);
        if (p != null) {
            addToCart(p);
            txtBarcode.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Barcode not found!");
            txtBarcode.selectAll();
        }
        txtBarcode.requestFocus();
    }

    private void applyGlobalDiscount(DiscountDTO d) {
        this.currentDiscountPercent = d.getPercentage();
        lblDiscountInfo.setText("Applied: " + d.getName() + " (-" + d.getPercentage() + "%)");
        updateTable();
        JOptionPane.showMessageDialog(this, "Discount Applied: " + d.getName());
    }

    private void addToCart(ProductsDTO p) {
        for(InvoiceDetailsDTO item : cart) {
            if(item.getProductId() == p.getProduct_id()) {
                item.setQuantity(item.getQuantity() + 1);
                updateTable();
                return;
            }
        }
        InvoiceDetailsDTO newItem = new InvoiceDetailsDTO();
        newItem.setProductId(p.getProduct_id());
        newItem.setProductName(p.getName());
        newItem.setQuantity(1);
        newItem.setUnitPrice(p.getPrice()); // Base Price
        cart.add(newItem);
        updateTable();
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        double total = 0;

        for(InvoiceDetailsDTO item : cart) {
            double discountedPrice = item.getUnitPrice() * (1.0 - (currentDiscountPercent / 100.0));
            double subtotal = item.getQuantity() * discountedPrice;
            total += subtotal;

            tableModel.addRow(new Object[]{
                    item.getProductId(),
                    item.getProductName(),
                    String.format("%.2f", discountedPrice),
                    item.getQuantity(),
                    String.format("%.2f", subtotal)
            });
        }
        lblTotal.setText(String.format("$%.2f", total));
    }

    private void processCheckout() {
        if(cart.isEmpty()) return;

        double finalTotal = 0;
        for(InvoiceDetailsDTO item : cart) {
            double discountedPrice = item.getUnitPrice() * (1.0 - (currentDiscountPercent / 100.0));
            item.setUnitPrice(discountedPrice);
            finalTotal += (discountedPrice * item.getQuantity());
        }

        String result = salesBUS.processSale(currentUser.getId(), cart);

        if(result.equals("SUCCESS")) {
            showInvoiceDialog(finalTotal);
            cart.clear();
            currentDiscountPercent = 0.0;
            lblDiscountInfo.setText("");
            updateTable();

            productBUS.readData();
        } else {
            JOptionPane.showMessageDialog(this, result, "Checkout Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showInvoiceDialog(double totalAmount) {
        JDialog dialog = new JDialog(this, "Receipt & Payment", true);
        dialog.setSize(400, 650);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);

        JEditorPane txtReceipt = new JEditorPane();
        txtReceipt.setEditable(false);
        txtReceipt.setContentType("text/html");

        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family: monospace; font-size: 12px;'>");
        sb.append("<h2 style='text-align: center;'>MINISTORE RECEIPT</h2>");
        sb.append("<hr>");
        sb.append("<table width='100%'>");
        sb.append("<tr><th align='left'>Item</th><th align='center'>Qty</th><th align='right'>Total</th></tr>");

        for (InvoiceDetailsDTO item : cart) {
            String name = item.getProductName();
            if (name.length() > 20) name = name.substring(0, 17) + "...";

            sb.append("<tr>");
            sb.append("<td>").append(name).append("</td>");
            sb.append("<td align='center'>").append(item.getQuantity()).append("</td>");
            sb.append("<td align='right'>").append(String.format("%.2f", item.getSubtotal())).append("</td>");
            sb.append("</tr>");
        }
        sb.append("</table>");
        sb.append("<hr>");
        sb.append("<h3 style='text-align: right;'>TOTAL: ").append(String.format("%.2f", totalAmount)).append("</h3>");
        sb.append("<p style='text-align: center;'><i>Thank you for shopping!</i></p>");
        sb.append("</body></html>");

        txtReceipt.setText(sb.toString());
        dialog.add(new JScrollPane(txtReceipt), BorderLayout.CENTER);


        JPanel qrPanel = new JPanel();
        qrPanel.setLayout(new BoxLayout(qrPanel, BoxLayout.Y_AXIS)); // Stack vertically
        qrPanel.setPreferredSize(new Dimension(400, 300));
        qrPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Scan to Pay",
                javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP
        ));
        qrPanel.setBackground(Color.WHITE);

        qrPanel.add(Box.createVerticalStrut(10));

        JLabel lblQR = new JLabel("Loading QR...", SwingConstants.CENTER);
        lblQR.setAlignmentX(Component.CENTER_ALIGNMENT); // Center in BoxLayout
        lblQR.setPreferredSize(new Dimension(250, 250));
        lblQR.setMaximumSize(new Dimension(250, 250)); // Prevent it from growing too big

        qrPanel.add(lblQR);

        qrPanel.add(Box.createVerticalStrut(10));

        JLabel lblInstruction = new JLabel("Please scan with your banking app");
        lblInstruction.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblInstruction.setAlignmentX(Component.CENTER_ALIGNMENT);
        qrPanel.add(lblInstruction);

        qrPanel.add(Box.createVerticalStrut(10));

        new Thread(() -> {
            ImageIcon icon = VietQRGenerator.generateQR(totalAmount, "MiniStore Payment");
            if (icon != null) {
                SwingUtilities.invokeLater(() -> {
                    lblQR.setText("");
                    lblQR.setIcon(icon);
                });
            } else {
                SwingUtilities.invokeLater(() -> {
                    lblQR.setText("QR Generation Failed");
                });
            }
        }).start();

        dialog.add(qrPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}