package GUI;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;

public class TraCuuGUI extends JPanel {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtKeyword;
    private JCheckBox chkRooms, chkCustomers, chkInvoices, chkBookings;
    private JLabel lblResultCount;

    public TraCuuGUI(String role, String userId) {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(0xf8fafc)); // Slate 50 background

        initUI();
    }

    private void initUI() {
        // --- Left Sidebar (Filters) ---
        JPanel pnlSidebar = new JPanel(new BorderLayout());
        pnlSidebar.setPreferredSize(new Dimension(220, 0));
        pnlSidebar.setBackground(Color.WHITE);
        pnlSidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0xe2e8f0)));

        JPanel pnlFilters = new JPanel();
        pnlFilters.setLayout(new BoxLayout(pnlFilters, BoxLayout.Y_AXIS));
        pnlFilters.setOpaque(false);
        pnlFilters.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel lblFilterHeader = new JLabel("BỘ LỌC TÌM KIẾM");
        lblFilterHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFilterHeader.setForeground(new Color(0x64748b));
        pnlFilters.add(lblFilterHeader);
        pnlFilters.add(Box.createVerticalStrut(20));

        chkRooms = createStyledCheckbox("Phòng Khách Sạn", true);
        chkCustomers = createStyledCheckbox("Khách Hàng", true);
        chkInvoices = createStyledCheckbox("Hóa Đơn", true);
        chkBookings = createStyledCheckbox("Phiếu Đặt Phòng", true);

        pnlFilters.add(chkRooms); pnlFilters.add(Box.createVerticalStrut(10));
        pnlFilters.add(chkCustomers); pnlFilters.add(Box.createVerticalStrut(10));
        pnlFilters.add(chkInvoices); pnlFilters.add(Box.createVerticalStrut(10));
        pnlFilters.add(chkBookings);

        pnlSidebar.add(pnlFilters, BorderLayout.NORTH);
        add(pnlSidebar, BorderLayout.WEST);

        // --- Main Content Area ---
        JPanel pnlMain = new JPanel(new BorderLayout(0, 0));
        pnlMain.setOpaque(false);
        pnlMain.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header (Search Bar)
        JPanel pnlHeader = new JPanel(new BorderLayout(20, 0));
        pnlHeader.setOpaque(false);
        
        JLabel lblTitle = new JLabel("Tra Cứu Thông Tin");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(Box.createVerticalStrut(15), BorderLayout.CENTER);

        txtKeyword = new JTextField();
        txtKeyword.setPreferredSize(new Dimension(0, 50));
        txtKeyword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtKeyword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Nhập mã, tên hoặc số điện thoại để tìm kiếm nhanh...");
        txtKeyword.putClientProperty(FlatClientProperties.STYLE, "arc: 15; focusWidth: 2; outlineColor: #1D9E75");
        
        JButton btnSearch = new JButton("TÌM KIẾM");
        btnSearch.setBackground(new Color(0x1D9E75));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSearch.setPreferredSize(new Dimension(120, 0));
        btnSearch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel pnlSearchBox = new JPanel(new BorderLayout(10, 0));
        pnlSearchBox.setOpaque(false);
        pnlSearchBox.add(txtKeyword, BorderLayout.CENTER);
        pnlSearchBox.add(btnSearch, BorderLayout.EAST);
        
        pnlHeader.add(pnlSearchBox, BorderLayout.SOUTH);
        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        // Table
        JPanel pnlTable = new JPanel(new BorderLayout(0, 10));
        pnlTable.setOpaque(false);
        pnlTable.setBorder(new EmptyBorder(25, 0, 0, 0));

        lblResultCount = new JLabel("Sẵn sàng tìm kiếm...");
        lblResultCount.setForeground(new Color(0x64748b));
        pnlTable.add(lblResultCount, BorderLayout.NORTH);

        String[] cols = {"LOẠI", "MÃ ĐỐI TƯỢNG", "THÔNG TIN CHÍNH", "NGÀY", "TRẠNG THÁI"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(45);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setBackground(new Color(0xf1f5f9));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xe2e8f0)));
        scroll.getViewport().setBackground(Color.WHITE);
        pnlTable.add(scroll, BorderLayout.CENTER);

        pnlMain.add(pnlTable, BorderLayout.CENTER);
        add(pnlMain, BorderLayout.CENTER);
        
        btnSearch.addActionListener(e -> performSearch());
        txtKeyword.addActionListener(e -> performSearch());
    }

    private JCheckBox createStyledCheckbox(String text, boolean selected) {
        JCheckBox chk = new JCheckBox(text, selected);
        chk.setOpaque(false);
        chk.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return chk;
    }

    private void performSearch() {
        String keyword = txtKeyword.getText().trim();
        if (keyword.isEmpty()) return;

        lblResultCount.setText(" đang tìm kiếm...");
        
        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> raw = ClientContext.getTraCuuDAO().globalSearch(keyword);
                // Filter client-side based on checkboxes
                return raw.stream().filter(row -> {
                    String type = (String) row[0];
                    if (type.equals("Phòng") && !chkRooms.isSelected()) return false;
                    if (type.equals("Khách Hàng") && !chkCustomers.isSelected()) return false;
                    if (type.equals("Hóa Đơn") && !chkInvoices.isSelected()) return false;
                    if (type.equals("Phiếu Đặt") && !chkBookings.isSelected()) return false;
                    return true;
                }).collect(java.util.stream.Collectors.toList());
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> results = get();
                    model.setRowCount(0);
                    for (Object[] row : results) {
                        model.addRow(row);
                    }
                    lblResultCount.setText("Tìm thấy " + results.size() + " kết quả cho '" + keyword + "'");
                } catch (Exception e) {
                    lblResultCount.setText("Lỗi khi tìm kiếm: " + e.getMessage());
                }
            }
        }.execute();
    }
}

