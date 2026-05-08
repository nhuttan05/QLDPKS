package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import enums.TrangThaiKhuyenMai;

@Entity
@Table(name = "KhuyenMai")
public class KhuyenMai implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaKhuyenMai")
    private String maKhuyenMai;

    @Column(name = "TenKM")
    private String tenKM;

    @Column(name = "ChietKhau")
    private String chietKhau;

    @Column(name = "NgayBatDau")
    private LocalDate ngayBatDau;

    @Column(name = "NgayKetThuc")
    private LocalDate ngayKetThuc;

    @Column(name = "LoaiKhuyenMai")
    private String loaiKhuyenMai;

    @Enumerated(EnumType.STRING)
    @Column(name = "TrangThai")
    private TrangThaiKhuyenMai trangThai;

    @Column(name = "MoTa")
    private String moTa;

    public KhuyenMai() {}

    public String getMaKhuyenMai() { return maKhuyenMai; }
    public void setMaKhuyenMai(String maKhuyenMai) { this.maKhuyenMai = maKhuyenMai; }
    public String getTenKM() { return tenKM; }
    public void setTenKM(String tenKM) { this.tenKM = tenKM; }
    public String getChietKhau() { return chietKhau; }
    public void setChietKhau(String chietKhau) { this.chietKhau = chietKhau; }
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public String getLoaiKhuyenMai() { return loaiKhuyenMai; }
    public void setLoaiKhuyenMai(String loaiKhuyenMai) { this.loaiKhuyenMai = loaiKhuyenMai; }
    public TrangThaiKhuyenMai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiKhuyenMai trangThai) { this.trangThai = trangThai; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    @Override
    public String toString() {
        return (tenKM != null ? tenKM : "") + (chietKhau != null ? " (" + chietKhau + "%)" : "");
    }
}