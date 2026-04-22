package views;

import dao.ComboDAO;
import dao.DishDAO;
import models.Combo;
import models.Dish;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FoodDetailView extends JFrame {
    private int dishId;
    
    private DishDAO dishDAO;
    private ComboDAO comboDAO;
    
    private JLabel lblName, lblType, lblPrice, lblStatus;
    private JTable comboTable;
    private DefaultTableModel tableModel;

    public FoodDetailView(int dishId) {
        this.dishId = dishId;
        this.dishDAO = new DishDAO();
        this.comboDAO = new ComboDAO();
        
        setTitle("Chi tiết: Thông tin Món ăn và Gói Combo");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Phân Chia 2 khu vực chính
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBorder(BorderFactory.createTitledBorder("Thông tin chi tiết Món ăn"));

        lblName = new JLabel();
        lblType = new JLabel();
        lblPrice = new JLabel();
        lblStatus = new JLabel();

        lblName.setFont(new Font("Arial", Font.BOLD, 16));
        
        // Cài lề cho topPanel
        lblName.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblType.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblPrice.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblStatus.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        topPanel.add(lblName);
        topPanel.add(lblType);
        topPanel.add(lblPrice);
        topPanel.add(lblStatus);
        
        add(topPanel, BorderLayout.NORTH);

        // Khu vực 2: Danh sách combo
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Các Gói Combo chứa Món ăn này"));
        
        String[] columns = {"Mã Combo", "Tên Combo", "Giá Combo", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        comboTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(comboTable);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);

        // Nút quay lại
        JPanel bottomPanel = new JPanel();
        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dispose());
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Gọi dữ liệu
        displayDetail();
    }

    // Nạp toàn bộ dữ liệu qua DAO
    private void displayDetail() {
        Dish dish = dishDAO.getDishById(dishId);
        if (dish != null) {
            lblName.setText("Tên món: " + dish.getName());
            lblType.setText("Loại: " + dish.getType());
            lblPrice.setText("Giá bán: " + String.format("%.0f VNĐ", dish.getCurrentPrice()));
            lblStatus.setText("Trạng thái: " + dish.getStatus());
        } else {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin món ăn!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        // Lấy danh sách Combo
        List<Combo> comboList = comboDAO.getComboList(dishId);
        
        if (comboList == null || comboList.isEmpty()) {
            // Không chứa trong combo nào
            tableModel.setRowCount(0); // Làm Rỗng
            // Cài label text đặc biệt thông báo
            Object[] row = {"-", "Món ăn này hiện chưa nằm trong Combo nào", "-", "-"};
            tableModel.addRow(row);
        } else {
            tableModel.setRowCount(0);
            for (Combo c : comboList) {
                Object[] row = {
                    c.getId(),
                    c.getName(),
                    c.getComboPrice(),
                    c.getStatus()
                };
                tableModel.addRow(row);
            }
        }
    }
}
