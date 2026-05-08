package Util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton cung cấp EntityManagerFactory dùng chung.
 * Áp dụng "Initialization-on-Demand Holder" idiom:
 * - Thread-safe tuyệt đối mà không cần synchronized
 * - Chỉ khởi tạo khi lần đầu tiên được gọi (lazy init)
 */
public class EntityManagerFactoryUtil {

    private static final Logger LOGGER = Logger.getLogger(EntityManagerFactoryUtil.class.getName());
    private static final String PERSISTENCE_UNIT = "HotelManagementPU";

    private final EntityManagerFactory emf;

    // ── Constructor riêng tư ─────────────────────────────────────
    private EntityManagerFactoryUtil() {
        EntityManagerFactory factory;
        try {
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
            LOGGER.info("EntityManagerFactory khởi tạo thành công (PU: " + PERSISTENCE_UNIT + ").");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE,
                "Không thể khởi tạo EntityManagerFactory! Kiểm tra persistence.xml.", e);
            factory = null;
        }
        this.emf = factory;
    }

    // ── Holder: JVM đảm bảo chỉ khởi tạo 1 lần, thread-safe ────
    private static final class Holder {
        static final EntityManagerFactoryUtil INSTANCE = new EntityManagerFactoryUtil();
    }

    /** Trả về instance singleton duy nhất. */
    public static EntityManagerFactoryUtil getInstance() {
        return Holder.INSTANCE;
    }

    /** Trả về EntityManagerFactory dùng chung. */
    public static EntityManagerFactory getEntityManagerFactory() {
        return Holder.INSTANCE.emf;
    }

    /**
     * Tạo và trả về EntityManager mới.
     * Caller chịu trách nhiệm đóng EntityManager sau khi dùng xong.
     * @throws IllegalStateException nếu EMF chưa được khởi tạo thành công.
     */
    public EntityManager getEntityManager() {
        if (emf == null || !emf.isOpen()) {
            throw new IllegalStateException(
                "EntityManagerFactory chưa được khởi tạo hoặc đã đóng. " +
                "Kiểm tra lại cấu hình persistence.xml.");
        }
        return emf.createEntityManager();
    }

    /** Đóng EMF khi ứng dụng tắt. Nên gọi trong shutdown hook. */
    public void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            LOGGER.info("EntityManagerFactory đã đóng.");
        }
    }
}
