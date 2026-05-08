package GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatClientProperties;

import Util.ClientContext;
import GUI.main.MainGUI;

public class LichLamViecGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;
    
    private JTable scheduleTable;
    private DefaultTableModel scheduleModel;
    
    // Pagination variables
    private List<Object[]> allDataCache = new ArrayList<>(); // Lưu toàn bộ dữ liệu từ SQL
    private List<Object[]> filteredDataCache = new ArrayList<>(); // Lưu dữ liệu sau khi tìm kiếm
    private int currentPage = 1;
    private int rowsPerPage = 15; // Số dòng mỗi trang
    private int totalPages = 1;
    
    private JLabel lblCurrentWeek;
    private LocalDate startOfWeek;
    private JTextField txtSearch;
    private JTextField txtPage;
    private JLabel lblTotalPages;
    private JButton btnFirst, btnPrev, btnNext, btnLast;
    
    private final String currentUserRole; 

    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 16);

    public LichLamViecGUI(String role) {
        this.currentUserRole = role;

        setLayout(new BorderLayout(15, 15));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        startOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel weekControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        weekControls.setOpaque(false);
        lblCurrentWeek = new JLabel();
        lblCurrentWeek.setFont(new Font("Segoe UI", Font.BOLD, 20));
        updateWeekLabel();

        JButton btnPrevWeek = new JButton("< Tuần Trước");
        btnPrevWeek.setFont(BODY_FONT);
        JButton btnNextWeek = new JButton("Tuần Sau >");
        btnNextWeek.setFont(BODY_FONT);
        
        weekControls.add(btnPrevWeek);
        weekControls.add(lblCurrentWeek);
        weekControls.add(btnNextWeek);
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setOpaque(false);
        JLabel lblSearch = new JLabel("Tìm kiếm (Tên/Mã): ");
        lblSearch.setFont(BODY_FONT);
        txtSearch = new JTextField(15);
        txtSearch.setFont(BODY_FONT);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập để tìm...");
        filterPanel.add(lblSearch);
        filterPanel.add(txtSearch);

        header.add(weekControls, BorderLayout.WEST);
        header.add(filterPanel, BorderLayout.EAST);

        // --- TABLE ---
        String[] days = {"Mã NV", "Họ Tên", "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "CN"};
        
        scheduleModel = new DefaultTableModel(days, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                if ("LT".equalsIgnoreCase(currentUserRole)) return false;
                return col >= 2; 
            }
        };
        
        scheduleTable = new JTable(scheduleModel);
        setupTable(scheduleTable);
        
        // Không dùng TableRowSorter nữa vì xung đột với Pagination thủ công
        // Thay vào đó dùng filter list

        for (int i = 2; i < 9; i++) {
            scheduleTable.getColumnModel().getColumn(i).setCellRenderer(new ScheduleCellRenderer());
            if (!"LT".equalsIgnoreCase(currentUserRole)) {
                JComboBox<String> cbShift = new JComboBox<>(new String[]{"-", "Ca 1", "Ca 2", "Ca 3"});
                cbShift.setFont(BODY_FONT);
                scheduleTable.getColumnModel().getColumn(i).setCellEditor(new DefaultCellEditor(cbShift));
            }
        }
        
        // --- XỬ LÝ ẨN CỘT MÃ NHÂN VIÊN ---
        if ("LT".equalsIgnoreCase(currentUserRole)) {
            scheduleTable.removeColumn(scheduleTable.getColumnModel().getColumn(0));
            scheduleTable.getColumnModel().getColumn(0).setPreferredWidth(180); 
        } else {
            scheduleTable.getColumnModel().getColumn(0).setPreferredWidth(80);
            scheduleTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        }

        JScrollPane scrollPane = new JScrollPane(scheduleTable);
        scrollPane.setBorder(new LineBorder(new Color(200, 200, 200), 1, true));

        // --- FOOTER (PAGINATION + ACTIONS) ---
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);

        // Pagination Controls (Center)
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        paginationPanel.setOpaque(false);
        
        btnFirst = createNavButton("<<");
        btnPrev = createNavButton("<");
        btnNext = createNavButton(">");
        btnLast = createNavButton(">>");
        
        txtPage = new JTextField("1");
        txtPage.setPreferredSize(new Dimension(40, 30));
        txtPage.setHorizontalAlignment(JTextField.CENTER);
        
        lblTotalPages = new JLabel("/ 1");
        lblTotalPages.setFont(BODY_FONT);
        
        paginationPanel.add(btnFirst);
        paginationPanel.add(btnPrev);
        paginationPanel.add(Box.createHorizontalStrut(5));
        paginationPanel.add(new JLabel("Trang:"));
        paginationPanel.add(txtPage);
        paginationPanel.add(lblTotalPages);
        paginationPanel.add(Box.createHorizontalStrut(5));
        paginationPanel.add(btnNext);
        paginationPanel.add(btnLast);

        // Action Buttons (Right)
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);
        JButton btnReload = new RoundedButton("Tải lại", new Color(108, 117, 125));
        actionPanel.add(btnReload);
        
        if (!"LT".equalsIgnoreCase(currentUserRole)) {
            JButton btnSave = new RoundedButton("Lưu Trang Này", new Color(0, 166, 90));
            btnSave.addActionListener(e -> saveScheduleData());
            actionPanel.add(btnSave);
        }

        footerPanel.add(paginationPanel, BorderLayout.CENTER);
        footerPanel.add(actionPanel, BorderLayout.EAST);
        // Dummy panel to balance layout
        JPanel dummy = new JPanel(); dummy.setOpaque(false); dummy.setPreferredSize(new Dimension(200, 10));
        footerPanel.add(dummy, BorderLayout.WEST);

        // --- ADD TO MAIN PANEL ---
        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        // --- EVENTS ---
        btnPrevWeek.addActionListener(e -> { startOfWeek = startOfWeek.minusWeeks(1); updateWeekLabel(); loadData(); });
        btnNextWeek.addActionListener(e -> { startOfWeek = startOfWeek.plusWeeks(1); updateWeekLabel(); loadData(); });
        btnReload.addActionListener(e -> loadData());
        
        // Search Event
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        // Pagination Events
        btnFirst.addActionListener(e -> changePage(1));
        btnLast.addActionListener(e -> changePage(totalPages));
        btnPrev.addActionListener(e -> changePage(currentPage - 1));
        btnNext.addActionListener(e -> changePage(currentPage + 1));
        txtPage.addActionListener(e -> {
            try {
                int p = Integer.parseInt(txtPage.getText().trim());
                changePage(p);
            } catch (NumberFormatException ex) {
                txtPage.setText(String.valueOf(currentPage));
            }
        });

        loadData();
    }

    public LichLamViecGUI() {
        this("QTV");
    }

    private void updateWeekLabel() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM");
        lblCurrentWeek.setText("  Tuần: " + startOfWeek.format(dtf) + " - " + startOfWeek.plusDays(6).format(dtf) + "  ");
    }
    
    private void setupTable(JTable table) {
        table.setFont(BODY_FONT);
        table.getTableHeader().setFont(HEADER_FONT);
        table.setRowHeight(75);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(230, 230, 230));
        table.setIntercellSpacing(new Dimension(1, 1));
    }

    // --- LOGIC PHÂN TRANG VÀ TÌM KIẾM ---

    private void applyFilter() {
        String keyword = txtSearch.getText().toLowerCase().trim();
        if (keyword.isEmpty()) {
            filteredDataCache = new ArrayList<>(allDataCache);
        } else {
            filteredDataCache = allDataCache.stream().filter(row -> {
                String maNV = row[0].toString().toLowerCase();
                String tenNV = row[1].toString().toLowerCase();
                return maNV.contains(keyword) || tenNV.contains(keyword);
            }).collect(Collectors.toList());
        }
        calculatePagination();
        changePage(1); // Reset về trang 1 khi tìm kiếm
    }

    private void calculatePagination() {
        totalPages = (int) Math.ceil((double) filteredDataCache.size() / rowsPerPage);
        if (totalPages == 0) totalPages = 1;
        lblTotalPages.setText("/ " + totalPages);
    }

    private void changePage(int page) {
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        
        currentPage = page;
        txtPage.setText(String.valueOf(currentPage));
        
        btnFirst.setEnabled(currentPage > 1);
        btnPrev.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < totalPages);
        btnLast.setEnabled(currentPage < totalPages);
        
        renderTable();
    }

    private void renderTable() {
        scheduleModel.setRowCount(0);
        int start = (currentPage - 1) * rowsPerPage;
        int end = Math.min(start + rowsPerPage, filteredDataCache.size());
        
        for (int i = start; i < end; i++) {
            scheduleModel.addRow(filteredDataCache.get(i));
        }
    }

    // --- DATA LOADING ---

    public void loadData() {
        allDataCache.clear();
        filteredDataCache.clear();
        scheduleModel.setRowCount(0);

        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                return ClientContext.getLichLamViecDAO().getLichLamViecTuan(startOfWeek);
            }
            @Override protected void done() {
                try {
                    allDataCache = get();
                    applyFilter(); 
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        worker.execute();
    }

    private void saveScheduleData() {
        if (scheduleTable.isEditing()) scheduleTable.getCellEditor().stopCellEditing();
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                List<Object[]> dataToSave = new ArrayList<>();
                for (int r = 0; r < scheduleModel.getRowCount(); r++) {
                    Object[] row = new Object[9];
                    for (int c = 0; c < 9; c++) row[c] = scheduleModel.getValueAt(r, c);
                    dataToSave.add(row);
                }
                ClientContext.getLichLamViecDAO().saveLichLamViec(dataToSave, startOfWeek);
                return null;
            }
            @Override protected void done() {
                try { get(); JOptionPane.showMessageDialog(LichLamViecGUI.this, "Đã lưu lịch làm việc của trang hiện tại!"); loadData(); }
                catch (Exception e) { JOptionPane.showMessageDialog(LichLamViecGUI.this, "Lỗi: " + e.getMessage()); }
            }
        };
        worker.execute();
    }

    @Override public void refreshData() { loadData(); }

    private JButton createNavButton(String text) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(45, 30));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static class RoundedButton extends JButton {
        private Color c;
        public RoundedButton(String t, Color c) { super(t); this.c=c; setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); setFont(new Font("Segoe UI", Font.BOLD, 15)); setForeground(Color.WHITE); setCursor(new Cursor(Cursor.HAND_CURSOR)); }
        @Override protected void paintComponent(Graphics g) { Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); g2.setColor(c); g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15); super.paintComponent(g); g2.dispose(); }
    }

    private static class ScheduleCellRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t,v,s,f,r,c);
            l.setHorizontalAlignment(CENTER); String txt = (v!=null)?v.toString():"-";
            
            l.setBackground(s ? t.getSelectionBackground() : UIManager.getColor("Table.background"));
            l.setForeground(s ? t.getSelectionForeground() : UIManager.getColor("Table.foreground"));
            l.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(230, 230, 230)));

            if(txt.contains("Ca 1")) { 
                l.setBackground(new Color(209,242,235)); 
                l.setForeground(new Color(14, 102, 85));
                l.setText("<html><center><b>Sáng (Ca 1)</b><br>06:00 - 14:00</center></html>"); 
            }
            else if(txt.contains("Ca 2")) { 
                l.setBackground(new Color(254, 249, 231)); 
                l.setForeground(new Color(183, 149, 11));
                l.setText("<html><center><b>Chiều (Ca 2)</b><br>14:00 - 22:00</center></html>"); 
            }
            else if(txt.contains("Ca 3")) { 
                l.setBackground(new Color(245, 238, 248)); 
                l.setForeground(new Color(136, 78, 160));
                l.setText("<html><center><b>Tối (Ca 3)</b><br>22:00 - 06:00</center></html>"); 
            } else {
                 l.setText("");
            }
            
            if (s) {
                l.setBackground(t.getSelectionBackground());
                l.setForeground(t.getSelectionForeground());
            }
            
            return l;
        }
    }
}
