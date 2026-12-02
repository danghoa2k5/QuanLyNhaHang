package nhahang.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import nhahang.model.DiningTable;
import nhahang.model.Dish;
import nhahang.model.Order;
import nhahang.model.OrderItem;
import nhahang.model.User;
import nhahang.service.DishManager;
import nhahang.service.OrderManager;
import nhahang.service.TableManager;
import nhahang.util.Validator;

/**
 * Màn hình SƠ ĐỒ BÀN & GỌI MÓN & THANH TOÁN - chức năng giao dịch (JPanel Form).
 */
public class OrderPanel extends javax.swing.JPanel {

    private User nguoiDung;
    private final TableManager tableManager = new TableManager();
    private final DishManager dishManager = new DishManager();
    private final OrderManager orderManager = new OrderManager();
    private DefaultTableModel model;

    private DiningTable banDangChon = null;
    private Order hoaDon = null;
    private List<OrderItem> dsChiTiet = new ArrayList<>();
    private List<Dish> dsMonDangBan = new ArrayList<>();
    private List<Dish> dsMonLoc = new ArrayList<>();
    private boolean dangNapDuLieu = false;

    /**
     * Creates new form OrderPanel
     */
    public OrderPanel(User user) {
        initComponents();
        this.nguoiDung = user;
        model = (DefaultTableModel) tblHoaDon.getModel();
        UiUtil.setupTable(tblHoaDon, 3, 4);
        javax.swing.JPanel boc = new javax.swing.JPanel(new java.awt.BorderLayout());
        boc.add(pnlBan, java.awt.BorderLayout.NORTH);
        scrSoDo.setViewportView(boc);
        loadData();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        pnlSoDo = new javax.swing.JPanel();
        lblKhuVuc = new javax.swing.JLabel();
        cboKhuVuc = new javax.swing.JComboBox<>();
        btnLamMoi = new javax.swing.JButton();
        lblTrong = new javax.swing.JLabel();
        lblCoKhach = new javax.swing.JLabel();
        lblDangChon = new javax.swing.JLabel();
        scrSoDo = new javax.swing.JScrollPane();
        pnlBan = new javax.swing.JPanel();
        pnlGoiMon = new javax.swing.JPanel();
        pnlChonMon = new javax.swing.JPanel();
        lblThongTinBan = new javax.swing.JLabel();
        lblChonDanhMuc = new javax.swing.JLabel();
        cboChonDanhMuc = new javax.swing.JComboBox<>();
        lblChonMon = new javax.swing.JLabel();
        cboChonMon = new javax.swing.JComboBox<>();
        lblSoLuong = new javax.swing.JLabel();
        spnSoLuong = new javax.swing.JSpinner();
        btnThemMon = new javax.swing.JButton();
        scrHoaDon = new javax.swing.JScrollPane();
        tblHoaDon = new javax.swing.JTable();
        pnlThanhToan = new javax.swing.JPanel();
        btnSuaSoLuong = new javax.swing.JButton();
        btnXoaMon = new javax.swing.JButton();
        lblTamTinh = new javax.swing.JLabel();
        lblTienTamTinh = new javax.swing.JLabel();
        lblGiamGia = new javax.swing.JLabel();
        txtGiamGia = new javax.swing.JTextField();
        lblTongCong = new javax.swing.JLabel();
        lblTienTongCong = new javax.swing.JLabel();
        btnChuyenBan = new javax.swing.JButton();
        btnHuyHoaDon = new javax.swing.JButton();
        btnThanhToan = new javax.swing.JButton();

        pnlSoDo.setBorder(javax.swing.BorderFactory.createTitledBorder("Sơ đồ bàn"));
        pnlSoDo.setPreferredSize(new java.awt.Dimension(510, 560));

        lblKhuVuc.setText("Khu vực :");

        cboKhuVuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả" }));
        cboKhuVuc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboKhuVucActionPerformed(evt);
            }
        });

        btnLamMoi.setText("Làm mới");
        btnLamMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiActionPerformed(evt);
            }
        });

        lblTrong.setBackground(new java.awt.Color(76, 175, 80));
        lblTrong.setForeground(new java.awt.Color(255, 255, 255));
        lblTrong.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTrong.setText("Trống");
        lblTrong.setOpaque(true);

        lblCoKhach.setBackground(new java.awt.Color(229, 57, 53));
        lblCoKhach.setForeground(new java.awt.Color(255, 255, 255));
        lblCoKhach.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCoKhach.setText("Có khách");
        lblCoKhach.setOpaque(true);

        lblDangChon.setBackground(new java.awt.Color(255, 193, 7));
        lblDangChon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblDangChon.setText("Đang chọn");
        lblDangChon.setOpaque(true);

        pnlBan.setLayout(new java.awt.GridLayout(0, 4, 10, 10));
        scrSoDo.setViewportView(pnlBan);

        javax.swing.GroupLayout pnlSoDoLayout = new javax.swing.GroupLayout(pnlSoDo);
        pnlSoDo.setLayout(pnlSoDoLayout);
        pnlSoDoLayout.setHorizontalGroup(
            pnlSoDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSoDoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSoDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrSoDo)
                    .addGroup(pnlSoDoLayout.createSequentialGroup()
                        .addComponent(lblKhuVuc)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboKhuVuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLamMoi)
                        .addGap(31, 31, 31)
                        .addComponent(lblTrong, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblCoKhach, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblDangChon, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 45, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlSoDoLayout.setVerticalGroup(
            pnlSoDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSoDoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSoDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKhuVuc)
                    .addComponent(cboKhuVuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLamMoi)
                    .addComponent(lblTrong, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCoKhach, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblDangChon, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrSoDo)
                .addContainerGap())
        );

        pnlGoiMon.setBorder(javax.swing.BorderFactory.createTitledBorder("Gọi món & Thanh toán"));
        pnlGoiMon.setPreferredSize(new java.awt.Dimension(590, 560));
        pnlGoiMon.setLayout(new java.awt.BorderLayout());

        lblThongTinBan.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblThongTinBan.setForeground(new java.awt.Color(111, 78, 55));
        lblThongTinBan.setText("Chọn một bàn trên sơ đồ");

        lblChonDanhMuc.setText("Danh mục:");

        cboChonDanhMuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả" }));
        cboChonDanhMuc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboChonDanhMucActionPerformed(evt);
            }
        });

        lblChonMon.setText("Món:");

        lblSoLuong.setText("SL :");

        spnSoLuong.setModel(new javax.swing.SpinnerNumberModel(1, 1, 99, 1));

        btnThemMon.setBackground(new java.awt.Color(76, 175, 80));
        btnThemMon.setForeground(new java.awt.Color(255, 255, 255));
        btnThemMon.setText("Thêm món");
        btnThemMon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemMonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlChonMonLayout = new javax.swing.GroupLayout(pnlChonMon);
        pnlChonMon.setLayout(pnlChonMonLayout);
        pnlChonMonLayout.setHorizontalGroup(
            pnlChonMonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlChonMonLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlChonMonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblThongTinBan)
                    .addGroup(pnlChonMonLayout.createSequentialGroup()
                        .addComponent(lblChonDanhMuc)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboChonDanhMuc, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblChonMon)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboChonMon, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblSoLuong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(spnSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnThemMon)))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        pnlChonMonLayout.setVerticalGroup(
            pnlChonMonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlChonMonLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblThongTinBan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlChonMonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblChonDanhMuc)
                    .addComponent(cboChonDanhMuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblChonMon)
                    .addComponent(cboChonMon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSoLuong)
                    .addComponent(spnSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnThemMon))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pnlGoiMon.add(pnlChonMon, java.awt.BorderLayout.PAGE_START);

        tblHoaDon.setAutoCreateRowSorter(true);
        tblHoaDon.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Tên món", "Số lượng", "Đơn giá", "Thành tiền"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.Integer.class, java.lang.Long.class, java.lang.Long.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHoaDon.setRowHeight(25);
        tblHoaDon.getTableHeader().setReorderingAllowed(false);
        scrHoaDon.setViewportView(tblHoaDon);

        pnlGoiMon.add(scrHoaDon, java.awt.BorderLayout.CENTER);

        btnSuaSoLuong.setText("Sửa số lượng");
        btnSuaSoLuong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaSoLuongActionPerformed(evt);
            }
        });

        btnXoaMon.setText("Xóa món");
        btnXoaMon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaMonActionPerformed(evt);
            }
        });

        lblTamTinh.setText("Tạm tính :");

        lblTienTamTinh.setText("0 đ");

        lblGiamGia.setText("Giảm giá (%) :");

        txtGiamGia.setText("0");
        txtGiamGia.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtGiamGiaFocusLost(evt);
            }
        });
        txtGiamGia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtGiamGiaActionPerformed(evt);
            }
        });

        lblTongCong.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTongCong.setText("TỔNG CỘNG:");

        lblTienTongCong.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTienTongCong.setForeground(new java.awt.Color(229, 57, 53));
        lblTienTongCong.setText("0 đ");

        btnChuyenBan.setText("Chuyển bàn");
        btnChuyenBan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChuyenBanActionPerformed(evt);
            }
        });

        btnHuyHoaDon.setBackground(new java.awt.Color(229, 57, 53));
        btnHuyHoaDon.setForeground(new java.awt.Color(255, 255, 255));
        btnHuyHoaDon.setText("Hủy hóa đơn");
        btnHuyHoaDon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHuyHoaDonActionPerformed(evt);
            }
        });

        btnThanhToan.setBackground(new java.awt.Color(111, 78, 55));
        btnThanhToan.setForeground(new java.awt.Color(255, 255, 255));
        btnThanhToan.setText("THANH TOÁN");
        btnThanhToan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThanhToanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlThanhToanLayout = new javax.swing.GroupLayout(pnlThanhToan);
        pnlThanhToan.setLayout(pnlThanhToanLayout);
        pnlThanhToanLayout.setHorizontalGroup(
            pnlThanhToanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThanhToanLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlThanhToanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlThanhToanLayout.createSequentialGroup()
                        .addComponent(btnSuaSoLuong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnXoaMon))
                    .addGroup(pnlThanhToanLayout.createSequentialGroup()
                        .addGroup(pnlThanhToanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTamTinh)
                            .addComponent(lblGiamGia)
                            .addComponent(lblTongCong))
                        .addGap(25, 25, 25)
                        .addGroup(pnlThanhToanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTienTamTinh)
                            .addComponent(txtGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlThanhToanLayout.createSequentialGroup()
                                .addComponent(lblTienTongCong, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnChuyenBan)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnHuyHoaDon)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnThanhToan)))))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        pnlThanhToanLayout.setVerticalGroup(
            pnlThanhToanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThanhToanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlThanhToanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSuaSoLuong)
                    .addComponent(btnXoaMon))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlThanhToanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTamTinh)
                    .addComponent(lblTienTamTinh))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlThanhToanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGiamGia)
                    .addComponent(txtGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlThanhToanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTongCong)
                    .addComponent(lblTienTongCong)
                    .addComponent(btnChuyenBan)
                    .addComponent(btnHuyHoaDon)
                    .addComponent(btnThanhToan))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlGoiMon.add(pnlThanhToan, java.awt.BorderLayout.PAGE_END);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlSoDo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlGoiMon, javax.swing.GroupLayout.DEFAULT_SIZE, 620, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlSoDo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlGoiMon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
    }// </editor-fold>                        

    /** Tải lại: khu vực, danh sách món, sơ đồ bàn. */
    public void loadData() {
        dangNapDuLieu = true;
        try {
            Object kv = cboKhuVuc.getSelectedItem();
            cboKhuVuc.removeAllItems();
            cboKhuVuc.addItem("Tất cả");
            for (String a : tableManager.getAreas()) cboKhuVuc.addItem(a);
            if (kv != null) cboKhuVuc.setSelectedItem(kv);

            dsMonDangBan = dishManager.getAvailable();
            Object dm = cboChonDanhMuc.getSelectedItem();
            cboChonDanhMuc.removeAllItems();
            cboChonDanhMuc.addItem("Tất cả");
            for (Dish d : dsMonDangBan) {
                if (((javax.swing.DefaultComboBoxModel<String>) cboChonDanhMuc.getModel()).getIndexOf(d.getCategoryName()) < 0) {
                    cboChonDanhMuc.addItem(d.getCategoryName());
                }
            }
            if (dm != null) cboChonDanhMuc.setSelectedItem(dm);
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        } finally {
            dangNapDuLieu = false;
        }
        locMonTheoDanhMuc();
        veSoDoBan();
    }

    /** Vẽ sơ đồ bàn: mỗi bàn là 1 JButton, tô màu theo trạng thái. */
    private void veSoDoBan() {
        try {
            String khuVuc = cboKhuVuc.getSelectedIndex() <= 0 ? null : (String) cboKhuVuc.getSelectedItem();
            List<DiningTable> dsBan = tableManager.getAll(khuVuc);
            pnlBan.removeAll();
            DiningTable chonLai = null;
            for (DiningTable t : dsBan) {
                JButton b = new JButton("<html><center><b>" + t.getName() + "</b><br>" + t.getSeats()
                        + " ghế<br>" + t.getStatusText() + "</center></html>");
                b.setPreferredSize(new Dimension(100, 80));
                b.setFocusPainted(false);
                b.setForeground(Color.WHITE);
                b.setBackground(t.isFree() ? UiUtil.FREE : UiUtil.BUSY);
                if (banDangChon != null && banDangChon.getId() == t.getId()) {
                    b.setBackground(UiUtil.SELECTED);
                    b.setForeground(Color.BLACK);
                    chonLai = t;
                }
                b.addActionListener(e -> chonBan(t));
                pnlBan.add(b);
            }
            pnlBan.revalidate();
            pnlBan.repaint();
            if (chonLai != null) {
                banDangChon = chonLai;
                taiHoaDon();
            }
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    /** Lọc JComboBox món theo danh mục đang chọn. */
    private void locMonTheoDanhMuc() {
        if (dangNapDuLieu) return;
        String dm = (String) cboChonDanhMuc.getSelectedItem();
        dsMonLoc = new ArrayList<>();
        cboChonMon.removeAllItems();
        for (Dish d : dsMonDangBan) {
            if (cboChonDanhMuc.getSelectedIndex() <= 0 || d.getCategoryName().equals(dm)) {
                dsMonLoc.add(d);
                cboChonMon.addItem(d.getCode() + " - " + d.getName() + " (" + UiUtil.money(d.getPrice()) + ")");
            }
        }
    }

    /** Bấm vào 1 bàn trên sơ đồ. */
    private void chonBan(DiningTable t) {
        banDangChon = t;
        veSoDoBan();
    }

    /** Tải hóa đơn đang phục vụ của bàn đang chọn lên JTable. */
    private void taiHoaDon() {
        try {
            hoaDon = orderManager.getOpenOrder(banDangChon.getId());
            dsChiTiet = hoaDon == null ? new ArrayList<>() : orderManager.getItems(hoaDon.getId());
            model.setRowCount(0);
            int stt = 1;
            for (OrderItem i : dsChiTiet) {
                model.addRow(new Object[]{stt++, i.getDishName(), i.getQuantity(), i.getUnitPrice(), i.getAmount()});
            }
            if (hoaDon == null) {
                lblThongTinBan.setText(banDangChon.getName() + " - " + banDangChon.getArea() + " (Trống)");
                txtGiamGia.setText("0");
            } else {
                lblThongTinBan.setText(banDangChon.getName() + " - HĐ #" + hoaDon.getId()
                        + " - Vào lúc " + UiUtil.format(hoaDon.getCreatedAt()) + " - NV: " + hoaDon.getUserName());
            }
            capNhatTongTien();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    /** Tính lại Tạm tính và Tổng cộng theo % giảm giá. */
    private void capNhatTongTien() {
        long tamTinh = OrderManager.subtotal(dsChiTiet);
        double giamGia;
        try {
            giamGia = Validator.requirePercent(txtGiamGia.getText(), "Giảm giá");
        } catch (IllegalArgumentException e) {
            giamGia = 0;
        }
        lblTienTamTinh.setText(UiUtil.money(tamTinh));
        lblTienTongCong.setText(UiUtil.money(OrderManager.applyDiscount(tamTinh, giamGia)));
    }

    private boolean kiemTraChonBan() {
        if (banDangChon == null) {
            UiUtil.warn(this, "Hãy chọn bàn trên sơ đồ trước.");
            return false;
        }
        return true;
    }

    private boolean kiemTraCoHoaDon() {
        if (!kiemTraChonBan()) return false;
        if (hoaDon == null) {
            UiUtil.warn(this, "Bàn này đang trống, chưa có hóa đơn.");
            return false;
        }
        return true;
    }

    /** Nút "Thêm món": nếu bàn đang trống thì tự động MỞ BÀN (tạo hóa đơn mới). */
    private void themMon() {
        if (!kiemTraChonBan()) return;
        int i = cboChonMon.getSelectedIndex();
        if (i < 0) {
            UiUtil.warn(this, "Hãy chọn món.");
            return;
        }
        try {
            int maHoaDon;
            if (hoaDon == null) {
                maHoaDon = orderManager.openOrder(banDangChon.getId(), nguoiDung.getId());
            } else {
                maHoaDon = hoaDon.getId();
            }
            orderManager.addItem(maHoaDon, dsMonLoc.get(i).getId(), (Integer) spnSoLuong.getValue());
            spnSoLuong.setValue(1);
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
        veSoDoBan();
    }

    /** Lấy dòng chi tiết đang chọn trong bảng hóa đơn. */
    private OrderItem chiTietDangChon() {
        int row = UiUtil.selectedModelRow(tblHoaDon);
        if (row < 0) {
            UiUtil.warn(this, "Hãy chọn món trong hóa đơn.");
            return null;
        }
        return dsChiTiet.get(row);
    }

    private void suaSoLuong() {
        if (!kiemTraCoHoaDon()) return;
        OrderItem item = chiTietDangChon();
        if (item == null) return;
        String nhap = JOptionPane.showInputDialog(this, "Số lượng mới cho \"" + item.getDishName() + "\":", item.getQuantity());
        if (nhap == null) return;
        try {
            int sl = (int) Validator.requireLong(nhap, "Số lượng", 1);
            if (sl > 99) throw new IllegalArgumentException("Số lượng tối đa 99.");
            orderManager.updateItemQuantity(item.getId(), sl);
            taiHoaDon();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void xoaMon() {
        if (!kiemTraCoHoaDon()) return;
        OrderItem item = chiTietDangChon();
        if (item == null) return;
        if (!UiUtil.confirm(this, "Xóa \"" + item.getDishName() + "\" khỏi hóa đơn?")) return;
        try {
            orderManager.removeItem(item.getId());
            taiHoaDon();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    /** Nút "Chuyển bàn": chuyển khách sang 1 bàn đang trống. */
    private void chuyenBan() {
        if (!kiemTraCoHoaDon()) return;
        try {
            List<DiningTable> banTrong = new ArrayList<>();
            for (DiningTable t : tableManager.getAll(null)) {
                if (t.isFree()) banTrong.add(t);
            }
            if (banTrong.isEmpty()) {
                UiUtil.warn(this, "Không còn bàn trống.");
                return;
            }
            DiningTable banMoi = (DiningTable) JOptionPane.showInputDialog(this, "Chuyển sang bàn:", "Chuyển bàn",
                    JOptionPane.QUESTION_MESSAGE, null, banTrong.toArray(), banTrong.get(0));
            if (banMoi == null) return;
            orderManager.moveTable(hoaDon.getId(), banDangChon.getId(), banMoi.getId());
            UiUtil.info(this, "Đã chuyển " + banDangChon.getName() + " sang " + banMoi.getName() + ".");
            banDangChon = banMoi;
            veSoDoBan();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void huyHoaDon() {
        if (!kiemTraCoHoaDon()) return;
        if (!UiUtil.confirm(this, "Bạn có chắc chắn muốn HỦY hóa đơn #" + hoaDon.getId() + " không?")) return;
        try {
            orderManager.cancel(hoaDon.getId());
            veSoDoBan();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    /** Nút "THANH TOÁN": kiểm tra, xác nhận, lưu CSDL, in hóa đơn, trả bàn. */
    private void thanhToan() {
        if (!kiemTraCoHoaDon()) return;
        try {
            if (dsChiTiet.isEmpty()) {
                throw new IllegalStateException("Hóa đơn chưa có món nào. Hãy gọi món hoặc hủy hóa đơn.");
            }
            double giamGia = Validator.requirePercent(txtGiamGia.getText(), "Giảm giá");
            long tongTien = OrderManager.applyDiscount(OrderManager.subtotal(dsChiTiet), giamGia);
            if (!UiUtil.confirm(this, "Thanh toán " + banDangChon.getName() + "?\nTổng cộng: " + UiUtil.money(tongTien))) return;

            String noiDung = taoHoaDonIn(giamGia, tongTien);
            orderManager.checkout(hoaDon.getId(), giamGia);
            JTextArea txa = new JTextArea(noiDung);
            txa.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
            txa.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(txa), "Thanh toán thành công", JOptionPane.INFORMATION_MESSAGE);
            txtGiamGia.setText("0");
            veSoDoBan();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    /** Tạo nội dung hóa đơn dạng văn bản để in. */
    private String taoHoaDonIn(double giamGia, long tongTien) {
        StringBuilder sb = new StringBuilder();
        sb.append("          HÓA ĐƠN THANH TOÁN\n");
        sb.append("HĐ số : ").append(hoaDon.getId()).append("\n");
        sb.append("Bàn   : ").append(banDangChon.getName()).append("\n");
        sb.append("Vào   : ").append(UiUtil.format(hoaDon.getCreatedAt())).append("\n");
        sb.append("Ra    : ").append(UiUtil.format(OrderManager.now())).append("\n");
        sb.append("Thu ngân: ").append(nguoiDung.getFullName()).append("\n");
        sb.append("----------------------------------------\n");
        for (OrderItem i : dsChiTiet) {
            String ten = i.getDishName().length() <= 22 ? i.getDishName() : i.getDishName().substring(0, 21) + ".";
            sb.append(String.format("%-22s x%-3d %12s%n", ten, i.getQuantity(), UiUtil.money(i.getAmount())));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-26s %13s%n", "Tạm tính:", UiUtil.money(OrderManager.subtotal(dsChiTiet))));
        sb.append(String.format("%-26s %12s%%%n", "Giảm giá:", giamGia));
        sb.append(String.format("%-26s %13s%n", "TỔNG CỘNG:", UiUtil.money(tongTien)));
        sb.append("\n        Cảm ơn quý khách, hẹn gặp lại!\n");
        return sb.toString();
    }

    private void cboKhuVucActionPerformed(java.awt.event.ActionEvent evt) {
        if (!dangNapDuLieu) veSoDoBan();
    }

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) { loadData(); }
    private void cboChonDanhMucActionPerformed(java.awt.event.ActionEvent evt) { locMonTheoDanhMuc(); }
    private void btnThemMonActionPerformed(java.awt.event.ActionEvent evt) { themMon(); }
    private void btnSuaSoLuongActionPerformed(java.awt.event.ActionEvent evt) { suaSoLuong(); }
    private void btnXoaMonActionPerformed(java.awt.event.ActionEvent evt) { xoaMon(); }
    private void txtGiamGiaActionPerformed(java.awt.event.ActionEvent evt) { capNhatTongTien(); }
    private void txtGiamGiaFocusLost(java.awt.event.FocusEvent evt) { capNhatTongTien(); }
    private void btnChuyenBanActionPerformed(java.awt.event.ActionEvent evt) { chuyenBan(); }
    private void btnHuyHoaDonActionPerformed(java.awt.event.ActionEvent evt) { huyHoaDon(); }
    private void btnThanhToanActionPerformed(java.awt.event.ActionEvent evt) { thanhToan(); }

    // Variables declaration - do not modify                     
    private javax.swing.JButton btnChuyenBan;
    private javax.swing.JButton btnHuyHoaDon;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSuaSoLuong;
    private javax.swing.JButton btnThanhToan;
    private javax.swing.JButton btnThemMon;
    private javax.swing.JButton btnXoaMon;
    private javax.swing.JComboBox<String> cboChonDanhMuc;
    private javax.swing.JComboBox<String> cboChonMon;
    private javax.swing.JComboBox<String> cboKhuVuc;
    private javax.swing.JLabel lblChonDanhMuc;
    private javax.swing.JLabel lblChonMon;
    private javax.swing.JLabel lblCoKhach;
    private javax.swing.JLabel lblDangChon;
    private javax.swing.JLabel lblGiamGia;
    private javax.swing.JLabel lblKhuVuc;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JLabel lblTamTinh;
    private javax.swing.JLabel lblThongTinBan;
    private javax.swing.JLabel lblTienTamTinh;
    private javax.swing.JLabel lblTienTongCong;
    private javax.swing.JLabel lblTongCong;
    private javax.swing.JLabel lblTrong;
    private javax.swing.JPanel pnlBan;
    private javax.swing.JPanel pnlChonMon;
    private javax.swing.JPanel pnlGoiMon;
    private javax.swing.JPanel pnlSoDo;
    private javax.swing.JPanel pnlThanhToan;
    private javax.swing.JScrollPane scrHoaDon;
    private javax.swing.JScrollPane scrSoDo;
    private javax.swing.JSpinner spnSoLuong;
    private javax.swing.JTable tblHoaDon;
    private javax.swing.JTextField txtGiamGia;
    // End of variables declaration         
    
}