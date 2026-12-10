/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nhahang.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import nhahang.model.DiningTable;
import nhahang.model.Order;
import nhahang.model.OrderItem;
import nhahang.service.OrderManager;
import nhahang.service.TableManager;

/**
 * Màn hình LỊCH SỬ HÓA ĐƠN (Phần 7): tra cứu, xem chi tiết món và in lại hóa đơn.
 */
public class InvoiceHistoryPanel extends JPanel {

    private final OrderManager orderManager = new OrderManager();
    private final TableManager tableManager = new TableManager();

    private JTextField txtTuNgay;
    private JTextField txtDenNgay;
    private JComboBox<Object> cboBan;
    private JComboBox<String> cboTrangThai;
    private JTextField txtThuNgan;
    private JButton btnTimKiem;
    private JButton btnLamMoi;

    private JTable tblHoaDon;
    private DefaultTableModel modelHoaDon;
    private JLabel lblTongHoaDon;
    private JLabel lblTongDoanhThu;

    private JTable tblChiTiet;
    private DefaultTableModel modelChiTiet;
    private JLabel lblTieuDeChiTiet;
    private JButton btnInLai;

    private List<Order> dsHoaDon = new ArrayList<>();
    private List<OrderItem> dsChiTiet = new ArrayList<>();
    private Order hoaDonDangChon = null;

    public InvoiceHistoryPanel() {
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // 1. KHUNG BỘ LỌC (NORTH)
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pnlFilter.setBorder(BorderFactory.createTitledBorder("Tìm kiếm & Lọc hóa đơn"));

        pnlFilter.add(new JLabel("Từ ngày (dd/MM/yyyy):"));
        txtTuNgay = new JTextField(9);
        pnlFilter.add(txtTuNgay);

        pnlFilter.add(new JLabel("Đến ngày:"));
        txtDenNgay = new JTextField(9);
        pnlFilter.add(txtDenNgay);

        pnlFilter.add(new JLabel("Bàn:"));
        cboBan = new JComboBox<>();
        cboBan.setPreferredSize(new Dimension(130, 26));
        pnlFilter.add(cboBan);

        pnlFilter.add(new JLabel("Trạng thái:"));
        cboTrangThai = new JComboBox<>(new String[]{"Tất cả", "Đã thanh toán", "Đã hủy", "Chưa thanh toán"});
        pnlFilter.add(cboTrangThai);

        pnlFilter.add(new JLabel("Thu ngân:"));
        txtThuNgan = new JTextField(11);
        pnlFilter.add(txtThuNgan);

        btnTimKiem = new JButton("Tìm kiếm");
        btnTimKiem.setBackground(new Color(111, 78, 55));
        btnTimKiem.setForeground(Color.WHITE);
        btnTimKiem.addActionListener(e -> timKiem());
        pnlFilter.add(btnTimKiem);

        btnLamMoi = new JButton("Làm mới");
        btnLamMoi.addActionListener(e -> resetVaTaiLai());
        pnlFilter.add(btnLamMoi);

        add(pnlFilter, BorderLayout.NORTH);

        // 2. BẢNG DANH SÁCH HÓA ĐƠN (TRÁI)
        JPanel pnlLeft = new JPanel(new BorderLayout(5, 5));
        pnlLeft.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn"));

        modelHoaDon = new DefaultTableModel(
                new String[]{"Mã HĐ", "Bàn", "Thu ngân", "Giờ vào", "Giờ ra", "Giảm (%)", "Tổng tiền", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblHoaDon = new JTable(modelHoaDon);
        tblHoaDon.setRowHeight(26);
        tblHoaDon.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblHoaDon.getTableHeader().setReorderingAllowed(false);
        UiUtil.setupTable(tblHoaDon, 5, 6);

        tblHoaDon.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chonHoaDon();
            }
        });

        pnlLeft.add(new JScrollPane(tblHoaDon), BorderLayout.CENTER);

        JPanel pnlSummary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
        lblTongHoaDon = new JLabel("Tổng số hóa đơn: 0");
        lblTongHoaDon.setFont(new Font("Segoe UI", Font.BOLD, 13));

        lblTongDoanhThu = new JLabel("Doanh thu đã thanh toán: 0 đ");
        lblTongDoanhThu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTongDoanhThu.setForeground(new Color(229, 57, 53));

        pnlSummary.add(lblTongHoaDon);
        pnlSummary.add(lblTongDoanhThu);
        pnlLeft.add(pnlSummary, BorderLayout.SOUTH);

        // 3. BẢNG CHI TIẾT MÓN CỦA HÓA ĐƠN (PHẢI)
        JPanel pnlRight = new JPanel(new BorderLayout(5, 5));
        pnlRight.setBorder(BorderFactory.createTitledBorder("Chi tiết hóa đơn"));

        lblTieuDeChiTiet = new JLabel("Chọn một hóa đơn bên trái để xem chi tiết");
        lblTieuDeChiTiet.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTieuDeChiTiet.setForeground(new Color(111, 78, 55));
        lblTieuDeChiTiet.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        pnlRight.add(lblTieuDeChiTiet, BorderLayout.NORTH);

        modelChiTiet = new DefaultTableModel(
                new String[]{"STT", "Tên món", "Số lượng", "Đơn giá", "Thành tiền"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblChiTiet = new JTable(modelChiTiet);
        tblChiTiet.setRowHeight(25);
        tblChiTiet.getTableHeader().setReorderingAllowed(false);
        UiUtil.setupTable(tblChiTiet, 3, 4);
        pnlRight.add(new JScrollPane(tblChiTiet), BorderLayout.CENTER);

        JPanel pnlRightBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        btnInLai = new JButton("In lại hóa đơn");
        btnInLai.setBackground(new Color(76, 175, 80));
        btnInLai.setForeground(Color.WHITE);
        btnInLai.addActionListener(e -> inLaiHoaDon());
        pnlRightBottom.add(btnInLai);
        pnlRight.add(pnlRightBottom, BorderLayout.SOUTH);

        // CHIA ĐÔI MÀN HÌNH
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlLeft, pnlRight);
        splitPane.setResizeWeight(0.62);
        splitPane.setDividerLocation(720);
        add(splitPane, BorderLayout.CENTER);
    }

    /** Tải lại danh sách bàn và toàn bộ hóa đơn mới nhất. */
    public void loadData() {
        try {
            Object banCu = cboBan.getSelectedItem();
            cboBan.removeAllItems();
            cboBan.addItem("Tất cả");
            for (DiningTable t : tableManager.getAll(null)) {
                cboBan.addItem(t);
            }
            if (banCu != null) {
                cboBan.setSelectedItem(banCu);
            }
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
        timKiem();
    }

    private void resetVaTaiLai() {
        txtTuNgay.setText("");
        txtDenNgay.setText("");
        cboBan.setSelectedIndex(0);
        cboTrangThai.setSelectedIndex(0);
        txtThuNgan.setText("");
        loadData();
    }

    private LocalDate parseDate(String text, String fieldName) {
        String s = text == null ? "" : text.trim();
        if (s.isEmpty()) return null;
        DateTimeFormatter[] formats = {
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd")
        };
        for (DateTimeFormatter fmt : formats) {
            try {
                return LocalDate.parse(s, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }
        throw new IllegalArgumentException(fieldName + " không hợp lệ. Hãy nhập dạng dd/MM/yyyy (VD: 10/12/2026).");
    }

    private void timKiem() {
        try {
            LocalDate from = parseDate(txtTuNgay.getText(), "Từ ngày");
            LocalDate to = parseDate(txtDenNgay.getText(), "Đến ngày");
            if (from != null && to != null && from.isAfter(to)) {
                throw new IllegalArgumentException("Từ ngày không được lớn hơn Đến ngày.");
            }

            Integer tableId = null;
            Object selectedBan = cboBan.getSelectedItem();
            if (selectedBan instanceof DiningTable) {
                tableId = ((DiningTable) selectedBan).getId();
            }

            String status = cboTrangThai.getSelectedIndex() <= 0 ? null : (String) cboTrangThai.getSelectedItem();
            String staff = txtThuNgan.getText();

            dsHoaDon = orderManager.search(from, to, tableId, status, staff);
            modelHoaDon.setRowCount(0);
            modelChiTiet.setRowCount(0);
            hoaDonDangChon = null;
            lblTieuDeChiTiet.setText("Chọn một hóa đơn bên trái để xem chi tiết");

            long doanhThu = 0;
            for (Order o : dsHoaDon) {
                modelHoaDon.addRow(new Object[]{
                    o.getId(),
                    o.getTableName(),
                    o.getUserName(),
                    o.getCreatedAt() == null ? "" : UiUtil.format(o.getCreatedAt()),
                    o.getPaidAt() == null ? "-" : UiUtil.format(o.getPaidAt()),
                    o.getDiscount(),
                    UiUtil.money(o.getTotal()),
                    o.getStatus()
                });
                if ("Đã thanh toán".equalsIgnoreCase(o.getStatus())) {
                    doanhThu += o.getTotal();
                }
            }

            lblTongHoaDon.setText("Tổng số hóa đơn: " + dsHoaDon.size());
            lblTongDoanhThu.setText("Doanh thu đã thanh toán: " + UiUtil.money(doanhThu));
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void chonHoaDon() {
        int row = tblHoaDon.getSelectedRow();
        if (row < 0 || row >= dsHoaDon.size()) return;
        hoaDonDangChon = dsHoaDon.get(row);
        lblTieuDeChiTiet.setText("Chi tiết HĐ #" + hoaDonDangChon.getId()
                + " - " + hoaDonDangChon.getTableName()
                + " (" + hoaDonDangChon.getStatus() + ")");
        try {
            dsChiTiet = orderManager.getItems(hoaDonDangChon.getId());
            modelChiTiet.setRowCount(0);
            int stt = 1;
            for (OrderItem i : dsChiTiet) {
                modelChiTiet.addRow(new Object[]{
                    stt++,
                    i.getDishName(),
                    i.getQuantity(),
                    UiUtil.money(i.getUnitPrice()),
                    UiUtil.money(i.getAmount())
                });
            }
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void inLaiHoaDon() {
        if (hoaDonDangChon == null) {
            UiUtil.warn(this, "Hãy chọn một hóa đơn trong danh sách trước.");
            return;
        }
        long tamTinh = OrderManager.subtotal(dsChiTiet);
        StringBuilder sb = new StringBuilder();
        sb.append("          HÓA ĐƠN THANH TOÁN\n");
        sb.append("HĐ số   : ").append(hoaDonDangChon.getId()).append("\n");
        sb.append("Bàn     : ").append(hoaDonDangChon.getTableName()).append("\n");
        sb.append("Vào     : ").append(hoaDonDangChon.getCreatedAt() == null ? "" : UiUtil.format(hoaDonDangChon.getCreatedAt())).append("\n");
        sb.append("Ra      : ").append(hoaDonDangChon.getPaidAt() == null ? "Chưa thanh toán" : UiUtil.format(hoaDonDangChon.getPaidAt())).append("\n");
        sb.append("Thu ngân: ").append(hoaDonDangChon.getUserName()).append("\n");
        sb.append("Trạng thái: ").append(hoaDonDangChon.getStatus()).append("\n");
        sb.append("----------------------------------------\n");
        for (OrderItem i : dsChiTiet) {
            String ten = i.getDishName().length() <= 22 ? i.getDishName() : i.getDishName().substring(0, 21) + ".";
            sb.append(String.format("%-22s x%-3d %12s%n", ten, i.getQuantity(), UiUtil.money(i.getAmount())));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-26s %13s%n", "Tạm tính:", UiUtil.money(tamTinh)));
        sb.append(String.format("%-26s %12s%%%n", "Giảm giá:", hoaDonDangChon.getDiscount()));
        sb.append(String.format("%-26s %13s%n", "TỔNG CỘNG:", UiUtil.money(hoaDonDangChon.getTotal())));
        sb.append("\n        Cảm ơn quý khách, hẹn gặp lại!\n");

        JTextArea txa = new JTextArea(sb.toString());
        txa.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txa.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(txa),
                "Hóa đơn #" + hoaDonDangChon.getId(), JOptionPane.INFORMATION_MESSAGE);
    }
}
