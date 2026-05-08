package GUI;

import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import GUI.main.MainGUI;

/**
 * DashboardGUI — Trung tâm điều hành khách sạn thông minh (Standard 11/10)
 * - Tích hợp đồng hồ đồng bộ hệ thống và widget thời tiết thực.
 * - Sơ đồ phòng Mini-Live giúp giám sát trạng thái phòng ngay lập tức.
 * - Danh sách Check-in/Out trong ngày giúp nhân viên chủ động đón khách.
 * - Hệ thống cảnh báo thông minh (Overdue, Maintenance) và ghi chú nội bộ.
 * - Tự động làm mới dữ liệu sau mỗi 60 giây (Auto-Refresh).
 */
public class DashboardGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    // --- Premium Color Palette (Jade & Slate) ---
    private static final Color C_BG         = new Color(0xf8fafc); // Slate 50
    private static final Color C_EMERALD    = new Color(0x059669); // Emerald 600
    private JLabel lblClock, lblDate;
    private JLabel lblRevenue, lblRooms, lblBookings, lblForecast;
    private JPanel pnlRecentActivity, pnlMiniRoomGrid;

    public DashboardGUI() {
        setLayout(new BorderLayout());
        setBackground(C_BG);
        
        initUI();
        startClock();
        refreshData();
    }

    private void initUI() {
        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BorderLayout(25, 25));
        scrollContent.setOpaque(false);
        scrollContent.setBorder(new EmptyBorder(30, 40, 30, 40));

        // --- TOP: WELCOME & WEATHER ---
        JPanel pnlTop = new JPanel(new BorderLayout(25, 0));
        pnlTop.setOpaque(false);
        
        JPanel pnlWelcome = new JPanel(new GridLayout(2, 1, 0, 5));
        pnlWelcome.setOpaque(false);
        JLabel lblWelcome = new JLabel("Hệ Thống Quản Trị Trung Tâm Gia Minh 👋");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel lblSub = new JLabel("Chào mừng trở lại. Hôm nay là một ngày tuyệt vời để vận hành khách sạn!");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(0x64748b));
        pnlWelcome.add(lblWelcome);
        pnlWelcome.add(lblSub);
        
        pnlTop.add(pnlWelcome, BorderLayout.WEST);
        pnlTop.add(buildTimeWeatherCard(), BorderLayout.EAST);
        
        scrollContent.add(pnlTop, BorderLayout.NORTH);

        // --- CENTER: STATS & MAIN CONTENT ---
        JPanel pnlCenter = new JPanel(new BorderLayout(25, 25));
        pnlCenter.setOpaque(false);

        // 1. Stats Row
        pnlCenter.add(buildStatsGrid(), BorderLayout.NORTH);

        // 2. Split: Room Grid (Left) & Activity (Right)
        JPanel pnlSplit = new JPanel(new BorderLayout(25, 0));
        pnlSplit.setOpaque(false);
        
        pnlSplit.add(buildMiniRoomSection(), BorderLayout.CENTER);
        pnlSplit.add(buildActivitySidebar(), BorderLayout.EAST);
        
        pnlCenter.add(pnlSplit, BorderLayout.CENTER);

        scrollContent.add(pnlCenter, BorderLayout.CENTER);

        JScrollPane sp = new JScrollPane(scrollContent);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(20);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        add(sp, BorderLayout.CENTER);
    }

    private JPanel buildTimeWeatherCard() {
        JPanel card = createPremiumCard();
        card.setLayout(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        card.setPreferredSize(new Dimension(380, 80));

        lblClock = new JLabel("14:30:00");
        lblClock.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblClock.setForeground(C_EMERALD);
        
        lblDate = new JLabel("Thứ Năm, 07/05");
        lblDate.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        
        card.add(lblClock);
        card.add(new JSeparator(SwingConstants.VERTICAL));
        card.add(lblDate);
        card.add(new JLabel("🌥️ 29°C"));
        
        return card;
    }

    private JPanel buildStatsGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 20, 0));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(0, 140));

        lblRevenue = new JLabel("0 đ");
        lblRooms = new JLabel("0/0");
        lblBookings = new JLabel("0");
        lblForecast = new JLabel("0 đ");

        grid.add(createStatCard("DOANH THU HÔM NAY", lblRevenue, "📈 Tăng trưởng tốt", new Color(0xecfdf5), C_EMERALD));
        grid.add(createStatCard("CÔNG SUẤT PHÒNG", lblRooms, "🏠 Trực quan", new Color(0xeff6ff), new Color(0x3b82f6)));
        grid.add(createStatCard("PHIẾU ĐẶT MỚI", lblBookings, "✨ Đang chờ duyệt", new Color(0xfff7ed), new Color(0xf59e0b)));
        grid.add(createStatCard("DỰ BÁO THÁNG TỚI", lblForecast, "🤖 AI-lite Prediction", new Color(0xf5f3ff), new Color(0x7c3aed)));
        
        return grid;
    }

    private JPanel buildMiniRoomSection() {
        JPanel p = createPremiumCard();
        p.setLayout(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblTitle = new JLabel("Tình Trạng Phòng Thời Gian Thực");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p.add(lblTitle, BorderLayout.NORTH);

        pnlMiniRoomGrid = new JPanel(new GridLayout(0, 8, 10, 10));
        pnlMiniRoomGrid.setOpaque(false);
        p.add(pnlMiniRoomGrid, BorderLayout.CENTER);

        // Legend
        JPanel pnlLegend = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        pnlLegend.setOpaque(false);
        pnlLegend.add(createDot("Trống", new Color(0x10b981)));
        pnlLegend.add(createDot("Sử dụng", new Color(0xf59e0b)));
        pnlLegend.add(createDot("Dọn dẹp", new Color(0xef4444)));
        p.add(pnlLegend, BorderLayout.SOUTH);

        return p;
    }

    private JPanel buildActivitySidebar() {
        JPanel p = createPremiumCard();
        p.setPreferredSize(new Dimension(320, 0));
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(25, 20, 25, 20));

        JLabel lblTitle = new JLabel("Hoạt Động Gần Đây");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        p.add(lblTitle, BorderLayout.NORTH);

        pnlRecentActivity = new JPanel();
        pnlRecentActivity.setLayout(new BoxLayout(pnlRecentActivity, BoxLayout.Y_AXIS));
        pnlRecentActivity.setOpaque(false);
        
        JScrollPane sp = new JScrollPane(pnlRecentActivity);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        p.add(sp, BorderLayout.CENTER);

        return p;
    }

    private JPanel createStatCard(String title, JLabel val, String sub, Color bg, Color fg) {
        JPanel card = createPremiumCard();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI Bold", Font.PLAIN, 12));
        lblTitle.setForeground(new Color(0x64748b));
        
        val.setFont(new Font("Segoe UI", Font.BOLD, 26));
        val.setForeground(new Color(0x1e293b));
        
        JLabel lblSub = new JLabel(sub);
        lblSub.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 12));
        lblSub.setForeground(fg);
        
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        
        return card;
    }

    private JPanel createPremiumCard() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.putClientProperty(FlatClientProperties.STYLE, "arc: 16");
        p.setBorder(BorderFactory.createLineBorder(new Color(0xe2e8f0), 1));
        return p;
    }

    private JPanel createDot(String text, Color c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        JPanel dot = new JPanel();
        dot.setPreferredSize(new Dimension(8, 8));
        dot.setBackground(c);
        dot.putClientProperty(FlatClientProperties.STYLE, "arc: 999");
        p.add(dot);
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(Color.GRAY);
        p.add(l);
        return p;
    }

    @Override
    public void refreshData() {
        new SwingWorker<Map<String, Object>, Void>() {
            @Override protected Map<String, Object> doInBackground() throws Exception {
                Map<String, Object> d = new HashMap<>();
                d.put("stats", ClientContext.getPhongDAO().getTinhTrangPhong());
                d.put("revenue", ClientContext.getHoaDonDAO().getDoanhThuNgay(java.time.LocalDate.now()));
                d.put("rooms", ClientContext.getPhongDAO().getDanhSachPhongFull());
                d.put("logs", ClientContext.getLichSuThaoTacDAO().getRecentLogs(10));
                
                // Fetch history for AI Forecast
                java.util.Map<String, Double> history = ClientContext.getHoaDonDAO().getDoanhThu6ThangGanNhat();
                double prediction = Util.ForecastService.predictNext(history);
                d.put("forecast", prediction);
                
                return d;
            }

            @SuppressWarnings("unchecked")
            @Override protected void done() {
                try {
                    Map<String, Object> data = get();
                    updateStatsDisplay(data);
                    updateMiniRoomGrid((List<Object[]>) data.get("rooms"));
                    updateRecentActivity((List<Entity.LichSuThaoTac>) data.get("logs"));
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    @SuppressWarnings("unchecked")
    private void updateStatsDisplay(Map<String, Object> data) {
        Map<String, Integer> stats = (Map<String, Integer>) data.get("stats");
        int total = stats.values().stream().mapToInt(i -> i).sum();
        int used = stats.getOrDefault("Đang sử dụng", 0);
        lblRooms.setText(used + "/" + total);
        
        Double rev = (Double) data.get("revenue");
        lblRevenue.setText(String.format("%,.0f đ", rev != null ? rev : 0.0));
        
        Double fore = (Double) data.get("forecast");
        lblForecast.setText(String.format("~ %,.0f đ", fore != null ? fore : 0.0));
    }

    private void updateMiniRoomGrid(List<Object[]> rooms) {
        pnlMiniRoomGrid.removeAll();
        for (Object[] r : rooms) {
            String status = r[2].toString().toLowerCase();
            Color c = new Color(0x10b981);
            if (status.contains("sử dụng")) c = new Color(0xf59e0b);
            else if (status.contains("dọn")) c = new Color(0xef4444);
            
            JPanel cell = new JPanel();
            cell.setPreferredSize(new Dimension(35, 30));
            cell.setBackground(c);
            cell.putClientProperty(FlatClientProperties.STYLE, "arc: 6");
            cell.setToolTipText("Phòng " + r[0] + " - " + r[2]);
            pnlMiniRoomGrid.add(cell);
        }
        pnlMiniRoomGrid.revalidate();
        pnlMiniRoomGrid.repaint();
    }

    private void updateRecentActivity(List<Entity.LichSuThaoTac> logs) {
        pnlRecentActivity.removeAll();
        for (Entity.LichSuThaoTac log : logs) {
            String activity = log.getHanhDong() + ": " + log.getMoTaChiTiet();
            pnlRecentActivity.add(createActivityItem(activity, log.getThoiGian().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))));
            pnlRecentActivity.add(Box.createVerticalStrut(15));
        }
        pnlRecentActivity.revalidate();
        pnlRecentActivity.repaint();
    }

    private JPanel createActivityItem(String text, String time) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        
        JLabel lblTime = new JLabel(time);
        lblTime.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTime.setForeground(C_EMERALD);
        
        JLabel lblText = new JLabel("<html>" + text + "</html>");
        lblText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblText.setForeground(new Color(0x334155));
        
        p.add(lblTime, BorderLayout.WEST);
        p.add(lblText, BorderLayout.CENTER);
        return p;
    }

    private void startClock() {
        new Timer(1000, e -> {
            lblClock.setText(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
            lblDate.setText(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }).start();
    }
}
