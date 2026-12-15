/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nhahang.ui;


import java.awt.Color;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFileChooser;
import javax.swing.table.DefaultTableModel;
import nhahang.model.DiningTable;
import nhahang.model.Order;
import nhahang.model.OrderItem;
import nhahang.service.OrderManager;
import nhahang.service.TableManager;



// --> XÓA TOÀN BỘ ĐOẠN BỊ LẶP NÀY (từ dòng "public class..." đầu tiên đến hết dấu "}" của constructor thứ nhất):
public class InvoiceHistoryPanel extends javax.swing.JPanel {

    // 1. Khai báo các lớp xử lý dữ liệu (Service) và danh sách lưu tạm
    private OrderManager orderManager = new OrderManager();
    private TableManager tableManager = new TableManager();
    private List<DiningTable> dsBan = new ArrayList<>();
    private List<Order> dsHoaDon = new ArrayList<>();

    private DefaultTableModel modelHoaDon;
    private DefaultTableModel modelChiTiet;

    public InvoiceHistoryPanel() {
        initComponents();

        // Lấy model của 2 bảng để thêm/xóa dòng
        modelHoaDon = (DefaultTableModel) tblHoaDon.getModel();
        modelChiTiet = (DefaultTableModel) tblChiTiet.getModel();

        // Căn chỉnh độ rộng các ô nhập và định dạng cột tiền
        txtTuNgay.setColumns(9);
        txtDenNgay.setColumns(9);
        txtNhanVien.setColumns(12);
        UiUtil.setupTable(tblHoaDon, 5, 6);
        UiUtil.setupTable(tblChiTiet, 2, 3);

        // Nạp danh sách trạng thái cố định
        cboTrangThai.setModel(new DefaultComboBoxModel<>(
                new String[]{"Tất cả", "Đã thanh toán", "Đã hủy", "Chưa thanh toán"}));

        loadData();
    }
// <--- DỪNG XÓA Ở ĐÂY (giữ lại dòng "public class InvoiceHistoryPanel..." thứ hai ngay bên dưới)

    

    // Hàm 1: Nạp danh sách bàn vào ComboBox và tải toàn bộ hóa đơn
    public void loadData() {
        try {
            dsBan = tableManager.getAll(null);
            cboBan.removeAllItems();
            cboBan.addItem("Tất cả");
            for (DiningTable ban : dsBan) {
                cboBan.addItem(ban.getName());
            }
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
        timKiem();
    }

    // Hàm hỗ trợ: Chuyển chữ "dd/MM/yyyy" người dùng nhập thành kiểu ngày LocalDate
    private LocalDate chuyenSangNgay(String text, String tenO) {
        String s = text.trim();
        if (s.isEmpty()) {
            return null; // Nếu bỏ trống thì không lọc theo ngày đó
        }
        try {
            DateTimeFormatter dinhDang = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return LocalDate.parse(s, dinhDang);
        } catch (Exception e) {
            throw new IllegalArgumentException(tenO + " phải nhập đúng dạng dd/MM/yyyy (VD: 10/12/2026)");
        }
    }

    // Hàm 2: Lọc hóa đơn theo điều kiện và hiển thị lên bảng trên
    private void timKiem() {
        try {
            // Bước 1: Lấy điều kiện lọc từ giao diện
            LocalDate tuNgay = chuyenSangNgay(txtTuNgay.getText(), "Từ ngày");
            LocalDate denNgay = chuyenSangNgay(txtDenNgay.getText(), "Đến ngày");

            Integer maBan = null;
            if (cboBan.getSelectedIndex() > 0) {
                maBan = dsBan.get(cboBan.getSelectedIndex() - 1).getId();
            }

            String trangThai = null;
            if (cboTrangThai.getSelectedIndex() > 0) {
                trangThai = cboTrangThai.getSelectedItem().toString();
            }

            String nhanVien = txtNhanVien.getText();

            // Bước 2: Gọi OrderManager truy vấn CSDL
            dsHoaDon = orderManager.search(tuNgay, denNgay, maBan, trangThai, nhanVien);

            // Bước 3: Xóa bảng cũ và đổ dữ liệu mới vào bảng tblHoaDon
            modelHoaDon.setRowCount(0);
            modelChiTiet.setRowCount(0);

            for (Order hd : dsHoaDon) {
                modelHoaDon.addRow(new Object[]{
                    hd.getId(),
                    hd.getTableName(),
                    hd.getUserName(),
                    hd.getCreatedAt() == null ? "" : UiUtil.format(hd.getCreatedAt()),
                    hd.getPaidAt() == null ? "-" : UiUtil.format(hd.getPaidAt()),
                    hd.getDiscount(),
                    UiUtil.money(hd.getTotal()),
                    hd.getStatus()
                });
            }
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    // Hàm 3: Khi bấm vào 1 hóa đơn ở bảng trên -> hiện các món của hóa đơn đó ở bảng dưới
    private void chonHoaDon() {
        int dongChon = tblHoaDon.getSelectedRow();
        if (dongChon < 0) {
            return;
        }
        try {
            Order hdDangChon = dsHoaDon.get(dongChon);
            List<OrderItem> dsMon = orderManager.getItems(hdDangChon.getId());

            modelChiTiet.setRowCount(0);
            for (OrderItem mon : dsMon) {
                modelChiTiet.addRow(new Object[]{
                    mon.getDishName(),
                    mon.getQuantity(),
                    UiUtil.money(mon.getUnitPrice()),
                    UiUtil.money(mon.getAmount())
                });
            }
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    // Hàm 4: Xuất danh sách hóa đơn đang hiển thị ra file CSV (mở bằng Excel)
    private void xuatExcel() {
        if (dsHoaDon.isEmpty()) {
            UiUtil.warn(this, "Không có dữ liệu hóa đơn để xuất.");
            return;
        }
        JFileChooser chonFile = new JFileChooser();
        chonFile.setSelectedFile(new File("DanhSachHoaDon.csv"));

        if (chonFile.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter out = new PrintWriter(chonFile.getSelectedFile(), StandardCharsets.UTF_8)) {
                out.write('\ufeff'); // Giúp Excel đọc tiếng Việt có dấu không bị lỗi font
                out.println("Số HĐ,Bàn,Nhân viên,Giờ vào,Giờ thanh toán,Giảm (%),Tổng tiền,Trạng thái");

                for (Order hd : dsHoaDon) {
                    out.println(hd.getId() + ","
                            + hd.getTableName() + ","
                            + hd.getUserName() + ","
                            + (hd.getCreatedAt() == null ? "" : UiUtil.format(hd.getCreatedAt())) + ","
                            + (hd.getPaidAt() == null ? "" : UiUtil.format(hd.getPaidAt())) + ","
                            + hd.getDiscount() + ","
                            + hd.getTotal() + ","
                            + hd.getStatus());
                }
                UiUtil.info(this, "Xuất file Excel (CSV) thành công!");
            } catch (Exception ex) {
                UiUtil.showError(this, ex);
            }
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTraCuu = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtTuNgay = new javax.swing.JTextField();
        txtDenNgay = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cboBan = new javax.swing.JComboBox<>();
        cboTrangThai = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        btnTimKiem = new javax.swing.JButton();
        btnXuatExcel = new javax.swing.JButton();
        txtNhanVien = new javax.swing.JTextField();
        pnlDanhSach = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblHoaDon = new javax.swing.JTable();
        pnlChiTiet = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblChiTiet = new javax.swing.JTable();

        setPreferredSize(new java.awt.Dimension(1150, 620));
        setLayout(new java.awt.BorderLayout());

        pnlTraCuu.setBorder(javax.swing.BorderFactory.createTitledBorder("Tra cứu hóa đơn"));

        jLabel1.setText("Từ ngày (dd/MM/yyyy):");

        jLabel2.setText("Đến ngày:");

        txtDenNgay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDenNgayActionPerformed(evt);
            }
        });

        jLabel3.setText("Bàn:");

        jLabel4.setText("Trạng thái:");

        cboBan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboBanActionPerformed(evt);
            }
        });

        jLabel5.setText("Nhân viên:");

        btnTimKiem.setText("Tìm kiếm");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });

        btnXuatExcel.setText("Xuất Excel");
        btnXuatExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXuatExcelActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTraCuuLayout = new javax.swing.GroupLayout(pnlTraCuu);
        pnlTraCuu.setLayout(pnlTraCuuLayout);
        pnlTraCuuLayout.setHorizontalGroup(
            pnlTraCuuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTraCuuLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(pnlTraCuuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTraCuuLayout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(18, 18, 18)
                        .addComponent(txtNhanVien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlTraCuuLayout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtTuNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(pnlTraCuuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTraCuuLayout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel2)
                        .addGap(17, 17, 17)
                        .addComponent(txtDenNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboBan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlTraCuuLayout.createSequentialGroup()
                        .addGap(65, 65, 65)
                        .addComponent(btnTimKiem)
                        .addGap(52, 52, 52)
                        .addComponent(btnXuatExcel)))
                .addContainerGap(25, Short.MAX_VALUE))
        );
        pnlTraCuuLayout.setVerticalGroup(
            pnlTraCuuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTraCuuLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlTraCuuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(txtTuNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDenNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(cboBan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlTraCuuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(btnTimKiem)
                    .addComponent(btnXuatExcel)
                    .addComponent(txtNhanVien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        add(pnlTraCuu, java.awt.BorderLayout.NORTH);

        pnlDanhSach.setBorder(javax.swing.BorderFactory.createTitledBorder("Danh sách hóa đơn"));
        pnlDanhSach.setPreferredSize(new java.awt.Dimension(1150, 620));
        pnlDanhSach.setRequestFocusEnabled(false);
        pnlDanhSach.setLayout(new java.awt.BorderLayout());

        tblHoaDon.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Số HĐ", "Bàn", "Nhân viên", "Giờ vào", "Giờ thanh toán", "Giảm (%)", "Tổng tiền", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHoaDon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHoaDonMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblHoaDon);

        pnlDanhSach.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(pnlDanhSach, java.awt.BorderLayout.CENTER);

        pnlChiTiet.setBorder(javax.swing.BorderFactory.createTitledBorder("Chi tiết hóa đơn"));
        pnlChiTiet.setPreferredSize(new java.awt.Dimension(1150, 190));
        pnlChiTiet.setLayout(new java.awt.BorderLayout());

        tblChiTiet.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tên món", "Số lượng", "Đơn giá", "Thành tiền"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblChiTiet);

        pnlChiTiet.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        add(pnlChiTiet, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void txtDenNgayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDenNgayActionPerformed
        // TODO add your handling code here:
        timKiem();
    }//GEN-LAST:event_txtDenNgayActionPerformed

    private void cboBanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboBanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboBanActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        // TODO add your handling code here:
        timKiem();
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void btnXuatExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatExcelActionPerformed
        // TODO add your handling code here:
        xuatExcel();
    }//GEN-LAST:event_btnXuatExcelActionPerformed

    private void tblHoaDonMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHoaDonMouseClicked
        // TODO add your handling code here:
        chonHoaDon();
    }//GEN-LAST:event_tblHoaDonMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXuatExcel;
    private javax.swing.JComboBox<String> cboBan;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JPanel pnlChiTiet;
    private javax.swing.JPanel pnlDanhSach;
    private javax.swing.JPanel pnlTraCuu;
    private javax.swing.JTable tblChiTiet;
    private javax.swing.JTable tblHoaDon;
    private javax.swing.JTextField txtDenNgay;
    private javax.swing.JTextField txtNhanVien;
    private javax.swing.JTextField txtTuNgay;
    // End of variables declaration//GEN-END:variables
}
