package Entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class BangGiaDacBietId implements Serializable {
    private static final long serialVersionUID = 1L;
    private String maLoaiPhong;
    private LocalDate ngayApDung;

    public BangGiaDacBietId() {}

    public BangGiaDacBietId(String maLoaiPhong, LocalDate ngayApDung) {
        this.maLoaiPhong = maLoaiPhong;
        this.ngayApDung = ngayApDung;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BangGiaDacBietId that = (BangGiaDacBietId) o;
        return Objects.equals(maLoaiPhong, that.maLoaiPhong) && Objects.equals(ngayApDung, that.ngayApDung);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maLoaiPhong, ngayApDung);
    }
}
