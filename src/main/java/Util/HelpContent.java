package Util;

public class HelpContent {

    public static String getManualContent() {
        return """
            <!DOCTYPE html>
            <html lang="vi">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Hướng Dẫn Sử Dụng - Gia Minh Hotel</title>
                <style>
                    /* --- 1. CORE VARIABLES & RESET --- */
                    :root {
                        --primary: #00A67E;       /* Xanh chủ đạo */
                        --primary-dark: #008f6b;
                        --primary-light: #e6f7f2;
                        --accent: #2563EB;        /* Xanh dương nhấn */
                        --text-dark: #1F2937;
                        --text-gray: #6B7280;
                        --bg-body: #F3F4F6;
                        --bg-white: #FFFFFF;
                        --border: #E5E7EB;
                        --shadow-sm: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
                        --shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
                        --radius: 10px;
                    }
                    * { box-sizing: border-box; margin: 0; padding: 0; }
                    
                    body {
                        font-family: 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                        background-color: var(--bg-body);
                        color: var(--text-dark);
                        line-height: 1.6;
                        display: flex;
                        height: 100vh;
                        overflow: hidden;
                    }

                    /* --- 2. SIDEBAR (THANH ĐIỀU HƯỚNG) --- */
                    aside {
                        width: 280px;
                        background: var(--bg-white);
                        border-right: 1px solid var(--border);
                        display: flex;
                        flex-direction: column;
                        flex-shrink: 0;
                        z-index: 10;
                    }
                    .sidebar-header {
                        padding: 24px;
                        border-bottom: 1px solid var(--border);
                    }
                    .brand {
                        font-size: 20px;
                        font-weight: 800;
                        color: var(--primary);
                        display: flex; align-items: center; gap: 10px;
                    }
                    .brand svg { width: 28px; height: 28px; }
                    
                    .nav-scroll {
                        flex: 1;
                        overflow-y: auto;
                        padding: 20px 15px;
                    }
                    .nav-group-title {
                        font-size: 11px;
                        text-transform: uppercase;
                        color: #9CA3AF;
                        font-weight: 700;
                        margin: 15px 0 8px 12px;
                        letter-spacing: 0.5px;
                    }
                    .nav-link {
                        display: flex;
                        align-items: center;
                        padding: 10px 15px;
                        color: var(--text-gray);
                        text-decoration: none;
                        border-radius: 8px;
                        font-weight: 500;
                        font-size: 14px;
                        transition: all 0.2s;
                        margin-bottom: 2px;
                    }
                    .nav-link:hover {
                        background-color: var(--primary-light);
                        color: var(--primary-dark);
                    }
                    .nav-link.active {
                        background-color: var(--primary-light);
                        color: var(--primary-dark);
                        font-weight: 700;
                    }
                    .nav-link svg { margin-right: 12px; width: 18px; height: 18px; }

                    /* --- 3. MAIN CONTENT --- */
                    main {
                        flex: 1;
                        overflow-y: auto;
                        scroll-behavior: smooth;
                        position: relative;
                        padding: 0 0 50px 0;
                    }

                    /* Hero Search Header */
                    .hero-header {
                        background: linear-gradient(135deg, var(--primary) 0%, #047857 100%);
                        color: white;
                        padding: 60px 40px 90px;
                        text-align: center;
                    }
                    .hero-title { font-size: 28px; font-weight: 700; margin-bottom: 10px; }
                    .search-wrapper {
                        max-width: 600px;
                        margin: 20px auto 0;
                        position: relative;
                    }
                    .search-input {
                        width: 100%;
                        padding: 15px 20px 15px 50px;
                        border-radius: 50px;
                        border: none;
                        outline: none;
                        font-size: 15px;
                        box-shadow: 0 4px 15px rgba(0,0,0,0.15);
                    }
                    .search-icon {
                        position: absolute; left: 20px; top: 50%;
                        transform: translateY(-50%);
                        color: #9CA3AF;
                    }

                    /* Content Container */
                    .container {
                        max-width: 960px;
                        margin: -50px auto 0;
                        padding: 0 20px;
                    }

                    /* Cards & Sections */
                    section {
                        background: white;
                        border-radius: var(--radius);
                        padding: 30px;
                        margin-bottom: 30px;
                        box-shadow: var(--shadow-md);
                        scroll-margin-top: 20px;
                        border: 1px solid var(--border);
                    }
                    .section-head {
                        display: flex; align-items: center;
                        margin-bottom: 25px;
                        padding-bottom: 15px;
                        border-bottom: 1px solid var(--border);
                    }
                    .section-icon {
                        width: 40px; height: 40px;
                        background: var(--primary-light);
                        color: var(--primary);
                        border-radius: 10px;
                        display: flex; align-items: center; justify-content: center;
                        font-size: 20px; margin-right: 15px;
                    }
                    h2 { font-size: 20px; color: var(--text-dark); }

                    /* --- 4. COMPONENTS --- */
                    
                    /* Color Grid */
                    .color-grid {
                        display: grid;
                        grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
                        gap: 15px;
                    }
                    .status-box {
                        display: flex; align-items: center;
                        padding: 15px;
                        border: 1px solid #F3F4F6;
                        border-radius: 8px;
                        background: #FAFAFA;
                    }
                    .dot { width: 14px; height: 14px; border-radius: 50%; margin-right: 12px; flex-shrink: 0; }
                    
                    /* Timeline Steps */
                    .timeline { position: relative; padding-left: 30px; }
                    .timeline::before {
                        content: ''; position: absolute; left: 8px; top: 5px; bottom: 0;
                        width: 2px; background: #E5E7EB;
                    }
                    .step { position: relative; margin-bottom: 35px; }
                    .step:last-child { margin-bottom: 0; }
                    .step-badge {
                        position: absolute; left: -30px; top: 0;
                        width: 18px; height: 18px;
                        background: var(--primary);
                        border: 4px solid white;
                        border-radius: 50%;
                        box-shadow: 0 0 0 1px var(--primary);
                    }
                    .step-title { font-weight: 700; color: var(--text-dark); margin-bottom: 5px; display: block; font-size: 16px; }
                    .step-desc { font-size: 14px; color: var(--text-gray); }
                    .highlight {
                        background: #FEF3C7; color: #92400E; padding: 2px 6px; border-radius: 4px; font-weight: 600; font-size: 13px;
                    }

                    /* Shortcuts Table */
                    .shortcut-table { width: 100%; border-collapse: collapse; }
                    .shortcut-table th, .shortcut-table td { text-align: left; padding: 12px; border-bottom: 1px solid #eee; }
                    .shortcut-table th { color: var(--text-gray); font-size: 13px; font-weight: 600; }
                    .kbd {
                        display: inline-block; padding: 3px 6px;
                        font-family: monospace; font-size: 12px;
                        background: #F3F4F6; border: 1px solid #D1D5DB;
                        border-radius: 4px; color: #374151; box-shadow: 0 1px 0 #D1D5DB;
                    }

                    /* Colors Utility */
                    .bg-green { background: #10B981; }
                    .bg-yellow { background: #F59E0B; }
                    .bg-red { background: #EF4444; }
                    .bg-cyan { background: #06B6D4; }
                    .bg-gray { background: #9CA3AF; }
                    .bg-orange { background: #F97316; }

                    /* FAQ Accordion */
                    .accordion-btn {
                        width: 100%; text-align: left; padding: 15px;
                        background: #F9FAFB; border: 1px solid #E5E7EB;
                        border-radius: 6px; margin-bottom: 10px;
                        font-weight: 600; cursor: pointer;
                        display: flex; justify-content: space-between;
                    }
                    .accordion-btn:hover { background: #F3F4F6; }
                    .accordion-content {
                        max-height: 0; overflow: hidden;
                        transition: max-height 0.3s ease-out;
                        padding: 0 15px; color: var(--text-gray); font-size: 14px;
                    }
                    .accordion-content.open { padding-bottom: 15px; max-height: 200px; }

                    /* Footer */
                    footer {
                        text-align: center; padding: 30px; font-size: 13px; color: #9CA3AF;
                    }

                    /* --- RESPONSIVE --- */
                    @media (max-width: 768px) {
                        aside { display: none; }
                        .container { padding: 0 15px; margin-top: -30px; }
                        .hero-header { padding: 40px 20px 60px; }
                    }
                </style>
            </head>
            <body>

                <aside>
                    <div class="sidebar-header">
                        <div class="brand">
                            <svg viewBox="0 0 24 24" fill="currentColor"><path d="M19 9h-2V7H7v2H5V7c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2v2zm0 8h-2v-2H7v2H5v-2c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2v2zM7 5h10V3H7v2zM5 21h14c1.1 0 2-.9 2-2v-6H3v6c0 1.1.9 2 2 2z"/></svg>
                            Gia Minh Docs
                        </div>
                    </div>
                    <div class="nav-scroll">
                        <div class="nav-group-title">Nghiệp Vụ Chính</div>
                        <a href="#colors" class="nav-link active">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"/></svg>
                            Trạng Thái Phòng
                        </a>
                        <a href="#checkin" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/></svg>
                            Nhận Phòng (Check-in)
                        </a>
                        <a href="#checkout" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M16 13l-1.41-1.41L13 13.17V4h-2v9.17l-1.59-1.59L8 13l4 4 4-4zM4 19v2h16v-2H4z"/></svg>
                            Trả Phòng (Check-out)
                        </a>
                        <a href="#booking" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M17 12h-5v5h5v-5zM16 1v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2h-1V1h-2zm3 18H5V8h14v11z"/></svg>
                            Đặt Phòng Trước
                        </a>

                        <div class="nav-group-title">Quản Lý & Tiện Ích</div>
                        <a href="#clean" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M16 11h-1V3c0-1.1-.9-2-2-2h-2c-1.1 0-2 .9-2 2v8H8v2h2v7h4v-7h2v-2zm-5-8h2v8h-2V3zm-6.68 6.55L3.1 11.23l4.63 2.13-1.07 2.34-4.62-2.12 1.23-2.67 1.05.64zM16.27 13.36l4.63-2.13 1.22 2.66 1.05-.63-1.22-2.66-4.63 2.13 1.07 2.34-4.62-2.12 1.23-2.67 1.05.64z"/></svg>
                            Dọn Phòng
                        </a>
                        <a href="#shortcuts" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M20 5H4c-1.1 0-1.99.9-1.99 2L2 17c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V7c0-1.1-.9-2-2-2zm-9 3h2v2h-2V8zm0 3h2v2h-2v-2zM8 8h2v2H8V8zm0 3h2v2H8v-2zm-1 2H5v-2h2v2zm0-3H5V8h2v2zm9 7H8v-2h8v2zm0-4h-2v-2h2v2zm0-3h-2V8h2v2zm3 3h-2v-2h2v2zm0-3h-2V8h2v2z"/></svg>
                            Phím Tắt Nhanh
                        </a>
                        <a href="#faq" class="nav-link">
                            <svg viewBox="0 0 24 24"><path fill="currentColor" d="M11 18h2v-2h-2v2zm1-16C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8-8zm0-14c-2.21 0-4 1.79-4 4h2c0-1.1.9-2 2-2s2 .9 2 2c0 2-3 1.75-3 5h2c0-2.25 3-2.5 3-5 0-2.21-1.79-4-4-4z"/></svg>
                            Xử Lý Sự Cố (FAQ)
                        </a>
                    </div>
                </aside>

                <main>
                    <div class="hero-header">
                        <div class="hero-title">Trung Tâm Trợ Giúp</div>
                        <p>Tài liệu hướng dẫn quy trình nghiệp vụ Lễ Tân Khách Sạn</p>
                        <div class="search-wrapper">
                            <span class="search-icon">🔍</span>
                            <input type="text" class="search-input" id="searchInput" placeholder="Bạn cần tìm gì? (VD: Check-in, đổi phòng, hủy cọc...)" onkeyup="filterContent()">
                        </div>
                    </div>

                    <div class="container">
                        
                        <section id="colors" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">🎨</div>
                                <h2>Ý Nghĩa Màu Sắc Sơ Đồ Phòng</h2>
                            </div>
                            <div class="color-grid">
                                <div class="status-box">
                                    <span class="dot bg-green"></span>
                                    <div>
                                        <div style="font-weight:700">Phòng Trống</div>
                                        <div style="font-size:12px; color:#6B7280">Sẵn sàng đón khách</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-yellow"></span>
                                    <div>
                                        <div style="font-weight:700">Đang Có Khách</div>
                                        <div style="font-size:12px; color:#6B7280">Khách đang thuê phòng</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-orange"></span>
                                    <div>
                                        <div style="font-weight:700">Sắp Hết Giờ</div>
                                        <div style="font-size:12px; color:#6B7280">Cần nhắc khách gia hạn</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-red"></span>
                                    <div>
                                        <div style="font-weight:700">Chờ Dọn Dẹp</div>
                                        <div style="font-size:12px; color:#6B7280">Phòng bẩn sau khi trả</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-cyan"></span>
                                    <div>
                                        <div style="font-weight:700">Đặt Trước</div>
                                        <div style="font-size:12px; color:#6B7280">Khách đã cọc phòng</div>
                                    </div>
                                </div>
                                <div class="status-box">
                                    <span class="dot bg-gray"></span>
                                    <div>
                                        <div style="font-weight:700">Bảo Trì</div>
                                        <div style="font-size:12px; color:#6B7280">Hỏng hóc, ngừng phục vụ</div>
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section id="checkin" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">📥</div>
                                <h2>Quy Trình Nhận Phòng (Check-in)</h2>
                            </div>
                            <div class="timeline">
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Bước 1: Chọn phòng</span>
                                    <div class="step-desc">
                                        Tìm phòng có màu <span class="highlight bg-green" style="color:white">Xanh Lá</span> trên sơ đồ. Nhấp đúp chuột vào phòng đó.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Bước 2: Nhập thông tin khách</span>
                                    <div class="step-desc">
                                        Nhập số <b>CCCD/CMND</b> và nhấn Enter.
                                        <ul>
                                            <li>Nếu là khách cũ: Hệ thống tự điền tên và địa chỉ.</li>
                                            <li>Nếu là khách mới: Vui lòng nhập đầy đủ Họ tên.</li>
                                        </ul>
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Bước 3: Chọn hình thức thuê</span>
                                    <div class="step-desc">
                                        Chọn một trong các loại giá:
                                        <b>Thuê Giờ</b> (mặc định 1-2h đầu), <b>Qua Đêm</b>, hoặc <b>Theo Ngày</b>. Kiểm tra lại số tiền dự kiến.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Bước 4: Hoàn tất</span>
                                    <div class="step-desc">
                                        Bấm nút <b>"Nhận Phòng"</b>. Phòng sẽ chuyển sang màu <span class="highlight bg-yellow" style="color:white">Vàng</span>. Đồng hồ bắt đầu tính giờ.
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section id="checkout" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">📤</div>
                                <h2>Quy Trình Trả Phòng (Check-out)</h2>
                            </div>
                            <div class="timeline">
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Bước 1: Mở hóa đơn</span>
                                    <div class="step-desc">
                                        Chọn phòng đang có khách (Màu Vàng/Cam). Bấm nút <b>"Thanh Toán"</b> hoặc nhấp đúp vào phòng.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Bước 2: Cập nhật dịch vụ (Minibar)</span>
                                    <div class="step-desc">
                                        Hỏi khách về đồ dùng trong phòng (Nước suối, mì ly, bò húc...).
                                        Chuyển sang tab <b>"Dịch vụ"</b> và thêm số lượng tương ứng.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Bước 3: Phụ thu & Giảm giá (Nếu có)</span>
                                    <div class="step-desc">
                                        <ul>
                                            <li>Nếu khách làm hỏng đồ: Nhập tiền phạt vào ô <b>"Phụ thu"</b>.</li>
                                            <li>Nếu khách quen/VIP: Nhập số tiền hoặc % vào ô <b>"Giảm giá"</b>.</li>
                                        </ul>
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Bước 4: Kết thúc</span>
                                    <div class="step-desc">
                                        Bấm <b>"Thanh Toán & In HĐ"</b>. Phòng chuyển sang màu <span class="highlight bg-red" style="color:white">Đỏ</span> (Chờ dọn).
                                    </div>
                                </div>
                            </div>
                        </section>
                        
                        <section id="booking" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">📅</div>
                                <h2>Quy Trình Đặt Phòng Trước</h2>
                            </div>
                            <div class="step-desc" style="margin-bottom:15px;">
                                Dành cho khách gọi điện thoại đặt trước.
                            </div>
                            <div class="timeline">
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Tạo Booking</span>
                                    <div class="step-desc">
                                        Nhấp chuột phải vào phòng trống -> Chọn <b>"Đặt phòng trước"</b>. Nhập tên khách, SĐT và giờ dự kiến đến.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Nhận cọc (Tùy chọn)</span>
                                    <div class="step-desc">
                                        Nếu khách chuyển khoản cọc, nhập số tiền vào ô <b>"Tiền trả trước"</b>. Phòng sẽ chuyển màu <span class="highlight bg-cyan" style="color:white">Xanh Dương</span>.
                                    </div>
                                </div>
                                <div class="step">
                                    <div class="step-badge"></div>
                                    <span class="step-title">Khi khách đến</span>
                                    <div class="step-desc">
                                        Nhấp đúp vào phòng Đặt trước -> Bấm <b>"Nhận phòng"</b> để chuyển sang trạng thái đang ở.
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section id="clean" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">🧹</div>
                                <h2>Quy Trình Dọn Phòng</h2>
                            </div>
                            <p style="color:#4B5563; margin-bottom:15px;">Sau khi khách trả phòng, phòng sẽ có màu Đỏ (Bẩn). Lễ tân cần báo tạp vụ dọn dẹp.</p>
                            <div style="background:#F3F4F6; padding:15px; border-radius:8px; border-left: 4px solid var(--primary);">
                                <strong>Thao tác:</strong> Sau khi dọn xong, chuột phải vào phòng màu Đỏ -> Chọn <b>"Đã dọn sạch"</b> -> Phòng trở về màu Xanh (Trống).
                            </div>
                        </section>

                        <section id="shortcuts" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">⌨️</div>
                                <h2>Phím Tắt Nhanh (Hotkeys)</h2>
                            </div>
                            <table class="shortcut-table">
                                <thead>
                                    <tr>
                                        <th>Phím tắt</th>
                                        <th>Chức năng</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td><span class="kbd">F5</span></td>
                                        <td>Làm mới (Refresh) trạng thái phòng</td>
                                    </tr>
                                    <tr>
                                        <td><span class="kbd">Ctrl</span> + <span class="kbd">F</span></td>
                                        <td>Mở khung tìm kiếm hóa đơn</td>
                                    </tr>
                                    <tr>
                                        <td><span class="kbd">Enter</span></td>
                                        <td>Xác nhận (trong các hộp thoại)</td>
                                    </tr>
                                    <tr>
                                        <td><span class="kbd">Esc</span></td>
                                        <td>Thoát / Đóng cửa sổ hiện tại</td>
                                    </tr>
                                </tbody>
                            </table>
                        </section>

                        <section id="faq" class="searchable">
                            <div class="section-head">
                                <div class="section-icon">❓</div>
                                <h2>Câu Hỏi Thường Gặp & Xử Lý Sự Cố</h2>
                            </div>
                            
                            <button class="accordion-btn">Khách muốn đổi sang phòng khác?</button>
                            <div class="accordion-content">
                                <p>Chuột phải vào phòng khách đang ở, chọn <b>"Đổi phòng"</b>. Danh sách các phòng trống sẽ hiện ra, bạn chọn phòng đích và bấm OK. Tiền phòng sẽ tự động tính nối tiếp.</p>
                            </div>

                            <button class="accordion-btn">Lỡ tay Check-out nhầm phòng?</button>
                            <div class="accordion-content">
                                <p>Vào mục <b>"Quản lý hóa đơn"</b> -> Tìm hóa đơn vừa thanh toán -> Chọn <b>"Mở lại phòng"</b>. Lưu ý: Chỉ thực hiện được trong vòng 30 phút sau khi check-out.</p>
                            </div>

                            <button class="accordion-btn">Thêm nước ngọt/đồ ăn vào kho thế nào?</button>
                            <div class="accordion-content">
                                <p>Vào menu <b>Kho & Dịch Vụ</b> trên thanh công cụ chính -> Chọn <b>"Nhập kho"</b>. Chọn mặt hàng và nhập số lượng, giá vốn.</p>
                            </div>
                            
                            <button class="accordion-btn">Phần mềm báo lỗi kết nối CSDL?</button>
                            <div class="accordion-content">
                                <p>Kiểm tra lại dây mạng LAN hoặc Wifi. Nếu vẫn không được, vui lòng gọi kỹ thuật viên: 09xx.xxx.xxx.</p>
                            </div>
                        </section>

                    </div> <footer>
                        &copy; 2024 Gia Minh Hotel Management System - Phiên bản Pro v3.0<br>
                        Hệ thống được thiết kế tối ưu hóa cho màn hình cảm ứng và chuột.
                    </footer>

                </main>
                
                <script>
                    // 1. Navigation Active on Scroll
                    const sections = document.querySelectorAll("section");
                    const navLinks = document.querySelectorAll(".nav-link");
                    const mainBox = document.querySelector("main");

                    mainBox.addEventListener("scroll", () => {
                        let current = "";
                        sections.forEach(section => {
                            const sectionTop = section.offsetTop;
                            if (mainBox.scrollTop >= sectionTop - 150) {
                                current = section.getAttribute("id");
                            }
                        });
                        navLinks.forEach(link => {
                            link.classList.remove("active");
                            if (link.getAttribute("href").includes(current)) {
                                link.classList.add("active");
                            }
                        });
                    });

                    // 2. Search Function
                    function filterContent() {
                        const input = document.getElementById("searchInput");
                        const filter = input.value.toUpperCase();
                        const items = document.getElementsByClassName("searchable");

                        for (let i = 0; i < items.length; i++) {
                            let text = items[i].innerText || items[i].textContent;
                            if (text.toUpperCase().indexOf(filter) > -1) {
                                items[i].style.display = "";
                            } else {
                                items[i].style.display = "none";
                            }
                        }
                    }

                    // 3. Accordion Logic
                    const accBtns = document.querySelectorAll(".accordion-btn");
                    accBtns.forEach(btn => {
                        btn.addEventListener("click", function() {
                            this.classList.toggle("active");
                            const content = this.nextElementSibling;
                            if (content.style.maxHeight) {
                                content.style.maxHeight = null;
                                content.classList.remove("open");
                            } else {
                                content.style.maxHeight = content.scrollHeight + "px";
                                content.classList.add("open");
                            }
                        });
                    });
                </script>
            </body>
            </html>
            """;
    }
}