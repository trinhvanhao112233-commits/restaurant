package views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ManagerHomeView extends JFrame {
    
    private JButton subManageFood;

    public ManagerHomeView() {
        setTitle("Trang chủ Quản lý");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("HỆ THỐNG QUẢN LÝ NHÀ HÀNG", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);
        
        JPanel panelCenter = new JPanel(new FlowLayout());
        subManageFood = new JButton("Quản lý món ăn");
        subManageFood.setFont(new Font("Arial", Font.PLAIN, 16));
        
        panelCenter.add(subManageFood);
        add(panelCenter, BorderLayout.CENTER);
        
        // Bắt sự kiện để mở màn hình Quản lý món ăn
        subManageFood.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Gọi mở màn hình FoodListView
                new FoodListView().setVisible(true);
            }
        });
    }

    public static void main(String[] args) {
        // Hàm main chạy độc lập để test
        SwingUtilities.invokeLater(() -> {
            new ManagerHomeView().setVisible(true);
        });
    }
}
