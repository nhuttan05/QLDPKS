package GUI;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatClientProperties;
import Entity.DichVu;
import Entity.ChiTietDichVu;
import Util.ClientContext;

public class ThemDichVuDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JButton btnAdd, btnClose;
    private String maHD;
    private List<DichVu> allDichVu;

    public ThemDichVuDialog(String maHD, Frame owner) {
        super(owner, "Thêm Dịch Vụ vào Hóa Đơn: " + maHD, true);
        this.maHD = maHD;

        setSize(700, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlSearch.setBorder(new EmptyBorder(10, 10, 10, 10));
        txtSearch = new JTextField(20);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập tên dịch vụ để tìm...");
        pnlSearch.add(new JLabel("Tìm kiếm:"));
        pnlSearch.add(txtSearch);
        add(pnlSearch, BorderLayout.NORTH);

        String[] headers = {"Mã DV", "Tên Dịch Vụ", "Đơn Giá", "Đơn Vị Tính", "Loại"};
        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(35);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        btnAdd = new JButton("Thêm Dịch Vụ");
        btnAdd.putClientProperty(FlatClientProperties.STYLE, "background: #16a34a; foreground: #ffffff; font: bold");
        
        btnClose = new JButton("Đóng");
        pnlBottom.add(btnAdd);
        pnlBottom.add(btnClose);
        add(pnlBottom, BorderLayout.SOUTH);

        setupEvents();
        loadDichVu();
    }

    private void setupEvents() {
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent e) {
                filterTable();
            }
        });

        btnAdd.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String maDV = (String) table.getValueAt(row, 0);
                String input = JOptionPane.showInputDialog(this, "Nhập số lượng:", "1");
                if (input != null && !input.trim().isEmpty()) {
                    try {
                        int sl = Integer.parseInt(input.trim());
                        if (sl <= 0) throw new NumberFormatException();
                        
                        addDichVuToInvoice(maDV, sl);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên dương!");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn dịch vụ!");
            }
        });

        btnClose.addActionListener(e -> dispose());
    }

    private void loadDichVu() {
        new SwingWorker<List<DichVu>, Void>() {
            @Override protected List<DichVu> doInBackground() throws Exception {
                return ClientContext.getDichVuDAO().getAllActiveDichVu();
            }
            @Override protected void done() {
                try {
                    allDichVu = get();
                    renderTable(allDichVu);
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void renderTable(List<DichVu> list) {
        model.setRowCount(0);
        for (DichVu dv : list) {
            model.addRow(new Object[]{
                dv.getMaDV(),
                dv.getTenDV(),
                dv.getDonGia(),
                "Cái", // Entity doesn't have donViTinh explicitly, defaulting
                dv.getMaLoaiDV()
            });
        }
    }

    private void filterTable() {
        String key = txtSearch.getText().toLowerCase().trim();
        List<DichVu> filtered = new ArrayList<>();
        for (DichVu dv : allDichVu) {
            if (dv.getTenDV().toLowerCase().contains(key) || dv.getMaDV().toLowerCase().contains(key)) {
                filtered.add(dv);
            }
        }
        renderTable(filtered);
    }

    private void addDichVuToInvoice(String maDV, int sl) {
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                ChiTietDichVu ctdv = new ChiTietDichVu();
                ctdv.setMaHD(maHD);
                ctdv.setMaDV(maDV);
                ctdv.setSoLuong(sl);
                return ClientContext.getChiTietDichVuDAO().add(ctdv);
            }
            @Override protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ThemDichVuDialog.this, "Đã thêm dịch vụ vào hóa đơn!");
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(ThemDichVuDialog.this, "Thêm thất bại!");
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }
}
