package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import enums.TrangThaiPhieuDat;

@Entity
@Table(name = "PhieuDatPhong")
public class PhieuDatPhong implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaPhieu")
    private String maPhieu;

    @Column(name = "MaPhong")
    private String maPhong;

    @Column(name = "MaKhachHang")
    private String maKhachHang;

    @Column(name = "MaNhanVien")
    private String maNhanVien;

    @Column(name = "NgayDangKi")
    private LocalDate ngayDangKi;

    @Column(name = "NgayNhan")
    private LocalDate ngayNhan;

    @Column(name = "NgayTraDuKien")
    private LocalDate ngayTraDuKien;

    @Column(name = "TienCoc")
    private BigDecimal tienCoc;

    @Column(name = "SoNguoi")
    private int soNguoi;

    @Enumerated(EnumType.STRING)
    @Column(name = "TinhTrang")
    private TrangThaiPhieuDat tinhTrang;

    @Column(name = "KhachDiCung")
    private String khachDiCung;

    public PhieuDatPhong() {}

    public String getMaPhieu() { return maPhieu; }
    public void setMaPhieu(String maPhieu) { this.maPhieu = maPhieu; }
    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }
    public String getMaKhachHang() { return maKhachHang; }
    public void setMaKhachHang(String maKhachHang) { this.maKhachHang = maKhachHang; }
    public String getMaNhanVien() { return maNhanVien; }
    public void setMaNhanVien(String maNhanVien) { this.maNhanVien = maNhanVien; }
    public LocalDate getNgayDangKi() { return ngayDangKi; }
    public void setNgayDangKi(LocalDate ngayDangKi) { this.ngayDangKi = ngayDangKi; }
    public LocalDate getNgayNhan() { return ngayNhan; }
    public void setNgayNhan(LocalDate ngayNhan) { this.ngayNhan = ngayNhan; }
    public LocalDate getNgayTraDuKien() { return ngayTraDuKien; }
    public void setNgayTraDuKien(LocalDate ngayTraDuKien) { this.ngayTraDuKien = ngayTraDuKien; }
    public BigDecimal getTienCoc() { return tienCoc; }
    public void setTienCoc(BigDecimal tienCoc) { this.tienCoc = tienCoc; }
    public int getSoNguoi() { return soNguoi; }
    public void setSoNguoi(int soNguoi) { this.soNguoi = soNguoi; }
    public TrangThaiPhieuDat getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(TrangThaiPhieuDat tinhTrang) { this.tinhTrang = tinhTrang; }
    public String getKhachDiCung() { return khachDiCung; }
    public void setKhachDiCung(String khachDiCung) { this.khachDiCung = khachDiCung; }
}