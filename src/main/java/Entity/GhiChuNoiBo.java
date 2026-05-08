package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "GhiChuNoiBo")
public class GhiChuNoiBo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String maNV;
    private String hoTenNV;
    private LocalDateTime thoiGian;
    
    @Column(columnDefinition = "TEXT")
    private String noiDung;

    public GhiChuNoiBo() {
        this.thoiGian = LocalDateTime.now();
    }

    public GhiChuNoiBo(String maNV, String hoTenNV, String noiDung) {
        this();
        this.maNV = maNV;
        this.hoTenNV = hoTenNV;
        this.noiDung = noiDung;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }
    public String getHoTenNV() { return hoTenNV; }
    public void setHoTenNV(String hoTenNV) { this.hoTenNV = hoTenNV; }
    public LocalDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(LocalDateTime thoiGian) { this.thoiGian = thoiGian; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
}
