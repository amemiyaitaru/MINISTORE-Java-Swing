package DAO;

import DTO.InvoicesDTO;
import DTO.InvoiceDetailsDTO;
import Database.DBConnection;

import java.sql.*;
import java.util.ArrayList;

public class InvoiceDAO {

    public static InvoiceDAO getInstance() {
        return new InvoiceDAO();
    }

    // SAVE RECEIPT
    public int insertInvoice(InvoicesDTO inv) {
        int generatedId = -1;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "INSERT INTO invoices(account_id, total_amount, created_at, status) VALUES(?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, inv.getAccountId());
            ps.setDouble(2, inv.getTotalAmount());
            ps.setTimestamp(3, inv.getCreatedAt());
            ps.setInt(4, inv.getStatus());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                generatedId = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return generatedId;
    }

    // SAVE INVOICE
    public void insertInvoiceDetail(InvoiceDetailsDTO detail) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();

            String sql = "INSERT INTO invoice_details(invoice_id, product_id, quantity, unit_price, subtotal) VALUES(?,?,?,?,?)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, detail.getInvoiceId());
            ps.setInt(2, detail.getProductId());
            ps.setInt(3, detail.getQuantity());
            ps.setDouble(4, detail.getUnitPrice());
            ps.setDouble(5, detail.getSubtotal()); // Include the subtotal calculation

            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    public ArrayList<InvoicesDTO> selectAll() {
        ArrayList<InvoicesDTO> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT * FROM invoices ORDER BY created_at DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new InvoicesDTO(
                        rs.getInt("invoice_id"),
                        rs.getInt("account_id"),
                        rs.getDouble("total_amount"),
                        rs.getTimestamp("created_at"),
                        rs.getInt("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return list;
    }

    public ArrayList<InvoiceDetailsDTO> selectDetails(int invoiceId) {
        ArrayList<InvoiceDetailsDTO> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT d.*, p.name FROM invoice_details d " +
                    "JOIN products p ON d.product_id = p.product_id " +
                    "WHERE d.invoice_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, invoiceId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                InvoiceDetailsDTO detail = new InvoiceDetailsDTO(
                        rs.getInt("detail_id"),
                        rs.getInt("invoice_id"),
                        rs.getInt("product_id"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price")
                );
                detail.setProductName(rs.getString("name"));
                list.add(detail);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return list;
    }
}