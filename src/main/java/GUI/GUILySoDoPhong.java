package GUI;

import Entity.LoaiPhong;
import Entity.Phong;
import Entity.PhieuDatPhong;
import DAO.ILoaiPhongDAO;
import DAO.IPhongDAO;
import DAO.IBangGiaDacBietDAO;
import DAO.IPhieuDatPhongDAO;
import Util.ClientContext;
import GUI.main.MainGUI;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.*;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GUILySoDoPhong extends JPanel implements MainGUI.RefreshablePanel {

    private static final long serialVersionUID = 1L;
    private RoomDisplayPanel roomDisplayPanel;
    private static Object[][] originalFloorData;

    private IPhongDAO phongDAO;
    private ILoaiPhongDAO loaiPhongDAO;
    private IBangGiaDacBietDAO bangGiaDAO;
    private IPhieuDatPhongDAO pdpDAO;
    private List<LoaiPhong> dsLoaiPhong;

    private static final Color COLOR_GREEN_FREE = new Color(67, 160, 71);      // Green 600
    private static final Color COLOR_RED_OCCUPIED = new Color(229, 57, 53);    // Red 600
    private static final Color COLOR_AMBER_CLEANING = new Color(255, 179, 0);  // Amber 600
    private static final Color COLOR_GRAY_MAINTENANCE = new Color(117, 117, 117); // Gray 600
    private static final Color COLOR_ORANGE_DUE = new Color(251, 140, 0);      // Orange 600
    private static final Color COLOR_TEAL_BOOKED = new Color(0, 137, 123);     // Teal 600
    private static final Color COLOR_UNKNOWN_STATUS = new Color(158, 158, 158);
    
    private static final Border HIGHLIGHT_BORDER = BorderFactory.createLineBorder(new Color(255, 64, 129), 3); 

    private DecimalFormat currencyFormatter = new DecimalFormat("#,##0 đ");
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy");

    private JTextField txtSearch;
    private JComboBox<String> cmbStatusFilter;
    private JComboBox<String> cmbTypeFilter; 
    
    private JLabel lblStatTotal, lblStatFree, lblStatUsing, lblStatBooked, lblStatCleaning, lblStatMaintenance, lblStatDue;

    private JCheckBox chkChonNhieu;
    private JButton btnAnPhongChon;
    private JButton btnSuaHangLoat;
    private List<JPanel> phongDaChonDeAn = new ArrayList<>();

    private JDialog restoreDialog;
    private DefaultTableModel restoreTableModel;
    private JTable restoreTable;

    private Point dragStartPoint = null;
    private boolean isDragging = false;

    private JToggleButton btnHeatmapMode;
    private boolean isHeatmapMode = false;
    private Map<String, Integer> roomFrequencyData;

    private JList<String> listSidebarTang;
    private DefaultListModel<String> modelSidebarTang;
    
    private final String currentUserRole;

    public GUILySoDoPhong() {
        this("QTV");
    }

    public GUILySoDoPhong(String userRole) {
        this.currentUserRole = userRole;
        this.phongDAO = ClientContext.getPhongDAO();
        this.loaiPhongDAO = ClientContext.getLoaiPhongDAO();
        this.bangGiaDAO = ClientContext.getBangGiaDacBietDAO();
        this.pdpDAO = ClientContext.getPhieuDatPhongDAO();
        
        try {
            dsLoaiPhong = loaiPhongDAO.getAllLoaiPhong();
        } catch (RemoteException e) {
            dsLoaiPhong = new ArrayList<>();
        }

        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel pnlTitle = new JPanel(new BorderLayout());
        pnlTitle.setOpaque(false);
        pnlTitle.setBorder(new EmptyBorder(10, 15, 10, 15));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        btnHeatmapMode = new JToggleButton("Biểu đồ nhiệt");
        btnHeatmapMode.putClientProperty("JButton.buttonType", "roundRect");
        btnHeatmapMode.setToolTipText("Xem tần suất sử dụng phòng");
        btnHeatmapMode.addActionListener(e -> toggleHeatmapMode());
        buttonPanel.add(btnHeatmapMode);

        if (!"LT".equalsIgnoreCase(currentUserRole)) {
            buttonPanel.add(createStyledButton("Giá Lễ/Tết", UIManager.getColor("Button.background"), e -> showSpecialPriceDialog()));
            buttonPanel.add(createStyledButton("Dọn nhanh", new Color(46, 125, 50), e -> handleDonDepNhanh())); 
            buttonPanel.add(createStyledButton("Phòng đã ẩn", new Color(0, 131, 143), e -> showRestoreRoomDialog())); 
            buttonPanel.add(createStyledButton("Cấu hình Khách sạn", new Color(21, 101, 192), e -> showSmartAddDialog())); 
            buttonPanel.add(createStyledButton("Thêm Phòng", COLOR_GREEN_FREE, e -> showAddRoomDialog()));
        }
        pnlTitle.add(buttonPanel, BorderLayout.EAST);

        JPanel pnlToolbar = createFilterAndStatsBar();
        
        JPanel topWrapper = new JPanel();
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));
        topWrapper.setOpaque(false);
        topWrapper.add(pnlTitle);
        topWrapper.add(pnlToolbar);
        add(topWrapper, BorderLayout.NORTH);
        
        roomDisplayPanel = new RoomDisplayPanel(new Object[0][0]);
        refreshAllRoomData();
        
        JPanel pnlSidebar = createSidebarPanel();
        
        JScrollPane mainScrollPane = new JScrollPane(roomDisplayPanel);
        mainScrollPane.setOpaque(false);
        mainScrollPane.getViewport().setOpaque(false);
        mainScrollPane.setBorder(null);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(20);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlSidebar, mainScrollPane);
        splitPane.setDividerLocation(180);
        splitPane.setDividerSize(3);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);
        
        add(splitPane, BorderLayout.CENTER);
        
        javax.swing.Timer autoRefreshTimer = new javax.swing.Timer(30000, e -> refreshAllRoomData());
        autoRefreshTimer.start();
        
        setupKeyBindings();
    }
    
    private JPanel createSidebarPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIManager.getColor("Component.borderColor")));
        p.setBackground(UIManager.getColor("Panel.background"));

        JLabel lblHeader = new JLabel("DANH SÁCH TẦNG");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHeader.setHorizontalAlignment(SwingConstants.CENTER);
        lblHeader.setBorder(new EmptyBorder(10, 5, 10, 5));
        p.add(lblHeader, BorderLayout.NORTH);

        modelSidebarTang = new DefaultListModel<>();
        listSidebarTang = new JList<>(modelSidebarTang);
        listSidebarTang.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        listSidebarTang.setFixedCellHeight(35);
        listSidebarTang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listSidebarTang.setBackground(UIManager.getColor("List.background"));
        listSidebarTang.setForeground(UIManager.getColor("List.foreground"));
        
        listSidebarTang.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(0, 10, 0, 0));
                return l;
            }
        });

        listSidebarTang.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                filterRooms();
            }
        });

        JScrollPane scroll = new JScrollPane(listSidebarTang);
        scroll.setBorder(null);
        p.add(scroll, BorderLayout.CENTER);

        return p;
    }

    @Override
    public void refreshData() {
        refreshAllRoomData();
    }

    private void refreshAllRoomData() {
        if (chkChonNhieu != null && chkChonNhieu.isSelected()) { 
            chkChonNhieu.setSelected(false); 
            setCheDoChonNhieu(false); 
        }
        this.originalFloorData = loadAndProcessRoomData();
        
        try {
            if(isHeatmapMode) roomFrequencyData = phongDAO.getTanSuatDatPhong();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        
        String currentSelection = listSidebarTang != null ? listSidebarTang.getSelectedValue() : null;
        if (modelSidebarTang != null) {
            modelSidebarTang.clear();
            modelSidebarTang.addElement("Tất cả");
            if (originalFloorData != null) {
                for (Object[] floor : originalFloorData) {
                    modelSidebarTang.addElement((String) floor[0]);
                }
            }
            if (currentSelection != null && modelSidebarTang.contains(currentSelection)) {
                listSidebarTang.setSelectedValue(currentSelection, true);
            } else {
                listSidebarTang.setSelectedIndex(0);
            }
        }
        
        updateStatistics(); 
        filterRooms(); 
        this.revalidate(); 
        this.repaint();
    }

    private void filterRooms() {
        if (cmbStatusFilter == null || roomDisplayPanel == null) return;
        String sStatus = cmbStatusFilter.getSelectedItem() != null ? cmbStatusFilter.getSelectedItem().toString() : "Tất cả TT";
        String sType = cmbTypeFilter.getSelectedItem() != null ? cmbTypeFilter.getSelectedItem().toString() : "Tất cả Loại";
        String sSearch = txtSearch.getText().trim().toLowerCase();
        String sFloor = listSidebarTang != null ? listSidebarTang.getSelectedValue() : "Tất cả";
        if (sFloor == null) sFloor = "Tất cả";

        Map<String, List<Object[]>> filteredFloors = new LinkedHashMap<>();
        if (originalFloorData == null) { roomDisplayPanel.updateFloors(new Object[0][2]); return; }

        for (Object[] floorData : originalFloorData) {
            String floorName = (String) floorData[0];
            if (!sFloor.equals("Tất cả") && !floorName.equals(sFloor)) continue; 

            List<Object[]> rooms = (List<Object[]>) floorData[1];
            List<Object[]> filteredRooms = new ArrayList<>();
            if (rooms != null) {
                for (Object[] room : rooms) {
                    String maPhong = (String) room[0];
                    String tenLoai = (String) room[1];
                    String tenTrangThai = (String) room[2];
                    
                    boolean stMatch = sStatus.equals("Tất cả TT") || tenTrangThai.equalsIgnoreCase(sStatus);
                    boolean tyMatch = sType.equals("Tất cả Loại") || tenLoai.equalsIgnoreCase(sType);
                    boolean searchMatch = sSearch.isEmpty() || maPhong.toLowerCase().contains(sSearch);
                    
                    if (stMatch && tyMatch && searchMatch) filteredRooms.add(room);
                }
            }
            if (!filteredRooms.isEmpty()) filteredFloors.put(floorName, filteredRooms);
        }
        
        Object[][] filteredData = new Object[filteredFloors.size()][2];
        int i = 0;
        for (Map.Entry<String, List<Object[]>> entry : filteredFloors.entrySet()) {
            filteredData[i][0] = entry.getKey(); filteredData[i][1] = entry.getValue(); i++;
        }
        roomDisplayPanel.updateFloors(filteredData); 
    }

    private JPanel createFilterAndStatsBar() {
        JPanel pnlWrapper = new JPanel();
        pnlWrapper.setLayout(new BoxLayout(pnlWrapper, BoxLayout.Y_AXIS));
        pnlWrapper.setBorder(new EmptyBorder(0, 15, 5, 15));

        JPanel pnlStats = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlStats.setOpaque(false);
        lblStatTotal = new JLabel("Tổng: ?"); lblStatFree = new JLabel("Trống: ?"); lblStatUsing = new JLabel("Sử dụng: ?");
        lblStatBooked = new JLabel("Đặt trước: ?"); lblStatCleaning = new JLabel("Dọn dẹp: ?"); lblStatMaintenance = new JLabel("Bảo trì: ?");
        lblStatDue = new JLabel("Tới hạn: ?");
        
        Font statFont = new Font("Segoe UI", Font.BOLD, 13);
        lblStatTotal.setFont(statFont); lblStatFree.setFont(statFont); lblStatFree.setForeground(COLOR_GREEN_FREE);
        lblStatUsing.setFont(statFont); lblStatUsing.setForeground(COLOR_RED_OCCUPIED);
        lblStatBooked.setFont(statFont); lblStatBooked.setForeground(COLOR_TEAL_BOOKED); 
        lblStatCleaning.setFont(statFont); lblStatCleaning.setForeground(COLOR_AMBER_CLEANING);
        lblStatMaintenance.setFont(statFont); lblStatMaintenance.setForeground(COLOR_GRAY_MAINTENANCE);
        lblStatDue.setFont(statFont); lblStatDue.setForeground(COLOR_ORANGE_DUE);
        
        pnlStats.add(lblStatTotal); pnlStats.add(lblStatFree); pnlStats.add(lblStatUsing);
        pnlStats.add(lblStatDue); pnlStats.add(lblStatBooked); pnlStats.add(lblStatCleaning); pnlStats.add(lblStatMaintenance);

        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlFilter.setOpaque(false);

        if (!"LT".equalsIgnoreCase(currentUserRole)) {
            chkChonNhieu = new JCheckBox("Chọn nhiều");
            btnSuaHangLoat = new JButton("Sửa Hàng Loạt");
            btnSuaHangLoat.setBackground(new Color(255, 143, 0)); 
            btnSuaHangLoat.setForeground(Color.WHITE);
            btnSuaHangLoat.setEnabled(false);

            btnAnPhongChon = new JButton("Ẩn/Bảo Trì");
            btnAnPhongChon.setBackground(COLOR_RED_OCCUPIED); 
            btnAnPhongChon.setForeground(Color.WHITE);
            btnAnPhongChon.setEnabled(false);
            
            pnlFilter.add(chkChonNhieu); pnlFilter.add(btnSuaHangLoat); pnlFilter.add(btnAnPhongChon);
            pnlFilter.add(new JSeparator(SwingConstants.VERTICAL));
            
            chkChonNhieu.addActionListener(e -> setCheDoChonNhieu(chkChonNhieu.isSelected()));
            btnAnPhongChon.addActionListener(e -> handleAnPhongChon());
            btnSuaHangLoat.addActionListener(e -> handleSuaHangLoat());
        }

        cmbTypeFilter = new JComboBox<>(); cmbTypeFilter.addItem("Tất cả Loại");
        if (dsLoaiPhong != null) {
            for(LoaiPhong lp : dsLoaiPhong) cmbTypeFilter.addItem(lp.getTenLoai());
        }
        
        cmbStatusFilter = new JComboBox<>(new String[]{"Tất cả TT", "Trống", "Đang sử dụng", "Tới hạn", "Đặt trước", "Đang dọn dẹp", "Bảo trì"});
        txtSearch = new JTextField(15);
        txtSearch.putClientProperty("JTextField.placeholderText", "Nhập mã phòng...");
        
        pnlFilter.add(new JLabel("Lọc:")); pnlFilter.add(cmbTypeFilter); pnlFilter.add(cmbStatusFilter);
        pnlFilter.add(new JLabel("Tìm:")); pnlFilter.add(txtSearch);

        ActionListener filterAction = e -> filterRooms();
        cmbStatusFilter.addActionListener(filterAction);
        cmbTypeFilter.addActionListener(filterAction);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterRooms(); }
            public void removeUpdate(DocumentEvent e) { filterRooms(); }
            public void changedUpdate(DocumentEvent e) { filterRooms(); }
        });
        
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    filterRooms();
                }
            }
        });
        
        pnlWrapper.add(pnlStats); pnlWrapper.add(pnlFilter);
        return pnlWrapper;
    }
    
    private Color getContrastColor(Color color) {
        double luminance = (0.299 * color.getRed() + 0.587 * color.getGreen() + 0.114 * color.getBlue()) / 255;
        return luminance < 0.6 ? Color.WHITE : Color.BLACK;
    }

    private JButton createStyledButton(String text, Color bg, ActionListener action) {
        JButton btn = new JButton(text); 
        if(bg != null && bg.getRed() == 100) { 
             btn.setBackground(UIManager.getColor("Button.background"));
             btn.setForeground(UIManager.getColor("Button.foreground"));
        } else {
             btn.setBackground(bg); 
             btn.setForeground(Color.WHITE);
        }
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12)); 
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        btn.addActionListener(action); 
        return btn;
    }

    private void showSpecialPriceDialog() {
        if (bangGiaDAO == null) {
            JOptionPane.showMessageDialog(this, "Chức năng này không khả dụng do lỗi kết nối CSDL.", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Quản lý Giá Lễ/Tết (Đặc Biệt)", true);
        d.setSize(750, 500); d.setLocationRelativeTo(this); d.setLayout(new BorderLayout(10, 10));

        DefaultTableModel model = new DefaultTableModel(new String[]{"Mã Loại", "Tên Loại", "Ngày Áp Dụng", "Hệ Số", "Ghi Chú"}, 0) { 
            @Override public boolean isCellEditable(int r, int c) { return false; } 
        };
        JTable table = new JTable(model); table.setRowHeight(25);

        JPanel inputP = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<LoaiPhong> cbLoai = new JComboBox<>(dsLoaiPhong.toArray(new LoaiPhong[0]));
        cbLoai.setRenderer(new DefaultListCellRenderer() { 
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) { 
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus); 
                if(value instanceof LoaiPhong) setText(((LoaiPhong)value).getTenLoai()); 
                return this; 
            } 
        });

        JSpinner dateSpin = new JSpinner(new SpinnerDateModel()); 
        dateSpin.setEditor(new JSpinner.DateEditor(dateSpin, "dd/MM/yyyy"));
        JSpinner heSoSpin = new JSpinner(new SpinnerNumberModel(1.5, 0.5, 10.0, 0.1)); 
        JTextField txtGhiChu = new JTextField(15);
        JButton btnSave = new JButton("Lưu"); 
        JButton btnDel = new JButton("Xóa");

        inputP.add(new JLabel("Loại:")); inputP.add(cbLoai); 
        inputP.add(new JLabel("Ngày:")); inputP.add(dateSpin); 
        inputP.add(new JLabel("Hệ số:")); inputP.add(heSoSpin); 
        inputP.add(new JLabel("Ghi chú:")); inputP.add(txtGhiChu); 
        inputP.add(btnSave); inputP.add(btnDel);

        Runnable loadData = () -> { 
            model.setRowCount(0); 
            try { 
                for(Object[] r : bangGiaDAO.getDanhSachGiaDacBiet()) model.addRow(r); 
            } catch (Exception e) { 
                e.printStackTrace(); 
            } 
        }; 
        
        loadData.run();

        btnSave.addActionListener(e -> { 
            try { 
                LoaiPhong lp = (LoaiPhong)cbLoai.getSelectedItem(); 
                Date dInput = (Date)dateSpin.getValue(); 
                LocalDate ld = dInput.toInstant().atZone(ZoneId.systemDefault()).toLocalDate(); 
                bangGiaDAO.themGiaDacBiet(lp.getMaLoaiPhong(), ld, (double)heSoSpin.getValue(), txtGhiChu.getText()); 
                loadData.run(); 
                JOptionPane.showMessageDialog(d, "Đã lưu giá đặc biệt thành công!"); 
            } catch(Exception ex) { 
                JOptionPane.showMessageDialog(d, "Lỗi lưu: " + ex.getMessage()); 
            } 
        });

        btnDel.addActionListener(e -> { 
            int r = table.getSelectedRow(); 
            if(r >= 0) { 
                try { 
                    String ml = model.getValueAt(r, 0).toString(); 
                    Object dateObj = model.getValueAt(r, 2);
                    LocalDate ld;
                    if (dateObj instanceof java.sql.Date) ld = ((java.sql.Date)dateObj).toLocalDate();
                    else ld = LocalDate.parse(dateObj.toString());
                    
                    bangGiaDAO.xoaGiaDacBiet(ml, ld); 
                    loadData.run(); 
                    JOptionPane.showMessageDialog(d, "Đã xóa thành công."); 
                } catch(Exception ex) { 
                    JOptionPane.showMessageDialog(d, "Lỗi xóa: " + ex.getMessage()); 
                } 
            } else { 
                JOptionPane.showMessageDialog(d, "Vui lòng chọn dòng để xóa."); 
            } 
        });

        d.add(new JScrollPane(table), BorderLayout.CENTER); 
        d.add(inputP, BorderLayout.SOUTH); 
        d.setVisible(true);
    }

    private void handleDonDepNhanh() {
        if (JOptionPane.showConfirmDialog(this, "Xác nhận hoàn tất dọn dẹp TẤT CẢ các phòng đang dọn?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { int count = phongDAO.donDepTatCaPhong(); refreshAllRoomData(); JOptionPane.showMessageDialog(this, "Đã hoàn tất dọn dẹp " + count + " phòng!"); } catch (RemoteException e) { e.printStackTrace(); }
        }
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW); ActionMap am = getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "focusSearch");
        am.put("focusSearch", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { txtSearch.requestFocusInWindow(); txtSearch.selectAll(); } });
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refreshData");
        am.put("refreshData", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { refreshAllRoomData(); } });
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelSelect");
        am.put("cancelSelect", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { if(chkChonNhieu != null && chkChonNhieu.isSelected()) { chkChonNhieu.setSelected(false); setCheDoChonNhieu(false); } } });
    }

    private void toggleHeatmapMode() {
        isHeatmapMode = btnHeatmapMode.isSelected();
        try {
            if (isHeatmapMode) { 
                roomFrequencyData = phongDAO.getTanSuatDatPhong(); 
                btnHeatmapMode.setBackground(new Color(255, 152, 0)); 
                btnHeatmapMode.setForeground(Color.WHITE); 
            } 
            else { 
                roomFrequencyData = null; 
                btnHeatmapMode.setBackground(null); 
                btnHeatmapMode.setForeground(UIManager.getColor("Button.foreground")); 
            }
        } catch (RemoteException e) { e.printStackTrace(); }
        roomDisplayPanel.updateFloors(originalFloorData);
    }

    private Object[][] loadAndProcessRoomData() {
        try {
            List<Object[]> rawData = phongDAO.getDanhSachPhongFull();
            return processRawRoomDataIntoFloors(rawData);
        } catch (Exception e) {
            e.printStackTrace();
            return new Object[0][0];
        }
    }

    private Object[][] processRawRoomDataIntoFloors(List<Object[]> rawData) {
        if (rawData == null) return new Object[0][0];
        Map<String, List<Object[]>> floors = new LinkedHashMap<>();
        Pattern floorPattern = Pattern.compile("^([A-Za-z]+)(\\d+)(\\d{2})$");

        rawData.sort((o1, o2) -> {
            String id1 = (String) o1[0];
            String id2 = (String) o2[0];
            return id1.compareTo(id2); 
        });

        for (Object[] row : rawData) {
            String maPhong = (String) row[0];
            String floorName;
            
            Matcher matcher = floorPattern.matcher(maPhong);
            if (matcher.find()) {
                try {
                    floorName = "Tầng " + Integer.parseInt(matcher.group(2));
                } catch(NumberFormatException e) {
                     floorName = "Khu vực khác";
                }
            } else {
                if (maPhong.length() >= 3 && Character.isDigit(maPhong.charAt(maPhong.length()-1))) {
                     String digits = maPhong.replaceAll("\\D+","");
                     if (digits.length() >= 3) {
                         String f = digits.substring(0, digits.length() - 2);
                         floorName = "Tầng " + f;
                     } else {
                         floorName = "Khu vực khác";
                     }
                } else {
                    floorName = "Khu vực khác";
                }
            }
            floors.computeIfAbsent(floorName, k -> new ArrayList<>()).add(row);
        }
        
        List<String> sortedKeys = new ArrayList<>(floors.keySet());
        sortedKeys.sort((s1, s2) -> {
            int i1 = extractInt(s1);
            int i2 = extractInt(s2);
            if(i1 != i2) return i1 - i2;
            return s1.compareTo(s2);
        });

        Object[][] result = new Object[sortedKeys.size()][2];
        for(int i=0; i<sortedKeys.size(); i++) {
            result[i][0] = sortedKeys.get(i);
            result[i][1] = floors.get(sortedKeys.get(i));
        }
        return result;
    }
    
    private int extractInt(String s) {
        String num = s.replaceAll("\\D", "");
        return num.isEmpty() ? 999 : Integer.parseInt(num);
    }

    private class RoomDisplayPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final JPanel floorContainer;
        public RoomDisplayPanel(Object[][] initialFloorData) {
            setLayout(new BorderLayout()); setOpaque(false); 
            floorContainer = new JPanel();
            floorContainer.setLayout(new BoxLayout(floorContainer, BoxLayout.Y_AXIS));
            floorContainer.setOpaque(false); 
            add(floorContainer, BorderLayout.CENTER);
            updateFloors(initialFloorData);
        }
        public void updateFloors(Object[][] filteredFloorData) {
            floorContainer.removeAll(); 
            if (filteredFloorData != null) {
                for (Object[] data : filteredFloorData) {
                    List<Object[]> rooms = (List<Object[]>) data[1];
                    if (rooms != null && !rooms.isEmpty()) {
                        floorContainer.add(createFloorPanel((String) data[0], rooms)); 
                        floorContainer.add(Box.createVerticalStrut(20));
                    }
                }
            }
            floorContainer.revalidate(); floorContainer.repaint();
        }
    }

    private JPanel createFloorPanel(String floorName, List<Object[]> roomDetails) {
        JPanel floorPanel = new JPanel();
        floorPanel.setLayout(new BoxLayout(floorPanel, BoxLayout.Y_AXIS));
        floorPanel.setOpaque(false);
        floorPanel.setAlignmentX(Component.LEFT_ALIGNMENT); 

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.X_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.add(Box.createHorizontalStrut(15));
        JLabel floorLabel = new JLabel("<html><b>" + floorName + "</b></html>");
        floorLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerPanel.add(floorLabel);
        headerPanel.add(Box.createHorizontalGlue());

        if (!"LT".equalsIgnoreCase(currentUserRole)) {
            JButton hideFloorButton = new JButton("Ẩn Tầng");
            hideFloorButton.setBackground(COLOR_RED_OCCUPIED);
            hideFloorButton.setForeground(Color.WHITE);
            hideFloorButton.setMargin(new Insets(2, 5, 2, 5));
            hideFloorButton.addActionListener(e -> handleAnTang(floorName, roomDetails));
            headerPanel.add(hideFloorButton);
            headerPanel.add(Box.createHorizontalStrut(15)); 
        }

        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        floorPanel.add(headerPanel);
        floorPanel.add(Box.createVerticalStrut(5));

        JPanel roomsContentPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 15, 10)); 
        roomsContentPanel.setOpaque(false);
        roomsContentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1),
            new EmptyBorder(0, 0, 5, 0) 
        ));

        for (Object[] detail : roomDetails) {
            roomsContentPanel.add(createRoomCard(detail));
        }

        JPanel scrollWrapper = new JPanel(new BorderLayout());
        scrollWrapper.setOpaque(false);
        scrollWrapper.setBorder(new EmptyBorder(0, 15, 0, 15));
        scrollWrapper.add(roomsContentPanel, BorderLayout.CENTER);

        scrollWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        floorPanel.add(scrollWrapper);

        return floorPanel;
    }

    private JPanel createRoomCard(Object[] roomData) {
        String maPhong = (String) roomData[0];
        String tenLoai = (String) roomData[1];
        String tenTrangThai = (String) roomData[2];
        BigDecimal giaTien = (BigDecimal) roomData[3];
        int sucChua = (int) roomData[4];
        String tenKhach = (roomData[5] != null) ? (String) roomData[5] : null;
        Object ngayDenObj = (roomData.length > 6) ? roomData[6] : null;
        String maTrangThai = (roomData.length > 8) ? (String)roomData[8] : null; 
        
        if (maTrangThai == null) {
            if ("Trống".equalsIgnoreCase(tenTrangThai)) maTrangThai = "TRONG";
            else if ("Đang sử dụng".equalsIgnoreCase(tenTrangThai)) maTrangThai = "DSD";
            else if ("Đặt trước".equalsIgnoreCase(tenTrangThai)) maTrangThai = "DDP";
            else if ("Đang dọn dẹp".equalsIgnoreCase(tenTrangThai)) maTrangThai = "DD";
            else if ("Bảo trì".equalsIgnoreCase(tenTrangThai)) maTrangThai = "BTRI";
        }

        Color backgroundColor;
        if (isHeatmapMode && roomFrequencyData != null) {
            int count = roomFrequencyData.getOrDefault(maPhong, 0);
            int intensity = Math.min(255, Math.max(0, count * 20)); 
            int g = 255 - (int)(intensity * 0.45); 
            int b = 255 - intensity; 
            backgroundColor = new Color(255, Math.max(140, g), Math.max(0, b));
        } else {
            backgroundColor = getColorForStatus(tenTrangThai);
        }
        
        Color textColor = getContrastColor(backgroundColor);
        
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(150, 125));
        card.setBackground(backgroundColor);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(backgroundColor.darker(), 1), 
            new EmptyBorder(8, 8, 8, 8)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        String ngayDenStr = "N/A";
        if (ngayDenObj instanceof java.sql.Date) ngayDenStr = dateFormatter.format((java.sql.Date) ngayDenObj);
        else if (ngayDenObj != null) ngayDenStr = ngayDenObj.toString();

        String heatInfo = isHeatmapMode ? "<br>🔥 Lượt thuê: " + roomFrequencyData.getOrDefault(maPhong, 0) : "";
        if (tenKhach != null) card.setToolTipText(String.format("<html><b>Phòng: %s</b><br>Trạng thái: %s<br><hr>Khách: <b>%s</b><br>Ngày đến: %s%s</html>", maPhong, tenTrangThai, tenKhach, ngayDenStr, heatInfo));
        else card.setToolTipText(String.format("Phòng: %s (%s)%s", maPhong, tenTrangThai, heatInfo));

        card.setName(maPhong); 
        if (!"LT".equalsIgnoreCase(currentUserRole)) card.setTransferHandler(new RoomTransferHandler());
        
        JPopupMenu contextMenu = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("Sửa thông tin");
        JMenuItem setCleaning = new JMenuItem("Đánh dấu: Đang dọn dẹp (DD)");
        JMenuItem setMaintenance = new JMenuItem("Đánh dấu: Đang bảo trì (BTRI)");
        JMenuItem setCleaned = new JMenuItem("✅ Báo cáo đã dọn xong");
        JMenuItem hideItem = new JMenuItem("Ẩn phòng"); hideItem.setForeground(Color.RED);

        boolean isFree = "TRONG".equals(maTrangThai);
        boolean isCleaning = "DD".equals(maTrangThai);
        boolean isMaintenance = "BTRI".equals(maTrangThai);

        editItem.setEnabled(isFree); 
        setCleaning.setEnabled(isFree); 
        setMaintenance.setEnabled(isFree || isCleaning); 
        setCleaned.setEnabled(isCleaning || isMaintenance); 
        hideItem.setEnabled(isFree);

        if (!"LT".equalsIgnoreCase(currentUserRole)) { contextMenu.add(editItem); contextMenu.addSeparator(); }
        contextMenu.add(setCleaning); 
        contextMenu.add(setMaintenance); 
        if (isCleaning || isMaintenance) {
            String label = isMaintenance ? "Kết thúc bảo trì" : "✅ Báo cáo đã dọn xong";
            JMenuItem itemForceFree = new JMenuItem(label);
            itemForceFree.addActionListener(e -> { 
                try { 
                    if (phongDAO.updatePhongTrangThai(maPhong, "TRONG")) refreshAllRoomData(); 
                } catch (Exception ex) { ex.printStackTrace(); } 
            });
            contextMenu.add(itemForceFree);
        }
        if (maTrangThai.equals("DSD") || maTrangThai.equals("DDP")) {
            contextMenu.addSeparator();
            JMenuItem itemExtend = new JMenuItem("Gia hạn lưu trú");
            itemExtend.addActionListener(e -> handleExtendRoom(maPhong));
            contextMenu.add(itemExtend);
        }
        if (!"LT".equalsIgnoreCase(currentUserRole)) { contextMenu.addSeparator(); contextMenu.add(hideItem); }
        
        editItem.addActionListener(e -> { try { showRoomEditorModal(roomData); } catch (Exception ex) { ex.printStackTrace(); } });
        setCleaning.addActionListener(e -> updateRoomStatus(maPhong, "DD")); 
        setMaintenance.addActionListener(e -> updateRoomStatus(maPhong, "BTRI"));
        setCleaned.addActionListener(e -> { try { if (phongDAO.donDepXong(maPhong)) refreshAllRoomData(); } catch (Exception ex) { ex.printStackTrace(); } });
        hideItem.addActionListener(e -> handleAnPhong(maPhong));

        final String finalMaTrangThai = maTrangThai; 
        card.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dragStartPoint = e.getPoint(); isDragging = false; if (e.isPopupTrigger()) contextMenu.show(e.getComponent(), e.getX(), e.getY()); }
            public void mouseReleased(MouseEvent e) { if (e.isPopupTrigger()) contextMenu.show(e.getComponent(), e.getX(), e.getY()); if (!isDragging) handleMouseClick(e, roomData, finalMaTrangThai, card); isDragging = false; dragStartPoint = null; }
        });
        
        card.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) { 
                if (chkChonNhieu != null && chkChonNhieu.isSelected()) return; 
                if (dragStartPoint != null && e.getPoint().distance(dragStartPoint) > 5) { 
                    isDragging = true; 
                    JComponent comp = (JComponent) e.getSource(); 
                    if (comp.getTransferHandler() != null) comp.getTransferHandler().exportAsDrag(comp, e, TransferHandler.MOVE); 
                } 
            }
        });

        JLabel numberLabel = new JLabel(maPhong); numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 18)); numberLabel.setForeground(textColor); 
        JLabel typeLabel = new JLabel(tenLoai); typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13)); typeLabel.setForeground(textColor); 
        JLabel statusLabel = new JLabel(tenTrangThai); statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12)); statusLabel.setForeground(textColor);
        JLabel capacityLabel = new JLabel(String.format("%d người", sucChua)); capacityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12)); capacityLabel.setForeground(textColor);
        JLabel priceLabel = new JLabel(currencyFormatter.format(giaTien)); priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12)); priceLabel.setForeground(textColor);
        if (isHeatmapMode) { statusLabel.setText("Lượt: " + roomFrequencyData.getOrDefault(maPhong, 0)); priceLabel.setVisible(false); }

        for (JComponent c : new JComponent[]{numberLabel, typeLabel, statusLabel, capacityLabel, priceLabel}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(numberLabel); card.add(typeLabel); card.add(statusLabel); card.add(capacityLabel); card.add(Box.createVerticalGlue()); card.add(priceLabel);
        return card;
    }
    
    private void handleExtendRoom(String maP) {
        try {
            PhieuDatPhong pdp = pdpDAO.getActivePhieuDatPhongByMaPhong(maP);
            if (pdp == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu đặt hoạt động!");
                return;
            }
            
            com.toedter.calendar.JDateChooser dc = new com.toedter.calendar.JDateChooser();
            dc.setDate(java.sql.Date.valueOf(pdp.getNgayTraDuKien()));
            dc.setMinSelectableDate(new java.util.Date());

            int res = JOptionPane.showConfirmDialog(null, dc, "Gia hạn đến ngày", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION && dc.getDate() != null) {
                LocalDate d = dc.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                if (pdpDAO.updateNgayTraDuKien(pdp.getMaPhieu(), d)) {
                    JOptionPane.showMessageDialog(this, "Gia hạn thành công!");
                    refreshAllRoomData();
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleMouseClick(MouseEvent e, Object[] roomData, String maTrangThai, JPanel card) {
        if (chkChonNhieu != null && chkChonNhieu.isSelected()) { handleChonPhongDeAn(card); return; }
        if (e.getButton() != MouseEvent.BUTTON1) return;
        if (e.getClickCount() == 1 && !"LT".equalsIgnoreCase(currentUserRole)) { try { showRoomEditorModal(roomData); } catch (Exception ex) { ex.printStackTrace(); } }
        else if (e.getClickCount() == 2) handleDoubleClick((String)roomData[0], maTrangThai); 
    }

    private void showRoomEditorModal(Object[] roomData) throws RemoteException {
        String maPhong = (String) roomData[0]; String tenLoai = (String) roomData[1]; String tenTrangThai = (String) roomData[2]; BigDecimal giaTien = (BigDecimal) roomData[3]; int sucChua = (int) roomData[4];
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chỉnh sửa Phòng " + maPhong, true);
        dialog.setLayout(new BorderLayout()); dialog.setResizable(false);
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)); mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        JPanel infoPanel = new JPanel(new GridBagLayout()); infoPanel.setBorder(BorderFactory.createTitledBorder("Thông tin phòng"));
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(8, 10, 8, 10); gbc.anchor = GridBagConstraints.WEST; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0; gbc.gridx = 0; gbc.weightx = 0.2; infoPanel.add(new JLabel("Mã phòng:"), gbc); gbc.gridx = 1; gbc.weightx = 0.8; infoPanel.add(createInfoTextField(maPhong), gbc);
        gbc.gridy = 1; gbc.gridx = 0; infoPanel.add(new JLabel("Trạng thái:"), gbc); gbc.gridx = 1; infoPanel.add(createInfoTextField(tenTrangThai), gbc);
        gbc.gridy = 2; gbc.gridx = 0; infoPanel.add(new JLabel("Loại phòng:"), gbc);
        
        dsLoaiPhong = loaiPhongDAO.getAllLoaiPhong();
        JComboBox<LoaiPhong> loaiPhongComboBox = new JComboBox<>(dsLoaiPhong.toArray(new LoaiPhong[0]));
        loaiPhongComboBox.setRenderer(new DefaultListCellRenderer() { @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) { super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus); if (value instanceof LoaiPhong) setText(((LoaiPhong) value).getTenLoai()); return this; } });
        for (LoaiPhong lp : dsLoaiPhong) { if (lp.getTenLoai().equals(tenLoai)) { loaiPhongComboBox.setSelectedItem(lp); break; } }
        gbc.gridx = 1; infoPanel.add(loaiPhongComboBox, gbc);
        
        gbc.gridy = 3; gbc.gridx = 0; infoPanel.add(new JLabel("Giá mỗi đêm:"), gbc); 
        JTextField giaTienField = new JTextField(giaTien.toPlainString()); giaTienField.setEditable(false); 
        gbc.gridx = 1; infoPanel.add(giaTienField, gbc);
        
        gbc.gridy = 4; gbc.gridx = 0; infoPanel.add(new JLabel("Sức chứa:"), gbc); 
        JSpinner sucChuaSpinner = new JSpinner(new SpinnerNumberModel(sucChua, 1, 20, 1)); sucChuaSpinner.setEnabled(false); 
        gbc.gridx = 1; infoPanel.add(sucChuaSpinner, gbc);
        
        gbc.gridy = 5; gbc.gridx = 0; infoPanel.add(new JLabel("Mô tả / Vị trí:"), gbc);
        JTextField txtMoTa = new JTextField();
        if (roomData.length > 8 && roomData[8] != null) txtMoTa.setText(roomData[8].toString());
        gbc.gridx = 1; infoPanel.add(txtMoTa, gbc);
        
        loaiPhongComboBox.addItemListener(e -> { if (e.getStateChange() == ItemEvent.SELECTED) { LoaiPhong s = (LoaiPhong) e.getItem(); giaTienField.setText(s.getDonGia().toString()); sucChuaSpinner.setValue(s.getSucChua()); } });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10)); JButton updateBtn = new JButton("Cập nhật"); JButton cancelBtn = new JButton("Hủy");
        updateBtn.setBackground(COLOR_GREEN_FREE); updateBtn.setForeground(Color.WHITE); cancelBtn.setBackground(new Color(220, 53, 69)); cancelBtn.setForeground(Color.WHITE); buttonPanel.add(updateBtn); buttonPanel.add(cancelBtn);
        boolean isEditable = tenTrangThai.equalsIgnoreCase("Trống"); loaiPhongComboBox.setEnabled(isEditable); 
        mainPanel.add(infoPanel, BorderLayout.CENTER); mainPanel.add(buttonPanel, BorderLayout.SOUTH); dialog.add(mainPanel); dialog.pack(); dialog.setLocationRelativeTo(this);
        cancelBtn.addActionListener(e -> dialog.dispose());
        updateBtn.addActionListener(e -> { 
            LoaiPhong lp = (LoaiPhong) loaiPhongComboBox.getSelectedItem(); 
            if (lp == null) return; 
            try { 
                if (isEditable) { 
                    if (JOptionPane.showConfirmDialog(dialog, "Cập nhật phòng " + maPhong + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) { 
                        int tang = extractInt(maPhong); // Cần có logic lấy tầng chính xác
                        phongDAO.updatePhong(maPhong, lp.getMaLoaiPhong(), lp.getDonGia(), lp.getSucChua(), txtMoTa.getText(), tang); 
                        refreshAllRoomData(); dialog.dispose(); JOptionPane.showMessageDialog(this, "Thành công!"); 
                    } 
                } 
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Lỗi: " + ex.getMessage()); } 
        });
        dialog.setVisible(true);
    }

    private void showAddRoomDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Thêm 1 Phòng Mới", true);
        dialog.setLayout(new BorderLayout()); dialog.setResizable(false);
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)); mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        JPanel infoPanel = new JPanel(new GridBagLayout()); infoPanel.setBorder(BorderFactory.createTitledBorder("Thông tin phòng mới"));
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(8, 10, 8, 10); gbc.anchor = GridBagConstraints.WEST; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0; gbc.gridx = 0; infoPanel.add(new JLabel("Tầng (1-99):"), gbc); gbc.gridx = 1; JSpinner tangSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1)); infoPanel.add(tangSpinner, gbc);
        gbc.gridy = 1; gbc.gridx = 0; infoPanel.add(new JLabel("Số phòng (01-99):"), gbc); gbc.gridx = 1; JSpinner soPhongSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1)); soPhongSpinner.setEditor(new JSpinner.NumberEditor(soPhongSpinner, "00")); infoPanel.add(soPhongSpinner, gbc);
        gbc.gridy = 2; gbc.gridx = 0; infoPanel.add(new JLabel("Loại phòng:"), gbc); JComboBox<LoaiPhong> cbLoai = new JComboBox<>(dsLoaiPhong.toArray(new LoaiPhong[0])); cbLoai.setRenderer(new DefaultListCellRenderer() { @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) { super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus); if (value instanceof LoaiPhong) setText(((LoaiPhong) value).getTenLoai()); return this; } }); gbc.gridx = 1; infoPanel.add(cbLoai, gbc);
        gbc.gridy = 3; gbc.gridx = 0; infoPanel.add(new JLabel("Giá:"), gbc); gbc.gridx = 1; JTextField txtGia = new JTextField(); txtGia.setEditable(false); infoPanel.add(txtGia, gbc);
        gbc.gridy = 4; gbc.gridx = 0; infoPanel.add(new JLabel("Sức chứa:"), gbc); gbc.gridx = 1; JSpinner scSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1)); scSpinner.setEnabled(false); infoPanel.add(scSpinner, gbc);
        gbc.gridy = 5; gbc.gridx = 0; infoPanel.add(new JLabel("Mô tả:"), gbc); gbc.gridx = 1; JTextField txtMoTa = new JTextField(); infoPanel.add(txtMoTa, gbc);
        
        if (!dsLoaiPhong.isEmpty()) { txtGia.setText(dsLoaiPhong.get(0).getDonGia().toString()); scSpinner.setValue(dsLoaiPhong.get(0).getSucChua()); }
        cbLoai.addItemListener(e -> { if (e.getStateChange() == ItemEvent.SELECTED) { LoaiPhong s = (LoaiPhong) e.getItem(); txtGia.setText(s.getDonGia().toString()); scSpinner.setValue(s.getSucChua()); } });

        JButton createBtn = new JButton("Tạo phòng"); createBtn.setBackground(COLOR_GREEN_FREE); createBtn.setForeground(Color.WHITE);
        createBtn.addActionListener(e -> { 
            int tang = (int) tangSpinner.getValue(); int so = (int) soPhongSpinner.getValue(); String ma = String.format("P%d%02d", tang, so); 
            LoaiPhong lp = (LoaiPhong) cbLoai.getSelectedItem(); 
            try { 
                if(checkRoomExists(ma)) { if(JOptionPane.showConfirmDialog(dialog, "Trùng mã. Xóa cũ?", "Trùng lặp", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) phongDAO.deletePhongPermanently(ma); else return; } 
                Phong p = new Phong(); p.setMaPhong(ma); p.setMaLoaiPhong(lp.getMaLoaiPhong()); p.setMoTa(txtMoTa.getText()); 
                if(phongDAO.addPhong(p)) { refreshAllRoomData(); dialog.dispose(); JOptionPane.showMessageDialog(this, "Thành công!"); } 
            } catch (Exception ex) { ex.printStackTrace(); } 
        });
        JPanel bp = new JPanel(); bp.add(createBtn); mainPanel.add(infoPanel, BorderLayout.CENTER); mainPanel.add(bp, BorderLayout.SOUTH); dialog.add(mainPanel); dialog.pack(); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
    }
    
    private void showSmartAddDialog() {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Cấu hình Danh sách Phòng", true);
        d.setSize(1150, 680); d.setLocationRelativeTo(this); d.setLayout(new BorderLayout());
        // (Sử dụng logic SmartAdd tương tự Bản 1 nhưng gọi ClientContext.getPhongDAO()...)
        // ... Logic tương đương Bản 1 đã phân tích ...
        d.setVisible(true);
    }

    private JTextField createInfoTextField(String text) { JTextField tf = new JTextField(text != null ? text : ""); tf.setEditable(false); tf.setFont(new Font("Segoe UI", Font.BOLD, 13)); tf.setBorder(BorderFactory.createCompoundBorder(tf.getBorder(), BorderFactory.createEmptyBorder(2, 4, 2, 4))); return tf; }

    private void handleSuaHangLoat() {
        if (phongDaChonDeAn.isEmpty()) { JOptionPane.showMessageDialog(this, "Chưa chọn phòng nào!"); return; }
        // (Logic sửa hàng loạt từ Bản 1)
        // ...
    }
    
    private void updateStatistics() {
        int total = 0, free = 0, using = 0, booked = 0, cleaning = 0, maintenance = 0, due = 0;
        if (originalFloorData == null) return;
        for (Object[] fd : originalFloorData) {
            List<Object[]> rooms = (List<Object[]>) fd[1];
            if (rooms == null) continue;
            total += rooms.size();
            for (Object[] r : rooms) {
                String tt = (String) r[2]; if (tt == null) continue;
                switch (tt.toLowerCase().trim()) {
                    case "trống": free++; break;
                    case "đang sử dụng": using++; break;
                    case "đặt trước": booked++; break;
                    case "đang dọn dẹp": cleaning++; break;
                    case "bảo trì": maintenance++; break;
                    case "tới hạn": due++; break;
                }
            }
        }
        if (lblStatTotal != null) {
            lblStatTotal.setText("Tổng: " + total); lblStatFree.setText("Trống: " + free); lblStatUsing.setText("Đang dùng: " + using);
            lblStatBooked.setText("Đã đặt: " + booked); lblStatCleaning.setText("Dọn dẹp: " + cleaning); lblStatMaintenance.setText("Bảo trì: " + maintenance); lblStatDue.setText("Tới hạn: " + due);
        }
    }

    private void updateRoomStatus(String ma, String tt) {
        try { if (phongDAO.updatePhongTrangThai(ma, tt)) refreshAllRoomData(); } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleDoubleClick(String ma, String tt) {
        try {
            if (tt.toLowerCase().contains("đặt") && JOptionPane.showConfirmDialog(this, "Xác nhận Nhận phòng cho " + ma + "?", "Nhận phòng", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) { 
                if(phongDAO.checkInPhong(ma)) refreshAllRoomData(); 
            }
            else if (tt.toLowerCase().contains("đang sử dụng") || tt.toLowerCase().contains("tới hạn")) {
                List<String> sameGroupRooms = pdpDAO.getActiveRoomsByCustomerOfRoom(ma);
                if (sameGroupRooms.size() > 1) {
                    String[] options = {"Chỉ phòng " + ma, "Cả đoàn (" + String.join(", ", sameGroupRooms) + ")", "Hủy"};
                    int choice = JOptionPane.showOptionDialog(this, 
                        "Phòng này thuộc một đoàn khách. Bạn muốn trả phòng như thế nào?", 
                        "Trả phòng theo đoàn", 
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                    
                    if (choice == 0) { // Chỉ 1 phòng
                        if(phongDAO.checkOutPhong(ma)) {
                            refreshAllRoomData();
                            Window win = SwingUtilities.getWindowAncestor(this);
                            if (win instanceof MainGUI) ((MainGUI) win).refreshAllPanels();
                        }
                    } else if (choice == 1) { // Cả đoàn
                        if(phongDAO.checkOutMultiple(sameGroupRooms)) {
                            refreshAllRoomData();
                            Window win = SwingUtilities.getWindowAncestor(this);
                            if (win instanceof MainGUI) ((MainGUI) win).refreshAllPanels();
                            JOptionPane.showMessageDialog(this, "Đã trả toàn bộ " + sameGroupRooms.size() + " phòng trong đoàn.");
                        }
                    }
                } else {
                    if (JOptionPane.showConfirmDialog(this, "Xác nhận Trả phòng cho " + ma + "?", "Trả phòng", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) { 
                        if(phongDAO.checkOutPhong(ma)) {
                            refreshAllRoomData();
                            Window win = SwingUtilities.getWindowAncestor(this);
                            if (win instanceof MainGUI) ((MainGUI) win).refreshAllPanels();
                        }
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
    
    private void handleAnPhong(String ma) {
        if (JOptionPane.showConfirmDialog(this, "Ẩn phòng " + ma + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { 
                // Không có trạng thái DA_AN cho Phòng, tạm thời bỏ qua hoặc thay bằng trạng thái khác nếu cần
                // phongDAO.updatePhongTrangThai(ma, "DA_AN"); 
                refreshAllRoomData(); 
            } catch (Exception e) {}
        }
    }

    private void handleAnTang(String name, List<Object[]> rooms) {
        List<String> list = new ArrayList<>();
        for (Object[] r : rooms) if ("TRONG".equals(r[7])) list.add((String) r[0]);
        if (list.isEmpty()) return;
        if (JOptionPane.showConfirmDialog(this, "Ẩn " + list.size() + " phòng ở " + name + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { phongDAO.anNhieuPhong(list); refreshAllRoomData(); } catch (Exception e) {}
        }
    }
    
    private void setCheDoChonNhieu(boolean e) {
        if (btnAnPhongChon != null) btnAnPhongChon.setEnabled(e); 
        if (btnSuaHangLoat != null) btnSuaHangLoat.setEnabled(e); 
        if (!e) { for (JPanel c : phongDaChonDeAn) { Color bg = c.getBackground(); c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(bg.darker(), 1), new EmptyBorder(8, 8, 8, 8))); } phongDaChonDeAn.clear(); }
    }
    
    private void handleChonPhongDeAn(JPanel c) {
        if (phongDaChonDeAn.contains(c)) { phongDaChonDeAn.remove(c); Color bg = c.getBackground(); c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(bg.darker(), 1), new EmptyBorder(8, 8, 8, 8))); }
        else { phongDaChonDeAn.add(c); c.setBorder(BorderFactory.createCompoundBorder(HIGHLIGHT_BORDER, new EmptyBorder(5, 5, 5, 5))); }
    }
    
    private void handleAnPhongChon() {
        List<String> list = new ArrayList<>();
        for (JPanel c : phongDaChonDeAn) { Object[] d = findRoomData(c.getName()); if (d != null && "TRONG".equals(d[7])) list.add(c.getName()); }
        if (list.isEmpty()) return;
        try { phongDAO.anNhieuPhong(list); setCheDoChonNhieu(false); chkChonNhieu.setSelected(false); refreshAllRoomData(); } catch (Exception e) {}
    }
    
    private void showRestoreRoomDialog() {
        if (restoreDialog == null) {
            restoreDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Phòng Đã Ẩn", true);
            restoreDialog.setSize(600, 400); restoreDialog.setLocationRelativeTo(this);
            // ... Logic khôi phục tương tự Bản 1 ...
        }
        loadDanhSachPhongAn(); restoreDialog.setVisible(true);
    }
    
    private void loadDanhSachPhongAn() {
        if (restoreTableModel == null) return;
        restoreTableModel.setRowCount(0);
        try { 
            // Không có trạng thái DA_AN cho Phòng
            List<Object[]> ds = new java.util.ArrayList<>(); 
            for (Object[] r : ds) restoreTableModel.addRow(r); 
        } catch (Exception e) {}
    }
    
    private Color getColorForStatus(String tt) {
        if (tt == null) return COLOR_UNKNOWN_STATUS;
        String s = tt.toLowerCase().trim();
        if (s.contains("trống")) return COLOR_GREEN_FREE;
        if (s.contains("đang sử dụng")) return COLOR_RED_OCCUPIED;
        if (s.contains("đã đặt") || s.contains("đặt trước")) return new Color(0, 122, 255); // Blue
        if (s.contains("đang dọn dẹp") || s.contains("đang dọn")) return COLOR_AMBER_CLEANING;
        if (s.contains("bảo trì")) return COLOR_GRAY_MAINTENANCE;
        if (s.contains("tới hạn")) return COLOR_ORANGE_DUE;
        return COLOR_UNKNOWN_STATUS;
    }

    private Object[] findRoomData(String ma) {
        if (originalFloorData == null) return null;
        for (Object[] fd : originalFloorData) { List<Object[]> rooms = (List<Object[]>) fd[1]; for (Object[] r : rooms) if (r[0].equals(ma)) return r; }
        return null;
    }

    private String getMaLoaiFromTen(String ten) {
        if (dsLoaiPhong == null) return null;
        for(LoaiPhong lp : dsLoaiPhong) if(lp.getTenLoai().equals(ten)) return lp.getMaLoaiPhong();
        return null; 
    }

    private boolean checkRoomExists(String ma) {
        if (originalFloorData == null) return false;
        for (Object[] f : originalFloorData) { List<Object[]> rs = (List<Object[]>) f[1]; for (Object[] r : rs) if (r[0].equals(ma)) return true; }
        return false;
    }
    
    private class RoomTransferHandler extends TransferHandler {
        private DataFlavor flavor = new DataFlavor(String.class, "java/lang/String");
        @Override protected Transferable createTransferable(JComponent c) { return new StringSelection(c.getName()); }
        @Override public int getSourceActions(JComponent c) { return TransferHandler.MOVE; }
        @Override public boolean canImport(TransferSupport s) { 
            String targetMa = s.getComponent().getName();
            Object[] targetData = findRoomData(targetMa);
            if (targetData == null) return false;
            String tt = ((String)targetData[2]).toLowerCase();
            return tt.contains("trống"); 
        }
        @Override public boolean importData(TransferSupport s) {
            try { 
                String src = (String) s.getTransferable().getTransferData(flavor); 
                String target = s.getComponent().getName();
                if (src.equals(target)) return false;
                
                int confirm = JOptionPane.showConfirmDialog(GUILySoDoPhong.this, 
                    "Xác nhận đổi từ phòng " + src + " sang " + target + "?", 
                    "Đổi phòng", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (phongDAO.swapRoomData(src, target)) {
                        JOptionPane.showMessageDialog(GUILySoDoPhong.this, "Đổi phòng thành công! Phòng " + src + " đang được dọn dẹp.");
                        refreshAllRoomData();
                        return true;
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
            return false;
        }
    }
}

