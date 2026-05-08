package GUI.dialogs;

import Util.InvoiceHTMLExporter;
import java.awt.*;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class ChiTietHoaDonDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private final String maHD;
    private JEditorPane invoicePane;

    public ChiTietHoaDonDialog(String maHD, Frame owner) {
        super(owner, "Chi Tiết Hóa Đơn - Xem trước khi in", true);
        this.maHD = maHD;

        setSize(650, 750); 
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        JPanel contentPane = (JPanel) getContentPane();
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));

        invoicePane = new JEditorPane();
        invoicePane.setContentType("text/html");
        invoicePane.setEditable(false);
        invoicePane.setBorder(null);
        invoicePane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        
        invoicePane.setBackground(Color.WHITE); 
        invoicePane.setForeground(Color.BLACK);
        invoicePane.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JPanel paperPanel = new JPanel(new BorderLayout());
        paperPanel.setBackground(Color.WHITE); 
        paperPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1), 
            new EmptyBorder(30, 30, 30, 30) 
        ));
        paperPanel.add(invoicePane, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(paperPanel);
        scrollPane.setBorder(null); 
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        
        scrollPane.getViewport().setBackground(UIManager.getColor("Panel.background")); 
        
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));

        JButton btnPrint = new JButton("In Hóa Đơn");
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrint.setBackground(new Color(22, 163, 74));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFocusPainted(false);
        btnPrint.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnClose = new JButton("Đóng");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnClose.setBackground(new Color(220, 53, 69)); 
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(btnPrint);
        buttonPanel.add(btnClose);
        add(buttonPanel, BorderLayout.SOUTH);

        btnPrint.addActionListener(e -> printInvoice());
        btnClose.addActionListener(e -> dispose());

        loadAndRenderInvoice();
    }

    private void loadAndRenderInvoice() {
        invoicePane.setText("<html><body style='text-align:center; font-family: Segoe UI;'><h2>Đang tải dữ liệu hóa đơn...</h2></body></html>");
        
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                InvoiceHTMLExporter exporter = new InvoiceHTMLExporter();
                return exporter.generateHTMLString(maHD);
            }

            @Override
            protected void done() {
                try {
                    String htmlContent = get();
                    invoicePane.setText(htmlContent);
                    invoicePane.setCaretPosition(0);
                } catch (Exception e) {
                    e.printStackTrace();
                    invoicePane.setText("<html><h2 style='color:red'>Lỗi tải dữ liệu: " + e.getMessage() + "</h2></html>");
                }
            }
        }.execute();
    }

    private void printInvoice() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("HoaDon_" + maHD);

        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return java.awt.print.Printable.NO_SUCH_PAGE;

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            
            double pageWidth = pageFormat.getImageableWidth();
            double paneWidth = invoicePane.getWidth();
            double scale = pageWidth / (paneWidth > 0 ? paneWidth : 600);
            
            if (scale < 0.5) scale = 0.5;
            if (scale > 1.0) scale = 1.0; 

            g2d.scale(scale, scale);

            invoicePane.printAll(g2d);
            return java.awt.print.Printable.PAGE_EXISTS;
        });

        boolean doPrint = job.printDialog();
        if (doPrint) {
            try {
                job.print();
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi in: " + e.getMessage());
            }
        }
    }
}