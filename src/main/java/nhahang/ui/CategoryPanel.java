/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nhahang.ui;

import javax.swing.table.DefaultTableModel;
import nhahang.model.Category;
import nhahang.service.CategoryManager;
import nhahang.util.Validator;

public class CategoryPanel extends javax.swing.JPanel {

    private final CategoryManager manager = new CategoryManager();
    private DefaultTableModel model;
    private int idDangChon = 0;   // 0 = chưa chọn dòng nào

    /**
     * Creates new form CategoryPanel
     */
    public CategoryPanel() {
        initComponents();
        model = (DefaultTableModel) tblDanhMuc.getModel();
        UiUtil.setupTable(tblDanhMuc);
        loadData();
    }

    /** Tải danh sách danh mục từ CSDL lên JTable. */
    public void loadData() {
        try {
            model.setRowCount(0);
            for (Object[] row : manager.getAllWithDishCount()) {
                model.addRow(row);
            }
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    /** Click vào bảng -> đưa dữ liệu lên form. */
    private void hienThiLenForm() {
        int row = UiUtil.selectedModelRow(tblDanhMuc);
        if (row < 0) return;
        idDangChon = (Integer) model.getValueAt(row, 0);
        txtTenDanhMuc.setText((String) model.getValueAt(row, 1));
        Object moTa = model.getValueAt(row, 2);
        txaMoTa.setText(moTa == null ? "" : moTa.toString());
    }

    /** Đọc + kiểm tra dữ liệu trên form. */
    private Category docForm() {
        String ten = Validator.requireText(txtTenDanhMuc.getText(), "Tên danh mục", 100);
        String moTa = txaMoTa.getText().trim();
        if (moTa.length() > 255) throw new IllegalArgumentException("Mô tả tối đa 255 ký tự.");
        return new Category(idDangChon, ten, moTa);
    }

    private void themDanhMuc() {
        try {
            manager.add(docForm());
            UiUtil.info(this, "Thêm danh mục thành công!");
            lamMoiForm();
            loadData();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void suaDanhMuc() {
        if (idDangChon == 0) {
            UiUtil.warn(this, "Hãy chọn danh mục cần sửa trong bảng.");
            return;
        }
        try {
            manager.update(docForm());
            UiUtil.info(this, "Cập nhật thành công!");
            lamMoiForm();
            loadData();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void xoaDanhMuc() {
        if (idDangChon == 0) {
            UiUtil.warn(this, "Hãy chọn danh mục cần xóa trong bảng.");
            return;
        }
        if (!UiUtil.confirm(this, "Bạn có chắc chắn muốn xóa danh mục \"" + txtTenDanhMuc.getText() + "\" không?")) return;
        try {
            manager.delete(idDangChon);
            UiUtil.info(this, "Đã xóa danh mục.");
            lamMoiForm();
            loadData();
        } catch (Exception ex) {
            UiUtil.showError(this, ex);
        }
    }

    private void lamMoiForm() {
        idDangChon = 0;
        txtTenDanhMuc.setText("");
        txaMoTa.setText("");
        tblDanhMuc.clearSelection();
        txtTenDanhMuc.requestFocus();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlThongTin = new javax.swing.JPanel();
        lblTenDanhMuc = new javax.swing.JLabel();
        txtTenDanhMuc = new javax.swing.JTextField();
        lblMoTa = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txaMoTa = new javax.swing.JTextArea();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        scrDanhMuc = new javax.swing.JScrollPane();
        tblDanhMuc = new javax.swing.JTable();

        pnlThongTin.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin danh mục"));

        lblTenDanhMuc.setText("Tên danh mục:");

        lblMoTa.setText("Mô tả:");

        txaMoTa.setColumns(20);
        txaMoTa.setLineWrap(true);
        txaMoTa.setRows(5);
        jScrollPane1.setViewportView(txaMoTa);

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

        javax.swing.GroupLayout pnlThongTinLayout = new javax.swing.GroupLayout(pnlThongTin);
        pnlThongTin.setLayout(pnlThongTinLayout);
        pnlThongTinLayout.setHorizontalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTenDanhMuc)
                    .addComponent(lblMoTa))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1)
                    .addComponent(txtTenDanhMuc))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlThongTinLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnThem)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSua)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnXoa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLamMoi)
                .addContainerGap())
        );
        pnlThongTinLayout.setVerticalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTenDanhMuc)
                    .addComponent(txtTenDanhMuc, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMoTa)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSua)
                    .addComponent(btnThem)
                    .addComponent(btnXoa)
                    .addComponent(btnLamMoi))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        scrDanhMuc.setBorder(javax.swing.BorderFactory.createTitledBorder("Danh sách danh mục"));

        tblDanhMuc.setAutoCreateRowSorter(true);
        tblDanhMuc.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã", "Tên danh mục", "Mô tả", "Số món"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tblDanhMuc.setRowHeight(25);
        tblDanhMuc.getTableHeader().setReorderingAllowed(false);
        tblDanhMuc.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDanhMucMouseClicked(evt);
            }
        });
        scrDanhMuc.setViewportView(tblDanhMuc);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlThongTin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrDanhMuc, javax.swing.GroupLayout.DEFAULT_SIZE, 644, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrDanhMuc, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlThongTin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        themDanhMuc();
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        suaDanhMuc();
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        xoaDanhMuc();
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        lamMoiForm();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    private void tblDanhMucMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDanhMucMouseClicked
        hienThiLenForm();
    }//GEN-LAST:event_tblDanhMucMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JLabel lblTenDanhMuc;
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JScrollPane scrDanhMuc;
    private javax.swing.JTable tblDanhMuc;
    private javax.swing.JTextArea txaMoTa;
    private javax.swing.JTextField txtTenDanhMuc;
    // End of variables declaration//GEN-END:variables
}
