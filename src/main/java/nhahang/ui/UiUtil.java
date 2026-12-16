/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.ui;

import java.awt.Color;//tạo mã màu RGB chuẩn cho hệ thống.
import java.awt.Component;// lớp cha của mọi thành phần giao diện swing.
import java.io.File;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;//hàm tiện ích dùng chung có thể nhận trưc tiếp bất kỳ bảng nào 
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import nhahang.db.DatabaseConnection;
import nhahang.util.ExportUtil;


public final class UiUtil {
    public static final Color PRIMARY = new Color(111, 78, 55);   // nâu cà phê
    public static final Color FREE = new Color(76, 175, 80);      // bàn trống (xanh lá )
    public static final Color BUSY = new Color(229, 57, 53);      // bàn có khách (đỏ)
    public static final Color SELECTED = new Color(255, 193, 7);  // bàn đang chọn (vàng)

    // mẫu định dạng ngày giờ và tiền(có dấu phẩy phân cách hàng nghìn)
    public static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0");

    private UiUtil() { }

    public static String money(long amount) { return MONEY.format(amount) + " đ"; }// biến 125000 thành 125,000 đ hiển thị gdien
    
    //nếu null thì trả về chuỗi rỗng chứ không lỗi.
    public static String format(LocalDateTime t) { return t == null ? "" : t.format(DATE_TIME_FMT); }//
    public static String format(LocalDate d) { return d == null ? "" : d.format(DATE_FMT); }

    
    public static void setupTable(JTable t, int... moneyColumns) {
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);// chỉ cho chọn 1 dòng tại 1 thời điểm trên bảng
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override protected void setValue(Object v) {
                setText(v instanceof Number ? money(((Number) v).longValue()) : (v == null ? "" : v.toString()));// Nếu ô chứa số thì định dạng thành tiền (125,000 đ), nếu rỗng thì để trống, ngược lại giữ nguyên chữ

            }
        };
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c : moneyColumns) t.getColumnModel().getColumn(c).setCellRenderer(r);
    }

    
    public static int selectedModelRow(JTable t) {
        int v = t.getSelectedRow();
        return v < 0 ? -1 : t.convertRowIndexToModel(v);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    /** Hoi xac nhan Yes/No, tra ve true neu chon Yes. */
    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Xác nhận",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * XU LY NGOAI LE TAP TRUNG: chuyen loi ky thuat thanh thong bao de hieu.
     * - IllegalArgumentException / IllegalStateException: loi nhap lieu / nghiep vu
     * - SQLIntegrityConstraintViolationException: trung ma (UNIQUE) hoac dang duoc dung (khoa ngoai)
     * - SQLException co SQLState "08xxx": mat ket noi toi MySQL
     */
    public static void showError(Component parent, Exception e) {
        String msg;
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            warn(parent, e.getMessage());
            return;
        } else if (e instanceof SQLIntegrityConstraintViolationException) {
            String m = e.getMessage() == null ? "" : e.getMessage();
            if (m.contains("Duplicate")) msg = "Dữ liệu bị trùng (mã hoặc tên đã tồn tại).";
            else if (m.contains("foreign key")) msg = "Không thể xóa vì dữ liệu này đang được sử dụng ở nơi khác.";
            else msg = "Dữ liệu vi phạm ràng buộc: " + m;
        } else if (e instanceof SQLException && ((SQLException) e).getSQLState() != null
                && ((SQLException) e).getSQLState().startsWith("08")) {
            msg = DatabaseConnection.testConnection();
            if (msg == null) msg = "Mất kết nối tới máy chủ CSDL, vui lòng thử lại.";
        } else {
            msg = "Đã xảy ra lỗi: " + e.getMessage();
        }
        JOptionPane.showMessageDialog(parent, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    /** Hop thoai chon noi luu va xuat JTable ra file CSV (mo bang Excel). */
    public static void exportTable(Component parent, JTable table, String defaultName) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Xuất dữ liệu ra Excel (CSV)");
        fc.setFileFilter(new FileNameExtensionFilter("CSV (Excel)", "csv"));
        fc.setSelectedFile(new File(defaultName + ".csv"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) f = new File(f.getParentFile(), f.getName() + ".csv");
        try {
            ExportUtil.exportToCsv(table, f);
            info(parent, "Đã xuất " + table.getRowCount() + " dòng ra file:\n" + f.getAbsolutePath());
        } catch (Exception ex) {
            showError(parent, ex);
        }
    }
}
