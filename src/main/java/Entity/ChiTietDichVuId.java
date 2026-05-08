package Entity;

import java.io.Serializable;
import java.util.Objects;

public class ChiTietDichVuId implements Serializable {
    private String maHD;
    private String maDV;

    public ChiTietDichVuId() {}

    public ChiTietDichVuId(String maHD, String maDV) {
        this.maHD = maHD;
        this.maDV = maDV;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChiTietDichVuId that = (ChiTietDichVuId) o;
        return Objects.equals(maHD, that.maHD) && Objects.equals(maDV, that.maDV);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maHD, maDV);
    }
}
