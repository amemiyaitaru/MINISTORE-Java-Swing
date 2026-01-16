package GUI;

import BUS.SalesBUS;
import BUS.AccountBUS;
import DTO.InvoicesDTO;
import DTO.InvoiceDetailsDTO;
import DTO.AccountDTO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class HistoryGUI extends JFrame {

    private SalesBUS salesBUS = new SalesBUS();
    private AccountBUS accountBUS = new AccountBUS();

    private JTable tblInvoices;
    private DefaultTableModel modelInvoices;
    private JTable tblDetails;
    private DefaultTableModel modelDetails;

    private JTextField txtSearch;
    private JButton btnSearch;

    public HistoryGUI() {
        setTitle("Sales History");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(300); // Top takes 300px height
        splitPane.setResizeWeight(0.5);

        JPanel pnlInvoices = new JPanel(new BorderLayout());
        pnlInvoices.setBorder(BorderFactory.createTitledBorder("Transaction History"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (ID/Staff):"));
        txtSearch = new JTextField(15);
        btnSearch = new JButton("Find");
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText();
            ArrayList<InvoicesDTO> result = salesBUS.searchInvoices(keyword, accountBUS);
            loadInvoices(result);
        });
        txtSearch.addActionListener(e -> btnSearch.doClick());

        pnlInvoices.add(searchPanel, BorderLayout.NORTH);

        String[] invCols = {"Invoice ID", "Staff", "Date", "Total Amount"};
        modelInvoices = new DefaultTableModel(invCols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblInvoices = new JTable(modelInvoices);
        tblInvoices.setRowHeight(25);
        tblInvoices.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Listener to load details when row selected
        tblInvoices.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblInvoices.getSelectedRow();
                if (row != -1) {
                    try {
                        Object idObj = tblInvoices.getValueAt(row, 0);
                        if (idObj != null) {
                            int invoiceId = Integer.parseInt(idObj.toString());
                            loadDetails(invoiceId);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });

        pnlInvoices.add(new JScrollPane(tblInvoices), BorderLayout.CENTER);
        splitPane.setTopComponent(pnlInvoices);

        JPanel pnlDetails = new JPanel(new BorderLayout());
        pnlDetails.setBorder(BorderFactory.createTitledBorder("Invoice Details"));

        String[] detCols = {"Product", "Quantity", "Unit Price", "Subtotal"};
        modelDetails = new DefaultTableModel(detCols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblDetails = new JTable(modelDetails);
        tblDetails.setRowHeight(25);
        tblDetails.setFillsViewportHeight(true);

        pnlDetails.add(new JScrollPane(tblDetails), BorderLayout.CENTER);
        splitPane.setBottomComponent(pnlDetails);

        add(splitPane, BorderLayout.CENTER);

        loadInvoices(salesBUS.getAllInvoices());

        setVisible(true);
    }

    private void loadInvoices(ArrayList<InvoicesDTO> list) {
        modelInvoices.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        for (InvoicesDTO inv : list) {
            String staffName = "Unknown (ID: " + inv.getAccountId() + ")";
            for(AccountDTO acc : accountBUS.getList()) {
                if(acc.getId() == inv.getAccountId()) {
                    staffName = acc.getFull_name();
                    break;
                }
            }

            modelInvoices.addRow(new Object[]{
                    inv.getId(),
                    staffName,
                    (inv.getCreatedAt() != null ? sdf.format(inv.getCreatedAt()) : "N/A"),
                    String.format("$%.2f", inv.getTotalAmount())
            });
        }
    }

    private void loadDetails(int invoiceId) {
        modelDetails.setRowCount(0);

        ArrayList<InvoiceDetailsDTO> list = salesBUS.getInvoiceDetails(invoiceId);

        for (InvoiceDetailsDTO d : list) {
            String pName = (d.getProductName() == null) ? "Unknown Product (ID: " + d.getProductId() + ")" : d.getProductName();

            modelDetails.addRow(new Object[]{
                    pName,
                    d.getQuantity(),
                    String.format("$%.2f", d.getUnitPrice()),
                    String.format("$%.2f", d.getSubtotal())
            });
        }
    }
}