package dao;

import models.Combo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComboDAO {
    
    // Truy vấn danh sách gói Combo chứa món ăn đó (dựa vào dishId)
    public List<Combo> getComboList(int dishId) {
        List<Combo> list = new ArrayList<>();
        // Kết hợp 2 bảng combos và combo_detail
        String sql = "SELECT c.id, c.name, c.description, c.comboPrice, c.status " +
                     "FROM combos c " +
                     "INNER JOIN combo_detail cd ON c.id = cd.comboId " +
                     "WHERE cd.dishId = ?";
                     
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, dishId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Combo c = new Combo(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("comboPrice"),
                        rs.getString("status")
                    );
                    list.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
