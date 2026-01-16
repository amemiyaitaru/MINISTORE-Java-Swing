package DAO;

import DTO.AccountDTO;
import Database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class AccountDAO {

    private static AccountDAO instance;
    private AccountDAO() {}
    public static AccountDAO getInstance() {
        if (instance == null) instance = new AccountDAO();
        return instance;
    }

    public ArrayList<AccountDTO> selectAll() {
        ArrayList<AccountDTO> resultList = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT * FROM accounts";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                AccountDTO sqlRowAccount = new AccountDTO(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("full_name"),
                        rs.getString("role"),
                        rs.getInt("status"),
                        rs.getString("email")
                );
                resultList.add(sqlRowAccount);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return resultList;
    }

    public AccountDTO selectByUsername(String username) {
        AccountDTO result = null;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT * FROM accounts WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                result = new AccountDTO(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("full_name"),
                        rs.getString("role"),
                        rs.getInt("status"),
                        rs.getString("email")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }

    // ADD
    public int insert(AccountDTO accountToInsert) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "INSERT INTO accounts(username, password, full_name, role, status, email) VALUES(?,?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, accountToInsert.getUsername());
            ps.setString(2, accountToInsert.getPassword());
            ps.setString(3, accountToInsert.getFull_name());
            ps.setString(4, accountToInsert.getRole());
            ps.setInt(5, accountToInsert.getStatus());
            ps.setString(6, accountToInsert.getEmail());

            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }

    // UPDATE
    public int update(AccountDTO accountToUpdate) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "UPDATE accounts SET full_name=?, password=?, role=?, status=?, email=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, accountToUpdate.getFull_name());
            ps.setString(2, accountToUpdate.getPassword());
            ps.setString(3, accountToUpdate.getRole());
            ps.setInt(4, accountToUpdate.getStatus());
            ps.setString(5, accountToUpdate.getEmail());
            ps.setInt(6, accountToUpdate.getId());

            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }

    // DELETE
    public static int delete(int idToDelete) {
        int result = 0;
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String sql = "DELETE FROM accounts WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idToDelete);
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return result;
    }
}