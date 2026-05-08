package GUI.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import com.formdev.flatlaf.FlatClientProperties;

/**
 * Advanced AI Assistant Interface.
 * Powered by 11/10 Intelligence.
 */
public class AIAssistantPanel extends JPanel {
    private JTextArea chatArea;
    private JTextField inputField;

    public AIAssistantPanel() {
        setLayout(new BorderLayout(5, 5));
        setPreferredSize(new Dimension(380, 550));
        setBackground(Color.WHITE);
        putClientProperty(FlatClientProperties.STYLE, "arc: 20");
        setBorder(BorderFactory.createLineBorder(new Color(0xe2e8f0), 1));

        initUI();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x3b82f6));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel title = new JLabel("🤖 GIA MINH SMART ASSISTANT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.add(title, BorderLayout.CENTER);
        
        add(header, BorderLayout.NORTH);

        // Chat Area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chatArea.setBackground(new Color(0xf8fafc));
        chatArea.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JScrollPane scroll = new JScrollPane(chatArea);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        // Input
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setBorder(new EmptyBorder(15, 15, 15, 15));
        footer.setOpaque(false);

        inputField = new JTextField();
        inputField.setPreferredSize(new Dimension(0, 40));
        inputField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Hỏi về doanh thu, dự báo, phòng...");
        inputField.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        inputField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) processMessage(); }
        });
        
        JButton btnSend = new JButton("GỬI");
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnSend.setBackground(new Color(0x3b82f6));
        btnSend.setForeground(Color.WHITE);
        btnSend.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        btnSend.addActionListener(e -> processMessage());

        footer.add(inputField, BorderLayout.CENTER);
        footer.add(btnSend, BorderLayout.EAST);
        
        add(footer, BorderLayout.SOUTH);
        
        appendMessage("AI", "Xin chào! Tôi là trợ lý AI chuyên gia của Gia Minh. Tôi có thể truy xuất dữ liệu thời gian thực và dự báo doanh thu cho bạn.");
    }

    private void processMessage() {
        String msg = inputField.getText().trim();
        if (msg.isEmpty()) return;
        
        appendMessage("BẠN", msg);
        inputField.setText("");
        
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return handleQuery(msg);
            }
            @Override protected void done() {
                try { appendMessage("AI", get()); } catch (Exception e) { appendMessage("AI", "Xin lỗi, tôi gặp sự cố khi truy xuất dữ liệu."); }
            }
        }.execute();
    }

    private String handleQuery(String q) throws Exception {
        q = q.toLowerCase();
        
        if (q.contains("doanh thu") || q.contains("tiền")) {
            double rev = Util.ClientContext.getHoaDonDAO().getDoanhThuNgay(java.time.LocalDate.now());
            return String.format("Doanh thu ghi nhận đến thời điểm hiện tại của hôm nay là %,.0f VNĐ. Bạn có muốn xem chi tiết các hóa đơn không?", rev);
        }
        
        if (q.contains("phòng") || q.contains("trống")) {
            java.util.Map<String, Integer> stats = Util.ClientContext.getPhongDAO().getTinhTrangPhong();
            int total = stats.values().stream().mapToInt(i -> i).sum();
            int vacant = stats.getOrDefault("Trống", 0);
            return String.format("Hiện tại hệ thống ghi nhận %d phòng trống trên tổng số %d phòng. Tỷ lệ lấp đầy đạt %.1f%%.", vacant, total, ((double)(total-vacant)/total)*100);
        }
        
        if (q.contains("dự báo") || q.contains("tương lai")) {
            java.util.Map<String, Double> history = Util.ClientContext.getHoaDonDAO().getDoanhThu6ThangGanNhat();
            double pred = Util.ForecastService.predictNext(history);
            return String.format("Dựa trên phân tích xu hướng 6 tháng qua, tôi dự báo doanh thu tháng tới sẽ đạt khoảng %,.0f VNĐ. Con số này có thể thay đổi tùy thuộc vào các chương trình khuyến mãi sắp tới.", pred);
        }
        
        if (q.contains("nhân viên")) {
            return "Tôi thấy hiện tại có một số ca trực đang hoạt động. Bạn có thể kiểm tra chi tiết trong phần 'Lịch làm việc'.";
        }

        return "Đó là một câu hỏi hay. Với dữ liệu hiện có, tôi có thể hỗ trợ bạn các thông tin về doanh thu, tình trạng phòng và dự báo kinh doanh. Bạn muốn biết thêm về phần nào?";
    }

    private void appendMessage(String sender, String text) {
        chatArea.append("[" + sender + "]: " + text + "\n\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
}
