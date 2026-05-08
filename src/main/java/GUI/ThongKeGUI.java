package GUI;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import com.formdev.flatlaf.FlatClientProperties;
import Entity.ModernPieChart;
import DAO.IThongKeDAO;
import java.util.Map;
import java.util.HashMap;

public class ThongKeGUI extends JPanel {
    private static final long serialVersionUID = 1L;

    private JLabel lblTotalRevenue, lblBookingCount, lblServiceRevenue;
    private ModernPieChart chartRoomType;
    private JPanel pnlRecentInvoices;

    public ThongKeGUI() {
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        setBackground(UIManager.getColor("Panel.background"));

        initUI();
        refreshData();
    }

    private void initUI() {
        // --- Header ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);
        JLabel lblTitle = new JLabel("Thống Kê Kinh Doanh");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        pnlHeader.add(lblTitle, BorderLayout.WEST);
        
        JButton btnExport = new JButton("Xuất Báo Cáo 📄");
        btnExport.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        pnlHeader.add(btnExport, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // --- Content Area ---
        JPanel pnlContent = new JPanel(new GridBagLayout());
        pnlContent.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Top Stats Cards
        JPanel pnlStats = new JPanel(new GridLayout(1, 3, 20, 0));
        pnlStats.setOpaque(false);
        
        lblTotalRevenue = new JLabel("0 VNĐ");
        lblBookingCount = new JLabel("0");
        lblServiceRevenue = new JLabel("0 VNĐ");

        pnlStats.add(createStatCard("TỔNG DOANH THU", lblTotalRevenue, new Color(34, 197, 94)));
        pnlStats.add(createStatCard("LƯỢT ĐẶT PHÒNG", lblBookingCount, new Color(59, 130, 246)));
        pnlStats.add(createStatCard("DOANH THU DỊCH VỤ", lblServiceRevenue, new Color(168, 85, 247)));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weighty = 0.3;
        pnlContent.add(pnlStats, gbc);

        // Chart Area
        JPanel pnlChart = new JPanel(new BorderLayout());
        pnlChart.setBackground(UIManager.getColor("Table.background"));
        pnlChart.setBorder(new LineBorder(UIManager.getColor("Component.borderColor"), 1, true));
        pnlChart.add(new JLabel("  Cơ cấu loại phòng đã đặt", SwingConstants.LEFT), BorderLayout.NORTH);
        
        chartRoomType = new ModernPieChart();
        pnlChart.add(chartRoomType, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.4; gbc.weighty = 0.7;
        pnlContent.add(pnlChart, gbc);

        // Recent Invoices / Details
        JPanel pnlDetails = new JPanel(new BorderLayout());
        pnlDetails.setBackground(UIManager.getColor("Table.background"));
        pnlDetails.setBorder(new LineBorder(UIManager.getColor("Component.borderColor"), 1, true));
        pnlDetails.add(new JLabel("  Hoạt động gần đây", SwingConstants.LEFT), BorderLayout.NORTH);
        
        pnlRecentInvoices = new JPanel();
        pnlRecentInvoices.setLayout(new BoxLayout(pnlRecentInvoices, BoxLayout.Y_AXIS));
        pnlRecentInvoices.setOpaque(false);
        pnlDetails.add(new JScrollPane(pnlRecentInvoices), BorderLayout.CENTER);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.6;
        pnlContent.add(pnlDetails, gbc);

        add(pnlContent, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(UIManager.getColor("Table.background"));
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIManager.getColor("Component.borderColor"), 1, true),
            new EmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(Color.GRAY);
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color);
        
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        new SwingWorker<Map<String, Object>, Void>() {
            @Override
            protected Map<String, Object> doInBackground() throws Exception {
                Map<String, Object> data = new HashMap<>();
                try {
                    IThongKeDAO dao = Util.ClientContext.getThongKeDAO();
                    data.put("revenue", dao.getDoanhThuHomNay());
                    data.put("bookings", dao.getSoLuongCheckIn());
                    data.put("roomTypeRatio", dao.getTyLeLoaiPhongTheoThang(
                        java.time.LocalDate.now().getYear(), 
                        java.time.LocalDate.now().getMonthValue()
                    ));
                    // Add more as needed
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return data;
            }

            @Override
            protected void done() {
                try {
                    Map<String, Object> data = get();
                    if (data.containsKey("revenue")) {
                        lblTotalRevenue.setText(String.format("%,.0f VNĐ", (Double) data.get("revenue")));
                        lblBookingCount.setText(String.valueOf(data.get("bookings")));
                        
                        Map<String, Integer> ratio = (Map<String, Integer>) data.get("roomTypeRatio");
                        chartRoomType.clearData();
                        if (ratio != null) {
                            Color[] colors = {new Color(59, 130, 246), new Color(34, 197, 94), new Color(239, 68, 68), new Color(168, 85, 247)};
                            int i = 0;
                            for (Map.Entry<String, Integer> entry : ratio.entrySet()) {
                                chartRoomType.addData(entry.getKey(), entry.getValue(), colors[i % colors.length]);
                                i++;
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }
}
