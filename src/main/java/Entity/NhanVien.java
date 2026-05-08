package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import enums.TrangThaiNhanVien;

@Entity
@Table(name = "NhanVien")
public class NhanVien implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaNV")
    private String maNV;

    @Column(name = "HoTen")
    private String hoTen;

    @Column(name = "SoCMND") // Map to SoCMND in DB
    private String soCCCD;

    @Column(name = "SoDienThoai")
    private String soDienThoai;

    @Column(name = "Email")
    private String email;

    @Column(name = "NgaySinh")
    private LocalDate ngaySinh;

    @Column(name = "MaLoaiNhanVien")
    private String maLoaiNhanVien;

    @Column(name = "GioiTinh")
    private String gioiTinh;

    @Column(name = "MatKhau")
    private String matKhau;

    @Column(name = "QuanLy")
    private String quanLy;

    @Column(name = "MaDiaChi")
    private String maDiaChi;

    @Column(name = "AnhDaiDien")
    private String anhDaiDien;

    @Enumerated(EnumType.STRING)
    @Column(name = "TrangThai")
    private TrangThaiNhanVien trangThai;

    public NhanVien() {}

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getSoCCCD() { return soCCCD; }
    public void setSoCCCD(String soCCCD) { this.soCCCD = soCCCD; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getMaLoaiNhanVien() { return maLoaiNhanVien; }
    public void setMaLoaiNhanVien(String maLoaiNhanVien) { this.maLoaiNhanVien = maLoaiNhanVien; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getQuanLy() { return quanLy; }
    public void setQuanLy(String quanLy) { this.quanLy = quanLy; }
    public String getMaDiaChi() { return maDiaChi; }
    public void setMaDiaChi(String maDiaChi) { this.maDiaChi = maDiaChi; }
    public String getAnhDaiDien() { return anhDaiDien; }
    public void setAnhDaiDien(String anhDaiDien) { this.anhDaiDien = anhDaiDien; }
    public TrangThaiNhanVien getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiNhanVien trangThai) { this.trangThai = trangThai; }

    @Override
    public int hashCode() { return Objects.hash(maNV); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        NhanVien other = (NhanVien) obj;
        return Objects.equals(maNV, other.maNV);
    }
}