/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package nhahang;

/**
 *
 * @author Admiin
 */
import nhahang.db.DatabaseConnection;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import nhahang.db.DatabaseConnection;
import nhahang.ui.LoginFrame;

public class BTLQuanLyNhaHang {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Dùng giao diện Metal để màu nền các nút bấm hiển thị chuẩn trên Windows
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { }

            // Kiểm tra kết nối CSDL trước khi mở màn hình đăng nhập
            String error = DatabaseConnection.testConnection();
            if (error != null) {
                JOptionPane.showMessageDialog(null, error, "Lỗi kết nối CSDL", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new LoginFrame().setVisible(true);
        });
    }
} 
