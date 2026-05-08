package Util;

import Entity.*;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * InvoiceHTMLExporter — Công cụ xuất hóa đơn điện tử (Jade Premium Edition).
 * - Tạo tài liệu HTML chất lượng cao với thiết kế hiện đại (Inter Font, Emerald Palette).
 * - Tối ưu hóa cho in ấn và gửi Email.
 * - Tự động tính toán số đêm lưu trú và trình bày chi tiết tiền phòng/dịch vụ.
 */
public class InvoiceHTMLExporter {

    // Định dạng tiền tệ và ngày tháng
    private DecimalFormat currencyFormatter = new DecimalFormat("#,##0 đ");
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public InvoiceHTMLExporter() {}

    /**
     * Xuất danh sách hóa đơn ra file HTML và mở bằng trình duyệt mặc định.
     */
    public void export(List<String> maHDList) {
        if (maHDList == null || maHDList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Không có hóa đơn nào để xử lý.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu Hóa Đơn Điện Tử");
        fileChooser.setSelectedFile(new File("GiaMinh_HD_" + maHDList.get(0) + ".html"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("HTML Document (*.html)", "html"));

        if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getAbsolutePath().endsWith(".html")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".html");
            }

            try {
                String htmlContent = generateHTMLStringMultiple(maHDList);
                try (FileWriter fw = new FileWriter(fileToSave)) {
                    fw.write(htmlContent);
                }
                JOptionPane.showMessageDialog(null, "Đã xuất hóa đơn thành công!", "Hoàn tất", JOptionPane.INFORMATION_MESSAGE);
                Desktop.getDesktop().open(fileToSave);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Lỗi xuất file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void emailInvoice(String maHD) {
        try {
            HoaDon hd = ClientContext.getHoaDonDAO().getHoaDonById(maHD);
            if (hd == null) return;
            
            KhachHang kh = ClientContext.getKhachHangDAO().getKhachHang(hd.getMaKH());
            if (kh == null || kh.getEmail() == null || kh.getEmail().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Khách hàng này chưa đăng ký Email trên hệ thống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String htmlContent = generateHTMLString(maHD);
            
            new Thread(() -> {
                EmailService emailService = new EmailService();
                boolean success = emailService.sendInvoiceEmail(kh.getEmail(), kh.getHoTen(), hd.getMaHD(), htmlContent);
                SwingUtilities.invokeLater(() -> {
                    if (success) JOptionPane.showMessageDialog(null, "Hóa đơn đã được gửi tới: " + kh.getEmail());
                    else JOptionPane.showMessageDialog(null, "Gửi email thất bại. Kiểm tra cấu hình SMTP!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi hệ thống: " + e.getMessage());
        }
    }

    public String generateHTMLString(String maHD) throws Exception {
        return generateHTMLStringMultiple(List.of(maHD));
    }

    private String generateHTMLStringMultiple(List<String> maHDList) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>")
          .append("<link href='https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700;800&display=swap' rel='stylesheet'>")
          .append(getHTMLStyles())
          .append("</head><body>");

        for (String maHD : maHDList) {
            HoaDon hd = ClientContext.getHoaDonDAO().getHoaDonById(maHD);
            if (hd == null) continue;
            
            KhachHang kh = ClientContext.getKhachHangDAO().getKhachHang(hd.getMaKH());
            List<ChiTietHoaDon> dsPhongThue = ClientContext.getChiTietHoaDonDAO().getChiTietByMaHD(maHD);
            List<ChiTietDichVu> dsDichVu = ClientContext.getChiTietDichVuDAO().getChiTietByMaHD(maHD);

            sb.append("<div class='invoice-card'>");
            
            // Header
            sb.append("<div class='header'>");
            sb.append("<div><div class='brand'>GIA MINH HOTEL</div><div class='title'>HÓA ĐƠN DỊCH VỤ</div></div>");
            sb.append("<div class='invoice-meta'>Mã HĐ: #").append(hd.getMaHD()).append("<br>Ngày: ").append(hd.getNgayLap().format(dtf)).append("</div>");
            sb.append("</div>");

            // Client & Info
            sb.append("<div class='info-grid'>");
            sb.append("<div><label>Khách hàng</label><div class='val'>").append(kh != null ? kh.getHoTen() : "Khách vãng lai").append("</div>")
              .append("<div class='sub-val'>").append(kh != null ? kh.getSoDienThoai() : "").append("</div></div>");
            sb.append("<div class='text-right'><label>Trạng thái</label><div><span class='badge'>")
              .append(hd.getTrangThai().getDisplayName()).append("</span></div></div>");
            sb.append("</div>");

            // Rooms Table
            if (!dsPhongThue.isEmpty()) {
                sb.append("<h3><i class='icon'>🏨</i> Chi tiết tiền phòng</h3>");
                sb.append("<table><thead><tr><th>Phòng</th><th>Thời gian lưu trú</th><th class='text-center'>Đêm</th><th class='text-right'>Đơn giá</th><th class='text-right'>Thành tiền</th></tr></thead><tbody>");
                for (ChiTietHoaDon c : dsPhongThue) {
                    long nights = ChronoUnit.DAYS.between(c.getNgayNhanPhong().toLocalDate(), c.getNgayTraPhong().toLocalDate());
                    if (nights == 0) nights = 1;
                    sb.append("<tr><td><b>").append(c.getMaPhong()).append("</b></td>")
                      .append("<td>").append(c.getNgayNhanPhong().format(dtf)).append(" - ").append(c.getNgayTraPhong().format(dtf)).append("</td>")
                      .append("<td class='text-center'>").append(nights).append("</td>")
                      .append("<td class='text-right'>").append(currencyFormatter.format(c.getDonGiaPhong())).append("</td>")
                      .append("<td class='text-right'><b>").append(currencyFormatter.format(c.getThanhTien())).append("</b></td></tr>");
                }
                sb.append("</tbody></table>");
            }

            // Services Table
            if (!dsDichVu.isEmpty()) {
                sb.append("<h3><i class='icon'>🍽️</i> Chi tiết dịch vụ</h3>");
                sb.append("<table><thead><tr><th>Dịch vụ</th><th class='text-center'>SL</th><th class='text-right'>Đơn giá</th><th class='text-right'>Thành tiền</th></tr></thead><tbody>");
                for (ChiTietDichVu c : dsDichVu) {
                    DichVu dv = ClientContext.getDichVuDAO().getDichVuById(c.getMaDV());
                    String ten = (dv != null) ? dv.getTenDV() : "Dịch vụ " + c.getMaDV();
                    BigDecimal tt = c.getDonGia().multiply(BigDecimal.valueOf(c.getSoLuong()));
                    sb.append("<tr><td>").append(ten).append("</td>")
                      .append("<td class='text-center'>").append(c.getSoLuong()).append("</td>")
                      .append("<td class='text-right'>").append(currencyFormatter.format(c.getDonGia())).append("</td>")
                      .append("<td class='text-right'><b>").append(currencyFormatter.format(tt)).append("</b></td></tr>");
                }
                sb.append("</tbody></table>");
            }

            // Totals
            sb.append("<div class='footer-section'>");
            sb.append("<div class='qr-sim'><img src='https://api.qrserver.com/v1/create-qr-code/?size=100x100&data=GiaMinhHotel_").append(hd.getMaHD()).append("' width='80'><div>Quét để thanh toán</div></div>");
            sb.append("<div class='totals'>");
            sb.append("<div class='row'><span>Tiền phòng</span><span>").append(currencyFormatter.format(hd.getTienPhong())).append("</span></div>");
            sb.append("<div class='row'><span>Dịch vụ</span><span>").append(currencyFormatter.format(hd.getTienDichVu())).append("</span></div>");
            sb.append("<div class='row discount'><span>Giảm giá</span><span>- ").append(currencyFormatter.format(hd.getTienGiam())).append("</span></div>");
            sb.append("<div class='row vat'><span>VAT (8%)</span><span>").append(currencyFormatter.format(hd.getThueVAT())).append("</span></div>");
            sb.append("<div class='row grand'><span>TỔNG CỘNG</span><span>").append(currencyFormatter.format(hd.getTongTien())).append("</span></div>");
            sb.append("</div>");
            sb.append("</div>");

            sb.append("<div class='signature-section'><div>Người lập phiếu<br><small>(Ký và ghi rõ họ tên)</small></div><div>Khách hàng<br><small>(Ký và ghi rõ họ tên)</small></div></div>");
            sb.append("<div class='thanks'>Cảm ơn quý khách đã tin tưởng và sử dụng dịch vụ tại Gia Minh Hotel!</div>");
            sb.append("</div>");
        }

        sb.append("</body></html>");
        return sb.toString();
    }

    private String getHTMLStyles() {
        return "<style>" +
            "body { font-family: 'Inter', sans-serif; background-color: #f1f5f9; padding: 40px; color: #1e293b; line-height: 1.5; }" +
            ".invoice-card { max-width: 800px; margin: 0 auto; background: #fff; border-radius: 16px; box-shadow: 0 15px 35px rgba(0,0,0,0.05); padding: 50px; position: relative; }" +
            ".header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 40px; }" +
            ".brand { color: #10b981; font-weight: 800; font-size: 16px; letter-spacing: 2px; }" +
            ".title { font-size: 28px; font-weight: 800; color: #0f172a; margin-top: 5px; }" +
            ".invoice-meta { text-align: right; font-size: 14px; color: #64748b; }" +
            ".info-grid { display: flex; justify-content: space-between; padding: 25px 0; border-top: 1px solid #f1f5f9; border-bottom: 1px solid #f1f5f9; margin-bottom: 30px; }" +
            ".info-grid label { font-size: 11px; text-transform: uppercase; letter-spacing: 1px; color: #94a3b8; font-weight: 700; }" +
            ".info-grid .val { font-size: 18px; font-weight: 700; color: #334155; }" +
            ".info-grid .sub-val { font-size: 13px; color: #64748b; }" +
            ".badge { background: #ecfdf5; color: #10b981; padding: 6px 12px; border-radius: 99px; font-size: 12px; font-weight: 700; }" +
            "h3 { font-size: 14px; font-weight: 800; color: #334155; margin: 30px 0 15px; text-transform: uppercase; }" +
            "table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }" +
            "th { text-align: left; padding: 12px; border-bottom: 2px solid #f1f5f9; color: #64748b; font-size: 12px; font-weight: 700; text-transform: uppercase; }" +
            "td { padding: 12px; border-bottom: 1px solid #f8fafc; font-size: 14px; }" +
            ".text-right { text-align: right; } .text-center { text-align: center; }" +
            ".footer-section { display: flex; justify-content: space-between; align-items: flex-end; margin-top: 40px; padding-top: 30px; border-top: 2px solid #f1f5f9; }" +
            ".qr-sim { text-align: center; font-size: 10px; color: #94a3b8; font-weight: 600; }" +
            ".totals { width: 320px; }" +
            ".totals .row { display: flex; justify-content: space-between; padding: 6px 0; font-size: 14px; }" +
            ".totals .discount { color: #ef4444; } .totals .vat { color: #64748b; }" +
            ".totals .grand { margin-top: 15px; padding-top: 15px; border-top: 2px solid #f1f5f9; font-size: 22px; font-weight: 800; color: #10b981; }" +
            ".signature-section { display: flex; justify-content: space-between; margin-top: 60px; padding: 0 40px; text-align: center; font-weight: 700; font-size: 14px; }" +
            ".signature-section small { font-weight: 400; color: #94a3b8; }" +
            ".thanks { text-align: center; margin-top: 80px; color: #94a3b8; font-size: 12px; font-style: italic; }" +
            "@media print { body { background: #fff; padding: 0; } .invoice-card { box-shadow: none; border: none; padding: 20px; } }" +
            "</style>";
    }

    private String buildRoomTable(List<ChiTietHoaDon> dsPhongThue) { return ""; } // No longer used, logic moved to main method
    private String buildServiceTable(List<ChiTietDichVu> dsDichVu) { return ""; } // No longer used, logic moved to main method
    private String buildTotalsSection(HoaDon hd) { return ""; } // No longer used, logic moved to main method
}