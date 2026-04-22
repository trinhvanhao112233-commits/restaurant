package views;

import dao.DishDAO;
import models.Dish;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class FoodListView extends JFrame implements ActionListener {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JButton btnSearch, btnAdd, btnEdit, btnDelete, btnRefresh, btnViewDetail;
    
    private DishDAO dishDAO;

    public FoodListView() {
        dishDAO = new DishDAO();
        
        setTitle("Danh sách Món ăn");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Phía trên - Thanh công cụ
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(20);
        btnSearch = new JButton("Tìm kiếm");
        btnRefresh = new JButton("Làm mới");
        
        topPanel.add(new JLabel("Tìm kiếm (Tên/Loại): "));
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        topPanel.add(btnRefresh);

        add(topPanel, BorderLayout.NORTH);

        // Ở giữa - Bảng
        String[] columnNames = {"ID", "Loại", "Tên món ăn", "Giá", "Trạng thái"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho phép sửa trực tiếp trên bảng
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Phía dưới - Các nút chức năng
        JPanel bottomPanel = new JPanel(new FlowLayout());
        btnAdd = new JButton("Thêm mới");
        btnEdit = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        btnViewDetail = new JButton("Xem Chi tiết");
        
        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(btnDelete);
        bottomPanel.add(btnViewDetail);
        
        add(bottomPanel, BorderLayout.SOUTH);

        // Bắt sự kiện
        btnSearch.addActionListener(this);
        btnRefresh.addActionListener(this);
        btnAdd.addActionListener(this);
        btnEdit.addActionListener(this);
        btnDelete.addActionListener(this);
        btnViewDetail.addActionListener(this);

        // Tải dữ liệu ban đầu
        displayList();
    }

    // Load tất cả dữ liệu
    public void displayList() {
        List<Dish> list = dishDAO.getDish();
        updateTableData(list);
    }
    
    // Helper đổ List ra Table
    private void updateTableData(List<Dish> list) {
        tableModel.setRowCount(0); // Xoá sạch dữ liệu cũ
        if (list == null || list.isEmpty()) {
            if (!txtSearch.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy kết quả!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            }
            return;
        }
        for (Dish d : list) {
            Object[] row = {
                d.getId(),
                d.getType(),
                d.getName(),
                d.getCurrentPrice(),
                d.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSearch) {
            String key = txtSearch.getText().trim();
            if (key.isEmpty()) {
                displayList(); // Rỗng thì hiển thị tất cả
            } else {
                List<Dish> list = dishDAO.searchDish(key);
                updateTableData(list);
            }
        } 
        else if (e.getSource() == btnRefresh) {
            txtSearch.setText("");
            displayList();
        } 
        else if (e.getSource() == btnAdd) {
            // Mở form Thêm (Truyền parent để gọi callback load dữ liệu)
            new FoodFormView(this, null).setVisible(true);
        } 
        else if (e.getSource() == btnEdit) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 món ăn để sửa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            Dish selectedDish = dishDAO.getDishById(id);
            if (selectedDish != null) {
                new FoodFormView(this, selectedDish).setVisible(true);
            }
        } 
        else if (e.getSource() == btnDelete) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 món ăn để xóa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            
            // Xử lý logic rất quan trọng: Ràng buộc xem có nằm trong Combo nào ko?
            if (dishDAO.isDishInAnyCombo(id)) {
                JOptionPane.showMessageDialog(this, "Không thể xóa! Món ăn đang là thành phần của Combo.", "Lỗi Ràng buộc", JOptionPane.ERROR_MESSAGE);
                return; // Chặn lại ngay lập tức
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa?", "Xác nhận Xóa", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = dishDAO.deleteDish(id);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Xóa thành công!");
                    displayList(); // Render lại danh sách
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại. Vui lòng thử lại", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        } 
        else if (e.getSource() == btnViewDetail) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 món ăn để xem chi tiết!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            new FoodDetailView(id).setVisible(true);
        }
    }
}
