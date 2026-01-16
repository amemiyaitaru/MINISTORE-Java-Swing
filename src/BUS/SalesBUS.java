package BUS;

import DAO.InvoiceDAO;
import DAO.ProductDAO;
import BUS.ProductBUS; // Import
import BUS.AccountBUS; // Import
import DTO.InvoicesDTO;
import DTO.InvoiceDetailsDTO;
import DTO.ProductsDTO;
import DTO.AccountDTO;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class SalesBUS {

    private final InvoiceDAO invoiceDAO = InvoiceDAO.getInstance();
    private final ProductDAO productDAO = ProductDAO.getInstance();
    private final ProductBUS productBUS = new ProductBUS();

    public String processSale(int accountId, ArrayList<InvoiceDetailsDTO> cartItems) {
        if (cartItems.isEmpty()) return "Cart is empty!";
        productBUS.readData();
        for (InvoiceDetailsDTO item : cartItems) {
            ProductsDTO product = productBUS.getProductById(item.getProductId());
            if (product == null) return "Error: Product ID " + item.getProductId() + " not found.";
            if (product.getQuantity() < item.getQuantity()) return "Out of Stock: " + product.getName() + " (Only " + product.getQuantity() + " left)";
        }
        double total = 0;
        for (InvoiceDetailsDTO item : cartItems) total += item.getSubtotal();
        InvoicesDTO invoice = new InvoicesDTO();
        invoice.setAccountId(accountId);
        invoice.setTotalAmount(total);
        invoice.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        invoice.setStatus(1);
        int invoiceId = invoiceDAO.insertInvoice(invoice);
        if (invoiceId == -1) return "Transaction Failed: Could not create invoice.";
        for (InvoiceDetailsDTO item : cartItems) {
            item.setInvoiceId(invoiceId);
            invoiceDAO.insertInvoiceDetail(item);
            productDAO.updateStock(item.getProductId(), -item.getQuantity());
        }
        return "SUCCESS";
    }


    public ArrayList<InvoicesDTO> getAllInvoices() {
        return invoiceDAO.selectAll();
    }

    public ArrayList<InvoiceDetailsDTO> getInvoiceDetails(int invoiceId) {
        return invoiceDAO.selectDetails(invoiceId);
    }

    public ArrayList<InvoicesDTO> searchInvoices(String keyword, AccountBUS accountBUS) {
        ArrayList<InvoicesDTO> all = getAllInvoices();
        if (keyword == null || keyword.trim().isEmpty()) return all;

        String lowerKey = keyword.toLowerCase();

        return all.stream().filter(inv -> {
            if (String.valueOf(inv.getId()).contains(lowerKey)) return true;

            String staffName = "";
            for (AccountDTO acc : accountBUS.getList()) {
                if (acc.getId() == inv.getAccountId()) {
                    staffName = acc.getFull_name().toLowerCase();
                    break;
                }
            }
            return staffName.contains(lowerKey);

        }).collect(Collectors.toCollection(ArrayList::new));
    }
}