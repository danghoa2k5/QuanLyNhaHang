/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nhahang.ui;

import java.awt.Image;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import nhahang.model.Category;
import nhahang.model.Dish;
import nhahang.service.CategoryManager;
import nhahang.service.DishManager;
import nhahang.util.Validator;

public class DishPanel extends javax.swing.JPanel {

    private final DishManager dishManager = new DishManager();
    private final CategoryManager categoryManager = new CategoryManager();
    private DefaultTableModel model;
    private List<Dish> dsMon = new ArrayList<>();
    private List<Category> dsDanhMuc = new ArrayList<>();
    private Dish monDangChon = null;
    private String tenAnh = null; // Lưu tên file ảnh của món đang chọn/nhập

    public DishPanel() {
        initComponents();
        model = (DefaultTableModel) tblMon.getModel();
        UiUtil.setupTable(tblMon, 3);
        hienThiAnh(null);
        loadData();
    }

    /** Co giãn và hiển thị ảnh từ thư mục images/ lên khung lblHinhAnh. */
    private void hienThiAnh(String fileName) {
        lblHinhAnh.setText("");
        lblHinhAnh.setIcon(null);
        if (fileName == null || fileName.trim().isEmpty()) {
            lblHinhAnh.setText("Chưa có ảnh");
            return;
        }
        File file = new File("images", fileName);
        if (file.exists()) {
            ImageIcon icon = new ImageIcon(file.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
            lblHinhAnh.setIcon(new ImageIcon(img));
        } else {
            lblHinhAnh.setText("Không thấy ảnh");
        }
    }

    /** Tải lại danh mục (JComboBox) và danh sách món (JTable). */
    public void loadData() {
        loadDanhMuc();
        try {
            hienThiDanhSach(dishManager.getAll());
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    /** Nạp danh mục vào 2 JComboBox: ô nhập liệu và ô tìm kiếm. */
    private void loadDanhMuc() {
        try {
            dsDanhMuc = categoryManager.getAll();
            int chon = cboTkDanhMuc.getSelectedIndex();
            cboDanhMuc.removeAllItems();
            cboTkDanhMuc.removeAllItems();
            cboTkDanhMuc.addItem("Tất cả");
            for (Category c : dsDanhMuc) {
                cboDanhMuc.addItem(c.getName());
                cboTkDanhMuc.addItem(c.getName());
            }
            if (chon > 0 && chon < cboTkDanhMuc.getItemCount()) cboTkDanhMuc.setSelectedIndex(chon);
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    /** Hiển thị danh sách món lên JTable. */
    private void hienThiDanhSach(List<Dish> list) {
        dsMon = list;
        model.setRowCount(0);
        for (Dish d : list) {
            model.addRow(new Object[]{d.getCode(), d.getName(), d.getCategoryName(), d.getPrice(), d.getStatusText()});
        }
        lblTongSo.setText("Tổng số: " + list.size() + " món");
    }

    /** Nút "Tìm kiếm": tìm theo các tiêu chí đã nhập, kết quả hiển thị trong JTable. */
    private void timKiem() {
        try {
            Integer maDanhMuc = null;
            if (cboTkDanhMuc.getSelectedIndex() > 0) {
                maDanhMuc = dsDanhMuc.get(cboTkDanhMuc.getSelectedIndex() - 1).getId();
            }
            String trangThai = null;
            if (cboTkTrangThai.getSelectedIndex() == 1) trangThai = Dish.DANG_BAN;
            if (cboTkTrangThai.getSelectedIndex() == 2) trangThai = Dish.NGUNG_BAN;
            Long giaTu = Validator.optionalLong(txtGiaTu.getText(), "Giá từ");
            Long giaDen = Validator.optionalLong(txtGiaDen.getText(), "Giá đến");
            if (giaTu != null && giaDen != null && giaTu > giaDen) {
                throw new IllegalArgumentException("Giá từ phải nhỏ hơn hoặc bằng giá đến.");
            }
            hienThiDanhSach(dishManager.search(txtTuKhoa.getText(), maDanhMuc, trangThai, giaTu, giaDen));
            if (dsMon.isEmpty()) UiUtil.info(this, "Không tìm thấy món nào phù hợp.");
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    /** Nút "Hiện tất cả": xóa điều kiện tìm kiếm và tải lại. */
    private void hienTatCa() {
        txtTuKhoa.setText("");
        txtGiaTu.setText("");
        txtGiaDen.setText("");
        cboTkDanhMuc.setSelectedIndex(0);
        cboTkTrangThai.setSelectedIndex(0);
        loadData();
    }

    /** Click vào 1 dòng trên bảng -> đưa dữ liệu và ảnh lên form. */
    private void hienThiLenForm() {
        int row = UiUtil.selectedModelRow(tblMon);
        if (row < 0) return;
        monDangChon = dsMon.get(row);
        txtMaMon.setText(monDangChon.getCode());
        txtTenMon.setText(monDangChon.getName());
        txtDonGia.setText(String.valueOf(monDangChon.getPrice()));
        cboTrangThai.setSelectedIndex(Dish.DANG_BAN.equals(monDangChon.getStatus()) ? 0 : 1);
        for (int i = 0; i < dsDanhMuc.size(); i++) {
            if (dsDanhMuc.get(i).getId() == monDangChon.getCategoryId()) cboDanhMuc.setSelectedIndex(i);
        }
        tenAnh = monDangChon.getImage();
        hienThiAnh(tenAnh);
    }

    /** Đọc và kiểm tra dữ liệu trên form, trả về đối tượng Dish kèm tên ảnh. */
    private Dish docForm(int id) {
        String ma = Validator.requireCode(txtMaMon.getText(), "Mã món");
        String ten = Validator.requireText(txtTenMon.getText(), "Tên món", 100);
        if (cboDanhMuc.getSelectedIndex() < 0) {
            throw new IllegalArgumentException("Hãy tạo danh mục trước khi thêm món.");
        }
        Category dm = dsDanhMuc.get(cboDanhMuc.getSelectedIndex());
        long gia = Validator.requireLong(txtDonGia.getText(), "Đơn giá", 0);
        if (gia > 100_000_000) throw new IllegalArgumentException("Đơn giá quá lớn.");
        String trangThai = cboTrangThai.getSelectedIndex() == 0 ? Dish.DANG_BAN : Dish.NGUNG_BAN;

        Dish d = new Dish(id, ma, ten, dm.getId(), dm.getName(), gia, trangThai);
        d.setImage(tenAnh);
        return d;
    }

    private void themMon() {
        try {
            dishManager.add(docForm(0));
            UiUtil.info(this, "Thêm món thành công!");
            lamMoiForm();
            loadData();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void suaMon() {
        if (monDangChon == null) {
            UiUtil.warn(this, "Hãy chọn món cần sửa trong bảng.");
            return;
        }
        try {
            dishManager.update(docForm(monDangChon.getId()));
            UiUtil.info(this, "Cập nhật món thành công!");
            lamMoiForm();
            loadData();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void xoaMon() {
        if (monDangChon == null) {
            UiUtil.warn(this, "Hãy chọn món cần xóa trong bảng.");
            return;
        }
        if (!UiUtil.confirm(this, "Bạn có chắc chắn muốn xóa món \"" + monDangChon.getName() + "\" không?")) return;
        try {
            dishManager.delete(monDangChon.getId());
            UiUtil.info(this, "Đã xóa món.");
            lamMoiForm();
            loadData();
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            UiUtil.warn(this, "Món này đã có trong hóa đơn nên không thể xóa.\n"
                    + "Hãy chuyển trạng thái sang \"Ngừng bán\" thay vì xóa.");
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void lamMoiForm() {
        monDangChon = null;
        tenAnh = null;
        hienThiAnh(null);
        txtMaMon.setText("");
        txtTenMon.setText("");
        txtDonGia.setText("");
        cboTrangThai.setSelectedIndex(0);
        tblMon.clearSelection();
        txtMaMon.requestFocus();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlThongTin = new javax.swing.JPanel();
        lblMaMon = new javax.swing.JLabel();
        lblTenMon = new javax.swing.JLabel();
        lblDanhMuc = new javax.swing.JLabel();
        txtMaMon = new javax.swing.JTextField();
        txtTenMon = new javax.swing.JTextField();
        cboDanhMuc = new javax.swing.JComboBox<>();
        lblDonGia = new javax.swing.JLabel();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        txtDonGia = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblHinhAnh = new javax.swing.JLabel();
        btnChonAnh = new javax.swing.JButton();
        lblTongSo = new javax.swing.JLabel();
        pnlTimKiem = new javax.swing.JPanel();
        lblTuKhoa = new javax.swing.JLabel();
        lblTkDanhMuc = new javax.swing.JLabel();
        txtTuKhoa = new javax.swing.JTextField();
        cboTkDanhMuc = new javax.swing.JComboBox<>();
        lblTkTrangThai = new javax.swing.JLabel();
        cboTkTrangThai = new javax.swing.JComboBox<>();
        lblGiaTu = new javax.swing.JLabel();
        txtGiaTu = new javax.swing.JTextField();
        lblGiaDen = new javax.swing.JLabel();
        txtGiaDen = new javax.swing.JTextField();
        btnTimKiem = new javax.swing.JButton();
        btnHienTatCa = new javax.swing.JButton();
        btnXuatExcel = new javax.swing.JButton();
        scrMon = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblMon = new javax.swing.JTable();

        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin món"));

        lblMaMon.setText("Mã món:");

        lblTenMon.setText("Tên món:");

        lblDanhMuc.setText("Danh mục:");

        txtMaMon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaMonActionPerformed(evt);
            }
        });

        lblDonGia.setText("Đơn giá:");

        lblTrangThai.setText("Trạng thái:");

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang bán", "Ngừng bán", " " }));
        cboTrangThai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTrangThaiActionPerformed(evt);
            }
        });

        btnThem.setBackground(new java.awt.Color(76, 175, 80));
        btnThem.setForeground(new java.awt.Color(255, 255, 255));
        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });

        btnSua.setBackground(new java.awt.Color(111, 78, 55));
        btnSua.setForeground(new java.awt.Color(255, 255, 255));
        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });

        btnXoa.setBackground(new java.awt.Color(229, 57, 53));
        btnXoa.setForeground(new java.awt.Color(255, 255, 255));
        btnXoa.setText("Xoá");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });

        btnLamMoi.setText("Làm mới");
        btnLamMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiActionPerformed(evt);
            }
        });

        lblHinhAnh.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHinhAnh.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lblHinhAnh.setMaximumSize(new java.awt.Dimension(140, 140));
        lblHinhAnh.setMinimumSize(new java.awt.Dimension(140, 140));
        lblHinhAnh.setPreferredSize(new java.awt.Dimension(140, 140));

        btnChonAnh.setText("Chọn ảnh");
        btnChonAnh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChonAnhActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlThongTinLayout = new javax.swing.GroupLayout(pnlThongTin);
        pnlThongTin.setLayout(pnlThongTinLayout);
        pnlThongTinLayout.setHorizontalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnThem)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 85, Short.MAX_VALUE)
                .addComponent(btnSua)
                .addGap(18, 18, 18)
                .addComponent(btnXoa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnLamMoi)
                .addGap(15, 15, 15))
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblMaMon)
                            .addComponent(lblDanhMuc)
                            .addComponent(lblTenMon)
                            .addComponent(lblDonGia)
                            .addComponent(lblTrangThai))
                        .addGap(37, 37, 37)
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cboTrangThai, 0, 216, Short.MAX_VALUE)
                            .addComponent(txtTenMon)
                            .addComponent(txtMaMon)
                            .addComponent(cboDanhMuc, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtDonGia)))
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(lblHinhAnh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnChonAnh)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlThongTinLayout.setVerticalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMaMon)
                    .addComponent(txtMaMon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTenMon)
                    .addComponent(txtTenMon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDanhMuc)
                    .addComponent(cboDanhMuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDonGia)
                    .addComponent(txtDonGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai)
                    .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHinhAnh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnChonAnh))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 23, Short.MAX_VALUE)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem)
                    .addComponent(btnSua)
                    .addComponent(btnXoa)
                    .addComponent(btnLamMoi))
                .addGap(15, 15, 15))
        );

        lblTongSo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTongSo.setText("Tổng số: 0 món");

        pnlTimKiem.setBorder(javax.swing.BorderFactory.createTitledBorder("Tìm kiếm nâng cao"));

        lblTuKhoa.setText("Mã/ Tên:");

        lblTkDanhMuc.setText("Danh mục:");

        txtTuKhoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTuKhoaActionPerformed(evt);
            }
        });

        cboTkDanhMuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả" }));
        cboTkDanhMuc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTkDanhMucActionPerformed(evt);
            }
        });

        lblTkTrangThai.setText("Trạng thái:");

        cboTkTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Đang bán", "Ngừng bán" }));

        lblGiaTu.setText("Giá từ:");

        lblGiaDen.setText("đến:");

        txtGiaDen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtGiaDenActionPerformed(evt);
            }
        });

        btnTimKiem.setBackground(new java.awt.Color(111, 78, 55));
        btnTimKiem.setForeground(new java.awt.Color(255, 255, 255));
        btnTimKiem.setText("Tìm kiếm");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });

        btnHienTatCa.setText("Hiện tất cả");
        btnHienTatCa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHienTatCaActionPerformed(evt);
            }
        });

        btnXuatExcel.setBackground(new java.awt.Color(76, 175, 80));
        btnXuatExcel.setForeground(new java.awt.Color(255, 255, 255));
        btnXuatExcel.setText("Xuất excel");
        btnXuatExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXuatExcelActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTimKiemLayout = new javax.swing.GroupLayout(pnlTimKiem);
        pnlTimKiem.setLayout(pnlTimKiemLayout);
        pnlTimKiemLayout.setHorizontalGroup(
            pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTimKiemLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTuKhoa)
                    .addComponent(lblGiaTu))
                .addGap(12, 12, 12)
                .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlTimKiemLayout.createSequentialGroup()
                        .addComponent(txtGiaTu)
                        .addGap(18, 18, 18)
                        .addComponent(lblGiaDen)
                        .addGap(43, 43, 43))
                    .addGroup(pnlTimKiemLayout.createSequentialGroup()
                        .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnTimKiem)
                            .addGroup(pnlTimKiemLayout.createSequentialGroup()
                                .addComponent(txtTuKhoa, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblTkDanhMuc)))
                        .addGap(12, 12, 12)))
                .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTimKiemLayout.createSequentialGroup()
                        .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txtGiaDen, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cboTkDanhMuc, javax.swing.GroupLayout.Alignment.LEADING, 0, 126, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(lblTkTrangThai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cboTkTrangThai, 0, 226, Short.MAX_VALUE))
                    .addGroup(pnlTimKiemLayout.createSequentialGroup()
                        .addComponent(btnHienTatCa)
                        .addGap(65, 65, 65)
                        .addComponent(btnXuatExcel)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlTimKiemLayout.setVerticalGroup(
            pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTimKiemLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTuKhoa)
                    .addComponent(txtTuKhoa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTkDanhMuc)
                    .addComponent(cboTkDanhMuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTkTrangThai)
                    .addComponent(cboTkTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGiaTu)
                    .addComponent(txtGiaTu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblGiaDen)
                    .addComponent(txtGiaDen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36)
                .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTimKiem)
                    .addComponent(btnHienTatCa)
                    .addComponent(btnXuatExcel))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        scrMon.setBorder(javax.swing.BorderFactory.createTitledBorder("Danh sách món"));

        tblMon.setAutoCreateRowSorter(true);
        tblMon.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã món", "Tên món", "Danh mục", "Đơn giá", "Trạng thái"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class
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
        tblMon.setRowHeight(25);
        tblMon.getTableHeader().setReorderingAllowed(false);
        tblMon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblMonMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblMon);

        javax.swing.GroupLayout scrMonLayout = new javax.swing.GroupLayout(scrMon);
        scrMon.setLayout(scrMonLayout);
        scrMonLayout.setHorizontalGroup(
            scrMonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
        );
        scrMonLayout.setVerticalGroup(
            scrMonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(scrMonLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlThongTin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(lblTongSo)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTimKiem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrMon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlThongTin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(lblTongSo)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrMon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(35, 35, 35))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtMaMonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaMonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaMonActionPerformed

    private void cboTrangThaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTrangThaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboTrangThaiActionPerformed

    private void cboTkDanhMucActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTkDanhMucActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboTkDanhMucActionPerformed

    private void txtGiaDenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGiaDenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGiaDenActionPerformed

    private void btnXuatExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatExcelActionPerformed
        UiUtil.exportTable(this, tblMon, "DanhSachMon");
    }//GEN-LAST:event_btnXuatExcelActionPerformed

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        themMon();
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        suaMon();
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        xoaMon();
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        lamMoiForm();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        timKiem();
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void btnHienTatCaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHienTatCaActionPerformed
        hienTatCa();
    }//GEN-LAST:event_btnHienTatCaActionPerformed

    private void tblMonMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblMonMouseClicked
        hienThiLenForm();
    }//GEN-LAST:event_tblMonMouseClicked

    private void txtTuKhoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTuKhoaActionPerformed
        timKiem();
    }//GEN-LAST:event_txtTuKhoaActionPerformed

    private void btnChonAnhActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChonAnhActionPerformed
        // TODO add your handling code here:
                JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn ảnh món ăn");
        chooser.setFileFilter(new FileNameExtensionFilter("Hình ảnh (JPG, PNG)", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File fileGoc = chooser.getSelectedFile();
                tenAnh = fileGoc.getName();

                File thuMuc = new File("images");
                if (!thuMuc.exists()) thuMuc.mkdirs();

                Files.copy(fileGoc.toPath(), new File(thuMuc, tenAnh).toPath(),
                        StandardCopyOption.REPLACE_EXISTING);

                hienThiAnh(tenAnh);
            } catch (Exception ex) {
                UiUtil.showError(this, ex);
            }
        }

    }//GEN-LAST:event_btnChonAnhActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChonAnh;
    private javax.swing.JButton btnHienTatCa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnXuatExcel;
    private javax.swing.JComboBox<String> cboDanhMuc;
    private javax.swing.JComboBox<String> cboTkDanhMuc;
    private javax.swing.JComboBox<String> cboTkTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDanhMuc;
    private javax.swing.JLabel lblDonGia;
    private javax.swing.JLabel lblGiaDen;
    private javax.swing.JLabel lblGiaTu;
    private javax.swing.JLabel lblHinhAnh;
    private javax.swing.JLabel lblMaMon;
    private javax.swing.JLabel lblTenMon;
    private javax.swing.JLabel lblTkDanhMuc;
    private javax.swing.JLabel lblTkTrangThai;
    private javax.swing.JLabel lblTongSo;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JLabel lblTuKhoa;
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JPanel pnlTimKiem;
    private javax.swing.JPanel scrMon;
    private javax.swing.JTable tblMon;
    private javax.swing.JTextField txtDonGia;
    private javax.swing.JTextField txtGiaDen;
    private javax.swing.JTextField txtGiaTu;
    private javax.swing.JTextField txtMaMon;
    private javax.swing.JTextField txtTenMon;
    private javax.swing.JTextField txtTuKhoa;
    // End of variables declaration//GEN-END:variables
}
