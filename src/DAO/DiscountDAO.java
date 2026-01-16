package DAO;

import DTO.DiscountDTO;
import Database.DBConnection;
import java.sql.*;
import java.util.ArrayList;

public class DiscountDAO {

    public static DiscountDAO getInstance() {
        return new DiscountDAO();
    }

    public ArrayList<DiscountDTO> selectAll() {
        ArrayList<DiscountDTO> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT * FROM discounts WHERE status = 1";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new DiscountDTO(
                        rs.getInt("discount_id"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getDouble("percentage"),
                        rs.getDate("start_date"),
                        rs.getDate("end_date"),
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

    public DiscountDTO selectByCode(String code) {
        DiscountDTO d = null;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT * FROM discounts WHERE code = ? AND status = 1";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                d = new DiscountDTO(
                        rs.getInt("discount_id"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getDouble("percentage"),
                        rs.getDate("start_date"),
                        rs.getDate("end_date"),
                        rs.getInt("status")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return d;
    }

    // ADD
    public int insert(DiscountDTO d) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "INSERT INTO discounts(code, name, percentage, start_date, end_date, status) VALUES(?,?,?,?,?,1)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, d.getCode());
            ps.setString(2, d.getName());
            ps.setDouble(3, d.getPercentage());
            ps.setDate(4, d.getStartDate());
            ps.setDate(5, d.getEndDate());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }

    // UPDATE
    public int update(DiscountDTO d) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "UPDATE discounts SET code=?, name=?, percentage=?, start_date=?, end_date=? WHERE discount_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, d.getCode());
            ps.setString(2, d.getName());
            ps.setDouble(3, d.getPercentage());
            ps.setDate(4, d.getStartDate());
            ps.setDate(5, d.getEndDate());
            ps.setInt(6, d.getDiscountId());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }

    // DELETE
    public int delete(int id) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "UPDATE discounts SET status=0 WHERE discount_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }
}