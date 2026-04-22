package dao;

import models.Dish;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DishDAO {

    // Lấy danh sách toàn bộ món ăn
    public List<Dish> getDish() {
        List<Dish> list = new ArrayList<>();
        String sql = "SELECT * FROM dishes ORDER BY id DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Dish d = new Dish(
                    rs.getInt("id"),
                    rs.getString("type"),
                    rs.getString("name"),
                    rs.getDouble("currentPrice"),
                    rs.getString("status")
                );
                list.add(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Tìm kiếm món ăn theo Tên hoặc Loại
    public List<Dish> searchDish(String key) {
        List<Dish> list = new ArrayList<>();
        String sql = "SELECT * FROM dishes WHERE name LIKE ? OR type LIKE ? ORDER BY id DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + key + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Dish d = new Dish(
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getString("name"),
                        rs.getDouble("currentPrice"),
                        rs.getString("status")
                    );
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy chi tiết món ăn theo ID
    public Dish getDishById(int id) {
        String sql = "SELECT * FROM dishes WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Dish(
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getString("name"),
                        rs.getDouble("currentPrice"),
                        rs.getString("status")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Thêm món ăn mới (Có kèm ID tự nhập)
    public boolean addDish(Dish d) {
        String sql = "INSERT INTO dishes (id, type, name, currentPrice, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, d.getId());
            ps.setString(2, d.getType());
            ps.setString(3, d.getName());
            ps.setDouble(4, d.getCurrentPrice());
            ps.setString(5, d.getStatus());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cập nhật thông tin món ăn, cho phép đổi ID gốc sang ID mới
    public boolean updateDish(Dish d, int oldId) {
        String sql = "UPDATE dishes SET id=?, type=?, name=?, currentPrice=?, status=? WHERE id=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, d.getId());
            ps.setString(2, d.getType());
            ps.setString(3, d.getName());
            ps.setDouble(4, d.getCurrentPrice());
            ps.setString(5, d.getStatus());
            ps.setInt(6, oldId);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xem món ăn có đang nằm trong combo nào không (Để báo lỗi khi xoá)
    public boolean isDishInAnyCombo(int dishId) {
        String sql = "SELECT COUNT(*) FROM combo_detail WHERE dishId = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, dishId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Kiểm tra ID món ăn đã tồn tại (dùng khi thêm mới)
    public boolean isDishIdExists(int id) {
        String sql = "SELECT COUNT(*) FROM dishes WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Kiểm tra tên món ăn tồn tại (Trừ ID hiện tại, dùng khi update)
    public boolean isDishNameExists(String name, int excludeId) {
        String sql = "SELECT COUNT(*) FROM dishes WHERE name = ? AND id != ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, name);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Gỡ món ăn
    public boolean deleteDish(int id) {
        String sql = "DELETE FROM dishes WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
