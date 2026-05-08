package ConnectDB;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Quản lý kết nối cơ sở dữ liệu MariaDB.
 * Cấu hình (host, port, user, password) được đọc từ file
 * src/main/resources/db.properties - mỗi thành viên tự chỉnh file đó
 * theo máy của mình mà KHÔNG cần sửa code Java.
 */
public class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    private static final String PROPERTIES_FILE = "/db.properties";

    // Các giá trị mặc định nếu file properties không tồn tại
    private static final String DEFAULT_HOST     = "localhost";
    private static final String DEFAULT_PORT     = "3306";
    private static final String DEFAULT_DB_NAME  = "QLDPKS";
    private static final String DEFAULT_USER     = "root";
    private static final String DEFAULT_PASSWORD = "sapassword";

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    // Khối static: đọc cấu hình MỘT LẦN khi lớp được nạp vào bộ nhớ
    static {
        Properties props = loadProperties();

        String host   = props.getProperty("db.host",     DEFAULT_HOST);
        String port   = props.getProperty("db.port",     DEFAULT_PORT);
        String dbName = props.getProperty("db.name",     DEFAULT_DB_NAME);
        USER          = props.getProperty("db.user",     DEFAULT_USER);
        PASSWORD      = props.getProperty("db.password", DEFAULT_PASSWORD);

        URL = "jdbc:mariadb://" + host + ":" + port + "/" + dbName
                + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh";

        LOGGER.log(Level.INFO, "Cấu hình DB được nạp: jdbc:mariadb://{0}:{1}/{2} | User: {3}",
                new Object[]{host, port, dbName, USER});
    }

    /**
     * Đọc file db.properties từ classpath.
     * Nếu không tìm thấy, trả về Properties rỗng (sẽ dùng giá trị mặc định).
     */
    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            } else {
                LOGGER.log(Level.WARNING,
                        "Không tìm thấy file ''{0}''. Sử dụng cấu hình mặc định (localhost:3306).",
                        PROPERTIES_FILE);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Lỗi khi đọc file cấu hình database.", e);
        }
        return props;
    }

    /**
     * Tạo và trả về một Connection mới tới cơ sở dữ liệu.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Không tìm thấy MariaDB JDBC Driver.", e);
            throw new SQLException("Lỗi cấu hình Driver: " + e.getMessage(), e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Đóng Connection an toàn (không ném exception ra ngoài).
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Lỗi khi đóng kết nối database.", e);
            }
        }
    }
}