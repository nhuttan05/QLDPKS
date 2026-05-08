package Entity;

import java.io.Serializable;
import java.util.Objects;

public class ChiTietHoaDonId implements Serializable {
    private String maHD;
    private String maPhong;

    public ChiTietHoaDonId() {}

    public ChiTietHoaDonId(String maHD, String maPhong) {
        this.maHD = maHD;
        this.maPhong = maPhong;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChiTietHoaDonId that = (ChiTietHoaDonId) o;
        return Objects.equals(maHD, that.maHD) && Objects.equals(maPhong, that.maPhong);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maHD, maPhong);
    }
}
