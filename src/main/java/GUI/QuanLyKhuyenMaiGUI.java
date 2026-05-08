package GUI;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import GUI.main.MainGUI;

/**
 * QuanLyKhuyenMaiGUI — Giao diện quản lý chương trình ưu đãi và khuyến mãi.
 * Thiết kế theo tiêu chuẩn Jade Edition:
 * - Toolbar hiện đại tích hợp tìm kiếm thông minh.
 * - Bảng dữ liệu tối ưu hóa trải nghiệm người dùng.
 * - Hệ thống lọc trạng thái trực quan.
 */
public class QuanLyKhuyenMaiGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    // --- Bảng màu Jade Edition ---
    private static final Color C_PRIMARY = new Color(0x059669);
    private static final Color C_BG      = new Color(0xf8fafc);

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JComboBox<String> cbStatus;
    private JLabel lblStatus;

    public QuanLyKhuyenMaiGUI(Object placeholder) {
        setLayout(new BorderLayout(20, 20));
        setBackground(C_BG);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        initUI();
        refreshData();
    }

    private void initUI() {
        // [Chức năng]: Tiêu đề và Thanh công cụ
        JPanel pnlHeader = new JPanel(new BorderLayout(20, 20));
        pnlHeader.setOpaque(false);

        JPanel pnlTitle = new JPanel(new GridLayout(2, 1, 0, 5));
        pnlTitle.setOpaque(false);
        JLabel lblTitle = new JLabel("Chiến Dịch Khuyến Mãi");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JLabel lblSub = new JLabel("Quản lý các chương trình ưu đãi, chiết khấu và mã giảm giá.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(0x64748b));
        pnlTitle.add(lblTitle);
        pnlTitle.add(lblSub);

        pnlHeader.add(pnlTitle, BorderLayout.WEST);

        // [Chức năng]: Các nút thao tác chính
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlActions.setOpaque(false);

        JButton btnAdd = createPremiumButton("TẠO CHIẾN DỊCH MỚI", "/icons/dashboard/plus.png", C_PRIMARY);
        JButton btnExport = createPremiumButton("XUẤT BÁO CÁO", "/icons/dashboard/export.png", new Color(0x3b82f6));
        
        pnlActions.add(btnExport);
        pnlActions.add(btnAdd);
        pnlHeader.add(pnlActions, BorderLayout.EAST);

        // [Chức năng]: Bộ lọc và Tìm kiếm
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlFilter.setOpaque(false);
        pnlFilter.setBorder(new EmptyBorder(10, 0, 0, 0));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(300, 40));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tìm theo tên hoặc mã KM...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { loadData(); }
        });

        cbStatus = new JComboBox<>(new String[]{"Tất cả trạng thái", "Đang diễn ra", "Sắp tới", "Đã kết thúc"});
        cbStatus.setPreferredSize(new Dimension(180, 40));
        cbStatus.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        cbStatus.addActionListener(e -> loadData());

        pnlFilter.add(new JLabel("Tìm kiếm:"));
        pnlFilter.add(txtSearch);
        pnlFilter.add(new JLabel("Trạng thái:"));
        pnlFilter.add(cbStatus);

        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        pnlTop.setOpaque(false);
        pnlTop.add(pnlHeader, BorderLayout.NORTH);
        pnlTop.add(pnlFilter, BorderLayout.SOUTH);

        add(pnlTop, BorderLayout.NORTH);

        // [Chức năng]: Bảng dữ liệu trung tâm
        String[] cols = {"Mã KM", "Tên Chương Trình", "Chiết Khấu", "Ngày Bắt Đầu", "Ngày Kết Thúc", "Trạng Thái"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(45);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.setShowVerticalLines(false);
        table.putClientProperty(FlatClientProperties.STYLE, "showHorizontalLines: true; intercellSpacing: 0,1");

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xe2e8f0)));
        // JScrollPane styling
        add(scroll, BorderLayout.CENTER);

        // [Chức năng]: Thanh trạng thái
        lblStatus = new JLabel("Dữ liệu được cập nhật từ hệ thống trung tâm.");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setForeground(Color.GRAY);
        add(lblStatus, BorderLayout.SOUTH);

        // Events
        btnAdd.addActionListener(e -> handleAddKM());
    }

    private JButton createPremiumButton(String text, String iconPath, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(180, 45));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    @Override
    public void refreshData() {
        loadData();
    }

    /**
     * Tải dữ liệu từ Server RMI và lọc theo các tiêu chí tìm kiếm.
     */
    public void loadData() {
        String query = txtSearch.getText().toLowerCase().trim();
        String statusFilter = cbStatus.getSelectedItem().toString();

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                List<Entity.KhuyenMai> list = ClientContext.getKhuyenMaiDAO().getAllKhuyenMai();
                List<Object[]> results = new java.util.ArrayList<>();
                for (Entity.KhuyenMai km : list) {
                    boolean match = km.getTenKM().toLowerCase().contains(query) || km.getMaKhuyenMai().toLowerCase().contains(query);
                    
                    // Logic lọc trạng thái dựa trên Enum TrangThaiKhuyenMai
                    if (statusFilter.equals("Đang diễn ra") && km.getTrangThai() != enums.TrangThaiKhuyenMai.DANG_DIEN_RA) match = false;
                    else if (statusFilter.equals("Sắp tới") && km.getTrangThai() != enums.TrangThaiKhuyenMai.SAP_DIEN_RA) match = false;
                    else if (statusFilter.equals("Đã kết thúc") && km.getTrangThai() != enums.TrangThaiKhuyenMai.DA_KET_THUC) match = false;
                    
                    if (match) {
                        results.add(new Object[]{
                            km.getMaKhuyenMai(), 
                            km.getTenKM(), 
                            km.getChietKhau() + "%", 
                            km.getNgayBatDau(), 
                            km.getNgayKetThuc(), 
                            km.getTrangThai()
                        });
                    }
                }
                return results;
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> list = get();
                    model.setRowCount(0);
                    for (Object[] row : list) model.addRow(row);
                    lblStatus.setText("Tổng cộng: " + list.size() + " chiến dịch đang hiển thị.");
                } catch (Exception e) {
                    lblStatus.setText("Lỗi kết nối Server RMI!");
                }
            }
        }.execute();
    }

    private void handleAddKM() {
        JOptionPane.showMessageDialog(this, "Tính năng đang được triển khai trong bản cập nhật kế tiếp.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
}
