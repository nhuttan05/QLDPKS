package GUI.main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import GUI.LoginGUI;
import ConnectDB.DatabaseConnection;
import java.util.logging.Level;
import java.util.logging.Logger;

// ═══════════════════════════════════════════════════════════════
//  ApplicationLauncher — Entry point của ứng dụng
// ═══════════════════════════════════════════════════════════════
public class ApplicationLauncher {
    private static final Logger LOGGER = Logger.getLogger(ApplicationLauncher.class.getName());

    public static void main(String[] args) {
        // Tắt scaling mặc định của HiDPI để giao diện rõ nét hơn
        System.setProperty("sun.java2d.uiScale", "1");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Không thể thiết lập System LookAndFeel.", e);
        }
        SwingUtilities.invokeLater(() -> {
            SplashFrame splash = new SplashFrame();
            splash.setVisible(true);
            splash.startLoading();
        });
    }
}

// ═══════════════════════════════════════════════════════════════
//  SplashConfig — Hằng số cấu hình giao diện (tránh Hardcode)
// ═══════════════════════════════════════════════════════════════
class SplashConfig {
    // Kích thước cửa sổ
    static final int WINDOW_WIDTH  = 700;
    static final int WINDOW_HEIGHT = 420;
    static final int CORNER_RADIUS = 24;

    // Bảng màu Dark Theme
    static final Color BG_TOP          = new Color(0x0D1B2A);   // Xanh đen đậm
    static final Color BG_BOTTOM       = new Color(0x1A3A2A);   // Xanh lá đậm
    static final Color THEME_COLOR     = new Color(0x00E676);   // Xanh lá neon
    static final Color THEME_DARK      = new Color(0x00B365);   // Xanh lá đậm hơn
    static final Color ACCENT_COLOR    = new Color(0x64FFDA);   // Teal sáng
    static final Color BORDER_COLOR    = new Color(0x00E676, false); // viền glow
    static final Color TEXT_PRIMARY    = new Color(0xECEFF1);   // Trắng nhạt
    static final Color TEXT_SECONDARY  = new Color(0x90A4AE);   // Xám xanh
    static final Color PROGRESS_TRACK  = new Color(0x263238);   // Nền thanh tiến trình
    static final Color PARTICLE_COLOR  = new Color(0x00E676);   // Màu hạt

    // Nội dung văn bản
    static final String TITLE     = "KHÁCH SẠN GIA MINH";
    static final String SUB_TITLE = "Hệ thống quản lý chuyên nghiệp";
    static final String VERSION   = "Phiên bản 1.0.0  •  © 2025 Nhóm 5";

    // Logo
    static final int ICON_SIZE = 110;

    // Tự động thử lại kết nối DB
    static final int DB_RETRY_COUNT    = 2;
    static final int DB_RETRY_DELAY_MS = 1500;
}

// ═══════════════════════════════════════════════════════════════
//  Particle — Hạt trang trí nền chuyển động
// ═══════════════════════════════════════════════════════════════
class Particle {
    float x, y, vx, vy, radius, alpha;

    Particle(int maxW, int maxH) {
        Random rnd = new Random();
        x      = rnd.nextInt(maxW);
        y      = rnd.nextInt(maxH);
        vx     = (rnd.nextFloat() - 0.5f) * 0.6f;
        vy     = (rnd.nextFloat() - 0.5f) * 0.6f;
        radius = 1.5f + rnd.nextFloat() * 2.5f;
        alpha  = 0.15f + rnd.nextFloat() * 0.4f;
    }

    void update(int maxW, int maxH) {
        x += vx;
        y += vy;
        if (x < 0 || x > maxW) vx = -vx;
        if (y < 0 || y > maxH) vy = -vy;
    }
}

// ═══════════════════════════════════════════════════════════════
//  SplashFrame — Khung cửa sổ Splash Screen
// ═══════════════════════════════════════════════════════════════
class SplashFrame extends JFrame {
    private volatile int    progress   = 0;
    private volatile String statusText = "Đang khởi động...";
    private volatile boolean isError   = false;

    private SplashPanel splashPanel;

    public SplashFrame() {
        setUndecorated(true);
        setSize(SplashConfig.WINDOW_WIDTH, SplashConfig.WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));
        setShape(new RoundRectangle2D.Double(
                0, 0,
                SplashConfig.WINDOW_WIDTH, SplashConfig.WINDOW_HEIGHT,
                SplashConfig.CORNER_RADIUS, SplashConfig.CORNER_RADIUS));

        splashPanel = new SplashPanel(this);
        setContentPane(splashPanel);
    }

    // ── Getters cho SplashPanel ──────────────────────────────────
    int     getProgress()   { return progress; }
    String  getStatusText() { return statusText; }
    boolean isError()       { return isError; }

    // ── Khởi động quá trình tải ──────────────────────────────────
    void startLoading() {
        splashPanel.startAnimationTimer();

        SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {

                // Bước 1 — Khởi tạo môi trường
                publish(new Object[]{"Đang thiết lập môi trường...", 5});
                Thread.sleep(300);

                // Bước 2 — Kết nối cơ sở dữ liệu (có cơ chế retry)
                publish(new Object[]{"Đang kết nối cơ sở dữ liệu...", 20});
                connectWithRetry();

                // Bước 3 — Tải cấu hình hệ thống
                publish(new Object[]{"Đang tải cấu hình hệ thống...", 45});
                Thread.sleep(350);

                // Bước 4 — Khởi tạo các module nghiệp vụ
                publish(new Object[]{"Đang tải module nghiệp vụ...", 65});
                Thread.sleep(300);

                // Bước 5 — Khởi tạo giao diện người dùng
                publish(new Object[]{"Đang tải giao diện người dùng...", 85});
                Thread.sleep(350);

                // Bước 6 — Hoàn tất
                publish(new Object[]{"Hoàn tất — Chào mừng đến Gia Minh!", 100});
                Thread.sleep(600);

                return null;
            }

            /** Thử kết nối DB, tự động retry khi thất bại */
            private void connectWithRetry() throws Exception {
                Exception lastException = null;
                for (int attempt = 1; attempt <= SplashConfig.DB_RETRY_COUNT + 1; attempt++) {
                    try (Connection conn = DatabaseConnection.getConnection()) {
                        if (conn != null && conn.isValid(3)) return; // ✅ Thành công
                    } catch (SQLException e) {
                        lastException = e;
                        if (attempt <= SplashConfig.DB_RETRY_COUNT) {
                            publish(new Object[]{
                                "Thử lại kết nối... (lần " + attempt + "/" + SplashConfig.DB_RETRY_COUNT + ")",
                                20
                            });
                            Thread.sleep(SplashConfig.DB_RETRY_DELAY_MS);
                        }
                    }
                }
                // Đã hết lần thử — ném lỗi rõ ràng
                throw new Exception(
                    "Không thể kết nối cơ sở dữ liệu sau " + (SplashConfig.DB_RETRY_COUNT + 1) + " lần thử.\n"
                    + (lastException != null ? lastException.getMessage() : "")
                    + "\n\nVui lòng kiểm tra file db.properties và đảm bảo MariaDB đang chạy.",
                    lastException);
            }

            @Override
            protected void process(List<Object[]> chunks) {
                Object[] latest = chunks.get(chunks.size() - 1);
                statusText = (String) latest[0];
                progress   = (Integer) latest[1];
                repaint();
            }

            @Override
            protected void done() {
                try {
                    get(); // Bắt exception từ doInBackground
                    splashPanel.stopAnimationTimer();
                    dispose();
                    SwingUtilities.invokeLater(() -> new LoginGUI().setVisible(true));
                } catch (Exception e) {
                    isError = true;
                    statusText = "Lỗi khởi động!";
                    repaint();
                    splashPanel.stopAnimationTimer();

                    // Tạo dialog lỗi đẹp hơn dialog mặc định
                    JTextArea ta = new JTextArea(e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
                    ta.setEditable(false);
                    ta.setWrapStyleWord(true);
                    ta.setLineWrap(true);
                    ta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    ta.setPreferredSize(new Dimension(480, 120));

                    JOptionPane.showMessageDialog(SplashFrame.this,
                        new Object[]{
                            "<html><b style='color:#D32F2F;font-size:14px'>⚠ Lỗi Khởi Động</b></html>",
                            ta
                        },
                        "Lỗi Khởi Động", JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            }
        };
        worker.execute();
    }
}

// ═══════════════════════════════════════════════════════════════
//  SplashPanel — Nơi vẽ toàn bộ giao diện Splash Screen
// ═══════════════════════════════════════════════════════════════
class SplashPanel extends JPanel {

    private final SplashFrame parentFrame;

    // ── Animation state ──────────────────────────────────────────
    private Timer       animTimer;
    private float       fadeAlpha      = 0f;   // Fade-in tổng thể (0.0 → 1.0)
    private float       pulseScale     = 1.0f; // Đập nhịp logo
    private boolean     pulseGrow      = true;
    private int         shimmerOffset  = 0;    // Hiệu ứng lướt sáng thanh tiến trình
    private final List<Particle> particles = new ArrayList<>();

    // ── Cache ảnh để tránh load lại nhiều lần ───────────────────
    private Image        logoImage;
    private boolean      logoChecked = false;

    SplashPanel(SplashFrame parentFrame) {
        this.parentFrame = parentFrame;
        setOpaque(false);
        initParticles();
    }

    // ── Khởi tạo hạt nền ────────────────────────────────────────
    private void initParticles() {
        for (int i = 0; i < 40; i++) {
            particles.add(new Particle(SplashConfig.WINDOW_WIDTH, SplashConfig.WINDOW_HEIGHT));
        }
    }

    // ── Bật timer animation (60fps) ─────────────────────────────
    void startAnimationTimer() {
        animTimer = new Timer(16, (ActionEvent e) -> {
            // Fade-in
            if (fadeAlpha < 1f) fadeAlpha = Math.min(1f, fadeAlpha + 0.025f);

            // Pulse logo
            if (pulseGrow) { pulseScale += 0.003f; if (pulseScale >= 1.06f) pulseGrow = false; }
            else           { pulseScale -= 0.003f; if (pulseScale <= 0.94f) pulseGrow = true;  }

            // Shimmer trên progress bar
            shimmerOffset = (shimmerOffset + 3) % (SplashConfig.WINDOW_WIDTH + 200);

            // Cập nhật vị trí hạt
            for (Particle p : particles) {
                p.update(SplashConfig.WINDOW_WIDTH, SplashConfig.WINDOW_HEIGHT);
            }
            repaint();
        });
        animTimer.start();
    }

    void stopAnimationTimer() {
        if (animTimer != null) animTimer.stop();
    }

    // ══════════════════════════════════════════════════════════════
    //  PAINT COMPONENT — Điểm vẽ chính
    // ══════════════════════════════════════════════════════════════
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        applyHints(g2);

        int w = getWidth(), h = getHeight();

        // 1. Nền gradient dark
        drawBackground(g2, w, h);

        // 2. Lớp hạt nổi (particles)
        drawParticles(g2);

        // 3. Glow viền
        drawBorder(g2, w, h);

        // Áp dụng fade-in cho tất cả nội dung còn lại
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeAlpha));

        // 4. Logo (với pulse)
        drawLogo(g2, w, h);

        // 5. Tiêu đề & phụ đề
        drawText(g2, w, h);

        // 6. Progress bar & trạng thái
        drawProgressBar(g2, w, h);

        // 7. Dòng phiên bản & bản quyền
        drawVersion(g2, w, h);

        g2.dispose();
    }

    // ── Bật hints tăng chất lượng vẽ ───────────────────────────
    private void applyHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,        RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,   RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,           RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,       RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }

    // ── Nền gradient hai chiều ───────────────────────────────────
    private void drawBackground(Graphics2D g2, int w, int h) {
        GradientPaint grad = new GradientPaint(
                0, 0, SplashConfig.BG_TOP,
                w, h, SplashConfig.BG_BOTTOM);
        g2.setPaint(grad);
        g2.fillRoundRect(0, 0, w, h, SplashConfig.CORNER_RADIUS, SplashConfig.CORNER_RADIUS);
    }

    // ── Hạt nổi trang trí ───────────────────────────────────────
    private void drawParticles(Graphics2D g2) {
        for (Particle p : particles) {
            Color c = new Color(
                    SplashConfig.PARTICLE_COLOR.getRed(),
                    SplashConfig.PARTICLE_COLOR.getGreen(),
                    SplashConfig.PARTICLE_COLOR.getBlue(),
                    (int)(p.alpha * 255 * fadeAlpha));
            g2.setColor(c);
            g2.fillOval((int)(p.x - p.radius), (int)(p.y - p.radius),
                        (int)(p.radius * 2),    (int)(p.radius * 2));
        }
    }

    // ── Viền glow mờ ─────────────────────────────────────────────
    private void drawBorder(Graphics2D g2, int w, int h) {
        // Glow ngoài
        for (int i = 4; i >= 1; i--) {
            float alpha = 0.06f * i;
            g2.setColor(new Color(
                    SplashConfig.THEME_COLOR.getRed(),
                    SplashConfig.THEME_COLOR.getGreen(),
                    SplashConfig.THEME_COLOR.getBlue(),
                    (int)(alpha * 255)));
            g2.setStroke(new BasicStroke(i * 2f));
            g2.drawRoundRect(i, i, w - i * 2, h - i * 2,
                    SplashConfig.CORNER_RADIUS, SplashConfig.CORNER_RADIUS);
        }
        // Viền chính
        g2.setColor(new Color(SplashConfig.THEME_COLOR.getRed(),
                SplashConfig.THEME_COLOR.getGreen(),
                SplashConfig.THEME_COLOR.getBlue(), 180));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(1, 1, w - 2, h - 2, SplashConfig.CORNER_RADIUS, SplashConfig.CORNER_RADIUS);
    }

    // ── Vẽ Logo với hiệu ứng pulse ──────────────────────────────
    private void drawLogo(Graphics2D g2, int w, int h) {
        int logoY = 38;
        int cx = w / 2;
        int cy = logoY + SplashConfig.ICON_SIZE / 2;

        // Hào quang (glow vòng tròn) đằng sau logo
        int glowRadius = (int)(SplashConfig.ICON_SIZE * 0.65 * pulseScale);
        RadialGradientPaint glow = new RadialGradientPaint(
                cx, cy, glowRadius,
                new float[]{0f, 1f},
                new Color[]{new Color(0, 230, 118, 55), new Color(0, 230, 118, 0)});
        g2.setPaint(glow);
        g2.fillOval(cx - glowRadius, cy - glowRadius, glowRadius * 2, glowRadius * 2);

        // Tải logo (chỉ 1 lần)
        if (!logoChecked) {
            URL url = getClass().getResource("/icons/logo.png");
            if (url != null) logoImage = new ImageIcon(url).getImage();
            logoChecked = true;
        }

        if (logoImage != null) {
            int iw = logoImage.getWidth(null), ih = logoImage.getHeight(null);
            int dw = SplashConfig.ICON_SIZE, dh = SplashConfig.ICON_SIZE;
            if (iw > 0 && ih > 0) {
                double ratio = (double) iw / ih;
                if (ratio > 1) dh = (int)(dw / ratio); else dw = (int)(dh * ratio);
            }
            // Scale theo pulse
            int pw = (int)(dw * pulseScale), ph = (int)(dh * pulseScale);
            g2.drawImage(logoImage,
                    cx - pw / 2, cy - ph / 2, pw, ph, null);
        } else {
            // Emoji fallback với scale pulse
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, (int)(72 * pulseScale)));
            String txt = "🏨";
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(SplashConfig.TEXT_PRIMARY);
            g2.drawString(txt, cx - fm.stringWidth(txt) / 2, cy + fm.getAscent() / 2);
        }
    }

    // ── Tiêu đề & Phụ đề ────────────────────────────────────────
    private void drawText(Graphics2D g2, int w, int h) {
        int cx = w / 2;

        // Dòng kẻ ngang trang trí bên cạnh tiêu đề
        g2.setColor(new Color(SplashConfig.THEME_COLOR.getRed(),
                SplashConfig.THEME_COLOR.getGreen(),
                SplashConfig.THEME_COLOR.getBlue(), 120));
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(80, 192, 230, 192);
        g2.drawLine(w - 230, 192, w - 80, 192);

        // Tiêu đề chính — chữ gradient từ xanh teal → xanh lá neon
        g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
        FontMetrics fmT = g2.getFontMetrics();
        int titleX = cx - fmT.stringWidth(SplashConfig.TITLE) / 2;
        GradientPaint titleGrad = new GradientPaint(
                titleX, 180, SplashConfig.ACCENT_COLOR,
                titleX + fmT.stringWidth(SplashConfig.TITLE), 180, SplashConfig.THEME_COLOR);
        g2.setPaint(titleGrad);
        g2.drawString(SplashConfig.TITLE, titleX, 196);

        // Phụ đề
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g2.setColor(SplashConfig.TEXT_SECONDARY);
        FontMetrics fmS = g2.getFontMetrics();
        g2.drawString(SplashConfig.SUB_TITLE, cx - fmS.stringWidth(SplashConfig.SUB_TITLE) / 2, 222);
    }

    // ── Progress bar với gradient + shimmer + glow ───────────────
    private void drawProgressBar(Graphics2D g2, int w, int h) {
        int barW = 480, barH = 7;
        int barX = (w - barW) / 2;
        int barY = h - 100;

        // Track nền
        g2.setColor(SplashConfig.PROGRESS_TRACK);
        g2.fillRoundRect(barX, barY, barW, barH, barH, barH);

        // Phần đã hoàn thành
        int fillW = (int)((parentFrame.getProgress() / 100.0) * barW);
        if (fillW > 0) {
            // Gradient fill
            GradientPaint fillGrad = new GradientPaint(
                    barX, barY, SplashConfig.THEME_DARK,
                    barX + fillW, barY, SplashConfig.ACCENT_COLOR);
            g2.setPaint(fillGrad);
            g2.fillRoundRect(barX, barY, fillW, barH, barH, barH);

            // Shimmer (lướt sáng) chỉ trên phần đã fill
            if (fillW > 30) {
                int shimX = barX + (shimmerOffset % (fillW + 80)) - 40;
                if (shimX > barX && shimX < barX + fillW) {
                    GradientPaint shimmer = new GradientPaint(
                            shimX - 20, barY, new Color(255, 255, 255, 0),
                            shimX,      barY, new Color(255, 255, 255, 70),
                            true);
                    // Clip vào phần fill
                    Shape clip = g2.getClip();
                    g2.clip(new RoundRectangle2D.Float(barX, barY, fillW, barH, barH, barH));
                    g2.setPaint(shimmer);
                    g2.fillRect(shimX - 20, barY - 2, 40, barH + 4);
                    g2.setClip(clip);
                }
            }

            // Glow đầu thanh
            RadialGradientPaint endGlow = new RadialGradientPaint(
                    barX + fillW, barY + barH / 2f, 8,
                    new float[]{0f, 1f},
                    new Color[]{new Color(100, 255, 218, 160), new Color(0, 230, 118, 0)});
            g2.setPaint(endGlow);
            g2.fillOval(barX + fillW - 8, barY - 4, 16, barH + 8);
        }

        // Text trạng thái
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        Color statusColor = parentFrame.isError()
                ? new Color(0xEF5350)          // Đỏ khi lỗi
                : SplashConfig.TEXT_SECONDARY;  // Xám bình thường
        g2.setColor(statusColor);
        String status = parentFrame.getStatusText() + "  " + parentFrame.getProgress() + "%";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(status, (w - fm.stringWidth(status)) / 2, barY + 24);
    }

    // ── Dòng phiên bản & bản quyền ──────────────────────────────
    private void drawVersion(Graphics2D g2, int w, int h) {
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(new Color(SplashConfig.TEXT_SECONDARY.getRed(),
                SplashConfig.TEXT_SECONDARY.getGreen(),
                SplashConfig.TEXT_SECONDARY.getBlue(), 140));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(SplashConfig.VERSION, (w - fm.stringWidth(SplashConfig.VERSION)) / 2, h - 16);
    }
}