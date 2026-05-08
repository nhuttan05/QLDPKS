package Entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "TrangThaiPhong")
public class TrangThaiPhong implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaTrangThai")
    private String maTrangThai;

    @Column(name = "TenTrangThai")
    private String tenTrangThai;

    public TrangThaiPhong() {}

    public TrangThaiPhong(String maTrangThai, String tenTrangThai) {
        this.maTrangThai = maTrangThai;
        this.tenTrangThai = tenTrangThai;
    }

    public String getMaTrangThai() {
        return maTrangThai;
    }

    public void setMaTrangThai(String maTrangThai) {
        this.maTrangThai = maTrangThai;
    }

    public String getTenTrangThai() {
        return tenTrangThai;
    }

    public void setTenTrangThai(String tenTrangThai) {
        this.tenTrangThai = tenTrangThai;
    }
}
