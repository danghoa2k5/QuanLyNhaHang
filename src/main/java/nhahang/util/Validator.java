/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Lop kiem tra du lieu dau vao. Neu du lieu sai se nem IllegalArgumentException
 * kem thong bao tieng Viet de giao dien hien thi bang JOptionPane.
 */
public final class Validator {
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Validator() { }

    /** Bat buoc khong de trong; tra ve chuoi da cat khoang trang. */
    public static String requireText(String value, String fieldName, int maxLength) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) throw new IllegalArgumentException(fieldName + " không được để trống.");
        if (v.length() > maxLength) throw new IllegalArgumentException(fieldName + " tối đa " + maxLength + " ký tự.");
        return v;
    }

    /** Ma chi gom chu, so, dau gach (VD: CF01). */
    public static String requireCode(String value, String fieldName) {
        String v = requireText(value, fieldName, 20).toUpperCase();
        if (!v.matches("[A-Z0-9_-]+"))
            throw new IllegalArgumentException(fieldName + " chỉ gồm chữ không dấu, số, '-' hoặc '_'.");
        return v;
    }

    /** So nguyen >= min (VD: gia tien, so luong, so ghe). */
    public static long requireLong(String value, String fieldName, long min) {
        String v = value == null ? "" : value.trim().replace(".", "").replace(",", "");
        if (v.isEmpty()) throw new IllegalArgumentException(fieldName + " không được để trống.");
        try {
            long n = Long.parseLong(v);
            if (n < min) throw new IllegalArgumentException(fieldName + " phải lớn hơn hoặc bằng " + min + ".");
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " phải là số nguyên.");
        }
    }

    /** So nguyen tuy chon: de trong -> tra ve null. */
    public static Long optionalLong(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) return null;
        return requireLong(value, fieldName, 0);
    }

    /** Phan tram 0..100. */
    public static double requirePercent(String value, String fieldName) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return 0;
        try {
            double d = Double.parseDouble(v.replace(",", "."));
            if (d < 0 || d > 100) throw new IllegalArgumentException(fieldName + " phải trong khoảng 0 - 100.");
            return d;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " phải là số.");
        }
    }

    /** Ngay theo dinh dang dd/MM/yyyy; de trong -> null. */
    public static LocalDate optionalDate(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(value.trim(), DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " phải có dạng dd/MM/yyyy (VD: 25/11/2026).");
        }
    }
}
