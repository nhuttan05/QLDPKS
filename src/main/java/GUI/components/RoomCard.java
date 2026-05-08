package GUI.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import DAO.IPhongDAO;

public class RoomCard extends JPanel {
    private static final long serialVersionUID = 1L;
    
    private final Object[] roomData;
    private final IPhongDAO phongDAO;
    private final Runnable refreshCallback;

    private Color baseColor;

    public RoomCard(Object[] roomData, IPhongDAO phongDAO, Runnable refreshCallback) {
        this.roomData = roomData;
        this.phongDAO = phongDAO;
        this.refreshCallback = refreshCallback;
        
        String tenTrangThai = (String) roomData[2];
        this.baseColor = getColorForStatus(tenTrangThai);
        
        initComponents();
    }

    private void initComponents() {
        String maPhong = (String) roomData[0];
        String tenLoai = (String) roomData[1];
        String tenTrangThai = (String) roomData[2];

        this.setLayout(new BorderLayout(10, 10));
        this.setPreferredSize(new Dimension(180, 140));
        this.setBackground(baseColor);
        
        // Premium FlatLaf styling: rounded corners and soft shadow (simulated with border)
        this.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, 
            "arc: 20; " + 
            "background: " + toHex(baseColor) + "; " +
            "hoverBackground: " + toHex(baseColor.brighter())
        );
        
        this.setBorder(new EmptyBorder(15, 15, 15, 15));
        this.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Header: Room ID and Status Icon
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);
        
        JLabel lblId = new JLabel(maPhong);
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblId.setForeground(Color.WHITE);
        pnlHeader.add(lblId, BorderLayout.WEST);
        
        JLabel lblIcon = new JLabel(getIconForStatus(tenTrangThai));
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblIcon.setForeground(new Color(255, 255, 255, 180));
        pnlHeader.add(lblIcon, BorderLayout.EAST);

        // Body: Type
        JLabel lblType = new JLabel(tenLoai.toUpperCase());
        lblType.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblType.setForeground(new Color(255, 255, 255, 200));

        // Footer: Quick Action
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pnlFooter.setOpaque(false);
        
        JButton btnAction = createQuickActionButton(tenTrangThai);
        if (btnAction != null) {
            pnlFooter.add(btnAction);
        } else {
            JLabel lblStatus = new JLabel(tenTrangThai);
            lblStatus.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 12));
            lblStatus.setForeground(Color.WHITE);
            pnlFooter.add(lblStatus);
        }

        this.add(pnlHeader, BorderLayout.NORTH);
        this.add(lblType, BorderLayout.CENTER);
        this.add(pnlFooter, BorderLayout.SOUTH);

        setupPopupMenu();
        setupHoverEffect();
    }

    private String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private String getIconForStatus(String status) {
        String s = status.toLowerCase();
        if (s.contains("trống")) return "🔓";
        if (s.contains("sử dụng")) return "🔐";
        if (s.contains("dọn")) return "🧹";
        if (s.contains("đặt")) return "📅";
        return "🏢";
    }

    private void setupHoverEffect() {
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // FlatLaf hoverBackground handles it, but we can add more
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.WHITE, 2, true),
                    new EmptyBorder(13, 13, 13, 13)
                ));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                setBorder(new EmptyBorder(15, 15, 15, 15));
            }
        });
    }

    private void setupPopupMenu() {
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem itemBook = new JMenuItem("Đặt/Thuê");
        JMenuItem itemCheckOut = new JMenuItem("Trả phòng");
        JMenuItem itemDetail = new JMenuItem("Chi tiết phòng");
        JMenuItem itemClean = new JMenuItem("Xác nhận sạch");

        String normStatus = ((String) roomData[2]).toLowerCase().trim();

        if (normStatus.contains("trống")) popupMenu.add(itemBook);
        else if (normStatus.contains("sử dụng")) popupMenu.add(itemCheckOut);
        else if (normStatus.contains("dọn")) popupMenu.add(itemClean);
        
        popupMenu.addSeparator();
        popupMenu.add(itemDetail);

        itemClean.addActionListener(e -> completeCleaning());
        this.setComponentPopupMenu(popupMenu);
    }

    private void completeCleaning() {
        String maPhong = (String) roomData[0];
        try {
            if (phongDAO.updatePhongTrangThai(maPhong, "TRONG")) {
                refreshCallback.run();
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private Color getColorForStatus(String status) {
        if (status == null) return new Color(0x64748b);
        String s = status.toLowerCase();
        if (s.contains("trống")) return new Color(0x10b981); // Emerald 500
        if (s.contains("sử dụng")) return new Color(0xf59e0b); // Amber 500
        if (s.contains("dọn")) return new Color(0xef4444); // Red 500
        if (s.contains("đặt")) return new Color(0x3b82f6); // Blue 500
        return new Color(0x64748b); // Slate 500
    }

    private JButton createQuickActionButton(String status) {
        String s = status.toLowerCase();
        if (!s.contains("dọn") && !s.contains("sử dụng")) return null;

        JButton btn = new JButton(s.contains("dọn") ? "XONG" : "TRẢ PHÒNG");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 10; borderWidth: 1; borderColor: #ffffff");
        
        if (s.contains("dọn")) btn.addActionListener(e -> completeCleaning());
        return btn;
    }
}

