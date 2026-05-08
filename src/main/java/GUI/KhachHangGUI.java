package GUI;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import Entity.KhachHang;
import GUI.main.MainGUI;

public class KhachHangGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JButton btnAdd, btnEdit, btnDelete;
    private JLabel lblStatus;

    private List<KhachHang> allCustomers = new ArrayList<>();

    public KhachHangGUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        initUI();
        setupEvents();
        refreshData();
    }

    private void initUI() {
        // Toolbar
        JPanel pnlToolbar = new JPanel(new BorderLayout());
        pnlToolbar.setOpaque(false);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlSearch.setOpaque(false);
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(300, 35));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Tìm tên, SĐT hoặc CMND...");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { applyFilter(); }
        });
        pnlSearch.add(txtSearch);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlActions.setOpaque(false);
        btnAdd = new JButton("Thêm Khách");
        btnEdit = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        
        pnlActions.add(btnAdd);
        pnlActions.add(btnEdit);
        pnlActions.add(btnDelete);

        pnlToolbar.add(pnlSearch, BorderLayout.WEST);
        pnlToolbar.add(pnlActions, BorderLayout.EAST);

        // Table
        String[] columns = {"Mã KH", "Họ Tên", "Số CMND", "Số Điện Thoại", "Địa Chỉ", "Email"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(UIManager.getColor("Component.borderColor")));

        add(pnlToolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        lblStatus = new JLabel("Đang tải dữ liệu khách hàng...");
        add(lblStatus, BorderLayout.SOUTH);
    }

    @Override
    public void refreshData() {
        new SwingWorker<List<KhachHang>, Void>() {
            @Override
            protected List<KhachHang> doInBackground() throws Exception {
                return ClientContext.getKhachHangDAO().getAllKhachHang();
            }

            @Override
            protected void done() {
                try {
                    allCustomers = get();
                    renderTable(allCustomers);
                    lblStatus.setText("Tổng số: " + allCustomers.size() + " khách hàng.");
                } catch (Exception e) {
                    lblStatus.setText("Lỗi khi tải dữ liệu khách hàng!");
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void clearForm() {
        txtSearch.setText("");
        table.clearSelection();
    }

    private void renderTable(List<KhachHang> list) {
        model.setRowCount(0);
        for (KhachHang kh : list) {
            model.addRow(new Object[]{
                kh.getMaKH(),
                kh.getHoTen(),
                kh.getSoCCCD(),
                kh.getSoDienThoai(),
                kh.getMaDiaChi() != null ? kh.getMaDiaChi() : "N/A",
                kh.getEmail()
            });
        }
    }

    private void applyFilter() {
        String key = txtSearch.getText().toLowerCase().trim();
        List<KhachHang> filtered = allCustomers.stream().filter(kh -> 
            kh.getHoTen().toLowerCase().contains(key) ||
            kh.getSoCCCD().contains(key) ||
            kh.getSoDienThoai().contains(key)
        ).collect(Collectors.toList());
        renderTable(filtered);
    }

    private void setupEvents() {
        btnAdd.addActionListener(e -> showCustomerDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String maKH = (String) model.getValueAt(row, 0);
                KhachHang selected = allCustomers.stream().filter(kh -> kh.getMaKH().equals(maKH)).findFirst().orElse(null);
                showCustomerDialog(selected);
            } else {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần sửa!");
            }
        });
        btnDelete.addActionListener(e -> handleDelete());
    }

    public void filterByCustomerList(List<?> customerList) {
        // Implement logic to filter table by a list of IDs if needed
    }

    private void showCustomerDialog(KhachHang kh) {
        JTextField txtId = new JTextField(kh != null ? kh.getMaKH() : "");
        txtId.setEditable(false);
        JTextField txtName = new JTextField(kh != null ? kh.getHoTen() : "");
        JTextField txtCCCD = new JTextField(kh != null ? kh.getSoCCCD() : "");
        JTextField txtPhone = new JTextField(kh != null ? kh.getSoDienThoai() : "");
        JTextField txtEmail = new JTextField(kh != null ? kh.getEmail() : "");

        Object[] message = {
            "Mã KH:", txtId,
            "Họ Tên:", txtName,
            "Số CCCD:", txtCCCD,
            "Số Điện Thoại:", txtPhone,
            "Email:", txtEmail
        };

        int option = JOptionPane.showConfirmDialog(this, message, (kh == null ? "Thêm" : "Sửa") + " Khách Hàng", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            KhachHang newKh = (kh == null) ? new KhachHang() : kh;
            newKh.setHoTen(txtName.getText());
            newKh.setSoCCCD(txtCCCD.getText());
            newKh.setSoDienThoai(txtPhone.getText());
            newKh.setEmail(txtEmail.getText());

            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception {
                    if (kh == null) {
                        newKh.setMaKH(ClientContext.getKhachHangDAO().generateSmartMaKH());
                        return ClientContext.getKhachHangDAO().addKhachHang(newKh);
                    } else {
                        return ClientContext.getKhachHangDAO().updateKhachHang(newKh);
                    }
                }
                @Override protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(null, "Thành công!");
                            refreshData();
                            clearForm();
                        } else {
                            JOptionPane.showMessageDialog(null, "Thất bại!");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        }
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        String maKH = (String) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa khách hàng này?", "Xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception {
                    return ClientContext.getKhachHangDAO().deleteKhachHang(maKH);
                }
                @Override protected void done() {
                    try {
                        // Assuming this was a logic placeholder for status update
                        // pdp.setTinhTrang(enums.TrangThaiPhieuDat.DA_HUY);
                        refreshData();
                        clearForm();
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        }
    }
}
