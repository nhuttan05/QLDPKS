package GUI;

import java.awt.*;
import java.awt.event.*;
import java.awt.print.PrinterException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import javax.swing.text.html.HTMLEditorKit;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;

import DAO.INhanVienDAO;
import Entity.NhanVien;
import enums.TrangThaiNhanVien;
import Util.ClientContext;
import GUI.main.MainGUI;

/**
 * QuanLyNhanVienGUI — Hệ thống quản lý nhân sự tập trung (Jade Edition).
 * - Quản lý hồ sơ nhân viên, chức vụ, giới tính và thông tin liên lạc.
 * - Giám sát ca trực thời gian thực qua hệ thống Badge Badge thông minh.
 * - Tích hợp quản lý hợp đồng lao động điện tử và in ấn trực tiếp.
 * - Phân quyền truy cập dựa trên vai trò (QTV, Quản lý, Lễ tân).
 */
public class QuanLyNhanVienGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    // --- Bảng màu Jade Edition ---
    private static final Color PRIMARY = new Color(0x059669); // Emerald 600
    private static final Color SUCCESS = new Color(0x10b981); // Emerald 500
    private static final Color WARNING = new Color(0xf59e0b); // Amber 500
    private static final Color DANGER  = new Color(0xef4444); // Red 500

    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_VALUE = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_ERROR = new Font("Segoe UI", Font.ITALIC, 11);

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JComboBox<String> cboFilter;
    
    private JButton btnContract;
    private JButton btnPromote;
    private JButton btnStatus;
    private JButton btnEdit;
    private JButton btnAdd;
    
    private int currentPage = 1;
    private int rowsPerPage = 20;
    private int totalPages = 1;
    private JTextField txtPage;
    private JLabel lblTotalPages;
    private JButton btnFirst, btnPrev, btnNext, btnLast;
    private JLabel lblStatus;

    private List<Object[]> allDataCache = new ArrayList<>();
    private List<Object[]> filteredDataCache = new ArrayList<>();
    
    private JLabel lblTotalValue, lblActiveValue, lblLeaveValue;
    
    private String currentUserRole = "QTV";

    public void setCurrentUserRole(String role) { this.currentUserRole = role; }

    public QuanLyNhanVienGUI() {
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        try {
            initUI();
            loadData();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private void initUI() {
        JPanel pnlHeader = new JPanel(new GridLayout(1, 3, 30, 0)); 
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new Dimension(0, 90)); 
        
        lblTotalValue = new JLabel("0");
        lblActiveValue = new JLabel("0");
        lblLeaveValue = new JLabel("0");
        
        pnlHeader.add(createStatPanel("TỔNG NHÂN VIÊN", lblTotalValue, new Color(59, 130, 246)));
        pnlHeader.add(createStatPanel("ĐANG LÀM VIỆC", lblActiveValue, new Color(34, 197, 94)));
        pnlHeader.add(createStatPanel("ĐÃ NGHỈ VIỆC", lblLeaveValue, UIManager.getColor("Label.disabledForeground")));
        
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlMain = new JPanel(new BorderLayout(0, 15));
        pnlMain.setOpaque(false);

        JPanel pnlToolbar = new JPanel(new BorderLayout());
        pnlToolbar.setOpaque(false);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlSearch.setOpaque(false);
        
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(280, 40));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Nhập tên, mã hoặc SĐT để tìm...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        
        cboFilter = new JComboBox<>(new String[]{"Tất cả trạng thái", "Đang làm việc", "Đã nghỉ"});
        cboFilter.setPreferredSize(new Dimension(160, 40));
        
        pnlSearch.add(txtSearch);
        pnlSearch.add(cboFilter);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlActions.setOpaque(false);

        btnContract = createStyledButton("Hợp Đồng", PRIMARY);
        btnPromote = createStyledButton("Đổi Chức Vụ", new Color(124, 58, 237));
        btnStatus = createStyledButton("Đổi Trạng Thái", WARNING);
        btnStatus.setPreferredSize(new Dimension(150, 38)); 
        btnEdit = createStyledButton("Sửa", UIManager.getColor("Component.borderColor"));
        btnEdit.setForeground(UIManager.getColor("Button.foreground"));
        btnAdd = createStyledButton("Thêm Mới", SUCCESS);

        if ("LT".equals(currentUserRole)) {
            btnContract.setVisible(false); btnPromote.setVisible(false);
            btnStatus.setVisible(false); btnEdit.setVisible(false); btnAdd.setVisible(false);
        }

        pnlActions.add(btnContract);
        pnlActions.add(btnPromote);
        pnlActions.add(btnStatus);
        pnlActions.add(btnEdit);
        pnlActions.add(btnAdd);

        pnlToolbar.add(pnlSearch, BorderLayout.WEST);
        pnlToolbar.add(pnlActions, BorderLayout.EAST);

        String[] headers = {"Mã NV", "Họ Tên", "Chức Vụ", "Giới Tính", "SĐT", "Email", "Trạng Thái", "Ca Trực"};
        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return c == 7 ? Integer.class : String.class; }
        };
        
        table = new JTable(model);
        styleTable(table);
        
        table.getColumnModel().getColumn(7).setCellRenderer(new ShiftBadgeRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusTextRenderer());
        
        int[] widths = {90, 180, 100, 70, 100, 180, 120, 110};
        for(int i=0; i<widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(UIManager.getColor("Component.borderColor"), 1, true));
        
        JPanel pnlPagination = new JPanel(new BorderLayout());
        pnlPagination.setOpaque(false);
        
        JPanel centerPage = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        centerPage.setOpaque(false);
        
        btnFirst = createNavButton("<<");
        btnPrev = createNavButton("<");
        btnNext = createNavButton(">");
        btnLast = createNavButton(">>");
        
        txtPage = new JTextField("1");
        txtPage.setPreferredSize(new Dimension(40, 30));
        txtPage.setHorizontalAlignment(JTextField.CENTER);
        
        lblTotalPages = new JLabel("/ 1");
        lblTotalPages.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        lblStatus = new JLabel("Đang tải...");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        
        centerPage.add(btnFirst);
        centerPage.add(btnPrev);
        centerPage.add(Box.createHorizontalStrut(5));
        centerPage.add(new JLabel("Trang:"));
        centerPage.add(txtPage);
        centerPage.add(lblTotalPages);
        centerPage.add(Box.createHorizontalStrut(5));
        centerPage.add(btnNext);
        centerPage.add(btnLast);
        
        pnlPagination.add(lblStatus, BorderLayout.WEST);
        pnlPagination.add(centerPage, BorderLayout.CENTER);

        pnlMain.add(pnlToolbar, BorderLayout.NORTH);
        pnlMain.add(scroll, BorderLayout.CENTER);
        pnlMain.add(pnlPagination, BorderLayout.SOUTH);
        
        add(pnlMain, BorderLayout.CENTER);

        setupEvents();
    }

    private void setupEvents() {
        btnFirst.addActionListener(e -> changePage(1));
        btnLast.addActionListener(e -> changePage(totalPages));
        btnPrev.addActionListener(e -> changePage(currentPage - 1));
        btnNext.addActionListener(e -> changePage(currentPage + 1));
        
        txtPage.addActionListener(e -> {
            try {
                int page = Integer.parseInt(txtPage.getText().trim());
                changePage(page);
            } catch (NumberFormatException ex) {
                txtPage.setText(String.valueOf(currentPage));
            }
        });

        KeyAdapter searchKey = new KeyAdapter() { 
            public void keyReleased(KeyEvent e) { applyFilter(); } 
        };
        txtSearch.addKeyListener(searchKey);
        cboFilter.addActionListener(e -> applyFilter());

        btnContract.addActionListener(e -> handleViewContract());
        btnPromote.addActionListener(e -> handlePromote());
        btnStatus.addActionListener(e -> handleStatusChange());
        
        btnEdit.addActionListener(e -> handleEdit());
        btnAdd.addActionListener(e -> showEditDialog(null));
    }

    private void loadData() {
        lblStatus.setText("Đang tải dữ liệu...");
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> list = new ArrayList<>();
                List<Object[]> results = ClientContext.getNhanVienDAO().getAllNhanVienWithShift();
                
                for(Object[] row : results) {
                    try {
                        String maNV = row[0] != null ? row[0].toString() : "";
                        String hoTen = row[1] != null ? row[1].toString() : "";
                        String maLoai = row[2] != null ? row[2].toString() : "";
                        String gioiTinhRaw = row[3] != null ? row[3].toString() : "";
                        String sdt = row[4] != null ? row[4].toString() : "";
                        String email = row[5] != null ? row[5].toString() : "";
                        String sttCode = row[6] != null ? row[6].toString() : "";
                        int caLam = row[7] != null ? ((Number) row[7]).intValue() : 0;

                        boolean isAct = "DANG_LAM_VIEC".equalsIgnoreCase(sttCode);
                        String role = "LT".equals(maLoai) ? "Lễ tân" : ("QL".equals(maLoai) ? "Quản lý" : "Quản trị viên");
                        String sex = ("F".equalsIgnoreCase(gioiTinhRaw) || "Nữ".equalsIgnoreCase(gioiTinhRaw)) ? "Nữ" : "Nam";
                        
                        list.add(new Object[]{ maNV, hoTen, role, sex, sdt, email, isAct ? "Đang làm việc" : "Đã nghỉ", caLam });
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
                return list;
            }
            @Override protected void done() {
                try {
                    allDataCache = get();
                    filteredDataCache = new ArrayList<>(allDataCache);
                    updateStats();
                    calculatePagination();
                    changePage(1);
                } catch(Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void applyFilter() {
        String keyword = txtSearch.getText().toLowerCase().trim();
        String statusFilter = (String) cboFilter.getSelectedItem();
        
        filteredDataCache = allDataCache.stream().filter(row -> {
            boolean matchKey = true;
            boolean matchStatus = true;
            
            if (!keyword.isEmpty()) {
                String ma = row[0].toString().toLowerCase();
                String ten = row[1].toString().toLowerCase();
                String sdt = row[4].toString().toLowerCase();
                matchKey = ma.contains(keyword) || ten.contains(keyword) || sdt.contains(keyword);
            }
            
            if (!"Tất cả trạng thái".equals(statusFilter)) {
                String stt = row[6].toString();
                matchStatus = stt.equalsIgnoreCase(statusFilter);
            }
            
            return matchKey && matchStatus;
        }).collect(Collectors.toList());
        
        calculatePagination();
        changePage(1);
    }

    private void calculatePagination() {
        totalPages = (int) Math.ceil((double) filteredDataCache.size() / rowsPerPage);
        if (totalPages == 0) totalPages = 1;
        lblTotalPages.setText("/ " + totalPages);
        lblStatus.setText("Tìm thấy " + filteredDataCache.size() + " nhân viên.");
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
        model.setRowCount(0);
        int start = (currentPage - 1) * rowsPerPage;
        int end = Math.min(start + rowsPerPage, filteredDataCache.size());
        
        for (int i = start; i < end; i++) {
            model.addRow(filteredDataCache.get(i));
        }
    }

    private void updateStats() {
        int total = allDataCache.size();
        long active = allDataCache.stream().filter(r -> "Đang làm việc".equals(r[6])).count();
        long leave = total - active;
        
        lblTotalValue.setText(String.valueOf(total));
        lblActiveValue.setText(String.valueOf(active));
        lblLeaveValue.setText(String.valueOf(leave));
    }

    private JPanel createStatPanel(String title, JLabel valueLabel, Color color) {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(UIManager.getColor("Table.background"));
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIManager.getColor("Component.borderColor"), 1, true),
            new EmptyBorder(15, 25, 15, 25) 
        ));

        JPanel indicator = new JPanel();
        indicator.setPreferredSize(new Dimension(5, 0));
        indicator.setBackground(color);
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_LABEL);
        lblTitle.setForeground(UIManager.getColor("Label.disabledForeground"));
        
        valueLabel.setFont(FONT_VALUE);
        valueLabel.setForeground(UIManager.getColor("Label.foreground"));
        
        textPanel.add(lblTitle);
        textPanel.add(valueLabel);
        
        panel.add(indicator, BorderLayout.WEST);
        panel.add(textPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private void handleViewContract() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Bạn chưa chọn nhân viên nào.\nVui lòng chọn một dòng trong danh sách để xem hợp đồng.", "Chưa chọn nhân viên", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maNV = (String) table.getValueAt(row, 0);

        new SwingWorker<String[], Void>() {
            @Override protected String[] doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().getContractData(maNV);
            }

            @Override protected void done() {
                try {
                    String[] data = get();
                    if (data != null) showContractDialog(data);
                    else JOptionPane.showMessageDialog(null, "Không tìm thấy thông tin hợp đồng cho nhân viên này.\nVui lòng kiểm tra lại hồ sơ.", "Không có dữ liệu", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void showContractDialog(String[] data) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Hợp Đồng Lao Động", true);
        dialog.setSize(800, 700);
        dialog.setLocationRelativeTo(null);

        JEditorPane editor = new JEditorPane();
        editor.setContentType("text/html");
        editor.setEditable(false);
        editor.setEditorKit(new HTMLEditorKit());
        
        String html = "<html><body style='font-family:serif; padding:30px; line-height:1.6;'>" +
            "<div style='text-align:center;'><b>CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM</b><br>Độc lập - Tự do - Hạnh phúc<br>---------o0o---------</div>" +
            "<h2 style='text-align:center; color:#b91c1c;'>HỢP ĐỒNG LAO ĐỘNG</h2>" +
            "<p style='text-align:center;'>Số: " + data[11] + "/HĐLĐ-GiaMinh</p>" +
            
            "<b>BÊN A: KHÁCH SẠN GIA MINH (Người sử dụng lao động)</b><br>" +
            "Đại diện: Ông Nguyễn Quang Admin - Chức vụ: Giám đốc<br>" +
            "Địa chỉ: 12 Nguyễn Văn Bảo, Gò Vấp, TP. Hồ Chí Minh<br><br>" +
            
            "<b>BÊN B: NGƯỜI LAO ĐỘNG</b><br>" +
            "Ông/Bà: <b>" + data[0].toUpperCase() + "</b><br>" +
            "Ngày sinh: " + data[1] + " - Giới tính: " + data[2] + "<br>" +
            "Số CMND/CCCD: " + data[3] + "<br>" +
            "Địa chỉ thường trú: " + data[5] + "<br>" +
            "Điện thoại: " + data[4] + "<br><br>" +

            "<div style='background-color:#f1f5f9; padding:10px;'><b>ĐIỀU KHOẢN THỎA THUẬN:</b></div>" +
            "1. Loại hợp đồng: " + (data[6] != null ? data[6] : "Có thời hạn") + "<br>" +
            "2. Thời hạn: Từ ngày " + data[7] + " đến " + (data[8] != null ? data[8] : "không xác định") + "<br>" +
            "3. Chức vụ chuyên môn: <b>" + data[10] + "</b><br>" +
            "4. Mức lương chính: <b>" + data[9] + " VNĐ/tháng</b><br>" +
            "5. Hình thức trả lương: Chuyển khoản qua ngân hàng vào ngày 05 hàng tháng.<br><br>" +

            "<table width='100%'><tr>" +
            "<td align='center'><b>ĐẠI DIỆN BÊN A</b><br><br><br>(Đã ký)</td>" +
            "<td align='center'><b>NGƯỜI LAO ĐỘNG</b><br><br><br><i>" + data[0] + "</i></td>" +
            "</tr></table>" +
            "</body></html>";

        editor.setText(html);
        
        JPanel pnlTools = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnPrint = new JButton("In Hợp Đồng");
        btnPrint.addActionListener(e -> {
            try { editor.print(); } catch (PrinterException ex) { ex.printStackTrace(); }
        });
        pnlTools.add(btnPrint);

        dialog.add(pnlTools, BorderLayout.NORTH);
        dialog.add(new JScrollPane(editor), BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void handlePromote() {
        int row = table.getSelectedRow();
        if(row == -1) { showToast("Vui lòng chọn nhân viên cần thay đổi chức vụ!", "warning"); return; }
        String currentMaNV = (String)table.getValueAt(row, 0);
        String name = (String)table.getValueAt(row, 1);
        String chucVu = (String)table.getValueAt(row, 2);
        String gioiTinh = (String)table.getValueAt(row, 3);
        
        if("Quản trị viên".equals(chucVu)) { showToast("Tài khoản Quản trị viên có quyền hạn cao nhất, không thể thay đổi chức vụ.", "error"); return; }
        
        String newRoleCode = "Quản lý".equals(chucVu) ? "LT" : "QL";
        String newRoleName = "Quản lý".equals(chucVu) ? "Lễ tân" : "Quản lý";
        
        String msg = "Bạn có chắc chắn muốn thay đổi chức vụ của nhân viên " + name + " thành " + newRoleName + "?\n\n" +
                     "Lưu ý: Hệ thống sẽ tự động cập nhật lại Mã nhân viên mới để phù hợp với chức vụ này.";
                     
        if(JOptionPane.showConfirmDialog(this, msg, "Xác nhận thăng/giáng chức", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception {
                    return ClientContext.getNhanVienDAO().promoteAndChangeID(currentMaNV, newRoleCode, "Nữ".equals(gioiTinh) ? "Nữ" : "Nam");
                }
                @Override protected void done() { 
                    try {
                        if(get()) {
                            loadData(); 
                            showToast("Cập nhật chức vụ và cấp mã nhân viên mới thành công!", "success");
                        } else {
                            showToast("Gặp sự cố khi cập nhật. Vui lòng thử lại sau.", "error");
                        }
                    } catch(Exception e) { e.printStackTrace(); }
                }
            }.execute();
        }
    }
    
    private void handleStatusChange() {
        int row = table.getSelectedRow();
        if(row == -1) { showToast("Vui lòng chọn nhân viên cần cập nhật trạng thái!", "warning"); return; }
        String maNV = (String)table.getValueAt(row, 0);
        String stt = (String)table.getValueAt(row, 6);
        String newStt = "Đang làm việc".equals(stt) ? "DA_NGHI" : "DANG_LAM_VIEC";
        String alertMsg = "Đang làm việc".equals(stt) 
            ? "Bạn có chắc chắn muốn cập nhật trạng thái nhân viên này thành ĐÃ NGHỈ VIỆC?" 
            : "Bạn có muốn kích hoạt lại trạng thái ĐANG LÀM VIỆC cho nhân viên này?";

        if(JOptionPane.showConfirmDialog(this, alertMsg, "Xác nhận đổi trạng thái", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    ClientContext.getNhanVienDAO().updateStatusInDAO(maNV, newStt);
                    return null;
                }
                @Override protected void done() { loadData(); showToast("Cập nhật trạng thái thành công!", "success"); }
            }.execute();
        }
    }

    private void handleEdit() {
        int row = table.getSelectedRow();
        if(row == -1) {
            showToast("Vui lòng chọn nhân viên cần sửa thông tin!", "warning");
            return;
        }
        
        String maNV = (String)table.getValueAt(row, 0);
        new SwingWorker<NhanVien, Void>() {
            @Override protected NhanVien doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().getByMaNV(maNV);
            }
            @Override protected void done() {
                try {
                    NhanVien nv = get();
                    if(nv != null) showEditDialog(nv);
                } catch(Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }
    
    private void showEditDialog(NhanVien nv) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), nv == null ? "Thêm Nhân Viên Mới" : "Cập Nhật Thông Tin", true);
        dialog.setSize(550, 700); 
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout());
        
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(new EmptyBorder(15, 30, 15, 30));
        pnlForm.setBackground(UIManager.getColor("Panel.background"));
        
        JTextField txtHoTen = new JTextField(nv == null ? "" : nv.getHoTen());
        JTextField txtCCCD = new JTextField(nv == null ? "" : nv.getSoCCCD());
        JTextField txtSDT = new JTextField(nv == null ? "" : nv.getSoDienThoai());
        JTextField txtEmail = new JTextField(nv == null ? "" : nv.getEmail());
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dobStr = (nv != null && nv.getNgaySinh() != null) ? nv.getNgaySinh().format(dtf) : "";
        JTextField txtNgaySinh = new JTextField(dobStr);
        txtNgaySinh.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "dd/MM/yyyy");
        
        JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
        if(nv != null) cboGioiTinh.setSelectedItem(nv.getGioiTinh());
        
        JComboBox<String> cboChucVu = new JComboBox<>(new String[]{"Lễ tân", "Quản lý"});
        if(nv != null) {
            if("QL".equals(nv.getMaLoaiNhanVien())) cboChucVu.setSelectedItem("Quản lý");
            else cboChucVu.setSelectedItem("Lễ tân");
        }
        
        JPasswordField txtMatKhau = new JPasswordField();
        if(nv != null) {
            txtMatKhau.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Để trống nếu không đổi pass");
        } else {
            txtMatKhau.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mặc định: 123456");
        }

        JLabel lblErrHoTen = new JLabel(" "); 
        JLabel lblErrCCCD = new JLabel(" ");
        JLabel lblErrSDT = new JLabel(" ");
        JLabel lblErrEmail = new JLabel(" ");
        JLabel lblErrNgaySinh = new JLabel(" ");
        
        int row = 0;
        addFormRow(pnlForm, row++, "Họ và tên:", txtHoTen, lblErrHoTen);
        addFormRow(pnlForm, row++, "CCCD/CMND:", txtCCCD, lblErrCCCD);
        addFormRow(pnlForm, row++, "Số điện thoại:", txtSDT, lblErrSDT);
        addFormRow(pnlForm, row++, "Email:", txtEmail, lblErrEmail);
        addFormRow(pnlForm, row++, "Ngày sinh:", txtNgaySinh, lblErrNgaySinh);
        
        addFormRow(pnlForm, row++, "Giới tính:", cboGioiTinh, null);
        addFormRow(pnlForm, row++, "Chức vụ:", cboChucVu, null);
        addFormRow(pnlForm, row++, "Mật khẩu:", txtMatKhau, null);
        
        GridBagConstraints gbcFiller = new GridBagConstraints();
        gbcFiller.gridx = 0; gbcFiller.gridy = row;
        gbcFiller.weighty = 1.0;
        gbcFiller.fill = GridBagConstraints.VERTICAL;
        pnlForm.add(Box.createVerticalGlue(), gbcFiller);

        JButton btnSave = new JButton("Lưu Thông Tin");
        btnSave.setBackground(SUCCESS);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setPreferredSize(new Dimension(200, 45)); 
        btnSave.putClientProperty(FlatClientProperties.STYLE, "arc: 10"); 
        
        btnSave.addActionListener(e -> {
            try {
                lblErrHoTen.setText(" "); lblErrCCCD.setText(" "); lblErrSDT.setText(" ");
                lblErrEmail.setText(" "); lblErrNgaySinh.setText(" ");
                boolean isValid = true;

                if (txtHoTen.getText().trim().isEmpty()) { lblErrHoTen.setText("Họ tên không được để trống!"); isValid = false; }
                if (txtCCCD.getText().trim().isEmpty()) { lblErrCCCD.setText("CCCD không được để trống!"); isValid = false; } 
                else if (!txtCCCD.getText().trim().matches("\\d{9}|\\d{12}")) { lblErrCCCD.setText("CCCD phải là 9 hoặc 12 chữ số!"); isValid = false; }
                if (txtSDT.getText().trim().isEmpty()) { lblErrSDT.setText("Số điện thoại không được để trống!"); isValid = false; } 
                else if (!txtSDT.getText().trim().matches("0\\d{9}")) { lblErrSDT.setText("SĐT phải bắt đầu bằng 0 và có 10 số!"); isValid = false; }
                String emailInput = txtEmail.getText().trim();
                if (emailInput.isEmpty()) { lblErrEmail.setText("Email không được để trống!"); isValid = false; } 
                else if (!emailInput.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) { lblErrEmail.setText("Email sai định dạng!"); isValid = false; }

                LocalDate ngaySinhDate = null;
                try {
                    ngaySinhDate = LocalDate.parse(txtNgaySinh.getText().trim(), dtf);
                    if (ngaySinhDate.isAfter(LocalDate.now().minusYears(18))) { lblErrNgaySinh.setText("Phải đủ 18 tuổi!"); isValid = false; }
                } catch (DateTimeParseException ex) { lblErrNgaySinh.setText("Sai định dạng dd/MM/yyyy!"); isValid = false; }

                if (!isValid) return;

                NhanVien temp = (nv == null) ? new NhanVien() : nv;
                temp.setHoTen(txtHoTen.getText().trim());
                temp.setSoCCCD(txtCCCD.getText().trim());
                temp.setSoDienThoai(txtSDT.getText().trim());
                temp.setEmail(txtEmail.getText().trim());
                temp.setGioiTinh((String)cboGioiTinh.getSelectedItem());
                temp.setNgaySinh(ngaySinhDate);
                
                String roleName = (String)cboChucVu.getSelectedItem();
                temp.setMaLoaiNhanVien("Quản lý".equals(roleName) ? "QL" : "LT");
                
                String rawPass = new String(txtMatKhau.getPassword());
                if(nv == null) {
                    temp.setMatKhau(rawPass.isEmpty() ? "123456" : rawPass);
                    temp.setTrangThai(TrangThaiNhanVien.DANG_LAM_VIEC);
                    temp.setMaDiaChi("DC001"); 
                } else {
                    if(!rawPass.isEmpty()) { temp.setMatKhau(rawPass); }
                }
                
                new SwingWorker<Boolean, Void>() {
                    @Override protected Boolean doInBackground() throws Exception {
                        INhanVienDAO dao = ClientContext.getNhanVienDAO();
                        if(nv == null) return dao.add(temp); else return dao.update(temp);
                    }
                    @Override protected void done() {
                        try {
                            if(get()) {
                                showToast(nv == null ? "Thêm mới thành công!" : "Cập nhật thành công!", "success");
                                dialog.dispose();
                                loadData();
                            } else {
                                showToast("Thao tác thất bại.", "error");
                            }
                        } catch(Exception ex) { ex.printStackTrace(); }
                    }
                }.execute();
                
            } catch(Exception ex) { ex.printStackTrace(); }
        });
        
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBottom.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIManager.getColor("Component.borderColor"), 1, false), 
            new EmptyBorder(10, 0, 10, 0)
        ));
        pnlBottom.setBackground(UIManager.getColor("Panel.background"));
        pnlBottom.add(btnSave);
        
        JScrollPane scrollPane = new JScrollPane(pnlForm);
        scrollPane.setBorder(null);
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(pnlBottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void addFormRow(JPanel panel, int row, String labelText, JComponent component, JLabel errorLabel) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; 
        gbc.gridy = row * 3;
        gbc.weightx = 1.0;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lbl, gbc);
        
        gbc.gridy = row * 3 + 1;
        component.setPreferredSize(new Dimension(0, 35));
        component.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        panel.add(component, gbc);
        
        if (errorLabel != null) {
            gbc.gridy = row * 3 + 2;
            gbc.insets = new Insets(0, 5, 10, 5);
            errorLabel.setForeground(Color.RED);
            errorLabel.setFont(FONT_ERROR);
            panel.add(errorLabel, gbc);
        } else {
            gbc.gridy = row * 3 + 2;
            gbc.insets = new Insets(0, 5, 10, 5);
            panel.add(Box.createVerticalStrut(5), gbc);
        }
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 38));
        b.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        return b;
    }
    
    private JButton createNavButton(String text) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(45, 30));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showToast(String msg, String type) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", "error".equals(type) ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    private void styleTable(JTable t) {
        t.setRowHeight(45);
        t.setFont(FONT_BODY);
        t.setShowVerticalLines(false);
        t.getTableHeader().setFont(FONT_HEADER);
        t.getTableHeader().setPreferredSize(new Dimension(0, 40));
    }

    private static class ShiftBadgeRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            int shift = (v instanceof Integer) ? (Integer)v : 0;
            String text = shift == 0 ? "Không trực" : "Ca " + shift;
            
            Color bg, fg;
            boolean isDark = FlatLaf.isLafDark();

            if (shift == 0) {
                 bg = isDark ? new Color(60, 60, 60) : new Color(241, 245, 249);
                 fg = isDark ? new Color(170, 170, 170) : new Color(100, 116, 139);
            } else if (shift == 1) {
                 bg = isDark ? new Color(20, 83, 45) : new Color(220, 252, 231);
                 fg = isDark ? new Color(134, 239, 172) : new Color(21, 128, 61);
            } else if (shift == 2) {
                 bg = isDark ? new Color(120, 53, 15) : new Color(254, 243, 199);
                 fg = isDark ? new Color(253, 230, 138) : new Color(180, 83, 9);
            } else {
                 bg = isDark ? new Color(88, 28, 135) : new Color(237, 233, 254);
                 fg = isDark ? new Color(216, 180, 254) : new Color(109, 40, 217);
            }
            
            if("Đã nghỉ".equals(t.getValueAt(r, 6))) { 
                text="-"; 
                bg = isDark ? new Color(40, 40, 40) : new Color(241, 245, 249);
                fg = isDark ? Color.GRAY : new Color(148, 163, 184);
            }

            JLabel l = new JLabel(text, SwingConstants.CENTER);
            l.setOpaque(true);
            l.setBackground(bg);
            l.setForeground(fg);
            l.setFont(new Font("Segoe UI", Font.BOLD, 12));
            l.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(10, 10, 10, 10), new LineBorder(bg, 0))); 
            
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            p.setOpaque(false);
            p.add(l);
            return p;
        }
    }

    private static class StatusTextRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t,v,s,f,r,c);
            setForeground("Đang làm việc".equals(v) ? SUCCESS : DANGER);
            if(s) setForeground(t.getSelectionForeground());
            return this;
        }
    }

    @Override public void refreshData() { loadData(); }
}
