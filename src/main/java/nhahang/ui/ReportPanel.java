/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nhahang.ui;


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import nhahang.service.ReportManager;

public class ReportPanel extends javax.swing.JPanel {

    // 1. Khai báo Service thống kê và các biến quản lý dữ liệu
    private ReportManager reportManager = new ReportManager();
    private DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private DefaultTableModel modelTopMon;
    private BieuDoCotPanel khungBieuDo;

    public ReportPanel() {
        initComponents();

        // Lấy model của bảng Top món và định dạng cột tiền (cột số 3)
        modelTopMon = (DefaultTableModel) tblTopMon.getModel();
        UiUtil.setupTable(tblTopMon, 3);

        // Căn chỉnh độ rộng 2 ô ngày và tô màu nổi bật cho nút Thống kê & Tổng doanh thu
        txtTuNgay.setColumns(9);
        txtDenNgay.setColumns(9);
        btnThongKe.setBackground(new Color(111, 78, 55));
        btnThongKe.setForeground(Color.WHITE);
        lblTongDoanhThu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTongDoanhThu.setForeground(new Color(46, 125, 50));

        // Gắn panel vẽ biểu đồ cột vào vùng giữa (pnlBieuDo)
        khungBieuDo = new BieuDoCotPanel();
        pnlBieuDo.add(khungBieuDo, BorderLayout.CENTER);

        // Mặc định khi mở lên sẽ thống kê từ đầu tháng đến hôm nay
        chonKhoangNgay(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    // Hàm hỗ trợ: Điền nhanh khoảng ngày vào 2 ô nhập rồi tải thống kê
    private void chonKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        txtTuNgay.setText(tuNgay.format(dinhDangNgay));
        txtDenNgay.setText(denNgay.format(dinhDangNgay));
        loadData();
    }

    // Hàm hỗ trợ: Chuyển chữ "dd/MM/yyyy" thành kiểu ngày LocalDate
    private LocalDate chuyenSangNgay(String text, String tenO) {
        String s = text.trim();
        if (s.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập " + tenO + ".");
        }
        try {
            return LocalDate.parse(s, dinhDangNgay);
        } catch (Exception e) {
            throw new IllegalArgumentException(tenO + " phải nhập đúng dạng dd/MM/yyyy (VD: 14/12/2026)");
        }
    }

    // Hàm chính: Truy vấn số liệu thống kê, vẽ biểu đồ và đổ bảng Top món (MainFrame gọi khi chuyển tab)
    public void loadData() {
        try {
            // Bước 1: Đọc và kiểm tra ngày bắt đầu - kết thúc
            LocalDate tuNgay = chuyenSangNgay(txtTuNgay.getText(), "Từ ngày");
            LocalDate denNgay = chuyenSangNgay(txtDenNgay.getText(), "Đến ngày");
            if (tuNgay.isAfter(denNgay)) {
                throw new IllegalArgumentException("Từ ngày không được lớn hơn Đến ngày.");
            }

            // Bước 2: Lấy 3 chỉ số tổng quan (mảng gồm: [0] số đơn, [1] tổng doanh thu, [2] trung bình/đơn)
            long[] tongQuan = reportManager.getSummary(tuNgay, denNgay);
            lblTongHoaDon.setText("Số hóa đơn: " + tongQuan[0]);
            lblTongDoanhThu.setText("Tổng doanh thu: " + UiUtil.money(tongQuan[1]));
            lblTrungBinh.setText("Trung bình/đơn: " + UiUtil.money(tongQuan[2]));

            // Bước 3: Lấy doanh thu từng ngày và vẽ lại biểu đồ cột
            List<Object[]> dsTheoNgay = reportManager.getDailyRevenue(tuNgay, denNgay);
            khungBieuDo.capNhatDuLieu(dsTheoNgay);

            // Bước 4: Lấy Top 10 món bán chạy đổ vào bảng dưới
            List<Object[]> dsTopMon = reportManager.getTopDishes(tuNgay, denNgay, 10);
            modelTopMon.setRowCount(0);
            int hang = 1;
            for (Object[] dong : dsTopMon) {
                modelTopMon.addRow(new Object[]{
                    hang++,
                    dong[0],                       // Tên món
                    dong[1],                       // Số lượng bán
                    UiUtil.money((Long) dong[2])   // Doanh thu
                });
            }
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    // Lớp vẽ biểu đồ cột bằng thư viện đồ họa chuẩn Graphics2D của Java Swing
    private static class BieuDoCotPanel extends JPanel {

        private List<Object[]> duLieu = new ArrayList<>();

        public BieuDoCotPanel() {
            setBackground(Color.WHITE);
        }

        public void capNhatDuLieu(List<Object[]> dsMoi) {
            this.duLieu = (dsMoi == null) ? new ArrayList<>() : dsMoi;
            repaint(); // Yêu cầu Swing gọi lại paintComponent để vẽ mới
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Nếu chưa có doanh thu trong khoảng ngày này thì hiện thông báo ở giữa
            if (duLieu.isEmpty()) {
                g2.setColor(Color.GRAY);
                String tb = "Chưa có dữ liệu doanh thu đã thanh toán trong khoảng thời gian này";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(tb, (w - fm.stringWidth(tb)) / 2, h / 2);
                g2.dispose();
                return;
            }

            // Chừa lề trái/phải/trên/dưới để ghi nhãn trục tung và trục hoành
            int leTrai = 70, lePhai = 25, leTren = 28, leDuoi = 35;
            int rongBieuDo = w - leTrai - lePhai;
            int caoBieuDo = h - leTren - leDuoi;
            if (rongBieuDo <= 0 || caoBieuDo <= 0) {
                g2.dispose();
                return;
            }

            // Tìm ngày có doanh thu cao nhất để làm mốc 100% chiều cao biểu đồ
            long maxTien = 0;
            for (Object[] r : duLieu) {
                long tien = (Long) r[2];
                if (tien > maxTien) {
                    maxTien = tien;
                }
            }
            if (maxTien == 0) {
                maxTien = 100000;
            }

            // Vẽ 5 đường kẻ ngang chia mốc tiền (0%, 25%, 50%, 75%, 100%)
            for (int i = 0; i <= 4; i++) {
                int y = leTren + caoBieuDo - (i * caoBieuDo / 4);
                g2.setColor(new Color(235, 235, 235));
                g2.drawLine(leTrai, y, leTrai + rongBieuDo, y);

                String nhanTien = rutGonTien((maxTien * i) / 4);
                g2.setColor(Color.DARK_GRAY);
                g2.drawString(nhanTien, leTrai - g2.getFontMetrics().stringWidth(nhanTien) - 8, y + 4);
            }

            // Vẽ từng cột doanh thu theo ngày
            int soCot = duLieu.size();
            int khoangMotCot = rongBieuDo / soCot;
            int rongCot = Math.min(45, Math.max(14, (int) (khoangMotCot * 0.55)));

            for (int i = 0; i < soCot; i++) {
                String ngay = (String) duLieu.get(i)[0];
                long tien = (Long) duLieu.get(i)[2];

                int caoCot = (int) ((double) tien / maxTien * caoBieuDo);
                int x = leTrai + i * khoangMotCot + (khoangMotCot - rongCot) / 2;
                int y = leTren + caoBieuDo - caoCot;

                // Tô màu nâu cho cột
                g2.setColor(new Color(111, 78, 55));
                g2.fillRoundRect(x, y, rongCot, caoCot, 6, 6);

                // Ghi số tiền trên đỉnh cột
                g2.setColor(new Color(46, 125, 50));
                String giaTri = rutGonTien(tien);
                g2.drawString(giaTri, x + (rongCot - g2.getFontMetrics().stringWidth(giaTri)) / 2, Math.max(leTren - 4, y - 4));

                // Ghi ngày ở chân cột
                g2.setColor(Color.BLACK);
                g2.drawString(ngay, x + (rongCot - g2.getFontMetrics().stringWidth(ngay)) / 2, leTren + caoBieuDo + 18);
            }
            g2.dispose();
        }

        private String rutGonTien(long tien) {
            if (tien >= 1_000_000) {
                return String.format("%.1ftr", tien / 1_000_000.0);
            }
            if (tien >= 1_000) {
                return (tien / 1_000) + "k";
            }
            return tien + "đ";
        }
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlLoc = new javax.swing.JPanel();
        btnThongKe = new javax.swing.JButton();
        btnHomNay = new javax.swing.JButton();
        btn7Ngay = new javax.swing.JButton();
        btnThangNay = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtTuNgay = new javax.swing.JTextField();
        txtDenNgay = new javax.swing.JTextField();
        lblTongDoanhThu = new javax.swing.JLabel();
        lblTongHoaDon = new javax.swing.JLabel();
        lblTrungBinh = new javax.swing.JLabel();
        pnlBieuDo = new javax.swing.JPanel();
        pnlTopMon = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTopMon = new javax.swing.JTable();

        setPreferredSize(new java.awt.Dimension(1150, 620));
        setLayout(new java.awt.BorderLayout());

        pnlLoc.setBorder(javax.swing.BorderFactory.createTitledBorder("Thống kê doanh thu"));

        btnThongKe.setText("Thống kê");
        btnThongKe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThongKeActionPerformed(evt);
            }
        });

        btnHomNay.setText("Hôm nay");
        btnHomNay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHomNayActionPerformed(evt);
            }
        });

        btn7Ngay.setText("7 ngày qua");
        btn7Ngay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn7NgayActionPerformed(evt);
            }
        });

        btnThangNay.setText("Tháng này");
        btnThangNay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThangNayActionPerformed(evt);
            }
        });

        jLabel1.setText("Từ ngày:");

        jLabel2.setText("Đến ngày:");

        txtTuNgay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTuNgayActionPerformed(evt);
            }
        });

        txtDenNgay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDenNgayActionPerformed(evt);
            }
        });

        lblTongDoanhThu.setText("Tổng doanh thu: 0 đ");

        lblTongHoaDon.setText("Số hóa đơn: 0");

        lblTrungBinh.setText("Trung bình/đơn: 0 đ");

        javax.swing.GroupLayout pnlLocLayout = new javax.swing.GroupLayout(pnlLoc);
        pnlLoc.setLayout(pnlLocLayout);
        pnlLocLayout.setHorizontalGroup(
            pnlLocLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLocLayout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(lblTongDoanhThu)
                .addGap(106, 106, 106)
                .addComponent(lblTongHoaDon)
                .addGap(130, 130, 130)
                .addComponent(lblTrungBinh))
            .addGroup(pnlLocLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtTuNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addGap(15, 15, 15)
                .addComponent(txtDenNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnThongKe)
                .addGap(28, 28, 28)
                .addComponent(btnHomNay)
                .addGap(26, 26, 26)
                .addComponent(btn7Ngay)
                .addGap(18, 18, 18)
                .addComponent(btnThangNay))
        );
        pnlLocLayout.setVerticalGroup(
            pnlLocLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLocLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlLocLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTuNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDenNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(btnThongKe)
                    .addComponent(btnHomNay)
                    .addComponent(btn7Ngay)
                    .addComponent(btnThangNay))
                .addGap(34, 34, 34)
                .addGroup(pnlLocLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTongDoanhThu)
                    .addComponent(lblTrungBinh)
                    .addComponent(lblTongHoaDon))
                .addContainerGap(40, Short.MAX_VALUE))
        );

        add(pnlLoc, java.awt.BorderLayout.NORTH);

        pnlBieuDo.setBorder(javax.swing.BorderFactory.createTitledBorder("Biểu đồ doanh thu theo ngày"));
        pnlBieuDo.setLayout(new java.awt.BorderLayout());
        add(pnlBieuDo, java.awt.BorderLayout.CENTER);

        pnlTopMon.setBorder(javax.swing.BorderFactory.createTitledBorder("Top 10 món bán chạy"));
        pnlTopMon.setPreferredSize(new java.awt.Dimension(1150, 190));
        pnlTopMon.setLayout(new java.awt.BorderLayout());

        tblTopMon.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Top", "Tên món", "Số lượng bán", "Doanh thu"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblTopMon);

        pnlTopMon.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(pnlTopMon, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void txtTuNgayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTuNgayActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTuNgayActionPerformed

    private void txtDenNgayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDenNgayActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDenNgayActionPerformed

    private void btnThongKeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThongKeActionPerformed
        // TODO add your handling code here:
        loadData();
    }//GEN-LAST:event_btnThongKeActionPerformed

    private void btnHomNayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHomNayActionPerformed
        // TODO add your handling code here:
        chonKhoangNgay(LocalDate.now(), LocalDate.now());
    }//GEN-LAST:event_btnHomNayActionPerformed

    private void btn7NgayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn7NgayActionPerformed
        // TODO add your handling code here:
         chonKhoangNgay(LocalDate.now().minusDays(6), LocalDate.now());
    }//GEN-LAST:event_btn7NgayActionPerformed

    private void btnThangNayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThangNayActionPerformed
        // TODO add your handling code here:
        chonKhoangNgay(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }//GEN-LAST:event_btnThangNayActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn7Ngay;
    private javax.swing.JButton btnHomNay;
    private javax.swing.JButton btnThangNay;
    private javax.swing.JButton btnThongKe;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTongDoanhThu;
    private javax.swing.JLabel lblTongHoaDon;
    private javax.swing.JLabel lblTrungBinh;
    private javax.swing.JPanel pnlBieuDo;
    private javax.swing.JPanel pnlLoc;
    private javax.swing.JPanel pnlTopMon;
    private javax.swing.JTable tblTopMon;
    private javax.swing.JTextField txtDenNgay;
    private javax.swing.JTextField txtTuNgay;
    // End of variables declaration//GEN-END:variables
}
