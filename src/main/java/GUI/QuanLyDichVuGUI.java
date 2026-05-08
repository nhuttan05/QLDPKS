package GUI;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import GUI.main.MainGUI;

/**
 * QuanLyDichVuGUI — Hệ thống quản lý danh mục dịch vụ (Jade Edition).
 * - Quản lý các dịch vụ đi kèm: Spa, Gym, Nhà hàng, Giặt ủi...
 * - Tích hợp thống kê nhanh "Dịch vụ tiêu biểu" giúp tối ưu kinh doanh.
 * - Giao diện hiện đại với hệ thống thẻ thông tin và bảng tra cứu thông minh.
 */
public class QuanLyDichVuGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    // --- Jade Edition Theme ---
    private static final Color C_EMERALD = new Color(0x10b981);
    private static final Color C_BG      = new Color(0xf8fafc);

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JButton btnAdd, btnEdit, btnDelete;
    private JLabel lblStatus;
    private JPanel pnlTopServices;

    public QuanLyDichVuGUI(MainGUI mainGUI) {
        setLayout(new BorderLayout(25, 25));
        setBorder(new EmptyBorder(30, 40, 30, 40));
        setBackground(C_BG);

        initUI();
        refreshData();
    }

    private void initUI() {
        // [Phần 1]: Dashboard Thống kê nhanh
        pnlTopServices = new JPanel(new GridLayout(1, 3, 25, 0));
        pnlTopServices.setOpaque(false);
        pnlTopServices.setPreferredSize(new Dimension(0, 130));
        
        JPanel pnlHeader = new JPanel(new BorderLayout(0, 20));
        pnlHeader.setOpaque(false);
        
        JLabel lblHeaderTitle = new JLabel("Thống Kê Dịch Vụ Nổi Bật");
        lblHeaderTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pnlHeader.add(lblHeaderTitle, BorderLayout.NORTH);
        pnlHeader.add(pnlTopServices, BorderLayout.CENTER);
        
        add(pnlHeader, BorderLayout.NORTH);

        // [Phần 2]: Nội dung chính (Toolbar + Bảng)
        JPanel pnlContent = new JPanel(new BorderLayout(0, 20));
        pnlContent.setOpaque(false);

        // [Chức năng]: Thanh công cụ
        JPanel pnlToolbar = new JPanel(new BorderLayout());
        pnlToolbar.setOpaque(false);

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 45));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Tìm kiếm dịch vụ theo tên hoặc mã...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { loadDichVuData(); }
        });

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlActions.setOpaque(false);
        
        btnAdd = createPremiumButton("THÊM DỊCH VỤ", C_EMERALD);
        btnEdit = createPremiumButton("SỬA", new Color(0x64748b));
        btnDelete = createPremiumButton("XÓA", new Color(0xef4444));
        
        pnlActions.add(btnEdit);
        pnlActions.add(btnDelete);
        pnlActions.add(btnAdd);

        pnlToolbar.add(txtSearch, BorderLayout.WEST);
        pnlToolbar.add(pnlActions, BorderLayout.EAST);

        // [Chức năng]: Bảng dữ liệu
        String[] cols = {"MÃ DV", "TÊN DỊCH VỤ", "LOẠI", "ĐƠN GIÁ", "TRẠNG THÁI"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(45);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setShowVerticalLines(false);
        table.putClientProperty(FlatClientProperties.STYLE, "showHorizontalLines: true");
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xe2e8f0)));
        // JScrollPane styling

        pnlContent.add(pnlToolbar, BorderLayout.NORTH);
        pnlContent.add(scroll, BorderLayout.CENTER);

        // Thanh trạng thái
        lblStatus = new JLabel("Đang đồng bộ dữ liệu từ trung tâm...");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setForeground(Color.GRAY);
        pnlContent.add(lblStatus, BorderLayout.SOUTH);

        add(pnlContent, BorderLayout.CENTER);
    }

    private JButton createPremiumButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(150, 45));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    @Override
    public void refreshData() {
        loadDichVuData();
        loadTopServices();
    }

    private void loadTopServices() {
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                return ClientContext.getThongKeDAO().getTopDichVuSuDungNhieuNhat(3);
            }
            @Override protected void done() {
                try {
                    List<Object[]> tops = get();
                    pnlTopServices.removeAll();
                    for (Object[] obj : tops) {
                        pnlTopServices.add(createTopServiceCard((String)obj[0], ((Number)obj[1]).intValue()));
                    }
                    pnlTopServices.revalidate(); pnlTopServices.repaint();
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private JPanel createTopServiceCard(String name, int count) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16");
        card.setBorder(BorderFactory.createLineBorder(new Color(0xe2e8f0), 1));
        card.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel lblName = new JLabel(name);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 15));
        
        JLabel lblCount = new JLabel("<html><b>" + count + "</b> lượt sử dụng</html>");
        lblCount.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblCount.setForeground(C_EMERALD);
        
        JLabel lblBadge = new JLabel("🔥 Bán chạy");
        lblBadge.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 11));
        lblBadge.setForeground(new Color(0xf59e0b));
        
        card.add(lblName, BorderLayout.NORTH);
        card.add(lblCount, BorderLayout.CENTER);
        card.add(lblBadge, BorderLayout.SOUTH);
        
        return card;
    }

    public void loadDichVuData() {
        String query = txtSearch.getText().toLowerCase().trim();
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                List<Entity.DichVu> list = ClientContext.getDichVuDAO().getAllNonHiddenDichVu();
                List<Object[]> results = new ArrayList<>();
                for (Entity.DichVu dv : list) {
                    if (dv.getTenDV().toLowerCase().contains(query) || dv.getMaDV().toLowerCase().contains(query)) {
                        results.add(new Object[]{
                            dv.getMaDV(), dv.getTenDV(), dv.getMaLoaiDV(), 
                            String.format("%,.0f VNĐ", dv.getDonGia()), dv.getTrangThai()
                        });
                    }
                }
                return results;
            }
            @Override protected void done() {
                try {
                    List<Object[]> list = get();
                    model.setRowCount(0);
                    for (Object[] row : list) model.addRow(row);
                    lblStatus.setText("Tổng cộng: " + list.size() + " dịch vụ đang sẵn dụng.");
                } catch (Exception e) { lblStatus.setText("Lỗi kết nối RMI!"); }
            }
        }.execute();
    }
}
