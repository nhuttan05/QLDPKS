package GUI;

import java.awt.*;
import java.awt.event.*;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import com.formdev.flatlaf.FlatClientProperties;
import com.toedter.calendar.JDateChooser;
import Util.ClientContext;
import GUI.main.MainGUI;

/**
 * QuanLyHoaDonGUI — Hệ thống quản lý hóa đơn và doanh thu (Jade Edition).
 * - Theo dõi chi tiết các giao dịch thanh toán của khách hàng.
 * - Bộ lọc tìm kiếm thông minh theo mã hóa đơn, tên khách hàng, trạng thái và khoảng ngày.
 */
public class QuanLyHoaDonGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    private static final Color C_EMERALD = new Color(0x10b981);
    private static final Color C_BG      = new Color(0xf8fafc);

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JComboBox<String> cboStatus;
    private JDateChooser dateFrom, dateTo;
    private JButton btnView, btnEmail, btnPay;
    private JLabel lblStatus;

    private List<Object[]> allInvoices = new ArrayList<>();

    public QuanLyHoaDonGUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(C_BG);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        initUI();
        refreshData();
    }

    private void initUI() {
        // [Header]
        JPanel pnlHeader = new JPanel(new BorderLayout(20, 20));
        pnlHeader.setOpaque(false);

        JPanel pnlTitle = new JPanel(new GridLayout(2, 1, 0, 5));
        pnlTitle.setOpaque(false);
        JLabel lblTitle = new JLabel("Lịch Sử Giao Dịch & Hóa Đơn");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JLabel lblSub = new JLabel("Giám sát luồng tiền, quản lý biên lai và báo cáo doanh thu chi tiết.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(0x64748b));
        pnlTitle.add(lblTitle);
        pnlTitle.add(lblSub);
        pnlHeader.add(pnlTitle, BorderLayout.WEST);

        // [Toolbar]
        JPanel pnlToolbar = new JPanel(new BorderLayout(20, 15));
        pnlToolbar.setOpaque(false);

        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlFilters.setOpaque(false);
        
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(300, 45));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Tìm mã HĐ, tên khách, mã NV...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        
        cboStatus = new JComboBox<>(new String[]{"Tất cả trạng thái", "Chưa thanh toán", "Đã thanh toán", "Đã hủy"});
        cboStatus.setPreferredSize(new Dimension(160, 45));
        cboStatus.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        dateFrom = new JDateChooser();
        dateFrom.setPreferredSize(new Dimension(140, 45));
        dateFrom.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        dateTo = new JDateChooser();
        dateTo.setPreferredSize(new Dimension(140, 45));
        dateTo.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        pnlFilters.add(txtSearch);
        pnlFilters.add(cboStatus);
        pnlFilters.add(new JLabel("Từ:"));
        pnlFilters.add(dateFrom);
        pnlFilters.add(new JLabel("Đến:"));
        pnlFilters.add(dateTo);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlActions.setOpaque(false);
        
        btnPay = createPremiumButton("THANH TOÁN", "/icons/dashboard/pay.png", C_EMERALD);
        btnView = createPremiumButton("XEM & IN BIÊN LAI", "/icons/dashboard/print.png", new Color(0x3b82f6));
        btnEmail = createPremiumButton("GỬI EMAIL", "/icons/dashboard/email.png", new Color(0x64748b));

        pnlActions.add(btnPay);
        pnlActions.add(btnView);
        pnlActions.add(btnEmail);

        pnlToolbar.add(pnlFilters, BorderLayout.WEST);
        pnlToolbar.add(pnlActions, BorderLayout.EAST);

        JPanel pnlTop = new JPanel(new BorderLayout(15, 15));
        pnlTop.setOpaque(false);
        pnlTop.add(pnlHeader, BorderLayout.NORTH);
        pnlTop.add(pnlToolbar, BorderLayout.SOUTH);
        add(pnlTop, BorderLayout.NORTH);

        // [Table]
        String[] cols = {"MÃ HĐ", "NGÀY LẬP", "NHÂN VIÊN", "KHÁCH HÀNG", "TỔNG TIỀN", "TRẠNG THÁI"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(50);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setShowVerticalLines(false);
        table.putClientProperty(FlatClientProperties.STYLE, "showHorizontalLines: true");
        
        // Custom Renderer for Status
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setHorizontalAlignment(CENTER);
                String st = v.toString();
                if (st.equals("Đã thanh toán")) l.setForeground(C_EMERALD);
                else if (st.equals("Chưa thanh toán")) l.setForeground(Color.RED);
                else l.setForeground(Color.GRAY);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                return l;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xe2e8f0)));
        // JScrollPane styling
        add(scroll, BorderLayout.CENTER);

        lblStatus = new JLabel("Hệ thống đang kết nối dữ liệu RMI...");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        add(lblStatus, BorderLayout.SOUTH);

        setupEvents();
    }

    private JButton createPremiumButton(String text, String iconPath, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(160, 45));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void setupEvents() {
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { applyFilter(); }
        });
        cboStatus.addActionListener(e -> applyFilter());
        
        PropertyChangeListener dateFilter = e -> applyFilter();
        dateFrom.addPropertyChangeListener("date", dateFilter);
        dateTo.addPropertyChangeListener("date", dateFilter);

        btnPay.addActionListener(e -> handlePay());
        btnView.addActionListener(e -> handleView());
        btnEmail.addActionListener(e -> handleEmail());
    }

    private void applyFilter() {
        String key = txtSearch.getText().trim();
        String stt = (String) cboStatus.getSelectedItem();
        LocalDate dFrom = dateFrom.getDate() != null ? dateFrom.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : null;
        LocalDate dTo = dateTo.getDate() != null ? dateTo.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : null;
        
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                String statusParam = stt.equals("Tất cả trạng thái") ? "" : stt;
                return ClientContext.getHoaDonDAO().timKiemHoaDon(key, statusParam, dFrom, dTo);
            }
            @Override protected void done() {
                try {
                    allInvoices = get();
                    model.setRowCount(0);
                    java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    for (Object[] row : allInvoices) {
                        String ngayLap = "N/A";
                        if (row[1] != null) {
                            if (row[1] instanceof java.time.LocalDateTime) ngayLap = ((java.time.LocalDateTime)row[1]).format(dtf);
                            else if (row[1] instanceof java.sql.Timestamp) ngayLap = ((java.sql.Timestamp)row[1]).toLocalDateTime().format(dtf);
                            else ngayLap = row[1].toString();
                        }
                        
                        double tongTien = 0;
                        if (row[4] != null) {
                            if (row[4] instanceof java.math.BigDecimal) tongTien = ((java.math.BigDecimal)row[4]).doubleValue();
                            else if (row[4] instanceof Number) tongTien = ((Number)row[4]).doubleValue();
                            else tongTien = Double.parseDouble(row[4].toString());
                        }

                        String stt = (row[5] != null) ? row[5].toString() : "";
                        if (stt.equals("DA_THANH_TOAN")) stt = "Đã thanh toán";
                        else if (stt.equals("CHUA_THANH_TOAN")) stt = "Chưa thanh toán";
                        else if (stt.equals("DA_HUY")) stt = "Đã hủy";

                        model.addRow(new Object[]{
                            row[0], ngayLap, row[2], row[3], 
                            String.format("%,.0f đ", tongTien), 
                            stt
                        });
                    }
                    lblStatus.setText("Tìm thấy " + allInvoices.size() + " hóa đơn.");
                } catch (Exception e) { 
                    lblStatus.setText("Lỗi nạp dữ liệu: " + e.getMessage());
                }
            }
        }.execute();
    }

    @Override public void refreshData() { applyFilter(); }

    private void handlePay() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn chưa thanh toán!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = model.getValueAt(row, 5).toString();
        if (status.equals("Đã thanh toán")) {
            JOptionPane.showMessageDialog(this, "Hóa đơn này đã được thanh toán trước đó!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String maHD = model.getValueAt(row, 0).toString();
        int choice = JOptionPane.showConfirmDialog(this, "Xác nhận thanh toán cho hóa đơn " + maHD + "?", "Thanh toán", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception {
                    return ClientContext.getHoaDonDAO().thanhToanHoaDon(maHD);
                }
                @Override protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(null, "Thanh toán thành công!");
                            refreshData();
                        }
                    } catch (Exception e) { JOptionPane.showMessageDialog(null, "Lỗi: " + e.getMessage()); }
                }
            }.execute();
        }
    }

    private void handleView() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn để xem!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maHD = model.getValueAt(row, 0).toString();
        new Util.InvoiceHTMLExporter().export(java.util.List.of(maHD));
    }

    private void handleEmail() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn để gửi email!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maHD = model.getValueAt(row, 0).toString();
        new Util.InvoiceHTMLExporter().emailInvoice(maHD);
    }
}
