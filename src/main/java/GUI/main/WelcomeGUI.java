package GUI.main;

import javax.swing.*;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;
import java.util.Random;

public class WelcomeGUI extends JWindow {
    private static final long serialVersionUID = 1L;
    private JProgressBar progressBar;
    private JLabel lblStatus, lblTip;
    private Timer animationTimer;
    private float animationPhase = 0f;

    private final Color COLOR_BG = new Color(240, 248, 245);

    private final String[] tips = {
            "💡 Mẹo: Nhấn F5 để làm mới danh sách phòng.",
            "💡 Mẹo: Kiểm tra kỹ CCCD/Passport khi Check-in.",
            "💡 Mẹo: Dọn dẹp dữ liệu rác hàng tháng.",
            "😊 Hãy luôn cười tươi khi khách hàng bước vào!",
            "🔑 Bấm 'Quên mật khẩu' nếu bạn không nhớ tài khoản.",
            "⚡ Phần mềm chạy tốt nhất ở độ phân giải 1920x1080.",
            "🏨 Khách sạn Gia Minh - Nơi cảm xúc thăng hoa."
    };

    public WelcomeGUI() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize((int) (screenSize.width * 0.6), (int) (screenSize.height * 0.6));
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 40, 40));

        initUI();
        startBackgroundAnimation();
    }

    private void initUI() {
        JPanel contentPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(COLOR_BG);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                int yOffset1 = (int) (Math.sin(animationPhase) * 30);
                int xOffset2 = (int) (Math.cos(animationPhase * 0.8) * 40);

                RadialGradientPaint rgp1 = new RadialGradientPaint(
                        new Point(100, 100 + yOffset1), 200,
                        new float[] { 0f, 1f }, new Color[] { new Color(0, 200, 130, 40), new Color(0, 200, 130, 0) });
                g2d.setPaint(rgp1);
                g2d.fillOval(-100, -100 + yOffset1, 400, 400);

                RadialGradientPaint rgp2 = new RadialGradientPaint(
                        new Point(getWidth() - 100 + xOffset2, getHeight() - 100), 250,
                        new float[] { 0f, 1f },
                        new Color[] { new Color(50, 150, 250, 30), new Color(50, 150, 250, 0) });
                g2d.setPaint(rgp2);
                g2d.fillOval(getWidth() - 300 + xOffset2, getHeight() - 350, 500, 500);

                Path2D curve = new Path2D.Double();
                curve.moveTo(0, getHeight());
                curve.curveTo(getWidth() * 0.3, getHeight() - 80, getWidth() * 0.7, getHeight() - 20, getWidth(),
                        getHeight() - 100);
                curve.lineTo(getWidth(), getHeight());
                curve.closePath();

                GradientPaint gp = new GradientPaint(0, getHeight() - 100, new Color(20, 160, 120, 200), getWidth(),
                        getHeight(), new Color(0, 100, 70, 220));
                g2d.setPaint(gp);
                g2d.fill(curve);

                g2d.setColor(new Color(200, 200, 200, 100));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 40, 40);

                g2d.dispose();
            }
        };
        contentPane.setLayout(null);
        setContentPane(contentPane);

        int w = getWidth();
        int h = getHeight();

        JLabel lblLogo = new JLabel("🏨", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 70));
        lblLogo.setBounds(0, h / 2 - 160, w, 80);
        contentPane.add(lblLogo);

        JLabel lblTitle = new JLabel("KHÁCH SẠN GIA MINH", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 38));
        lblTitle.setForeground(new Color(15, 80, 60));
        lblTitle.setBounds(0, h / 2 - 60, w, 50);
        contentPane.add(lblTitle);

        JLabel lblSubTitle = new JLabel("HỆ THỐNG QUẢN LÝ DỊCH VỤ LƯU TRÚ", SwingConstants.CENTER);
        Font subtitleFont = new Font("Segoe UI", Font.PLAIN, 16);
        Map<TextAttribute, Object> attributes = (Map<TextAttribute, Object>) subtitleFont.getAttributes();
        attributes.put(TextAttribute.TRACKING, 0.2);
        lblSubTitle.setFont(subtitleFont.deriveFont(attributes));
        lblSubTitle.setForeground(new Color(100, 120, 110));
        lblSubTitle.setBounds(0, h / 2, w, 30);
        contentPane.add(lblSubTitle);

        lblTip = new JLabel(
                "<html><div style='text-align: center;'>" + tips[new Random().nextInt(tips.length)] + "</div></html>",
                SwingConstants.CENTER);
        lblTip.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblTip.setForeground(new Color(120, 120, 120));
        lblTip.setBounds(w / 4, h / 2 + 60, w / 2, 40);
        contentPane.add(lblTip);

        lblStatus = new JLabel("Đang khởi tạo kết nối...");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(Color.WHITE);
        lblStatus.setBounds(w / 8, h - 80, 400, 20);
        contentPane.add(lblStatus);

        JLabel lblVersion = new JLabel("Version 3.5.0 Pro");
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblVersion.setForeground(Color.WHITE);
        lblVersion.setHorizontalAlignment(SwingConstants.RIGHT);
        lblVersion.setBounds(w - w / 8 - 120, h - 80, 115, 20);
        contentPane.add(lblVersion);

        progressBar = new JProgressBar();
        progressBar.setBounds(w / 8, h - 55, 3 * w / 4, 12);
        progressBar.setBorderPainted(false);
        progressBar.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = (int) (c.getWidth() * progressBar.getPercentComplete());
                g2d.setColor(new Color(255, 255, 255, 50));
                g2d.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                GradientPaint fillGlow = new GradientPaint(0, 0, new Color(80, 240, 180), width, 0,
                        new Color(0, 255, 150));
                g2d.setPaint(fillGlow);
                g2d.fillRoundRect(0, 0, width, c.getHeight(), 12, 12);
            }
        });
        contentPane.add(progressBar);
    }

    private void startBackgroundAnimation() {
        animationTimer = new Timer(30, e -> {
            animationPhase += 0.05f;
            getContentPane().repaint();
        });
        animationTimer.start();
    }

    public void updateProgress(int value, String message) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(value);
            if (message != null)
                lblStatus.setText(message);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WelcomeGUI gui = new WelcomeGUI();
            gui.setVisible(true);
            new Thread(() -> {
                try {
                    for (int i = 0; i <= 100; i++) {
                        if (i < 30)
                            Thread.sleep(50);
                        else if (i < 70)
                            Thread.sleep(20);
                        else
                            Thread.sleep(60);

                        String msg = (i < 50) ? "Đang tải tài nguyên hệ thống..." : "Đang đồng bộ dữ liệu...";
                        if (i == 100)
                            msg = "Hoàn tất! Đang mở ứng dụng.";
                        gui.updateProgress(i, msg + " (" + i + "%)");
                    }
                    Thread.sleep(500);
                    if (gui.animationTimer != null)
                        gui.animationTimer.stop();
                    gui.dispose();
                } catch (Exception ignored) {
                }
            }).start();
        });
    }
}