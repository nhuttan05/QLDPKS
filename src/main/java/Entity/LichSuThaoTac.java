package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "LichSuThaoTac")
public class LichSuThaoTac implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long maThaoTac; 
    
    private String maNV; 
    private LocalDateTime thoiGian;
    private String hanhDong; 
    
    @Column(columnDefinition = "TEXT")
    private String moTaChiTiet;

    public LichSuThaoTac() {
        this.thoiGian = LocalDateTime.now();
    }

    public LichSuThaoTac(String maNV, String hanhDong, String moTaChiTiet) {
        this();
        this.maNV = maNV;
        this.hanhDong = hanhDong;
        this.moTaChiTiet = moTaChiTiet;
    }

    public long getMaThaoTac() {
        return maThaoTac;
    }
    public void setMaThaoTac(long maThaoTac) {
        this.maThaoTac = maThaoTac;
    }
    public String getMaNV() {
        return maNV;
    }
    public void setMaNV(String maNV) {
        this.maNV = maNV;
    }
    public LocalDateTime getThoiGian() {
        return thoiGian;
    }
    public void setThoiGian(LocalDateTime thoiGian) {
        this.thoiGian = thoiGian;
    }
    public String getHanhDong() {
        return hanhDong;
    }
    public void setHanhDong(String hanhDong) {
        this.hanhDong = hanhDong;
    }
    public String getMoTaChiTiet() {
        return moTaChiTiet;
    }
    public void setMoTaChiTiet(String moTaChiTiet) {
        this.moTaChiTiet = moTaChiTiet;
    }
}