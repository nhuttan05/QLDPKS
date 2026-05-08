package GUI;

import java.awt.*;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import Util.ClientContext;
import Entity.HoaDon;
import GUI.dialogs.ChiTietHoaDonDialog;

public class LichSuThuePhongDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private JTable table;
    private DefaultTableModel model;
    private String maKH;
    private DecimalFormat df = new DecimalFormat("#,### đ");
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public LichSuThuePhongDialog(Frame owner, String maKH, String tenKH) {
        super(owner, "Lịch Sử Thuê Phòng - " + tenKH, true);
        this.maKH = maKH;

        setSize(900, 600);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlHeader.setBorder(new EmptyBorder(15, 20, 15, 20));
        pnlHeader.putClientProperty(FlatClientProperties.STYLE, "background: $Panel.background");

        JLabel lblTitle = new JLabel("LỊCH SỬ GIAO DỊCH");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(UIManager.getColor("Label.foreground"));
        pnlHeader.add(lblTitle);

        add(pnlHeader, BorderLayout.NORTH);

        String[] headers = {"Mã HĐ", "Ngày Lập", "Nhân Viên", "Tổng Tiền", "Trạng Thái"};
        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); 
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); 
        
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                l.setHorizontalAlignment(CENTER);
                
                String status = (value != null) ? value.toString() : "";
                boolean isDark = FlatLaf.isLafDark();
                
                if ("DA_THANH_TOAN".equals(status) || "Đã thanh toán".equalsIgnoreCase(status)) {
                    l.setForeground(isDark ? new Color(74, 222, 128) : new Color(22, 163, 74)); 
                    l.setText("Đã thanh toán");
                } else {
                    l.setForeground(isDark ? new Color(248, 113, 113) : new Color(220, 38, 38)); 
                    l.setText("Chưa thanh toán");
                }
                
                if (isSelected) l.setForeground(table.getSelectionForeground());
                return l;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        
        add(scroll, BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        
        JButton btnDetail = new JButton("Xem Chi Tiết");
        btnDetail.putClientProperty(FlatClientProperties.STYLE, 
            "background: #3b82f6; foreground: #ffffff; font: bold 14");
        
        JButton btnClose = new JButton("Đóng");
        btnClose.putClientProperty(FlatClientProperties.STYLE, 
            "background: $Button.background; font: 14");

        btnDetail.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String maHD = (String) table.getValueAt(row, 0);
                new ChiTietHoaDonDialog(maHD, owner).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn để xem chi tiết!");
            }
        });

        btnClose.addActionListener(e -> dispose());

        pnlFooter.add(btnDetail);
        pnlFooter.add(btnClose);
        add(pnlFooter, BorderLayout.SOUTH);

        loadHistoryData();
    }

    public void loadHistoryData() {
        model.setRowCount(0);
        SwingWorker<List<HoaDon>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<HoaDon> doInBackground() throws Exception {
                return ClientContext.getHoaDonDAO().getListHoaDonByMaKH(maKH);
            }

            @Override
            protected void done() {
                try {
                    List<HoaDon> list = get();
                    for (HoaDon hd : list) {
                        model.addRow(new Object[]{
                            hd.getMaHD(),
                            hd.getNgayLap() != null ? hd.getNgayLap().format(dtf) : "",
                            hd.getMaNV(),
                            df.format(hd.getTongTien()),
                            hd.getTrangThai() 
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
