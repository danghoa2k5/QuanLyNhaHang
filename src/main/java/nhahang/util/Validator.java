/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.util;

import java.time.LocalDate;// lớp biểu diễn ngày tháng năm
import java.time.format.DateTimeFormatter;//lớp định dạng và phân tích chuỗi ngày tháng
import java.time.format.DateTimeParseException;// lớp bắt lỗi khi sai định dạng ngày

//thêm final để khai báo công khai nhưng cấm lớp khác kế thừa
public final class Validator {
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");// định dạng ngày chuẩn Vnam 
    private Validator() { }//chỉ cho gọi new trong file này, tránh gây lãng phí bộ nhớ.
// thống nhất cách gọi validator.temham()
    // requireText : kiểm tra chuỗi bắt buộc nhập.
    public static String requireText(String value, String fieldName, int maxLength) {
        String v = value == null ? "" : value.trim();//null thì gán thành chuỗi rỗng, ko thì gọi trim để cắt bỏ dấu cách thừa ở đầu và cuối chuỗi.
        if (v.isEmpty()) throw new IllegalArgumentException(fieldName + " không được để trống.");// ném ra lỗi để trống
        if (v.length() > maxLength) throw new IllegalArgumentException(fieldName + " tối đa " + maxLength + " ký tự.");// ném ra lỗi báo giới hạn
        return v;
    }
    // requireCode : ktra mã định danh
    public static String requireCode(String value, String fieldName) {
        String v = requireText(value, fieldName, 20).toUpperCase();// ktra không rỗng và max 20ktu và chuyển toàn bộ mã sang chữ in hoa.
        if (!v.matches("[A-Z0-9_-]+"))//ktra kí tự trong chuỗi.
            throw new IllegalArgumentException(fieldName + " chỉ gồm chữ không dấu, số, '-' hoặc '_'.");// ném thông báo lỗi nếu mã ko khớp
        return v;
    }


    public static long requireLong(String value, String fieldName, long min) {
        String v = value == null ? "" : value.trim().replace(".", "").replace(",", "");//cắt khoảng trắng và xóa . và ,
        if (v.isEmpty()) throw new IllegalArgumentException(fieldName + " không được để trống.");// chặn nếu bỏ trôngs ô nhập số
        try {
            long n = Long.parseLong(v);//chuyển chuỗi sang kiểu số nguyên dài 
            if (n < min) throw new IllegalArgumentException(fieldName + " phải lớn hơn hoặc bằng " + min + ".");//ktra gtri p lớn hơn min
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " phải là số nguyên.");
        }
    }

    public static Long optionalLong(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) return null;//neu ko nhập gì thì trả về null.
        return requireLong(value, fieldName, 0);// nếu có thì gọi lại hàm requirelong để ktra tính hợp lệ
    }


    public static double requirePercent(String value, String fieldName) {
        String v = value == null ? "" : value.trim();// làm sạch khoảng trắng
        if (v.isEmpty()) return 0;// nếu ko nhập thì giảm giá bằng 0
        try {
            double d = Double.parseDouble(v.replace(",", "."));//đổi , thành . ép sang kiểu double
            if (d < 0 || d > 100) throw new IllegalArgumentException(fieldName + " phải trong khoảng 0 - 100.");// chặn giảm giá dưới hoặc vượt ngưỡng
            return d;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " phải là số.");// bắt lỗi nếu nhập chữ vào ô %
        }
    }


    public static LocalDate optionalDate(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) return null;// bỏ trống thì trả về null
        try {
            return LocalDate.parse(value.trim(), DATE_FMT);// ktra có đúng định dang hay ko và ngày nhập có thực tế hay ko
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " phải có dạng dd/MM/yyyy (VD: 25/11/2026).");// bắt lỗi và ném ra hdan nhập
        }
    }
}
