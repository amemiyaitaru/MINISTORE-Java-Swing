package DAO;

import DTO.ProductsDTO;
import Database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ProductDAO {

    public static ProductDAO getInstance() {
        return new ProductDAO();
    }

    public ArrayList<ProductsDTO> selectAll() {
        ArrayList<ProductsDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT * FROM products WHERE is_deleted = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ProductsDTO product = new ProductsDTO(
                        rs.getInt("product_id"),
                        rs.getString("barcode"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getString("img_path"),
                        rs.getInt("is_deleted")
                );
                result.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }

    public ProductsDTO selectByBarcode(String barcode) {
        ProductsDTO result = null;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT * FROM products WHERE barcode = ? AND is_deleted = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, barcode);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                result = new ProductsDTO(
                        rs.getInt("product_id"),
                        rs.getString("barcode"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getString("img_path"),
                        rs.getInt("is_deleted")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }


    public int insert(ProductsDTO p) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "INSERT INTO products(barcode, name, quantity, price, img_path, is_deleted) VALUES(?,?,?,?,?,0)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, p.getBarcode());
            ps.setString(2, p.getName());
            ps.setInt(3, p.getQuantity());
            ps.setDouble(4, p.getPrice());
            ps.setString(5, p.getImg_path());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }

    // UPDATE
    public int update(ProductsDTO p) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "UPDATE products SET name=?, quantity=?, price=?, img_path=? WHERE product_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, p.getName());
            ps.setInt(2, p.getQuantity());
            ps.setDouble(3, p.getPrice());
            ps.setString(4, p.getImg_path());
            ps.setInt(5, p.getProduct_id());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }

    //DELETE
    public int delete(int productId) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "UPDATE products SET is_deleted = 1 WHERE product_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, productId);
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }

    // STOCK UPDATE
    public int updateStock(int productId, int quantityChange) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "UPDATE products SET quantity = quantity + ? WHERE product_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, quantityChange);
            ps.setInt(2, productId);
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }
}