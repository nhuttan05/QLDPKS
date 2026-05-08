package Util;

import java.rmi.Naming;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationTargetException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import DAO.*;

/**
 * Cung cấp các DAO qua RMI với cơ chế Proxy an toàn.
 *
 * Cải tiến:
 * - Đọc rmi.host / rmi.port từ db.properties (không hardcode)
 * - Dùng volatile để đảm bảo visibility giữa các luồng
 * - Thêm resetAll() cho phép client reconnect khi server RMI khởi động lại
 * - Thay System.err bằng Logger
 */
public class ClientContext {

    private static final Logger LOGGER = Logger.getLogger(ClientContext.class.getName());

    // ── Đọc cấu hình RMI từ db.properties ───────────────────────
    private static final String RMI_BASE_URL;
    static {
        Properties props = new Properties();
        try (InputStream in = ClientContext.class.getResourceAsStream("/db.properties")) {
            if (in != null) props.load(in);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Không đọc được db.properties, dùng localhost:1099.", e);
        }
        String host = props.getProperty("rmi.host", "localhost");
        String port = props.getProperty("rmi.port", "1099");
        RMI_BASE_URL = "rmi://" + host + ":" + port + "/";
        LOGGER.info("RMI base URL: " + RMI_BASE_URL);
    }

    // ── Các DAO field dùng volatile để thread-safe ────────────────
    private static volatile IPhongDAO          phongDAO;
    private static volatile IKhachHangDAO      khachHangDAO;
    private static volatile IDichVuDAO         dichVuDAO;
    private static volatile IHoaDonDAO         hoaDonDAO;
    private static volatile IChiTietHoaDonDAO  chiTietHoaDonDAO;
    private static volatile IChiTietDichVuDAO  chiTietDichVuDAO;
    private static volatile IKhuyenMaiDAO      khuyenMaiDAO;
    private static volatile IDiaChiDAO         diaChiDAO;
    private static volatile IPhieuDatPhongDAO  phieuDatPhongDAO;
    private static volatile ITrangThaiPhongDAO trangThaiPhongDAO;
    private static volatile ILoaiPhongDAO      loaiPhongDAO;
    private static volatile IBangGiaDacBietDAO bangGiaDacBietDAO;
    private static volatile INhanVienDAO       nhanVienDAO;
    private static volatile ITraCuuDAO         traCuuDAO;
    private static volatile ILichLamViecDAO    lichLamViecDAO;
    private static volatile ILichSuThaoTacDAO  lichSuThaoTacDAO;
    private static volatile IGhiChuNoiBoDAO    ghiChuNoiBoDAO;
    private static volatile IThongKeDAO       thongKeDAO;



    // ── Getters với khởi tạo lười (lazy init) ────────────────────
    public static IPhongDAO getPhongDAO() {
        if (phongDAO == null) phongDAO = proxy(IPhongDAO.class, "IPhongDAO");
        return phongDAO;
    }
    public static IKhachHangDAO getKhachHangDAO() {
        if (khachHangDAO == null) khachHangDAO = proxy(IKhachHangDAO.class, "IKhachHangDAO");
        return khachHangDAO;
    }
    public static IDichVuDAO getDichVuDAO() {
        if (dichVuDAO == null) dichVuDAO = proxy(IDichVuDAO.class, "IDichVuDAO");
        return dichVuDAO;
    }
    public static IHoaDonDAO getHoaDonDAO() {
        if (hoaDonDAO == null) hoaDonDAO = proxy(IHoaDonDAO.class, "IHoaDonDAO");
        return hoaDonDAO;
    }
    public static IChiTietHoaDonDAO getChiTietHoaDonDAO() {
        if (chiTietHoaDonDAO == null) chiTietHoaDonDAO = proxy(IChiTietHoaDonDAO.class, "IChiTietHoaDonDAO");
        return chiTietHoaDonDAO;
    }
    public static IChiTietDichVuDAO getChiTietDichVuDAO() {
        if (chiTietDichVuDAO == null) chiTietDichVuDAO = proxy(IChiTietDichVuDAO.class, "IChiTietDichVuDAO");
        return chiTietDichVuDAO;
    }
    public static IKhuyenMaiDAO getKhuyenMaiDAO() {
        if (khuyenMaiDAO == null) khuyenMaiDAO = proxy(IKhuyenMaiDAO.class, "IKhuyenMaiDAO");
        return khuyenMaiDAO;
    }
    public static IDiaChiDAO getDiaChiDAO() {
        if (diaChiDAO == null) diaChiDAO = proxy(IDiaChiDAO.class, "IDiaChiDAO");
        return diaChiDAO;
    }
    public static IPhieuDatPhongDAO getPhieuDatPhongDAO() {
        if (phieuDatPhongDAO == null) phieuDatPhongDAO = proxy(IPhieuDatPhongDAO.class, "IPhieuDatPhongDAO");
        return phieuDatPhongDAO;
    }
    public static ITrangThaiPhongDAO getTrangThaiPhongDAO() {
        if (trangThaiPhongDAO == null) trangThaiPhongDAO = proxy(ITrangThaiPhongDAO.class, "ITrangThaiPhongDAO");
        return trangThaiPhongDAO;
    }
    public static ILoaiPhongDAO getLoaiPhongDAO() {
        if (loaiPhongDAO == null) loaiPhongDAO = proxy(ILoaiPhongDAO.class, "ILoaiPhongDAO");
        return loaiPhongDAO;
    }
    public static IBangGiaDacBietDAO getBangGiaDacBietDAO() {
        if (bangGiaDacBietDAO == null) bangGiaDacBietDAO = proxy(IBangGiaDacBietDAO.class, "IBangGiaDacBietDAO");
        return bangGiaDacBietDAO;
    }
    public static INhanVienDAO getNhanVienDAO() {
        if (nhanVienDAO == null) nhanVienDAO = proxy(INhanVienDAO.class, "INhanVienDAO");
        return nhanVienDAO;
    }
    public static ITraCuuDAO getTraCuuDAO() {
        if (traCuuDAO == null) traCuuDAO = proxy(ITraCuuDAO.class, "ITraCuuDAO");
        return traCuuDAO;
    }
    public static ILichLamViecDAO getLichLamViecDAO() {
        if (lichLamViecDAO == null) lichLamViecDAO = proxy(ILichLamViecDAO.class, "ILichLamViecDAO");
        return lichLamViecDAO;
    }
    public static ILichSuThaoTacDAO getLichSuThaoTacDAO() {
        if (lichSuThaoTacDAO == null) lichSuThaoTacDAO = proxy(ILichSuThaoTacDAO.class, "ILichSuThaoTacDAO");
        return lichSuThaoTacDAO;
    }
    public static IGhiChuNoiBoDAO getGhiChuNoiBoDAO() {
        if (ghiChuNoiBoDAO == null) ghiChuNoiBoDAO = proxy(IGhiChuNoiBoDAO.class, "IGhiChuNoiBoDAO");
        return ghiChuNoiBoDAO;
    }
    public static IThongKeDAO getThongKeDAO() {
        if (thongKeDAO == null) thongKeDAO = proxy(IThongKeDAO.class, "IThongKeDAO");
        return thongKeDAO;
    }


    /**
     * Đặt lại tất cả DAO về null để buộc tạo proxy mới trong lần gọi tiếp theo.
     * Hữu ích khi RMI server khởi động lại mà client không cần restart.
     */
    public static synchronized void resetAll() {
        phongDAO = null; khachHangDAO = null; dichVuDAO = null;
        hoaDonDAO = null; chiTietHoaDonDAO = null; chiTietDichVuDAO = null;
        khuyenMaiDAO = null; diaChiDAO = null; phieuDatPhongDAO = null;
        trangThaiPhongDAO = null; loaiPhongDAO = null; bangGiaDacBietDAO = null;
        nhanVienDAO = null; traCuuDAO = null; lichLamViecDAO = null;
        lichSuThaoTacDAO = null;
        ghiChuNoiBoDAO = null;
        thongKeDAO = null;


        LOGGER.info("Tất cả DAO proxy đã được reset. Sẽ tạo lại khi cần.");
    }

    /**
     * Kiểm tra độ trễ kết nối tới Server RMI.
     * @return Độ trễ (ms), -1 nếu không kết nối được.
     */
    public static long checkServerLatency() {
        long start = System.currentTimeMillis();
        try {
            Naming.lookup(RMI_BASE_URL + "IPhongDAO");
            return System.currentTimeMillis() - start;
        } catch (Exception e) {
            return -1;
        }
    }


    // ── Tạo proxy RMI an toàn ────────────────────────────────────
    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> iface, String serviceName) {
        return (T) Proxy.newProxyInstance(
            iface.getClassLoader(),
            new Class<?>[]{iface},
            (proxy, method, args) -> {
                try {
                    Object remote = Naming.lookup(RMI_BASE_URL + serviceName);
                    return method.invoke(remote, args);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE,
                        "RMI lỗi khi gọi " + serviceName + "." + method.getName(), e);
                    throw new RuntimeException(
                        "Không thể kết nối RMI service '" + serviceName + "': " + e.getMessage(), e);
                }
            }
        );
    }
}
