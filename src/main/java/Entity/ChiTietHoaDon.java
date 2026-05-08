package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ChiTietHoaDon")
@IdClass(ChiTietHoaDonId.class)
public class ChiTietHoaDon implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaHD")
    private String maHD;

    @Id
    @Column(name = "MaPhong")
    private String maPhong;

    @Column(name = "NgayNhanPhong")
    private LocalDateTime ngayNhanPhong;

    @Column(name = "NgayTraPhong")
    private LocalDateTime ngayTraPhong;

    @Column(name = "DonGiaPhong")
    private BigDecimal donGiaPhong;

    @Column(name = "ThanhTien")
    private BigDecimal thanhTien;

    public ChiTietHoaDon() {
    }

    public ChiTietHoaDon(String maHD, String maPhong, LocalDateTime ngayNhanPhong, LocalDateTime ngayTraPhong, BigDecimal donGiaPhong, BigDecimal thanhTien) {
        this.maHD = maHD;
        this.maPhong = maPhong;
        this.ngayNhanPhong = ngayNhanPhong;
        this.ngayTraPhong = ngayTraPhong;
        this.donGiaPhong = donGiaPhong;
        this.thanhTien = thanhTien;
    }

    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        this.maHD = maHD;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public LocalDateTime getNgayNhanPhong() {
        return ngayNhanPhong;
    }

    public void setNgayNhanPhong(LocalDateTime ngayNhanPhong) {
        this.ngayNhanPhong = ngayNhanPhong;
    }

    public LocalDateTime getNgayTraPhong() {
        return ngayTraPhong;
    }

    public void setNgayTraPhong(LocalDateTime ngayTraPhong) {
        this.ngayTraPhong = ngayTraPhong;
    }

    public BigDecimal getDonGiaPhong() {
        return donGiaPhong;
    }

    public void setDonGiaPhong(BigDecimal donGiaPhong) {
        this.donGiaPhong = donGiaPhong;
    }

    public BigDecimal getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(BigDecimal thanhTien) {
        this.thanhTien = thanhTien;
    }

    @Override
    public String toString() {
        return "ChiTietHoaDon [maHD=" + maHD + ", maPhong=" + maPhong + ", ngayNhanPhong=" + ngayNhanPhong
                + ", ngayTraPhong=" + ngayTraPhong + ", donGiaPhong=" + donGiaPhong + ", thanhTien=" + thanhTien + "]";
    }
}