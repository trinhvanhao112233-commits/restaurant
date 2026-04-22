package views;

import dao.DishDAO;
import models.Dish;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FoodFormView extends JFrame implements ActionListener {
    private JTextField txtId, txtName, txtType, txtPrice;
    private JComboBox<String> cbStatus;
    private JButton btnSave, btnCancel;
    
    private Dish currentDish; // Null nếu là Thêm mới, có giá trị nếu là Sửa
    private DishDAO dishDAO;
    private FoodListView parentView;

    // Constructor dùng chung cho Thêm và Sửa
    public FoodFormView(FoodListView parentView, Dish d) {
        this.parentView = parentView;
        this.currentDish = d;
        this.dishDAO = new DishDAO();

        setTitle(currentDish == null ? "Thêm món ăn mới" : "Sửa thông tin món ăn");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parentView); // Hiển thị ở giữa layout cha

        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("ID (*):"));
        txtId = new JTextField();
        if (currentDish == null) {
            txtId.setEnabled(true);
        } else {
            txtId.setEnabled(false); // Đã khóa ID lại khi Sửa theo yêu cầu
        }
        formPanel.add(txtId);

        formPanel.add(new JLabel("Tên món ăn (*):"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Loại món ăn (*):"));
        txtType = new JTextField();
        formPanel.add(txtType);

        formPanel.add(new JLabel("Giá bán (VNĐ) (*):"));
        txtPrice = new JTextField();
        formPanel.add(txtPrice);

        formPanel.add(new JLabel("Trạng thái:"));
        cbStatus = new JComboBox<>(new String[]{"Sẵn sàng", "Tạm hết", "Ngừng kinh doanh"});
        formPanel.add(cbStatus);

        add(formPanel, BorderLayout.CENTER);

        // Nút bấm
        JPanel buttonPanel = new JPanel();
        btnSave = new JButton("Lưu thay đổi");
        btnCancel = new JButton("Hủy");
        
        btnSave.addActionListener(this);
        btnCancel.addActionListener(e -> dispose()); // Tắt hiển thị

        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        add(buttonPanel, BorderLayout.SOUTH);

        // Khởi tạo dữ liệu màn hình
        displayForm();
    }

    // Hiển thị dữ liệu lên form (nếu sửa)
    private void displayForm() {
        if (currentDish != null) {
            txtId.setText(String.valueOf(currentDish.getId()));
            txtName.setText(currentDish.getName());
            txtType.setText(currentDish.getType());
            // Loại bỏ phần thập phân .0 nếu là số nguyên
            txtPrice.setText(String.format("%.0f", currentDish.getCurrentPrice())); 
            cbStatus.setSelectedItem(currentDish.getStatus());
        }
    }

    // Validate Input
    private boolean validateInput() {
        String idStr = txtId.getText().trim();
        String name = txtName.getText().trim();
        String type = txtType.getText().trim();
        String priceStr = txtPrice.getText().trim();

        if (idStr.isEmpty() || name.isEmpty() || type.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không được để trống các trường bắt buộc (*).", "Lỗi Validations", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Kiểm tra hợp lệ ID (Cho Cả Thêm Mới Và Sửa)
        try {
            int inputId = Integer.parseInt(idStr);
            if (inputId <= 0) {
                JOptionPane.showMessageDialog(this, "ID món ăn phải là số nguyên dương (> 0).", "Lỗi Validations", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            // Nếu là Thêm mới (current == null) HOẶC Sửa nhưng sửa lệch ID cũ -> Xét trùng trên Database
            if (currentDish == null || inputId != currentDish.getId()) {
                if (dishDAO.isDishIdExists(inputId)) {
                    JOptionPane.showMessageDialog(this, "ID này đã tồn tại trên hệ thống. Vui lòng nhập ID khác.", "Lỗi Validations", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID phải là chữ số nguyên hợp lệ.", "Lỗi Validations", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (name.length() > 255) {
            JOptionPane.showMessageDialog(this, "Tên món ăn không vượt quá 255 ký tự.", "Lỗi Validations", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate double and constraint
        try {
            double price = Double.parseDouble(priceStr);
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Giá tiền không được phép nhỏ hơn 0.", "Lỗi Validations", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (price > 100000000) { // Chặn tràn
                JOptionPane.showMessageDialog(this, "Giá tiền không hợp lệ. Vui lòng nhập số nhỏ hơn.", "Lỗi Validations", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá tiền phải là con số hợp lệ định dạng số.", "Lỗi Validations", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Kế tiếp: Chặn trùng lặp tên sử dụng DishDAO
        int currentId = currentDish == null ? -1 : currentDish.getId();
        if (dishDAO.isDishNameExists(name, currentId)) {
            JOptionPane.showMessageDialog(this, "Tên món ăn đã tồn tại trên hệ thống. Vui lòng chọn tên khác.", "Lỗi Validations", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSave) {
            // Anti-spam click double checking mechanism by disabling the button
            btnSave.setEnabled(false); 
            
            try {
                if (!validateInput()) {
                    btnSave.setEnabled(true); // Nếu lỗi, mở lại nút
                    return;
                }
                
                String idStr = txtId.getText().trim();
                String name = txtName.getText().trim();
                String type = txtType.getText().trim();
                double price = Double.parseDouble(txtPrice.getText().trim());
                String status = cbStatus.getSelectedItem().toString();

                boolean success = false;
                int inputId = Integer.parseInt(idStr);

                if (currentDish == null) {
                    // Thêm mới
                    Dish newDish = new Dish();
                    newDish.setId(inputId); // Nhận ID từ người dùng
                    newDish.setName(name);
                    newDish.setType(type);
                    newDish.setCurrentPrice(price);
                    newDish.setStatus(status);
                    
                    success = dishDAO.addDish(newDish);
                } else {
                    int oldId = currentDish.getId(); // Giữ lại ID cũ để update
                    // Cập nhật
                    currentDish.setId(inputId); // Cập nhật sang ID mới
                    currentDish.setName(name);
                    currentDish.setType(type);
                    currentDish.setCurrentPrice(price);
                    currentDish.setStatus(status);
                    
                    success = dishDAO.updateDish(currentDish, oldId);
                }

                if (success) {
                    JOptionPane.showMessageDialog(this, "Lưu dữ liệu thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    if (parentView != null) {
                        parentView.displayList(); // Flow reload dữ liệu ngay lập tức
                    }
                    this.dispose(); // Đóng thẻ
                } else {
                    JOptionPane.showMessageDialog(this, "Lưu thất bại do lỗi CSDL.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    btnSave.setEnabled(true);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Đã xảy ra lỗi bất ngờ", "Lỗi", JOptionPane.ERROR_MESSAGE);
                btnSave.setEnabled(true);
            }
        }
    }
}
