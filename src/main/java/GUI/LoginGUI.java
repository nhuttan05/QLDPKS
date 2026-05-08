package GUI;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import Entity.NhanVien;
import Util.ClientContext;
import GUI.main.MainGUI;

public class LoginGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color C_DARK = new Color(0x085041);
    private static final Color C_MID = new Color(0x0F6E56);
    private static final Color C_ACCENT = new Color(0x1D9E75);
    private static final Color C_LIGHT = new Color(0x5DCAA5);
    private static final Color C_PALE = new Color(0xE1F5EE);

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblMessage, lblClock, lblDate, lblSession;
    private Timer clockTimer;
    private float gradientPhase = 0f;

    private JToggleButton pillManager, pillReception, pillMaintenance;
    private ButtonGroup roleGroup;

    private JLabel lblStatRooms, lblStatRevenue, lblStatPending, lblStatRating;

    public LoginGUI() {
        setTitle("Đăng Nhập — Gia Minh Hotel Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int w = (int) (screen.width * 0.65);
        int h = (int) (screen.height * 0.65);
        setSize(w, h);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildLeftPanel());
        root.add(buildRightPanel());
        setContentPane(root);

        new Timer(40, e -> {
            gradientPhase += 0.02f;
            root.repaint();
        }).start();

        startClock();
        loadLiveStats();
    }

    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int colorShift = (int) (Math.sin(gradientPhase) * 15);
                Color dynamicMid = new Color(C_MID.getRed() + colorShift, C_MID.getGreen(), C_MID.getBlue());

                GradientPaint gp = new GradientPaint(0, 0, C_DARK, getWidth(), getHeight(), dynamicMid);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel logo = new JLabel("🏨 GIA MINH HOTEL");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(C_LIGHT);

        JLabel title = new JLabel("<html>Chào mừng<br>trở lại!</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 46));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(20, 0, 10, 0));

        JLabel desc = new JLabel(
                "<html>Quản lý lưu trú, dịch vụ và nhân sự tập trung.<br>Đăng nhập để bắt đầu phiên làm việc của bạn.</html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setForeground(C_PALE);

        JPanel statsGrid = new JPanel(new GridLayout(2, 2, 15, 15));
        statsGrid.setOpaque(false);
        statsGrid.setBorder(new EmptyBorder(30, 0, 30, 0));

        lblStatRooms = new JLabel("--");
        lblStatRevenue = new JLabel("--");
        lblStatPending = new JLabel("--");
        lblStatRating = new JLabel("--");

        statsGrid.add(createGlassCard("Phòng đang ở", lblStatRooms));
        statsGrid.add(createGlassCard("Doanh thu (Ngày)", lblStatRevenue));
        statsGrid.add(createGlassCard("Đặt phòng chờ", lblStatPending));
        statsGrid.add(createGlassCard("Độ hài lòng", lblStatRating));

        lblClock = new JLabel("00:00:00");
        lblClock.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblClock.setForeground(Color.WHITE);

        lblDate = new JLabel("Thứ ---, 00/00/0000");
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDate.setForeground(C_LIGHT);

        lblSession = new JLabel("Phiên: --:--:--");
        lblSession.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSession.setForeground(C_PALE);
        lblSession.setBorder(new EmptyBorder(5, 0, 0, 0));

        content.add(logo);
        content.add(title);
        content.add(desc);
        content.add(statsGrid);
        content.add(Box.createVerticalGlue());
        content.add(lblClock);
        content.add(lblDate);
        content.add(lblSession);

        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JPanel createGlassCard(String title, JLabel valLabel) {
        JPanel card = new JPanel(new BorderLayout(0, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(255, 255, 255, 60));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(15, 20, 15, 20));

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valLabel.setForeground(Color.WHITE);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(C_PALE);

        card.add(valLabel, BorderLayout.CENTER);
        card.add(lblTitle, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 60, 0, 60);
        g.gridx = 0;
        g.weightx = 1;

        JLabel title = new JLabel("Xác thực nhân viên");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(30, 30, 30));

        JLabel sub = new JLabel("Vui lòng chọn vai trò và nhập thông tin định danh");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(Color.GRAY);

        g.gridy = 0;
        g.insets = new Insets(0, 60, 5, 60);
        p.add(title, g);
        g.gridy = 1;
        g.insets = new Insets(0, 60, 30, 60);
        p.add(sub, g);

        roleGroup = new ButtonGroup();
        pillManager = buildRolePill("Quản lý");
        pillReception = buildRolePill("Lễ tân");
        pillMaintenance = buildRolePill("Bảo trì");
        pillReception.setSelected(true);
        roleGroup.add(pillManager);
        roleGroup.add(pillReception);
        roleGroup.add(pillMaintenance);

        JPanel pills = new JPanel(new GridLayout(1, 3, 10, 0));
        pills.setOpaque(false);
        pills.add(pillManager);
        pills.add(pillReception);
        pills.add(pillMaintenance);
        g.gridy = 2;
        g.insets = new Insets(0, 60, 25, 60);
        p.add(pills, g);

        txtUsername = new JTextField();
        txtUsername.setPreferredSize(new Dimension(0, 50));
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mã định danh (VD: NV001)");
        txtUsername.putClientProperty(FlatClientProperties.STYLE, "arc: 15; margin: 0, 15, 0, 15; focusColor: #1D9E75");
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        g.gridy = 3;
        g.insets = new Insets(0, 60, 20, 60);
        p.add(txtUsername, g);

        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(0, 50));
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mật khẩu truy cập");
        txtPassword.putClientProperty(FlatClientProperties.STYLE,
                "arc: 15; margin: 0, 15, 0, 15; showRevealButton: true; focusColor: #1D9E75");
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        g.gridy = 4;
        g.insets = new Insets(0, 60, 30, 60);
        p.add(txtPassword, g);

        btnLogin = new JButton("VÀO HỆ THỐNG") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? (getModel().isRollover() ? C_MID : C_ACCENT) : Color.LIGHT_GRAY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnLogin.setPreferredSize(new Dimension(0, 50));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        g.gridy = 5;
        g.insets = new Insets(0, 60, 15, 60);
        p.add(btnLogin, g);

        lblMessage = new JLabel(" ", SwingConstants.CENTER);
        lblMessage.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMessage.setForeground(new Color(0xD32F2F));
        g.gridy = 6;
        g.insets = new Insets(0, 60, 10, 60);
        p.add(lblMessage, g);

        JLabel lblForgot = new JLabel("Bạn quên mật khẩu? Khôi phục ngay", SwingConstants.CENTER);
        lblForgot.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblForgot.setForeground(C_MID);
        lblForgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblForgot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new GUI.dialogs.ForgotPasswordDialog(LoginGUI.this).setVisible(true);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                lblForgot.setText("<html><u>Bạn quên mật khẩu? Khôi phục ngay</u></html>");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                lblForgot.setText("Bạn quên mật khẩu? Khôi phục ngay");
            }
        });
        g.gridy = 7;
        g.insets = new Insets(10, 60, 0, 60);
        p.add(lblForgot, g);

        btnLogin.addActionListener(e -> handleLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocus());
        txtPassword.addActionListener(e -> handleLogin());

        return p;
    }

    private JToggleButton buildRolePill(String text) {
        JToggleButton btn = new JToggleButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(C_PALE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(C_ACCENT);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                } else {
                    g2.setColor(new Color(0xF5F5F5));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(new Color(0xE0E0E0));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setPreferredSize(new Dimension(0, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(C_DARK);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void startClock() {
        String[] days = { "Chủ nhật", "Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy" };
        clockTimer = new Timer(1000, e -> {
            LocalDateTime now = LocalDateTime.now();
            lblClock.setText(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            int dow = now.getDayOfWeek().getValue() % 7;
            lblDate.setText(days[dow] + ", " + now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            lblSession.setText("Phiên làm việc: " + now.format(DateTimeFormatter.ofPattern("HH:mm · dd/MM")));
        });
        clockTimer.start();
    }

    private void loadLiveStats() {
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                int occupied = ClientContext.getPhongDAO().getTinhTrangPhong().getOrDefault("Đang sử dụng", 0);
                double rev = ClientContext.getHoaDonDAO().getDoanhThuNgay(java.time.LocalDate.now());
                int pending = ClientContext.getPhieuDatPhongDAO().getOverdueBookings().size();
                return new Object[] { occupied, rev, pending, "98%" };
            }

            @Override
            protected void done() {
                try {
                    Object[] s = get();
                    lblStatRooms.setText(String.valueOf(s[0]));
                    lblStatRevenue.setText(String.format("%,.1fM", (double) s[1] / 1_000_000.0));
                    lblStatPending.setText(String.valueOf(s[2]));
                    lblStatRating.setText((String) s[3]);
                } catch (Exception e) {
                    lblStatRooms.setText("N/A");
                }
            }
        }.execute();
    }

    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            lblMessage.setText("⚠ Vui lòng nhập đầy đủ thông tin!");
            lblMessage.setForeground(new Color(0xD32F2F));
            return;
        }

        lblMessage.setText("⏳ Đang xác thực...");
        lblMessage.setForeground(new Color(0x1565C0));
        btnLogin.setEnabled(false);

        new SwingWorker<NhanVien, Void>() {
            @Override
            protected NhanVien doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().kiemTraDangNhap(user, pass);
            }

            @Override
            protected void done() {
                try {
                    NhanVien nv = get();
                    if (nv != null) {
                        clockTimer.stop();
                        dispose();
                        new MainGUI(nv).setVisible(true);
                    } else {
                        lblMessage.setText("✖ Sai mã nhân viên hoặc mật khẩu!");
                        lblMessage.setForeground(new Color(0xD32F2F));
                        txtPassword.setText("");
                        txtPassword.requestFocus();
                        btnLogin.setEnabled(true);
                    }
                } catch (Exception e) {
                    lblMessage.setText("⚡ Lỗi kết nối Server RMI!");
                    lblMessage.setForeground(new Color(0xD32F2F));
                    btnLogin.setEnabled(true);
                }
            }
        }.execute();
    }

    public static void main(String[] args) {
        FlatLaf.setup(new com.formdev.flatlaf.FlatLightLaf());
        SwingUtilities.invokeLater(() -> new LoginGUI().setVisible(true));
    }
}