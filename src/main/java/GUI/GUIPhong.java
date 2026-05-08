package GUI;

import Entity.*;
import enums.TrangThaiHoaDon;
import enums.TrangThaiPhieuDat;
import Util.ClientContext;
import GUI.main.MainGUI;
import com.toedter.calendar.JDateChooser;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.beans.PropertyChangeListener;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * GUIPhong - Giao diện Quản lý Đặt phòng hoàn thiện.
 * Kết hợp thẩm mỹ Bản 1 và kiến trúc Bản 2.
 */
public class GUIPhong extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;
    private DecimalFormat currencyFormatter = new DecimalFormat("#,##0 đ");
    private NhanVien nhanVienDangNhap;

    // Màu sắc nghiệp vụ Bản 1
    private static final Color COLOR_GREEN_FREE = new Color(67, 160, 71);
    private static final Color COLOR_BLUE_ALL = new Color(77, 103, 203);
    private static final Color COLOR_RED_OCCUPIED = new Color(229, 57, 53);
    private static final Color COLOR_AMBER_CLEANING = new Color(255, 179, 0);
    private static final Color COLOR_GRAY_MAINTENANCE = new Color(117, 117, 117);
    private static final Color COLOR_ORANGE_DUE = new Color(251, 140, 0);
    private static final Color COLOR_TEAL_BOOKED = new Color(2, 136, 209); // Chuyển sang màu xanh dương đậm để phân biệt với xanh lá

    // Thành phần giao diện
    private RoomDisplayPanel roomDisplayPanel;
    private JScrollPane mainRoomScrollPane;
    private JList<String> listFloors;
    private DefaultListModel<String> modelFloors;
    private Map<String, JPanel> floorPanelMap = new HashMap<>();
    private Object[][] originalFloorData;

    // Dữ liệu lựa chọn
    private List<Object[]> selectedRooms = new ArrayList<>();
    private List<Object[]> addedCustomers = new ArrayList<>();
    private List<Object[]> addedServices = new ArrayList<>();

    // Components Chi tiết (Bên phải)
    private JPanel selectedRoomsContentPanel;
    private TitledBorder selectedRoomsBorder;
    private JPanel addedCustomersContentPanel;
    private TitledBorder addedCustomersBorder;

    private JTextField txtHoTen, txtSdt, txtCmnd, txtEmail, txtGhiChu;
    private JDateChooser dateNgayNhan, dateNgayTra, dateNgaySinh;
    private JComboBox<String> cmbGioiTinh;
    private JLabel lblTamTinhSoDem;
    
    private JComboBox<DichVu> cbServices;
    private JComboBox<String> cbSvcRoom;
    private JComboBox<KhuyenMai> cbPromotions;
    private JSpinner spinServiceQty;
    private DefaultTableModel modelTableAddedServices;
    private JTable tableAddedServices;

    private JButton btnRent, btnCheckOut, btnBook, btnChange;
    private JTextField txtSearch;
    private JComboBox<String> cmbStatus;
    
    // Các trường địa chỉ mới
    private JComboBox<String> cmbTinhThanh, cmbQuanHuyen;
    private JTextField txtDiaChiChiTiet;
    private JLabel lblErrCmnd, lblErrHoTen, lblErrSdt, lblErrNgaySinh, lblErrEmail, lblErrDiaChi;
    private JButton btnAddCust;

    private static final Map<String, String[]> VIETNAM_DISTRICTS = new HashMap<>();
    static {
        VIETNAM_DISTRICTS.put("Hà Nội", new String[]{"Ba Đình", "Hoàn Kiếm", "Tây Hồ", "Long Biên", "Cầu Giấy", "Đống Đa", "Hai Bà Trưng", "Hoàng Mai", "Thanh Xuân", "Nam Từ Liêm", "Bắc Từ Liêm", "Hà Đông"});
        VIETNAM_DISTRICTS.put("TP. Hồ Chí Minh", new String[]{"Quận 1", "Quận 3", "Quận 4", "Quận 5", "Quận 6", "Quận 7", "Quận 8", "Quận 10", "Quận 11", "Quận 12", "Tân Bình", "Bình Tân", "Gò Vấp", "Phú Nhuận"});
        VIETNAM_DISTRICTS.put("Đà Nẵng", new String[]{"Hải Châu", "Thanh Khê", "Sơn Trà", "Ngũ Hành Sơn", "Liên Chiểu", "Cẩm Lệ", "Hòa Vàng"});
        VIETNAM_DISTRICTS.put("Khánh Hòa", new String[]{"Nha Trang", "Cam Ranh", "Ninh Hòa", "Vạn Ninh", "Diên Khánh", "Khánh Vĩnh"});
        // Fallback for others will be handled in code
    }

    private static final String[] VIETNAM_PROVINCES = {
        "-- Chọn Tỉnh/Thành --", "Hà Nội", "TP. Hồ Chí Minh", "Đà Nẵng", "An Giang", "Bà Rịa - Vũng Tàu", "Bắc Giang", "Bắc Kạn", "Bạc Liêu", "Bắc Ninh", "Bến Tre", "Bình Định",
        "Bình Dương", "Bình Phước", "Bình Thuận", "Cà Mau", "Cần Thơ", "Cao Bằng", "Đắk Lắk", "Đắk Nông", "Điện Biên",
        "Đồng Nai", "Đồng Tháp", "Gia Lai", "Hà Giang", "Hà Nam", "Hà Tĩnh", "Hải Dương", "Hải Phòng", "Hậu Giang", "Hòa Bình",
        "Hưng Yên", "Khánh Hòa", "Kiên Giang", "Kon Tum", "Lai Châu", "Lâm Đồng", "Lạng Sơn", "Lào Cai", "Long An", "Nam Định",
        "Nghệ An", "Ninh Bình", "Ninh Thuận", "Phú Thọ", "Phú Yên", "Quảng Bình", "Quảng Nam", "Quảng Ngãi", "Quảng Ninh", "Quảng Trị",
        "Sóc Trăng", "Sơn La", "Tây Ninh", "Thái Bình", "Thái Nguyên", "Thanh Hóa", "Thừa Thiên Huế", "Tiền Giang", "Trà Vinh", "Tuyên Quang",
        "Vĩnh Long", "Vĩnh Phúc", "Yên Bái"
    };
    
    private Consumer<List<String>> onCustomerGroupClick;

    public void setOnCustomerGroupClick(Consumer<List<String>> callback) {
        this.onCustomerGroupClick = callback;
    }

    public GUIPhong(NhanVien nv) {
        this.nhanVienDangNhap = nv;
        setLayout(new BorderLayout());
        setBackground(new Color(242, 244, 246));

        initLeftSidebar();
        initCenterMap();
        initRightDetails();
        
        setupEvents();
        refreshData();
    }

    private void initLeftSidebar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(140, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(220, 220, 220)));

        JLabel title = new JLabel("DANH SÁCH TẦNG");
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(new EmptyBorder(15, 5, 15, 5));
        panel.add(title, BorderLayout.NORTH);

        modelFloors = new DefaultListModel<>();
        listFloors = new JList<>(modelFloors);
        listFloors.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listFloors.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        listFloors.setFixedCellHeight(45);
        listFloors.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(new EmptyBorder(0, 15, 0, 0));
                if (isSelected) {
                    label.setBackground(COLOR_BLUE_ALL);
                    label.setForeground(Color.WHITE);
                }
                return label;
            }
        });

        panel.add(new JScrollPane(listFloors), BorderLayout.CENTER);
        add(panel, BorderLayout.WEST);
    }

    private void initCenterMap() {
        JPanel pnlCenter = new JPanel(new BorderLayout());
        pnlCenter.setOpaque(false);

        // Header
        JPanel pnlNorth = new JPanel(new BorderLayout());
        pnlNorth.setOpaque(false);
        pnlNorth.setBorder(new EmptyBorder(10, 15, 10, 15));

        JPanel pnlIndicators = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        pnlIndicators.setOpaque(false);
        pnlIndicators.add(createStatusIndicator("Trống", COLOR_GREEN_FREE));
        pnlIndicators.add(createStatusIndicator("Đang sử dụng", COLOR_RED_OCCUPIED));
        pnlIndicators.add(createStatusIndicator("Đã đặt", COLOR_TEAL_BOOKED));
        pnlIndicators.add(createStatusIndicator("Đang dọn dẹp", COLOR_AMBER_CLEANING));
        pnlIndicators.add(createStatusIndicator("Bảo trì", COLOR_GRAY_MAINTENANCE));
        pnlIndicators.add(createStatusIndicator("Tới hạn", COLOR_ORANGE_DUE));
        
        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlFilters.setOpaque(false);
        txtSearch = new JTextField(15);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Số phòng...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        
        cmbStatus = new JComboBox<>(new String[]{"Tất cả trạng thái", "Trống", "Đang sử dụng", "Đã đặt", "Đang dọn dẹp", "Bảo trì", "Tới hạn"});
        
        pnlFilters.add(new JLabel("Tìm kiếm:")); pnlFilters.add(txtSearch);
        pnlFilters.add(cmbStatus);

        pnlNorth.add(pnlIndicators, BorderLayout.CENTER);
        pnlNorth.add(pnlFilters, BorderLayout.SOUTH);
        
        pnlCenter.add(pnlNorth, BorderLayout.NORTH);

        roomDisplayPanel = new RoomDisplayPanel();
        mainRoomScrollPane = new JScrollPane(roomDisplayPanel);
        mainRoomScrollPane.setBorder(null);
        mainRoomScrollPane.getVerticalScrollBar().setUnitIncrement(25);
        pnlCenter.add(mainRoomScrollPane, BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);
    }

    private void initRightDetails() {
        JPanel pnlRight = new JPanel(new BorderLayout());
        pnlRight.setPreferredSize(new Dimension(580, 0));
        pnlRight.setBackground(Color.WHITE);
        pnlRight.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(220, 220, 220)));

        JTabbedPane tabs = new JTabbedPane();
        tabs.putClientProperty("JTabbedPane.showTabSeparators", true);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        tabs.addTab("THÔNG TIN ĐẶT PHÒNG", createBookingTab());
        tabs.addTab("DỊCH VỤ & KHUYẾN MÃI", createServiceTab());

        pnlRight.add(tabs, BorderLayout.CENTER);

        // Actions
        JPanel pnlActions = new JPanel(new GridLayout(1, 4, 10, 10));
        pnlActions.setBorder(new EmptyBorder(15, 15, 15, 15));
        pnlActions.setBackground(new Color(250, 250, 250));

        btnRent = createStyledButton("THUÊ PHÒNG", COLOR_GREEN_FREE);
        btnBook = createStyledButton("ĐẶT TRƯỚC", COLOR_TEAL_BOOKED);
        btnCheckOut = createStyledButton("TRẢ PHÒNG", COLOR_RED_OCCUPIED);
        btnChange = createStyledButton("ĐỔI PHÒNG", Color.DARK_GRAY);

        pnlActions.add(btnRent);
        pnlActions.add(btnBook);
        pnlActions.add(btnCheckOut);
        pnlActions.add(btnChange);

        pnlRight.add(pnlActions, BorderLayout.SOUTH);
        add(pnlRight, BorderLayout.EAST);
    }

    private JPanel createBookingTab() {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(15, 15, 15, 15));

        // 1. Selected Rooms
        selectedRoomsContentPanel = new JPanel();
        selectedRoomsContentPanel.setLayout(new BoxLayout(selectedRoomsContentPanel, BoxLayout.Y_AXIS));
        selectedRoomsBorder = createModernTitledBorder("PHÒNG ĐANG CHỌN");
        pnl.add(createScrollWrapper(selectedRoomsContentPanel, selectedRoomsBorder, 110));
        pnl.add(Box.createVerticalStrut(15));

        // 2. Dates
        JPanel pnlDates = new JPanel(new GridBagLayout());
        pnlDates.setBorder(createModernTitledBorder("THỜI GIAN LƯU TRÚ"));
        pnlDates.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        dateNgayNhan = new JDateChooser(new Date());
        dateNgayTra = new JDateChooser();
        lblTamTinhSoDem = new JLabel("Số đêm dự kiến: 0");
        lblTamTinhSoDem.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblTamTinhSoDem.setForeground(COLOR_BLUE_ALL);

        gbc.gridx = 0; gbc.gridy = 0; pnlDates.add(new JLabel("Ngày nhận:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; pnlDates.add(dateNgayNhan, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; pnlDates.add(new JLabel("Ngày trả:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; pnlDates.add(dateNgayTra, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; pnlDates.add(lblTamTinhSoDem, gbc);
        pnl.add(pnlDates);
        pnl.add(Box.createVerticalStrut(15));

        // 3. Customer
        JPanel pnlCust = new JPanel(new GridBagLayout());
        pnlCust.setBorder(createModernTitledBorder("THÔNG TIN KHÁCH HÀNG"));
        pnlCust.setBackground(Color.WHITE);
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 10, 4, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCmnd = createStyledTextField("Nhập CCCD để tìm nhanh...");
        txtHoTen = createStyledTextField("Họ và tên");
        txtSdt = createStyledTextField("Số điện thoại");
        txtEmail = createStyledTextField("Email");
        txtGhiChu = createStyledTextField("Ghi chú");
        dateNgaySinh = new JDateChooser();
        cmbGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
        
        cmbTinhThanh = new JComboBox<>(VIETNAM_PROVINCES);
        cmbQuanHuyen = new JComboBox<>(new String[]{"-- Chọn Quận/Huyện --"});
        cmbQuanHuyen.setEnabled(false);
        txtDiaChiChiTiet = createStyledTextField("Số nhà, Tên đường...");

        // Initialize Error Labels
        lblErrCmnd = createErrorLabel();
        lblErrHoTen = createErrorLabel();
        lblErrSdt = createErrorLabel();
        lblErrNgaySinh = createErrorLabel();
        lblErrEmail = createErrorLabel();
        lblErrDiaChi = createErrorLabel();

        int row = 0;
        // Helper to add label and field
        gbc.weightx = 0; gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.EAST;
        pnlCust.add(createModernLabel("CCCD:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        pnlCust.add(txtCmnd, gbc);
        
        row++; gbc.gridy = row; gbc.insets = new Insets(0, 10, 2, 10);
        pnlCust.add(lblErrCmnd, gbc);
        
        row++; gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(4, 10, 4, 10);
        pnlCust.add(createModernLabel("Họ tên:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        pnlCust.add(txtHoTen, gbc);
        
        row++; gbc.gridy = row; gbc.insets = new Insets(0, 10, 2, 10);
        pnlCust.add(lblErrHoTen, gbc);
        
        row++; gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(4, 10, 4, 10);
        pnlCust.add(createModernLabel("SĐT:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        pnlCust.add(txtSdt, gbc);
        
        row++; gbc.gridy = row; gbc.insets = new Insets(0, 10, 2, 10);
        pnlCust.add(lblErrSdt, gbc);

        row++; gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(4, 10, 4, 10);
        pnlCust.add(createModernLabel("Ngày sinh:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        dateNgaySinh.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pnlCust.add(dateNgaySinh, gbc);
        
        row++; gbc.gridy = row; gbc.insets = new Insets(0, 10, 2, 10);
        pnlCust.add(lblErrNgaySinh, gbc);

        row++; gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(4, 10, 4, 10);
        pnlCust.add(createModernLabel("Giới tính:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        cmbGioiTinh.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pnlCust.add(cmbGioiTinh, gbc);

        row++; gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        pnlCust.add(createModernLabel("Email:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        pnlCust.add(txtEmail, gbc);
        
        row++; gbc.gridy = row; gbc.insets = new Insets(0, 10, 2, 10);
        pnlCust.add(lblErrEmail, gbc);

        row++; gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(4, 10, 4, 10);
        pnlCust.add(createModernLabel("Tỉnh/Thành:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        cmbTinhThanh.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pnlCust.add(cmbTinhThanh, gbc);
        
        row++; gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        pnlCust.add(createModernLabel("Quận/Huyện:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        cmbQuanHuyen.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pnlCust.add(cmbQuanHuyen, gbc);
        
        row++; gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        pnlCust.add(createModernLabel("Đ/C chi tiết:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        pnlCust.add(txtDiaChiChiTiet, gbc);
        
        row++; gbc.gridy = row; gbc.insets = new Insets(0, 10, 2, 10);
        pnlCust.add(lblErrDiaChi, gbc);

        row++; gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(4, 10, 4, 10);
        pnlCust.add(createModernLabel("Ghi chú:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        pnlCust.add(txtGhiChu, gbc);

        btnAddCust = new JButton("THÊM VÀO DS KHÁCH");
        btnAddCust.setEnabled(false);
        btnAddCust.putClientProperty(FlatClientProperties.STYLE, "background: #f0f0f0; focusColor: #4d67cb");
        btnAddCust.addActionListener(e -> {
            String ten = txtHoTen.getText().trim();
            String cccd = txtCmnd.getText().trim();
            String sdt = txtSdt.getText().trim();
            String email = txtEmail.getText().trim();
            String tinh = cmbTinhThanh.getSelectedItem().toString();
            String huyen = cmbQuanHuyen.getSelectedItem().toString();
            String chiTiet = txtDiaChiChiTiet.getText().trim();
            String ghiChu = txtGhiChu.getText().trim();
            String gioiTinh = cmbGioiTinh.getSelectedItem().toString();
            LocalDate ngaySinh = dateNgaySinh.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            String[] addrData = new String[]{"", chiTiet, huyen, tinh};
            
            // Check if customer already exists in the list to update instead of add
            Object[] existing = addedCustomers.stream()
                .filter(c -> c[1].equals(cccd))
                .findFirst()
                .orElse(null);

            if (existing != null) {
                existing[0] = ten;
                existing[2] = sdt;
                existing[4] = email;
                existing[5] = addrData;
                existing[6] = ghiChu;
                existing[7] = gioiTinh;
                existing[8] = ngaySinh;
            } else {
                boolean isFirst = addedCustomers.isEmpty();
                addedCustomers.add(new Object[]{ten, cccd, sdt, isFirst, email, addrData, ghiChu, gioiTinh, ngaySinh, null});
            }
            
            // Clear form
            txtHoTen.setText(""); txtCmnd.setText(""); txtSdt.setText(""); txtEmail.setText("");
            txtDiaChiChiTiet.setText(""); txtGhiChu.setText("");
            cmbTinhThanh.setSelectedIndex(0);
            dateNgaySinh.setDate(null);
            resetErrorLabels();
            updateButtonState();
            txtCmnd.requestFocus();
            
            updateAddedCustomersUI();
        });
        row++; gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.insets = new Insets(10, 10, 5, 10);
        pnlCust.add(btnAddCust, gbc);
        pnl.add(pnlCust);
        pnl.add(Box.createVerticalStrut(15));

        // 4. Guest List
        addedCustomersContentPanel = new JPanel();
        addedCustomersContentPanel.setLayout(new BoxLayout(addedCustomersContentPanel, BoxLayout.Y_AXIS));
        addedCustomersBorder = createModernTitledBorder("DANH SÁCH KHÁCH LƯU TRÚ");
        pnl.add(createScrollWrapper(addedCustomersContentPanel, addedCustomersBorder, 160));

        return pnl;
    }

    private JPanel createServiceTab() {
        JPanel pnl = new JPanel(new BorderLayout(15, 15));
        pnl.setBorder(new EmptyBorder(20, 20, 20, 20));
        pnl.setBackground(Color.WHITE);

        // 3. Service
        JPanel pnlAdd = new JPanel(new GridBagLayout());
        pnlAdd.setBorder(createModernTitledBorder("THÊM DỊCH VỤ NHANH"));
        pnlAdd.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbServices = new JComboBox<>();
        cbSvcRoom = new JComboBox<>(new String[]{"Tất cả"});
        cbPromotions = new JComboBox<>();
        spinServiceQty = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        JButton btnAddSvc = new JButton("THÊM VÀO PHIẾU");
        btnAddSvc.setBackground(COLOR_BLUE_ALL);
        btnAddSvc.setForeground(Color.WHITE);
        
        btnAddSvc.addActionListener(e -> {
            DichVu dv = (DichVu) cbServices.getSelectedItem();
            if (dv != null) {
                String room = cbSvcRoom.getSelectedItem().toString();
                int sl = (int) spinServiceQty.getValue();
                BigDecimal tt = dv.getDonGia().multiply(new BigDecimal(sl));
                modelTableAddedServices.addRow(new Object[]{room, dv.getTenDV(), sl, currencyFormatter.format(tt), "X"});
                addedServices.add(new Object[]{dv, sl, room});
            }
        });

        int r = 0;
        gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0; pnlAdd.add(new JLabel("Chọn dịch vụ:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; pnlAdd.add(cbServices, gbc);
        
        r++; gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0; pnlAdd.add(new JLabel("Chọn phòng:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; pnlAdd.add(cbSvcRoom, gbc);

        r++; gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0; pnlAdd.add(new JLabel("Số lượng:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; pnlAdd.add(spinServiceQty, gbc);
        
        r++; gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0; pnlAdd.add(new JLabel("Khuyến mãi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; pnlAdd.add(cbPromotions, gbc);

        r++; gbc.gridy = r; gbc.gridx = 0; gbc.gridwidth = 2; gbc.insets = new Insets(15, 15, 10, 15);
        pnlAdd.add(btnAddSvc, gbc);
        
        pnl.add(pnlAdd, BorderLayout.NORTH);

        String[] cols = {"Phòng", "Tên dịch vụ", "SL", "Thành tiền", ""};
        modelTableAddedServices = new DefaultTableModel(cols, 0);
        tableAddedServices = new JTable(modelTableAddedServices);
        tableAddedServices.setRowHeight(35);
        tableAddedServices.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        pnl.add(new JScrollPane(tableAddedServices), BorderLayout.CENTER);

        return pnl;
    }

    private void setupEvents() {
        // Date calculation
        PropertyChangeListener dateChange = e -> calculateSoDem();
        dateNgayNhan.addPropertyChangeListener("date", dateChange);
        dateNgayTra.addPropertyChangeListener("date", dateChange);

        // Filter events
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { filterRooms(); }
        });
        cmbStatus.addActionListener(e -> filterRooms());

        // Floor selection
        listFloors.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) filterRooms();
        });

        // Customer search by CCCD
        txtCmnd.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { 
                validateField("cccd");
                findCustomerByCCCD(); 
            }
        });
        
        txtHoTen.addFocusListener(new FocusAdapter() { @Override public void focusLost(FocusEvent e) { validateField("hoten"); } });
        txtSdt.addFocusListener(new FocusAdapter() { @Override public void focusLost(FocusEvent e) { validateField("sdt"); } });
        txtEmail.addFocusListener(new FocusAdapter() { @Override public void focusLost(FocusEvent e) { validateField("email"); } });
        txtDiaChiChiTiet.addFocusListener(new FocusAdapter() { @Override public void focusLost(FocusEvent e) { validateField("diachi"); } });
        dateNgaySinh.addPropertyChangeListener("date", e -> validateField("ngaysinh"));

        cmbTinhThanh.addActionListener(e -> {
            String selected = (String) cmbTinhThanh.getSelectedItem();
            cmbQuanHuyen.removeAllItems();
            if (selected == null || selected.startsWith("--")) {
                cmbQuanHuyen.addItem("-- Chọn Quận/Huyện --");
                cmbQuanHuyen.setEnabled(false);
            } else {
                cmbQuanHuyen.setEnabled(true);
                String[] districts = VIETNAM_DISTRICTS.get(selected);
                if (districts != null) {
                    for (String d : districts) cmbQuanHuyen.addItem(d);
                } else {
                    cmbQuanHuyen.addItem("Quận/Huyện khác");
                }
            }
            updateButtonState();
        });
        cmbQuanHuyen.addActionListener(e -> updateButtonState());

        // Button actions
        btnRent.addActionListener(e -> handleCheckIn());
        btnBook.addActionListener(e -> handleBooking());
        btnCheckOut.addActionListener(e -> handleCheckOut());
        btnChange.addActionListener(e -> handleRoomChange());
    }

    private void calculateSoDem() {
        Date start = dateNgayNhan.getDate();
        Date end = dateNgayTra.getDate();
        if (start != null && end != null) {
            LocalDate d1 = start.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate d2 = end.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            long days = ChronoUnit.DAYS.between(d1, d2);
            if (days < 0) {
                lblTamTinhSoDem.setText("Lỗi: Ngày trả trước ngày nhận!");
                lblTamTinhSoDem.setForeground(Color.RED);
            } else {
                LocalDate today = LocalDate.now();
                if (d1.isBefore(today)) {
                    lblTamTinhSoDem.setText("Lỗi: Ngày nhận không được nhỏ hơn ngày hiện tại!");
                    lblTamTinhSoDem.setForeground(Color.RED);
                } else {
                    lblTamTinhSoDem.setText("Số đêm dự kiến: " + (days == 0 ? 1 : days));
                    lblTamTinhSoDem.setForeground(COLOR_BLUE_ALL);
                }
            }
        }
    }

    private void findCustomerByCCCD() {
        String cccd = txtCmnd.getText().trim();
        if (cccd.isEmpty()) return;
        new SwingWorker<Object[], Void>() {
            @Override protected Object[] doInBackground() throws Exception {
                KhachHang kh = ClientContext.getKhachHangDAO().getBySoCMND(cccd);
                DiaChi dc = null;
                if (kh != null && kh.getMaDiaChi() != null) {
                    dc = ClientContext.getDiaChiDAO().getDiaChiById(kh.getMaDiaChi());
                }
                return new Object[]{kh, dc};
            }
            @Override protected void done() {
                try {
                    Object[] res = get();
                    KhachHang kh = (KhachHang) res[0];
                    DiaChi dc = (DiaChi) res[1];
                    if (kh != null) {
                        txtHoTen.setText(kh.getHoTen());
                        txtSdt.setText(kh.getSoDienThoai());
                        txtEmail.setText(kh.getEmail());
                        
                        if (dc != null) {
                            cmbTinhThanh.setSelectedItem(dc.getTinhThanh());
                            // Khi chọn tỉnh thành, combo Quận Huyện sẽ tự load ở setupEvents
                            // Cần chờ combo load xong hoặc set giá trị trực tiếp
                            SwingUtilities.invokeLater(() -> {
                                cmbQuanHuyen.setSelectedItem(dc.getQuanHuyen());
                                txtDiaChiChiTiet.setText((dc.getSoNha() + " " + dc.getDuong()).trim());
                                validateField("diachi");
                            });
                        }

                        txtGhiChu.setText(kh.getGhiChu());
                        if (kh.getNgaySinh() != null) {
                            dateNgaySinh.setDate(java.sql.Date.valueOf(kh.getNgaySinh()));
                        }
                        if (kh.getGioiTinh() != null) {
                            cmbGioiTinh.setSelectedItem(kh.getGioiTinh());
                        }
                        validateField("hoten");
                        validateField("sdt");
                        validateField("ngaysinh");
                        validateField("email");
                        txtHoTen.setForeground(Color.BLACK);
                        txtSdt.setForeground(Color.BLACK);
                    }
                } catch (Exception ex) {}
            }
        }.execute();
    }

    private void filterRooms() {
        String query = txtSearch.getText().trim().toLowerCase();
        String statusFilter = cmbStatus.getSelectedItem().toString();
        String floorFilter = listFloors != null ? listFloors.getSelectedValue() : "Tất cả tầng";

        roomDisplayPanel.filter(query, statusFilter, floorFilter);
    }

    private KhachHang createKhachHangFromObject(Object[] obj) throws Exception {
        KhachHang kh = new KhachHang();
        kh.setHoTen((String) obj[0]);
        kh.setSoCCCD((String) obj[1]);
        kh.setSoDienThoai((String) obj[2]);
        kh.setEmail((String) obj[4]);
        
        Object addrObj = obj[5];
        if (addrObj instanceof String[]) {
            String[] parts = (String[]) addrObj;
            String soNha = parts[0];
            String duong = parts[1];
            String quanHuyen = parts[2];
            String tinhThanh = parts[3];
            
            DiaChi dc = ClientContext.getDiaChiDAO().findExistingDiaChi(soNha, duong, quanHuyen, tinhThanh);
            if (dc == null) {
                dc = new DiaChi();
                dc.setSoNha(soNha);
                dc.setDuong(duong);
                dc.setQuanHuyen(quanHuyen);
                dc.setTinhThanh(tinhThanh);
                String newId = ClientContext.getDiaChiDAO().addDiaChi(dc);
                kh.setMaDiaChi(newId);
            } else {
                kh.setMaDiaChi(dc.getMaDiaChi());
            }
        } else {
            kh.setMaDiaChi((String) addrObj);
        }

        kh.setGhiChu((String) obj[6]);
        kh.setGioiTinh((String) obj[7]);
        kh.setNgaySinh((LocalDate) obj[8]);
        return kh;
    }

    private void handleCheckIn() {
        if (selectedRooms.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa chọn phòng nào!"); return;
        }
        
        Object[] daiDien = addedCustomers.stream()
            .filter(c -> (boolean) c[3])
            .findFirst()
            .orElse(null);

        if (daiDien == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 khách hàng đại diện trong danh sách lưu trú!"); return;
        }

        if (dateNgayTra.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ngày trả dự kiến!"); return;
        }

        // Kiểm tra sức chứa
        int totalCapacity = selectedRooms.stream().mapToInt(r -> (int) r[4]).sum();
        if (addedCustomers.size() > totalCapacity) {
            JOptionPane.showMessageDialog(this, String.format("Sức chứa không đủ! \nSố khách: %d \nTổng sức chứa: %d", addedCustomers.size(), totalCapacity), "Cảnh báo sức chứa", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate ngayNhan = dateNgayNhan.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        if (ngayNhan.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Ngày nhận phòng không được nhỏ hơn ngày hiện tại!"); return;
        }

        new SwingWorker<List<PhieuDatPhong>, String>() {
            @Override protected List<PhieuDatPhong> doInBackground() throws Exception {
                List<PhieuDatPhong> createdPdps = new ArrayList<>();
                publish("Đang xử lý thuê phòng...");
                
                KhachHang kh = createKhachHangFromObject(daiDien);
                KhachHang existing = ClientContext.getKhachHangDAO().getBySoCMND(kh.getSoCCCD());
                if (existing == null) {
                    ClientContext.getKhachHangDAO().addKhachHang(kh);
                    kh = ClientContext.getKhachHangDAO().getBySoCMND(kh.getSoCCCD());
                } else kh = existing;

                String maNV = (nhanVienDangNhap != null) ? nhanVienDangNhap.getMaNV() : "NV001";
                String maKHDaiDien = kh.getMaKH();
                
                // 1. Map all guests to IDs
                Map<Object[], String> guestIdMap = new HashMap<>();
                for (Object[] cust : addedCustomers) {
                    KhachHang k = createKhachHangFromObject(cust);
                    KhachHang ex = ClientContext.getKhachHangDAO().getBySoCMND(k.getSoCCCD());
                    if (ex == null) {
                        ClientContext.getKhachHangDAO().addKhachHang(k);
                        ex = ClientContext.getKhachHangDAO().getBySoCMND(k.getSoCCCD());
                    }
                    if (ex != null) guestIdMap.put(cust, ex.getMaKH());
                }

                String baseTime = String.valueOf(System.currentTimeMillis()).substring(7);
                for (int i = 0; i < selectedRooms.size(); i++) {
                    Object[] r = selectedRooms.get(i);
                    String maP = (String) r[0];
                    final int roomIdx = i;
                    
                    PhieuDatPhong pdp = new PhieuDatPhong();
                    pdp.setMaPhieu("PDP" + maP + baseTime);
                    pdp.setMaPhong(maP);
                    pdp.setMaKhachHang(maKHDaiDien);
                    pdp.setMaNhanVien(maNV);
                    pdp.setNgayDangKi(LocalDate.now());
                    pdp.setNgayNhan(ngayNhan);
                    pdp.setNgayTraDuKien(dateNgayTra.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
                    pdp.setTinhTrang(TrangThaiPhieuDat.DA_NHAN);
                    
                    // Filter guests for this specific room
                    List<Object[]> guestsInRoom = addedCustomers.stream()
                        .filter(c -> {
                            String assigned = (String) c[9];
                            if (assigned == null || assigned.isEmpty()) return roomIdx == 0; // Default to first room
                            return assigned.equals(maP);
                        })
                        .collect(Collectors.toList());
                    
                    pdp.setSoNguoi(guestsInRoom.size());
                    pdp.setTienCoc(BigDecimal.ZERO);
                    
                    String strKhachDiCung = guestsInRoom.stream()
                        .map(c -> guestIdMap.get(c))
                        .filter(id -> id != null && !id.equals(maKHDaiDien))
                        .collect(Collectors.joining(","));

                    if (ClientContext.getPhieuDatPhongDAO().addPhieuDatPhong(pdp, strKhachDiCung, "DSD")) {
                        // Trạng thái phòng đã được DAO cập nhật nguyên tử cùng phiếu đặt
                        
                        HoaDon hd = new HoaDon();
                        String maHD = ClientContext.getHoaDonDAO().generateNextMaHD();
                        hd.setMaHD(maHD);
                        hd.setMaKH(maKHDaiDien);
                        hd.setMaNV(maNV);
                        hd.setMaPhieuDat(pdp.getMaPhieu());
                        hd.setNgayLap(LocalDateTime.now());
                        hd.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
                        hd.setTienPhong(BigDecimal.ZERO);
                        hd.setTienDichVu(BigDecimal.ZERO);
                        hd.setTienGiam(BigDecimal.ZERO);
                        hd.setThueVAT(BigDecimal.ZERO);
                        hd.setTongTien(BigDecimal.ZERO);
                        
                        if (ClientContext.getHoaDonDAO().addHoaDon(hd)) {
                            // Tạo Chi tiết hóa đơn cho phòng
                            Entity.ChiTietHoaDon cthd = new Entity.ChiTietHoaDon();
                            cthd.setMaHD(maHD);
                            cthd.setMaPhong(maP);
                            cthd.setNgayNhanPhong(LocalDateTime.now());
                            cthd.setDonGiaPhong(pdp.getTienCoc().equals(BigDecimal.ZERO) ? (BigDecimal) r[3] : pdp.getTienCoc()); // r[3] is giaTien
                            ClientContext.getChiTietHoaDonDAO().addChiTiet(cthd);

                            for (Object[] svcObj : addedServices) {
                                DichVu dv = (DichVu) svcObj[0];
                                int sl = (int) svcObj[1];
                                ClientContext.getChiTietDichVuDAO().addOrStackService(maHD, dv.getMaDV(), sl, dv.getDonGia());
                            }
                        }
                        createdPdps.add(pdp);
                    }
                }
                return createdPdps;
            }

            @Override protected void process(List<String> chunks) { }

            @Override protected void done() {
                try {
                    List<PhieuDatPhong> resultPdps = get();
                    if (!resultPdps.isEmpty()) {
                        JOptionPane.showMessageDialog(GUIPhong.this, "Thuê " + resultPdps.size() + " phòng thành công!");
                        showPhieuDatPhongDialog(resultPdps);
                        selectedRooms.clear();
                        addedCustomers.clear();
                        addedServices.clear();
                        refreshData();
                        Window win = SwingUtilities.getWindowAncestor(GUIPhong.this);
                        if (win instanceof MainGUI) ((MainGUI) win).refreshAllPanels();
                        updateSelectedRoomsUI();
                        updateAddedCustomersUI();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GUIPhong.this, "Lỗi: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void handleBooking() {
        if (selectedRooms.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa chọn phòng nào!"); return;
        }

        Object[] daiDien = addedCustomers.stream()
            .filter(c -> (boolean) c[3])
            .findFirst()
            .orElse(null);

        if (daiDien == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 khách hàng đại diện trong danh sách lưu trú!"); return;
        }

        if (dateNgayNhan.getDate() == null || dateNgayTra.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ngày nhận và ngày trả dự kiến!"); return;
        }
        
        LocalDate dNhan = dateNgayNhan.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate dTra = dateNgayTra.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        
        if (dNhan.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Ngày nhận không thể ở quá khứ!"); return;
        }
        if (!dTra.isAfter(dNhan)) {
            JOptionPane.showMessageDialog(this, "Ngày trả phải sau ngày nhận!"); return;
        }

        // Kiểm tra sức chứa
        int totalCapacity = selectedRooms.stream().mapToInt(r -> (int) r[4]).sum();
        if (addedCustomers.size() > totalCapacity) {
            JOptionPane.showMessageDialog(this, String.format("Sức chứa không đủ! \nSố khách: %d \nTổng sức chứa: %d", addedCustomers.size(), totalCapacity), "Cảnh báo sức chứa", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<List<PhieuDatPhong>, Void>() {
            @Override protected List<PhieuDatPhong> doInBackground() throws Exception {
                List<PhieuDatPhong> createdPdps = new ArrayList<>();
                KhachHang kh = createKhachHangFromObject(daiDien);
                KhachHang existing = ClientContext.getKhachHangDAO().getBySoCMND(kh.getSoCCCD());
                if (existing == null) {
                    ClientContext.getKhachHangDAO().addKhachHang(kh);
                    kh = ClientContext.getKhachHangDAO().getBySoCMND(kh.getSoCCCD());
                } else kh = existing;

                String maNV = (nhanVienDangNhap != null) ? nhanVienDangNhap.getMaNV() : "NV001";
                String maKHDaiDien = kh.getMaKH();
                
                // 1. Map all guests to IDs
                Map<Object[], String> guestIdMap = new HashMap<>();
                for (Object[] cust : addedCustomers) {
                    KhachHang k = createKhachHangFromObject(cust);
                    KhachHang ex = ClientContext.getKhachHangDAO().getBySoCMND(k.getSoCCCD());
                    if (ex == null) {
                        ClientContext.getKhachHangDAO().addKhachHang(k);
                        ex = ClientContext.getKhachHangDAO().getBySoCMND(k.getSoCCCD());
                    }
                    if (ex != null) guestIdMap.put(cust, ex.getMaKH());
                }
                
                String baseTime = String.valueOf(System.currentTimeMillis()).substring(7);

                for (int i = 0; i < selectedRooms.size(); i++) {
                    Object[] r = selectedRooms.get(i);
                    String maP = (String) r[0];
                    final int roomIdx = i;

                    PhieuDatPhong pdp = new PhieuDatPhong();
                    pdp.setMaPhieu("PDP" + maP + baseTime);
                    pdp.setMaPhong(maP);
                    pdp.setMaKhachHang(maKHDaiDien);
                    pdp.setMaNhanVien(maNV);
                    pdp.setNgayDangKi(LocalDate.now());
                    pdp.setNgayNhan(dNhan);
                    pdp.setNgayTraDuKien(dTra);
                    pdp.setTinhTrang(TrangThaiPhieuDat.CHO_NHAN);
                    // Filter guests for this specific room
                    List<Object[]> guestsInRoom = addedCustomers.stream()
                        .filter(c -> {
                            String assigned = (String) c[9];
                            if (assigned == null || assigned.isEmpty()) return roomIdx == 0;
                            return assigned.equals(maP);
                        })
                        .collect(Collectors.toList());
                        
                    pdp.setSoNguoi(guestsInRoom.size());
                    pdp.setTienCoc(BigDecimal.ZERO);
                    
                    String strKhachDiCung = guestsInRoom.stream()
                        .map(c -> guestIdMap.get(c))
                        .filter(id -> id != null && !id.equals(maKHDaiDien))
                        .collect(Collectors.joining(","));

                    String newStatus = "DDP"; // Luôn là Đã đặt khi dùng chức năng Đặt trước
                    if (ClientContext.getPhieuDatPhongDAO().addPhieuDatPhong(pdp, strKhachDiCung, newStatus)) {
                        createdPdps.add(pdp);
                    }
                }
                return createdPdps;
            }

            @Override protected void done() {
                try {
                    List<PhieuDatPhong> result = get();
                    if (!result.isEmpty()) {
                        JOptionPane.showMessageDialog(GUIPhong.this, "Đặt " + result.size() + " phòng thành công!");
                        showPhieuDatPhongDialog(result);
                        selectedRooms.clear();
                        addedCustomers.clear();
                        refreshData();
                        Window win = SwingUtilities.getWindowAncestor(GUIPhong.this);
                        if (win instanceof MainGUI) ((MainGUI) win).refreshAllPanels();
                        updateSelectedRoomsUI();
                        updateAddedCustomersUI();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GUIPhong.this, "Lỗi đặt phòng: " + e.getMessage());
                }
            }
        }.execute();
    }

    private KhachHang getOrCreateCustomer() throws Exception {
        String cccd = txtCmnd.getText().trim();
        KhachHang kh = ClientContext.getKhachHangDAO().getBySoCMND(cccd);
        if (kh == null) {
            kh = new KhachHang();
            kh.setSoCCCD(cccd);
            kh.setHoTen(txtHoTen.getText().trim());
            kh.setSoDienThoai(txtSdt.getText().trim());
            kh.setNgaySinh(LocalDate.now().minusYears(20));
            kh.setGioiTinh("Nam");
            ClientContext.getKhachHangDAO().addKhachHang(kh);
            kh = ClientContext.getKhachHangDAO().getBySoCMND(cccd);
        }
        return kh;
    }

    private void handleRoomChange() {
        if (selectedRooms.size() != 2) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đúng 2 phòng để thực hiện đổi phòng!\n(Chọn 1 phòng đang sử dụng và 1 phòng trống)");
            return;
        }

        Object[] r1 = selectedRooms.get(0);
        Object[] r2 = selectedRooms.get(1);
        
        String ma1 = (String) r1[0];
        String st1 = (String) r1[8]; // MaTrangThai
        BigDecimal gia1 = (BigDecimal) r1[3];
        
        String ma2 = (String) r2[0];
        String st2 = (String) r2[8]; // MaTrangThai
        BigDecimal gia2 = (BigDecimal) r2[3];

        // Xác định phòng nguồn (đang dùng/đã đặt) và phòng đích (trống)
        String srcMa, targetMa;
        BigDecimal srcGia, targetGia;
        
        boolean isSrc1 = "DSD".equals(st1) || "DDP".equals(st1);
        boolean isFree2 = "TRONG".equals(st2);
        
        boolean isSrc2 = "DSD".equals(st2) || "DDP".equals(st2);
        boolean isFree1 = "TRONG".equals(st1);

        if (isSrc1 && isFree2) {
            srcMa = ma1; srcGia = gia1;
            targetMa = ma2; targetGia = gia2;
        } else if (isSrc2 && isFree1) {
            srcMa = ma2; srcGia = gia2;
            targetMa = ma1; targetGia = gia1;
        } else {
            JOptionPane.showMessageDialog(this, "Phải chọn 1 phòng đang hoạt động (Đang dùng/Đã đặt) và 1 phòng trống!");
            return;
        }

        BigDecimal diff = targetGia.subtract(srcGia);
        String msg = String.format("Xác nhận đổi từ phòng %s sang %s?\nChênh lệch giá: %s / đêm", 
                                    srcMa, targetMa, currencyFormatter.format(diff));
        
        int confirm = JOptionPane.showConfirmDialog(this, msg, "Xác nhận Đổi phòng", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                // 1. Thực hiện swap data (bao gồm cập nhật PhieuDatPhong.MaPhong)
                boolean ok = ClientContext.getPhongDAO().swapRoomData(srcMa, targetMa);
                if (ok) {
                    // 2. Nếu có chênh lệch giá, cập nhật thông tin (tùy nghiệp vụ có thể lưu vào ghi chú hoặc điều chỉnh hóa đơn)
                    // Ở đây ta có thể cập nhật PhieuDatPhong hoặc HoaDon nếu cần.
                    // Tạm thời chỉ thông báo cho người dùng biết.
                }
                return ok;
            }

            @Override protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(GUIPhong.this, "Đổi phòng thành công!");
                        selectedRooms.clear();
                        refreshData();
                        Window win = SwingUtilities.getWindowAncestor(GUIPhong.this);
                        if (win instanceof MainGUI) ((MainGUI) win).refreshAllPanels();
                        updateSelectedRoomsUI();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GUIPhong.this, "Lỗi khi đổi phòng: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void handleCheckOut() {
        if (selectedRooms.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa chọn phòng nào để trả!"); return;
        }
        
        try {
            if (selectedRooms.size() == 1) {
                String ma = (String) selectedRooms.get(0)[0];
                List<String> sameGroupRooms = ClientContext.getPhieuDatPhongDAO().getActiveRoomsByCustomerOfRoom(ma);
                
                if (sameGroupRooms.size() > 1) {
                    String[] options = {"Chỉ phòng " + ma, "Cả đoàn (" + String.join(", ", sameGroupRooms) + ")", "Hủy"};
                    int choice = JOptionPane.showOptionDialog(this, 
                        "Phòng này thuộc một đoàn khách. Bạn muốn trả phòng như thế nào?", 
                        "Trả phòng theo đoàn", 
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                    
                    if (choice == 0) { // Chỉ 1 phòng
                        processCheckOut(java.util.Collections.singletonList(ma));
                    } else if (choice == 1) { // Cả đoàn
                        processCheckOut(sameGroupRooms);
                    }
                    return;
                }
            }

            // Mặc định trả các phòng đã chọn
            List<String> listToCheckout = new ArrayList<>();
            for (Object[] r : selectedRooms) {
                String tt = (String) r[2];
                if (tt.equalsIgnoreCase("Đang sử dụng") || tt.equalsIgnoreCase("Tới hạn")) {
                    listToCheckout.add((String) r[0]);
                }
            }
            
            if (listToCheckout.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không có phòng nào đang sử dụng để trả!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận trả phòng cho " + listToCheckout.size() + " phòng?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                processCheckOut(listToCheckout);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void processCheckOut(List<String> maPhongList) {
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                return ClientContext.getPhongDAO().checkOutMultiple(maPhongList);
            }
            @Override protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(GUIPhong.this, "Trả phòng thành công!");
                        selectedRooms.clear();
                        refreshData();
                        Window win = SwingUtilities.getWindowAncestor(GUIPhong.this);
                        if (win instanceof MainGUI) ((MainGUI) win).refreshAllPanels();
                        updateSelectedRoomsUI();
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }
                        
                        JOptionPane.showMessageDialog(GUIPhong.this, sb.toString(), "Thông báo Trả phòng", JOptionPane.INFORMATION_MESSAGE);
                        
                        selectedRooms.clear();
                        refreshData();
                        Window win = SwingUtilities.getWindowAncestor(GUIPhong.this);
                        if (win instanceof MainGUI) ((MainGUI) win).refreshAllPanels();
                        updateSelectedRoomsUI();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(GUIPhong.this, "Lỗi trả phòng: " + e.getMessage());
                }
            }
        }.execute();
    }

    private JScrollPane createScrollWrapper(JPanel content, TitledBorder border, int h) {
        content.setOpaque(false);
        JScrollPane s = new JScrollPane(content);
        s.setBorder(border);
        s.setPreferredSize(new Dimension(0, h));
        s.getViewport().setOpaque(false);
        s.setOpaque(false);
        return s;
    }

    private TitledBorder createModernTitledBorder(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)), title);
        tb.setTitleFont(new Font("Segoe UI", Font.BOLD, 11));
        tb.setTitleColor(Color.GRAY);
        return tb;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 0,5,0,5");
        return tf;
    }

    private JLabel createModernLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(60, 60, 60));
        return lbl;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(bg.equals(COLOR_RED_OCCUPIED) || bg.equals(COLOR_AMBER_CLEANING) ? Color.WHITE : Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createStatusIndicator(String text, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        JPanel dot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 0, getWidth(), getHeight());
            }
        };
        dot.setPreferredSize(new Dimension(14, 14));
        dot.setOpaque(false);
        p.add(dot);
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        p.add(lbl);
        return p;
    }

    @Override public void refreshData() {
        new SwingWorker<Object[][], Void>() {
            @Override protected Object[][] doInBackground() throws Exception {
                List<Object[]> raw = ClientContext.getPhongDAO().getDanhSachPhongFull();
                
                try {
                    List<DichVu> svcs = ClientContext.getDichVuDAO().getAllActiveDichVu();
                    SwingUtilities.invokeLater(() -> {
                        cbServices.removeAllItems();
                        for(DichVu d : svcs) cbServices.addItem(d);
                    });
                } catch (Exception e) {
                    System.err.println("Lỗi load dịch vụ: " + e.getMessage());
                }

                try {
                    List<KhuyenMai> promos = ClientContext.getKhuyenMaiDAO().getFilteredKhuyenMai("", "Tất cả loại", "DANG_DIEN_RA");
                    SwingUtilities.invokeLater(() -> {
                        cbPromotions.removeAllItems();
                        cbPromotions.addItem(null);
                        for(KhuyenMai k : promos) cbPromotions.addItem(k);
                    });
                } catch (Exception e) {
                    System.err.println("Lỗi load khuyến mãi: " + e.getMessage());
                }
                
                return processRooms(raw);
            }
            @Override protected void done() {
                try {
                    originalFloorData = get();
                    updateUI();
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    public void updateUI() {
        if (modelFloors == null || listFloors == null) return;
        String currentFloor = listFloors.getSelectedValue();
        modelFloors.clear();
        modelFloors.addElement("Tất cả tầng");
        if (originalFloorData != null) {
            for (Object[] f : originalFloorData) modelFloors.addElement((String) f[0]);
        }
        if (currentFloor != null && modelFloors.contains(currentFloor)) listFloors.setSelectedValue(currentFloor, true);
        else listFloors.setSelectedIndex(0);
        
        filterRooms();
    }

    private Object[][] processRooms(List<Object[]> raw) {
        if (raw == null) return new Object[0][0];
        Map<String, List<Object[]>> floors = new TreeMap<>();
        Pattern floorPattern = Pattern.compile("^([A-Za-z]+)(\\d+)(\\d{2})$");

        for (Object[] r : raw) {
            String ma = (String) r[0];
            String fName = "Khu vực khác";
            
            Matcher matcher = floorPattern.matcher(ma);
            if (matcher.find()) {
                fName = "Tầng " + matcher.group(2);
            } else {
                // Fallback: tìm chuỗi số đầu tiên
                String digits = ma.replaceAll("\\D+", "");
                if (digits.length() >= 3) {
                    fName = "Tầng " + digits.substring(0, digits.length() - 2);
                }
            }
            floors.computeIfAbsent(fName, k -> new ArrayList<>()).add(r);
        }
        Object[][] res = new Object[floors.size()][2];
        int i = 0;
        for (Map.Entry<String, List<Object[]>> e : floors.entrySet()) {
            res[i][0] = e.getKey();
            res[i][1] = e.getValue();
            i++;
        }
        return res;
    }

    private class RoomDisplayPanel extends JPanel {
        public RoomDisplayPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 15, 20, 15));
        }

        public void filter(String query, String status, String floor) {
            removeAll();
            for (Object[] fd : originalFloorData) {
                String fName = (String) fd[0];
                if (floor != null && !floor.equals("Tất cả tầng") && !floor.equals(fName)) continue;
                
                List<Object[]> rooms = (List<Object[]>) fd[1];
                List<Object[]> filtered = rooms.stream().filter(r -> {
                    boolean mQ = query.isEmpty() || ((String)r[0]).toLowerCase().contains(query);
                    boolean mS = status.equals("Tất cả trạng thái") || ((String)r[2]).equalsIgnoreCase(status);
                    return mQ && mS;
                }).collect(Collectors.toList());

                if (!filtered.isEmpty()) {
                    add(createFloorSection(fName, filtered));
                    add(Box.createVerticalStrut(25));
                }
            }
            revalidate(); repaint();
        }

        private JPanel createFloorSection(String name, List<Object[]> rooms) {
            JPanel p = new JPanel(new BorderLayout());
            p.setOpaque(false);
            JLabel lbl = new JLabel(name.toUpperCase());
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lbl.setForeground(new Color(100, 100, 100));
            lbl.setBorder(new EmptyBorder(0, 5, 10, 0));
            p.add(lbl, BorderLayout.NORTH);

            JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 15, 15));
            grid.setOpaque(false);
            for (Object[] r : rooms) grid.add(createRoomCard(r));
            p.add(grid, BorderLayout.CENTER);
            return p;
        }

        private void showRoomContextMenu(MouseEvent e, Object[] r) {
            String ma = (String) r[0];
            String tt = (String) r[2];
            JPopupMenu menu = new JPopupMenu();
            JMenuItem itemInfo = new JMenuItem("Xem chi tiết phòng " + ma);
            JMenuItem itemClean = new JMenuItem("Đã dọn dẹp xong");
            JMenuItem itemMaintenance = new JMenuItem("Bảo trì / Sửa chữa");
            JMenuItem itemCheckIn = new JMenuItem("Nhận phòng (Khách đặt trước)");
            JMenuItem itemViewSlip = new JMenuItem("Xem phiếu đặt phòng");

            menu.add(itemInfo);
            if (tt.toLowerCase().contains("dọn dẹp") || tt.toLowerCase().contains("bảo trì") || tt.equalsIgnoreCase("DD") || tt.equalsIgnoreCase("BTRI")) {
                String label = (tt.toLowerCase().contains("bảo trì") || tt.equalsIgnoreCase("BTRI")) ? "Kết thúc bảo trì" : "Đã dọn dẹp xong";
                JMenuItem itemForceFree = new JMenuItem(label);
                itemForceFree.addActionListener(al -> {
                    try { 
                        ClientContext.getPhongDAO().updatePhongTrangThai(ma, "TRONG"); 
                        refreshData(); 
                    } catch(Exception ex) { ex.printStackTrace(); }
                });
                menu.add(itemForceFree);
            }
            
            if (tt.equalsIgnoreCase("Trống")) menu.add(itemMaintenance);
            if (tt.toLowerCase().contains("đặt")) menu.add(itemCheckIn);
            
            if (tt.equalsIgnoreCase("Đang sử dụng") || tt.toLowerCase().contains("đặt") || tt.equalsIgnoreCase("Tới hạn")) {
                menu.add(new JSeparator());
                JMenuItem itemExtend = new JMenuItem("Gia hạn phòng");
                itemExtend.addActionListener(al -> handleExtendRoom(ma));
                menu.add(itemExtend);
                menu.add(itemViewSlip);
            }
            
            itemInfo.addActionListener(al -> {
                JOptionPane.showMessageDialog(this, "Thông tin phòng " + ma + ":\n- Trạng thái: " + tt + "\n- Loại phòng: " + r[1] + "\n- Giá: " + currencyFormatter.format(r[3]) + "\n- Sức chứa: " + r[4] + " người\n- Mô tả: " + (r[9] != null ? r[9] : "Không có"));
            });

            itemClean.addActionListener(al -> {
                try { ClientContext.getPhongDAO().donDepXong(ma); refreshData(); } catch(Exception ex) { ex.printStackTrace(); }
            });

            itemCheckIn.addActionListener(al -> {
                handleQuickCheckIn(ma);
            });

            itemViewSlip.addActionListener(al -> {
                new SwingWorker<PhieuDatPhong, Void>() {
                    @Override protected PhieuDatPhong doInBackground() throws Exception {
                        return ClientContext.getPhieuDatPhongDAO().getActivePhieuDatPhongByMaPhong(ma);
                    }
                    @Override protected void done() {
                        try {
                            PhieuDatPhong pdp = get();
                            if (pdp != null) {
                                List<PhieuDatPhong> list = new ArrayList<>();
                                list.add(pdp);
                                showPhieuDatPhongDialog(list);
                            } else {
                                JOptionPane.showMessageDialog(GUIPhong.this, "Không tìm thấy phiếu đặt phòng đang hoạt động cho phòng này!");
                            }
                        } catch (Exception ex) { ex.printStackTrace(); }
                    }
                }.execute();
            });

            menu.show(e.getComponent(), e.getX(), e.getY());
        }

        private void handleExtendRoom(String maP) {
            try {
                PhieuDatPhong pdp = ClientContext.getPhieuDatPhongDAO().getActivePhieuDatPhongByMaPhong(maP);
                if (pdp == null) {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu đặt hoạt động cho phòng này!");
                    return;
                }
                
                com.toedter.calendar.JDateChooser dateChooser = new com.toedter.calendar.JDateChooser();
                dateChooser.setDate(java.sql.Date.valueOf(pdp.getNgayTraDuKien()));
                dateChooser.setMinSelectableDate(new java.util.Date());

                int result = JOptionPane.showConfirmDialog(null, dateChooser, "Chọn ngày trả dự kiến mới", JOptionPane.OK_CANCEL_OPTION);
                if (result == JOptionPane.OK_OPTION && dateChooser.getDate() != null) {
                    LocalDate newDate = dateChooser.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    if (ClientContext.getPhieuDatPhongDAO().updateNgayTraDuKien(pdp.getMaPhieu(), newDate)) {
                        JOptionPane.showMessageDialog(this, "Gia hạn phòng thành công!");
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(this, "Gia hạn phòng thất bại!");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
            }
        }

        private void handleQuickCheckIn(String maP) {
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception {
                    PhieuDatPhong pdp = ClientContext.getPhieuDatPhongDAO().getActivePhieuDatPhongByMaPhong(maP);
                    if (pdp != null) {
                        // 1. Chuyển trạng thái phiếu sang Đã nhận
                        ClientContext.getPhieuDatPhongDAO().updateTinhTrang(pdp.getMaPhieu(), "DA_NHAN");
                        // 2. Chuyển trạng thái phòng sang Đang sử dụng
                        ClientContext.getPhongDAO().updatePhongTrangThai(maP, "DSD");
                        // 3. Tạo hóa đơn nếu chưa có
                        String maHD = ClientContext.getHoaDonDAO().getMaHoaDonHienTaiByPhong(maP);
                        if (maHD == null) {
                            HoaDon hd = new HoaDon();
                            hd.setMaHD(ClientContext.getHoaDonDAO().generateNextMaHD());
                            hd.setMaKH(pdp.getMaKhachHang());
                            hd.setMaNV(pdp.getMaNhanVien());
                            hd.setMaPhieuDat(pdp.getMaPhieu());
                            hd.setNgayLap(LocalDateTime.now());
                            hd.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
                            hd.setThueVAT(BigDecimal.ZERO);
                            hd.setTongTien(BigDecimal.ZERO);
                            if (ClientContext.getHoaDonDAO().addHoaDon(hd)) {
                                // Tạo Chi tiết hóa đơn
                                Entity.ChiTietHoaDon cthd = new Entity.ChiTietHoaDon();
                                cthd.setMaHD(hd.getMaHD());
                                cthd.setMaPhong(maP);
                                cthd.setNgayNhanPhong(LocalDateTime.now());
                                Object[] r = ClientContext.getPhongDAO().getPhongByIdSimple(maP);
                                if (r != null) cthd.setDonGiaPhong((BigDecimal) r[3]);
                                ClientContext.getChiTietHoaDonDAO().addChiTiet(cthd);
                            }
                        }
                        return true;
                    }
                    return false;
                }
                @Override protected void done() {
                    try { if (get()) refreshData(); } catch (Exception e) { e.printStackTrace(); }
                }
            }.execute();
        }

        private JPanel createRoomCard(Object[] r) {
            String ma = (String) r[0];
            String tt = (String) r[2];
            Color bg = getColorForStatus(tt);

            JPanel card = new JPanel(new BorderLayout());
            card.setPreferredSize(new Dimension(160, 110));
            card.setBackground(bg);
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            card.putClientProperty(FlatClientProperties.STYLE, "arc: 15");

            JLabel lblMa = new JLabel(ma, SwingConstants.CENTER);
            lblMa.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblMa.setForeground(Color.WHITE);

            JLabel lblLoai = new JLabel((String)r[1], SwingConstants.CENTER);
            lblLoai.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblLoai.setForeground(new Color(255, 255, 255, 200));

            card.add(lblMa, BorderLayout.CENTER);
            card.add(lblLoai, BorderLayout.SOUTH);

            // Selection Logic
            if (selectedRooms.stream().anyMatch(sr -> sr[0].equals(ma))) {
                card.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            } else {
                card.setBorder(null);
            }

            card.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        showRoomContextMenu(e, r);
                    } else {
                        if (selectedRooms.stream().anyMatch(sr -> sr[0].equals(ma))) selectedRooms.removeIf(sr -> sr[0].equals(ma));
                        else selectedRooms.add(r);
                        updateSelectedRoomsUI();
                        filterRooms(); 
                    }
                }
                @Override public void mouseEntered(MouseEvent e) {
                    card.setBackground(bg.brighter());
                }
                @Override public void mouseExited(MouseEvent e) {
                    card.setBackground(bg);
                }
            });

            return card;
        }
    }

    private void updateSelectedRoomsUI() {
        selectedRoomsContentPanel.removeAll();
        selectedRoomsBorder.setTitle("PHÒNG ĐANG CHỌN (" + selectedRooms.size() + ")");
        
        for (Object[] r : selectedRooms) {
            String ma = (String) r[0];
            String loai = (String) r[1];
            JPanel p = new JPanel(new BorderLayout());
            p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
            p.setBorder(new EmptyBorder(2, 5, 2, 5));
            p.setOpaque(false);
            
            JLabel lbl = new JLabel(ma + " - " + loai);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            p.add(lbl, BorderLayout.CENTER);
            
            JButton btnDel = new JButton("✕");
            btnDel.setForeground(Color.RED);
            btnDel.setContentAreaFilled(false);
            btnDel.setBorder(null);
            btnDel.addActionListener(e -> { 
                selectedRooms.remove(r); 
                updateSelectedRoomsUI(); 
                filterRooms(); 
            });
            p.add(btnDel, BorderLayout.EAST);
            selectedRoomsContentPanel.add(p);
        }
        selectedRoomsContentPanel.revalidate();
        selectedRoomsContentPanel.repaint();

        // Sync service room combo
        if (cbSvcRoom != null) {
            cbSvcRoom.removeAllItems();
            cbSvcRoom.addItem("Tất cả");
            for (Object[] r : selectedRooms) {
                cbSvcRoom.addItem((String) r[0]);
            }
        }
        
        // Update customer list to allow room selection if needed
        updateAddedCustomersUI();
    }

    private void updateAddedCustomersUI() {
        addedCustomersContentPanel.removeAll();
        addedCustomersBorder.setTitle("DANH SÁCH KHÁCH LƯU TRÚ (" + addedCustomers.size() + ")");
        
        for (Object[] c : addedCustomers) {
            String ten = (String) c[0];
            String cccd = (String) c[1];
            boolean isRep = (boolean) c[3];
            
            JPanel p = new JPanel(new BorderLayout());
            p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            p.setBorder(new EmptyBorder(5, 10, 5, 10));
            p.setOpaque(false);
            String displayText = ten + " (" + cccd + ")";
            if (isRep) displayText = "★ " + displayText + " [Đại diện]";
            
            JLabel lbl = new JLabel(displayText);
            lbl.setFont(new Font("Segoe UI", isRep ? Font.BOLD : Font.PLAIN, 13));
            if (isRep) lbl.setForeground(COLOR_BLUE_ALL);
            p.add(lbl, BorderLayout.CENTER);
            
            p.setCursor(new Cursor(Cursor.HAND_CURSOR));
            p.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    populateCustomerFields(c);
                }
                @Override public void mouseEntered(MouseEvent e) {
                    p.setOpaque(true);
                    p.setBackground(new Color(245, 247, 250));
                }
                @Override public void mouseExited(MouseEvent e) {
                    p.setOpaque(false);
                    p.setBackground(null);
                }
            });
            
            JPanel pActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
            pActions.setOpaque(false);
            
            // Room assignment combo for guest
            if (!selectedRooms.isEmpty()) {
                JComboBox<String> cbRoom = new JComboBox<>();
                cbRoom.addItem("-- Chọn phòng --");
                for (Object[] r : selectedRooms) cbRoom.addItem((String) r[0]);
                
                // Set current selection if any
                if (c.length > 9 && c[9] != null) cbRoom.setSelectedItem(c[9]);
                
                cbRoom.addActionListener(e -> {
                    String sel = (String) cbRoom.getSelectedItem();
                    if (sel != null && !sel.startsWith("--")) {
                        c[9] = sel;
                    } else {
                        c[9] = null;
                    }
                });
                cbRoom.setPreferredSize(new Dimension(110, 25));
                pActions.add(cbRoom);
            }

            if (!isRep) {
                JButton btnSetRep = new JButton("Chọn đại diện");
                btnSetRep.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                btnSetRep.addActionListener(e -> {
                    for (Object[] cust : addedCustomers) cust[3] = false;
                    c[3] = true;
                    updateAddedCustomersUI();
                });
                pActions.add(btnSetRep);
            }
            
            JButton btnDel = new JButton("✕");
            btnDel.setForeground(Color.RED);
            btnDel.setContentAreaFilled(false); btnDel.setBorder(null);
            btnDel.addActionListener(e -> { 
                addedCustomers.remove(c); 
                if (isRep && !addedCustomers.isEmpty()) {
                    addedCustomers.get(0)[3] = true;
                }
                updateAddedCustomersUI(); 
            });
            pActions.add(btnDel);
            
            p.add(pActions, BorderLayout.EAST);
            addedCustomersContentPanel.add(p);
        }
        addedCustomersContentPanel.revalidate();
        addedCustomersContentPanel.repaint();
    }

    private void populateCustomerFields(Object[] c) {
        txtHoTen.setText((String) c[0]);
        txtCmnd.setText((String) c[1]);
        txtSdt.setText((String) c[2]);
        txtEmail.setText((String) c[4]);
        
        Object addrObj = c[5];
        if (addrObj instanceof String[]) {
            String[] parts = (String[]) addrObj;
            cmbTinhThanh.setSelectedItem(parts[3]);
            SwingUtilities.invokeLater(() -> {
                cmbQuanHuyen.setSelectedItem(parts[2]);
                txtDiaChiChiTiet.setText(parts[1]);
                validateField("diachi");
            });
        }
        
        txtGhiChu.setText((String) c[6]);
        cmbGioiTinh.setSelectedItem(c[7]);
        dateNgaySinh.setDate(java.sql.Date.valueOf((LocalDate) c[8]));
        
        validateField("cccd");
        validateField("hoten");
        validateField("sdt");
        validateField("email");
        validateField("ngaysinh");
    }

    private Color getColorForStatus(String tt) {
        if (tt == null) return new Color(200, 200, 200);
        String s = tt.toLowerCase().trim();
        if (s.contains("trống")) return COLOR_GREEN_FREE;
        if (s.contains("đang sử dụng")) return COLOR_RED_OCCUPIED;
        if (s.contains("đã đặt") || s.contains("đặt trước")) return COLOR_TEAL_BOOKED;
        if (s.contains("đang dọn dẹp") || s.contains("đang dọn")) return COLOR_AMBER_CLEANING;
        if (s.contains("bảo trì")) return COLOR_GRAY_MAINTENANCE;
        if (s.contains("tới hạn")) return COLOR_ORANGE_DUE;
        return new Color(200, 200, 200);
    }

    private void resetErrorLabels() {
        lblErrCmnd.setText(" ");
        lblErrHoTen.setText(" ");
        lblErrSdt.setText(" ");
        lblErrNgaySinh.setText(" ");
        lblErrEmail.setText(" ");
        lblErrDiaChi.setText(" ");
    }

    private JLabel createErrorLabel() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lbl.setForeground(Color.RED);
        return lbl;
    }

    private boolean validateField(String field) {
        boolean ok = true;
        switch (field) {
            case "cccd":
                String cccd = txtCmnd.getText().trim();
                if (!cccd.matches("^(\\d{9}|\\d{12})$")) {
                    lblErrCmnd.setText("⚠ CCCD phải là 9 hoặc 12 chữ số!");
                    ok = false;
                } else {
                    lblErrCmnd.setText(" ");
                    if (cccd.length() == 12) {
                        int genderDigit = Character.getNumericValue(cccd.charAt(3));
                        if (genderDigit % 2 == 0) cmbGioiTinh.setSelectedIndex(1); 
                        else cmbGioiTinh.setSelectedIndex(0); 
                    }
                }
                break;
            case "hoten":
                String ten = txtHoTen.getText().trim();
                if (!ten.matches("^[a-zA-ZÀ-ỹ\\s]{2,50}$")) {
                    lblErrHoTen.setText("⚠ Họ tên từ 2-50 ký tự, không chứa số!");
                    ok = false;
                } else lblErrHoTen.setText(" ");
                break;
            case "sdt":
                String sdt = txtSdt.getText().trim();
                if (!sdt.matches("^(03|05|07|08|09)\\d{8}$")) {
                    lblErrSdt.setText("⚠ SĐT VN (03/05/07/08/09) đủ 10 số!");
                    ok = false;
                } else lblErrSdt.setText(" ");
                break;
            case "ngaysinh":
                if (dateNgaySinh.getDate() == null) {
                    lblErrNgaySinh.setText("⚠ Vui lòng chọn ngày sinh!");
                    ok = false;
                } else {
                    LocalDate birth = dateNgaySinh.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    if (Period.between(birth, LocalDate.now()).getYears() < 18) {
                        lblErrNgaySinh.setText("⚠ Khách hàng phải từ đủ 18 tuổi!");
                        ok = false;
                    } else lblErrNgaySinh.setText(" ");
                }
                break;
            case "email":
                String email = txtEmail.getText().trim();
                if (!email.isEmpty() && !email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
                    lblErrEmail.setText("⚠ Định dạng Email không hợp lệ!");
                    ok = false;
                } else lblErrEmail.setText(" ");
                break;
            case "diachi":
                if (txtDiaChiChiTiet.getText().trim().length() < 5) {
                    lblErrDiaChi.setText("⚠ Địa chỉ chi tiết tối thiểu 5 ký tự!");
                    ok = false;
                } else lblErrDiaChi.setText(" ");
                break;
        }
        updateButtonState();
        return ok;
    }

    private void updateButtonState() {
        boolean cccdOk = txtCmnd.getText().trim().matches("^(\\d{9}|\\d{12})$");
        boolean nameOk = txtHoTen.getText().trim().matches("^[a-zA-ZÀ-ỹ\\s]{2,50}$");
        boolean sdtOk = txtSdt.getText().trim().matches("^(03|05|07|08|09)\\d{8}$");
        boolean ageOk = false;
        if (dateNgaySinh.getDate() != null) {
            LocalDate birth = dateNgaySinh.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            ageOk = Period.between(birth, LocalDate.now()).getYears() >= 18;
        }
        boolean addrOk = txtDiaChiChiTiet.getText().trim().length() >= 5;
        boolean provinceOk = cmbTinhThanh != null && cmbTinhThanh.getSelectedIndex() > 0;
        
        if (btnAddCust != null) btnAddCust.setEnabled(cccdOk && nameOk && sdtOk && ageOk && addrOk && provinceOk);
    }
    private void showPhieuDatPhongDialog(List<PhieuDatPhong> pdps) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "PHIẾU ĐẶT PHÒNG", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(650, 550);
        dialog.setLocationRelativeTo(this);

        JPanel pnlContent = new JPanel();
        pnlContent.setLayout(new BoxLayout(pnlContent, BoxLayout.Y_AXIS));
        pnlContent.setBorder(new EmptyBorder(20, 20, 20, 20));
        pnlContent.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("XÁC NHẬN ĐẶT PHÒNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setForeground(COLOR_BLUE_ALL);
        pnlContent.add(lblTitle);
        pnlContent.add(Box.createVerticalStrut(25));

        for (PhieuDatPhong pdp : pdps) {
            JPanel p = new JPanel(new GridBagLayout());
            p.setOpaque(false);
            p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(null, "Phiếu: " + pdp.getMaPhieu(), 
                    javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, 
                    javax.swing.border.TitledBorder.DEFAULT_POSITION, 
                    new Font("Segoe UI", Font.BOLD, 14), COLOR_BLUE_ALL),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            // Row 1: Room and Dates
            gbc.gridx = 0; gbc.gridy = 0; p.add(new JLabel("Mã Phòng:"), gbc);
            gbc.gridx = 1; p.add(new JLabel(pdp.getMaPhong()), gbc);
            gbc.gridx = 2; p.add(new JLabel("Số Người:"), gbc);
            gbc.gridx = 3; p.add(new JLabel(String.valueOf(pdp.getSoNguoi())), gbc);

            gbc.gridx = 0; gbc.gridy = 1; p.add(new JLabel("Ngày Nhận:"), gbc);
            gbc.gridx = 1; p.add(new JLabel(pdp.getNgayNhan().toString()), gbc);
            gbc.gridx = 2; p.add(new JLabel("Ngày Trả Dự Kiến:"), gbc);
            gbc.gridx = 3; p.add(new JLabel(pdp.getNgayTraDuKien().toString()), gbc);

            // Row 2: Representative (Standout)
            gbc.gridx = 0; gbc.gridy = 2; p.add(new JLabel("Người đại diện:"), gbc);
            gbc.gridx = 1; gbc.gridwidth = 3;
            JLabel lblRep = createClickableMaKH(pdp.getMaKhachHang(), true);
            p.add(lblRep, gbc);

            // Row 3: Accompanying members
            if (pdp.getKhachDiCung() != null && !pdp.getKhachDiCung().isEmpty()) {
                gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
                p.add(new JLabel("Thành viên:"), gbc);
                gbc.gridx = 1; gbc.gridwidth = 3;
                
                JPanel pnlMembers = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
                pnlMembers.setOpaque(false);
                String[] members = pdp.getKhachDiCung().split(",");
                for (String m : members) {
                    String cleanId = m.trim();
                    if (cleanId.matches("^KH\\d+$")) {
                        pnlMembers.add(createClickableMaKH(cleanId, false));
                    } else {
                        pnlMembers.add(new JLabel(cleanId));
                    }
                }
                p.add(pnlMembers, gbc);
            }
            
            pnlContent.add(p);
            pnlContent.add(Box.createVerticalStrut(15));
        }

        JScrollPane scroll = new JScrollPane(pnlContent);
        scroll.setBorder(null);
        dialog.add(scroll, BorderLayout.CENTER);

        JButton btnClose = new JButton("ĐÓNG");
        btnClose.setPreferredSize(new Dimension(100, 35));
        btnClose.addActionListener(e -> dialog.dispose());
        JPanel pnlSouth = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        pnlSouth.add(btnClose);
        dialog.add(pnlSouth, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JLabel createClickableMaKH(String maKH, boolean isRep) {
        JLabel lbl = new JLabel(maKH + (isRep ? " (Đại diện)" : ""));
        lbl.setFont(new Font("Segoe UI", isRep ? Font.BOLD : Font.PLAIN, 14));
        lbl.setForeground(isRep ? Color.RED : COLOR_BLUE_ALL);
        lbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        lbl.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                showKhachHangDetailDialog(maKH);
            }
            @Override public void mouseEntered(MouseEvent e) {
                lbl.setText("<html><u>" + lbl.getText() + "</u></html>");
            }
            @Override public void mouseExited(MouseEvent e) {
                lbl.setText(lbl.getText().replaceAll("<html><u>|</u></html>", ""));
            }
        });
        return lbl;
    }

    private void showKhachHangDetailDialog(String maKH) {
        try {
            KhachHang kh = ClientContext.getKhachHangDAO().getKhachHang(maKH);
            if (kh == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin khách hàng " + maKH);
                return;
            }
            
            JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chi tiết khách hàng", true);
            d.setSize(400, 450);
            d.setLocationRelativeTo(this);
            d.setLayout(new BorderLayout());
            
            JPanel p = new JPanel(new GridBagLayout());
            p.setBorder(new EmptyBorder(20, 20, 20, 20));
            p.setBackground(Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(8, 5, 8, 5); gbc.anchor = GridBagConstraints.WEST;
            
            int r = 0;
            addDetailRow(p, "Mã khách hàng:", kh.getMaKH(), r++, gbc);
            addDetailRow(p, "Họ tên:", kh.getHoTen(), r++, gbc);
            addDetailRow(p, "Giới tính:", kh.getGioiTinh(), r++, gbc);
            addDetailRow(p, "Ngày sinh:", kh.getNgaySinh().toString(), r++, gbc);
            addDetailRow(p, "Số CCCD:", kh.getSoCCCD(), r++, gbc);
            addDetailRow(p, "Số điện thoại:", kh.getSoDienThoai(), r++, gbc);
            addDetailRow(p, "Email:", kh.getEmail(), r++, gbc);
            addDetailRow(p, "Hạng thành viên:", kh.getHangThanhVien(), r++, gbc);
            addDetailRow(p, "Điểm tích lũy:", String.valueOf(kh.getDiemTichLuy()), r++, gbc);
            
            d.add(new JScrollPane(p), BorderLayout.CENTER);
            JButton btnClose = new JButton("Đóng");
            btnClose.addActionListener(e -> d.dispose());
            d.add(btnClose, BorderLayout.SOUTH);
            
            d.setVisible(true);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải thông tin: " + ex.getMessage());
        }
    }

    private void addDetailRow(JPanel p, String label, String val, int row, GridBagConstraints gbc) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        p.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        p.add(new JLabel(val == null ? "N/A" : val), gbc);
    }
}
