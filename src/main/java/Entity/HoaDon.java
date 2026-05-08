package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import enums.TrangThaiHoaDon;

@Entity
@Table(name = "HoaDon")
public class HoaDon implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaHD")
    private String maHD;

    @Column(name = "MaKH")
    private String maKH;

    @Column(name = "MaNV")
    private String maNV;

    @Column(name = "MaKhuyenMai")
    private String maKM;

    @Column(name = "MaPhieuDat")
    private String maPhieuDat;

    @Column(name = "NgayLap")
    private LocalDateTime ngayLap;

    @Column(name = "TienPhong")
    private BigDecimal tienPhong;

    @Column(name = "TienDichVu")
    private BigDecimal tienDichVu;

    @Column(name = "TienGiam")
    private BigDecimal tienGiam;

    @Column(name = "ThueVAT")
    private BigDecimal thueVAT;

    @Column(name = "TongTien")
    private BigDecimal tongTien;

    @Enumerated(EnumType.STRING)
    @Column(name = "TrangThai")
    private TrangThaiHoaDon trangThai;

    @Column(name = "KhachDiCung")
    private String khachDiCung;

    public HoaDon() {
    }

    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        this.maHD = maHD;
    }

    public String getMaKH() {
        return maKH;
    }

    public void setMaKH(String maKH) {
        this.maKH = maKH;
    }

    public String getMaNV() {
        return maNV;
    }

    public void setMaNV(String maNV) {
        this.maNV = maNV;
    }

    public String getMaKM() {
        return maKM;
    }

    public void setMaKM(String maKM) {
        this.maKM = maKM;
    }

    public String getMaPhieuDat() {
        return maPhieuDat;
    }

    public void setMaPhieuDat(String maPhieuDat) {
        this.maPhieuDat = maPhieuDat;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public BigDecimal getTienPhong() {
        return tienPhong;
    }

    public void setTienPhong(BigDecimal tienPhong) {
        this.tienPhong = tienPhong;
    }

    public BigDecimal getTienDichVu() {
        return tienDichVu;
    }

    public void setTienDichVu(BigDecimal tienDichVu) {
        this.tienDichVu = tienDichVu;
    }

    public BigDecimal getTienGiam() {
        return tienGiam;
    }

    public void setTienGiam(BigDecimal tienGiam) {
        this.tienGiam = tienGiam;
    }

    public BigDecimal getThueVAT() {
        return thueVAT;
    }

    public void setThueVAT(BigDecimal thueVAT) {
        this.thueVAT = thueVAT;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public TrangThaiHoaDon getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiHoaDon trangThai) {
        this.trangThai = trangThai;
    }

    public String getKhachDiCung() {
        return khachDiCung;
    }

    public void setKhachDiCung(String khachDiCung) {
        this.khachDiCung = khachDiCung;
    }
}