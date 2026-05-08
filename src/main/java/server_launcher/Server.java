package server_launcher;

import java.io.IOException;
import java.io.InputStream;
import java.rmi.Remote;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

import DAO.impl.BangGiaDacBietDAOImpl;
import DAO.impl.ChiTietDichVuDAOImpl;
import DAO.impl.ChiTietHoaDonDAOImpl;
import DAO.impl.DiaChiDAOImpl;
import DAO.impl.DichVuDAOImpl;
import DAO.impl.HoaDonDAOImpl;
import DAO.impl.KhachHangDAOImpl;
import DAO.impl.KhuyenMaiDAOImpl;
import DAO.impl.LichLamViecDAOImpl;
import DAO.impl.LoaiPhongDAOImpl;
import DAO.impl.NhanVienDAOImpl;
import DAO.impl.PhieuDatPhongDAOImpl;
import DAO.impl.PhongDAOImpl;
import DAO.impl.LichSuThaoTacDAOImpl;
import DAO.impl.GhiChuNoiBoDAOImpl;
import DAO.impl.TraCuuDAOImpl;
import DAO.impl.ThongKeDAOImpl;


import DAO.impl.TrangThaiPhongDAOImpl;

/**
 * RMI Server — Khởi động và đăng ký tất cả DAO services.
 *
 * Fix:
 * - Mỗi DAO impl được khởi tạo + đăng ký riêng lẻ trong try-catch
 *   → lỗi 1 DAO không làm sập toàn bộ server
 * - Import cụ thể từng class thay vì wildcard (tránh xung đột)
 * - Port RMI đọc từ db.properties (không hardcode)
 * - Shutdown hook gọi đóng EntityManagerFactory
 */
public class Server {

    private static final Logger LOGGER = Logger.getLogger(Server.class.getName());
    private static final String PROPS_FILE = "/db.properties";

    public static void main(String[] args) {
        Properties props = loadAllProperties();
        int port = Integer.parseInt(props.getProperty("rmi.port", "1099"));
        String host = props.getProperty("rmi.host", "localhost");

        // ✅ QUAN TRỌNG: Thiết lập hostname để RMI stub không bị dính tên máy cũ (DESKTOP-...)
        System.setProperty("java.rmi.server.hostname", host);
        LOGGER.info("Đang cấu hình RMI với Host: " + host + " | Port: " + port);

        Registry registry = startRegistry(port);
        if (registry == null) {
            LOGGER.severe("Không thể khởi động RMI Registry tại cổng " + port + ". Dừng server.");
            System.exit(1);
        }

        int[] result = registerDaos(registry);
        addShutdownHook();

        System.out.println("════════════════════════════════════════════════");
        System.out.println("  ✅  RMI Server đang chạy — Cổng: " + port);
        System.out.println("  📦  DAO đăng ký thành công: " + result[0] + " / " + (result[0] + result[1]));
        if (result[1] > 0)
            System.out.println("  ⚠️   DAO lỗi (xem log): " + result[1]);
        System.out.println("  🛑  Nhấn Ctrl+C để dừng server.");
        System.out.println("════════════════════════════════════════════════");

        // Giữ server sống cho đến khi bị tắt
        try {
            synchronized (Server.class) {
                Server.class.wait();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.info("Server bị gián đoạn, đang tắt...");
        }
    }

    // ── Đọc cấu hình từ db.properties ───────────────────────────
    private static Properties loadAllProperties() {
        Properties props = new Properties();
        try (InputStream in = Server.class.getResourceAsStream(PROPS_FILE)) {
            if (in != null) {
                props.load(in);
            } else {
                LOGGER.warning("Không tìm thấy '" + PROPS_FILE + "'. Dùng cấu hình mặc định.");
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Lỗi khi đọc db.properties", e);
        }
        return props;
    }

    // ── Khởi động RMI Registry ───────────────────────────────────
    private static Registry startRegistry(int port) {
        try {
            Registry registry = LocateRegistry.createRegistry(port);
            LOGGER.info("RMI Registry khởi động thành công tại cổng " + port);
            return registry;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Không thể tạo RMI Registry tại cổng " + port, e);
            return null;
        }
    }

    /**
     * Đăng ký từng DAO vào registry.
     * Mỗi DAO được khởi tạo và bind riêng lẻ trong try-catch
     * → 1 DAO lỗi KHÔNG làm dừng đăng ký các DAO còn lại.
     *
     * @return int[]{thành_công, thất_bại}
     */
    private static int[] registerDaos(Registry registry) {
        int success = 0;

        // Mỗi DAO được khởi tạo và bind riêng lẻ trong try-catch qua bind()
        // → lỗi của 1 DAO KHÔNG làm dừng đăng ký các DAO còn lại
        success += bind(registry, "IPhongDAO",          () -> new PhongDAOImpl());
        success += bind(registry, "IKhachHangDAO",      () -> new KhachHangDAOImpl());
        success += bind(registry, "IDichVuDAO",         () -> new DichVuDAOImpl());
        success += bind(registry, "IHoaDonDAO",         () -> new HoaDonDAOImpl());
        success += bind(registry, "IChiTietHoaDonDAO",  () -> new ChiTietHoaDonDAOImpl());
        success += bind(registry, "IChiTietDichVuDAO",  () -> new ChiTietDichVuDAOImpl());
        success += bind(registry, "IKhuyenMaiDAO",      () -> new KhuyenMaiDAOImpl());
        success += bind(registry, "IDiaChiDAO",         () -> new DiaChiDAOImpl());
        success += bind(registry, "IPhieuDatPhongDAO",  () -> new PhieuDatPhongDAOImpl());
        success += bind(registry, "ITrangThaiPhongDAO", () -> new TrangThaiPhongDAOImpl());
        success += bind(registry, "ILoaiPhongDAO",      () -> new LoaiPhongDAOImpl());
        success += bind(registry, "IBangGiaDacBietDAO", () -> new BangGiaDacBietDAOImpl());
        success += bind(registry, "INhanVienDAO",       () -> new NhanVienDAOImpl());
        success += bind(registry, "ITraCuuDAO",         () -> new TraCuuDAOImpl());
        success += bind(registry, "ILichLamViecDAO",    () -> new LichLamViecDAOImpl());
        success += bind(registry, "ILichSuThaoTacDAO",  () -> new LichSuThaoTacDAOImpl());
        success += bind(registry, "IGhiChuNoiBoDAO",    () -> new GhiChuNoiBoDAOImpl());
        success += bind(registry, "IThongKeDAO",        () -> new ThongKeDAOImpl());

        final int total = 17;
        int failed = total - success;
        LOGGER.info("Kết quả đăng ký DAO — Thành công: " + success + "/" + total
                + " | Thất bại: " + failed);
        return new int[]{success, failed};
    }

    /**
     * Khởi tạo impl từ supplier và bind vào registry.
     * Trả về 1 nếu thành công, 0 nếu thất bại.
     */
    private static int bind(Registry registry, String name, DAOSupplier supplier) {
        try {
            Remote impl = supplier.get();
            registry.rebind(name, impl);
            LOGGER.info("  ✓ Đã đăng ký: " + name);
            return 1;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "  ✗ Lỗi đăng ký '" + name + "': " + e.getMessage(), e);
            return 0;
        }
    }

    // ── Shutdown hook dọn dẹp khi tắt server ─────────────────────
    private static void addShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n[Server] Đang tắt — Dọn dẹp tài nguyên...");
            try {
                Util.EntityManagerFactoryUtil.getInstance().close();
                System.out.println("[Server] EntityManagerFactory đã đóng.");
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Lỗi khi đóng EntityManagerFactory.", e);
            }
            System.out.println("[Server] Đã dừng hoàn toàn.");
        }, "server-shutdown-hook"));
    }

    /** Functional interface để truyền constructor DAO vào phương thức bind() */
    @FunctionalInterface
    private interface DAOSupplier {
        Remote get() throws Exception;
    }
}
