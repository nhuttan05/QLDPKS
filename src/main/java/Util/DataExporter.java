package Util;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public class DataExporter {
    
    public static void exportMapToCSV(String title, Map<String, ?> data, String keyHeader, String valueHeader) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu báo cáo CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new java.io.File(title + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".csv"));
        
        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(chooser.getSelectedFile(), StandardCharsets.UTF_8)) {
                // BOM for Excel UTF-8 support
                fw.write('\ufeff');
                
                fw.write(keyHeader + "," + valueHeader + "\n");
                for (Map.Entry<String, ?> entry : data.entrySet()) {
                    fw.write(entry.getKey() + "," + entry.getValue().toString() + "\n");
                }
                
                JOptionPane.showMessageDialog(null, "Xuất dữ liệu thành công!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Lỗi khi xuất dữ liệu: " + e.getMessage());
            }
        }
    }
}
