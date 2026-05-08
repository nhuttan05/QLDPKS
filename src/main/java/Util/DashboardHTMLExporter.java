package Util;

import DAO.ThongKeDAO;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * 10/10 Standard: Professional reporting for management.
 * Exports Dashboard statistics to a polished HTML report.
 */
public class DashboardHTMLExporter {

    private final DecimalFormat currencyFormatter = new DecimalFormat("#,##0 VNĐ");
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public void export() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu báo cáo thống kê");
        fileChooser.setSelectedFile(new File("BaoCao_GiaMinh_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyy")) + ".html"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("HTML Document (*.html)", "html"));

        if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".html")) {
                file = new File(file.getAbsolutePath() + ".html");
            }

            try {
                String html = generateHTML();
                try (FileWriter fw = new FileWriter(file)) {
                    fw.write(html);
                }
                JOptionPane.showMessageDialog(null, "Xuất báo cáo thành công!");
                Desktop.getDesktop().open(file);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Lỗi khi xuất báo cáo: " + e.getMessage());
            }
        }
    }

    private String generateHTML() throws Exception {
        ThongKeDAO tk = new ThongKeDAO();
        LocalDateTime now = LocalDateTime.now();

        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><style>")
          .append("body { font-family: 'Segoe UI', sans-serif; background: #f4f7f6; padding: 40px; color: #333; }")
          .append(".report-container { background: #fff; max-width: 900px; margin: 0 auto; padding: 40px; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,0.1); }")
          .append("h1 { color: #0BB783; border-bottom: 2px solid #0BB783; padding-bottom: 10px; }")
          .append(".grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-top: 30px; }")
          .append(".card { background: #f9fbfd; padding: 20px; border-radius: 8px; border-left: 5px solid #0BB783; }")
          .append(".card h3 { margin-top: 0; font-size: 14px; color: #777; text-transform: uppercase; }")
          .append(".card p { font-size: 24px; font-weight: bold; margin: 5px 0; color: #333; }")
          .append("table { width: 100%; border-collapse: collapse; margin-top: 30px; }")
          .append("th, td { text-align: left; padding: 12px; border-bottom: 1px solid #eee; }")
          .append("th { background: #f8f9fa; color: #555; }")
          .append(".footer { margin-top: 50px; text-align: center; font-size: 12px; color: #999; }")
          .append("</style></head><body>");

        sb.append("<div class='report-container'>")
          .append("<h1>BÁO CÁO KINH DOANH - KHÁCH SẠN GIA MINH</h1>")
          .append("<p>Thời gian xuất báo cáo: ").append(now.format(dtf)).append("</p>");

        sb.append("<div class='grid'>")
          .append("<div class='card'><h3>Doanh thu hôm nay</h3><p>").append(currencyFormatter.format(tk.getDoanhThuHomNay())).append("</p></div>")
          .append("<div class='card'><h3>Tỷ lệ lấp đầy</h3><p>").append(tk.getSoPhongDangSuDung()).append("/").append(tk.getTongSoPhong()).append(" phòng</p></div>")
          .append("<div class='card'><h3>Check-in hôm nay</h3><p>").append(tk.getSoLuongCheckIn()).append(" lượt</p></div>")
          .append("<div class='card'><h3>Check-out hôm nay</h3><p>").append(tk.getSoLuongCheckOut()).append(" lượt</p></div>")
          .append("</div>");

        sb.append("<h2>Doanh thu 7 ngày gần nhất</h2>")
          .append("<table><tr><th>Ngày</th><th>Doanh thu</th></tr>");
        Map<String, Double> chartData = tk.getDoanhThu7NgayGanNhat();
        for (Map.Entry<String, Double> e : chartData.entrySet()) {
            sb.append("<tr><td>").append(e.getKey()).append("</td><td>").append(currencyFormatter.format(e.getValue())).append("</td></tr>");
        }
        sb.append("</table>");

        sb.append("<h2>Top 5 phòng được thuê nhiều nhất</h2>")
          .append("<table><tr><th>Mã Phòng</th><th>Số lần thuê</th></tr>");
        Map<String, Integer> topRooms = tk.getTopPhongDuocThue(5);
        for (Map.Entry<String, Integer> e : topRooms.entrySet()) {
            sb.append("<tr><td>").append(e.getKey()).append("</td><td>").append(e.getValue()).append(" lượt</td></tr>");
        }
        sb.append("</table>");

        sb.append("<div class='footer'>Báo cáo được tạo tự động bởi Hệ thống Quản lý Khách sạn Gia Minh v3.5</div>")
          .append("</div></body></html>");

        return sb.toString();
    }
}
