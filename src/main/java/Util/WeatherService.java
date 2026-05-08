package Util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dịch vụ lấy dữ liệu thời tiết từ OpenWeatherMap API.
 *
 * Cấu hình trong db.properties:
 *   weather.api.key=YOUR_FREE_KEY
 *   weather.city=Da Nang
 *   weather.country=VN
 *
 * Đăng ký API key miễn phí tại: https://openweathermap.org/appid
 * (Gói free cho phép 60 calls/phút)
 */
public class WeatherService {

    private static final Logger LOGGER = Logger.getLogger(WeatherService.class.getName());
    private static final String BASE_URL =
        "https://api.openweathermap.org/data/2.5/weather?q=%s,%s&appid=%s&units=metric&lang=vi";

    /** Kết quả thời tiết đơn giản (POJO) */
    public static class WeatherResult {
        public final double   tempC;        // Nhiệt độ °C
        public final int      humidity;     // Độ ẩm %
        public final String   description; // Mô tả tiếng Việt
        public final String   icon;        // Emoji icon thời tiết
        public final String   city;        // Tên thành phố

        WeatherResult(double tempC, int humidity, String description, String icon, String city) {
            this.tempC = tempC; this.humidity = humidity;
            this.description = description; this.icon = icon; this.city = city;
        }

        /** Tiêu đề hiển thị: "28°C  💧62%  🌤 Ít mây" */
        public String toDisplayString() {
            return String.format("%.0f°C   💧%d%%   %s %s", tempC, humidity, icon, description);
        }
    }

    private final String apiKey;
    private final String city;
    private final String country;

    public WeatherService() {
        Properties props = loadProps();
        this.apiKey  = props.getProperty("weather.api.key", "").trim();
        this.city    = props.getProperty("weather.city",    "Da Nang").trim();
        this.country = props.getProperty("weather.country", "VN").trim();
    }

    private Properties loadProps() {
        Properties p = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/db.properties")) {
            if (in != null) p.load(in);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Không đọc được db.properties.", e);
        }
        return p;
    }

    /**
     * Gọi API và trả về WeatherResult.
     * Trả về null nếu lỗi mạng, thiếu API key, v.v.
     */
    public WeatherResult fetchWeather() {
        if (apiKey.isEmpty()) {
            LOGGER.warning("weather.api.key chưa được đặt trong db.properties.");
            return null;
        }
        String urlStr = String.format(BASE_URL, encode(city), encode(country), apiKey);
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int code = conn.getResponseCode();
            if (code != 200) {
                LOGGER.warning("Weather API trả về HTTP " + code + " cho: " + urlStr);
                return null;
            }

            String json = readResponse(conn);
            return parseJson(json);

        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Lỗi kết nối Weather API.", e);
            return null;
        }
    }

    // ── Đọc toàn bộ response body ────────────────────────────────
    private String readResponse(HttpURLConnection conn) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    // ── Parse JSON thủ công (không cần thư viện gson/jackson) ────
    private WeatherResult parseJson(String json) {
        try {
            double temp      = extractDouble(json, "\"temp\":");
            int humidity     = (int) extractDouble(json, "\"humidity\":");
            String desc      = extractString(json, "\"description\":\"");
            String mainCode  = extractString(json, "\"main\":\"");
            String cityName  = extractString(json, "\"name\":\"");

            // Capitalize first letter của description
            if (desc != null && !desc.isEmpty()) {
                desc = Character.toUpperCase(desc.charAt(0)) + desc.substring(1);
            }

            String emoji = toEmoji(mainCode);
            return new WeatherResult(temp, humidity, desc != null ? desc : "", emoji, cityName != null ? cityName : city);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Lỗi parse JSON thời tiết: " + json, e);
            return null;
        }
    }

    // ── Trích xuất số double từ JSON raw string ───────────────────
    private double extractDouble(String json, String key) {
        int idx = json.indexOf(key);
        if (idx < 0) return 0;
        int start = idx + key.length();
        int end   = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.' || json.charAt(end) == '-'))
            end++;
        return Double.parseDouble(json.substring(start, end));
    }

    // ── Trích xuất chuỗi từ JSON raw string ──────────────────────
    private String extractString(String json, String key) {
        int idx = json.indexOf(key);
        if (idx < 0) return null;
        int start = idx + key.length();
        int end   = json.indexOf("\"", start);
        return end > start ? json.substring(start, end) : null;
    }

    // ── Map mã thời tiết → Emoji ──────────────────────────────────
    private String toEmoji(String main) {
        if (main == null) return "🌡";
        return switch (main.toLowerCase()) {
            case "clear"        -> "☀️";
            case "clouds"       -> "⛅";
            case "rain"         -> "🌧️";
            case "drizzle"      -> "🌦️";
            case "thunderstorm" -> "⛈️";
            case "snow"         -> "❄️";
            case "mist", "fog", "haze" -> "🌫️";
            default             -> "🌡️";
        };
    }

    private String encode(String s) {
        return s.replace(" ", "+");
    }
}
