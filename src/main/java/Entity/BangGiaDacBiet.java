package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "BangGiaDacBiet")
@IdClass(BangGiaDacBietId.class)
public class BangGiaDacBiet implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaLoaiPhong")
    private String maLoaiPhong;

    @Id
    @Column(name = "NgayApDung")
    private LocalDate ngayApDung;

    @Column(name = "HeSoGia")
    private double heSoGia;

    @Column(name = "GhiChu")
    private String ghiChu;

    public BangGiaDacBiet() {}

    public String getMaLoaiPhong() { return maLoaiPhong; }
    public void setMaLoaiPhong(String maLoaiPhong) { this.maLoaiPhong = maLoaiPhong; }
    public LocalDate getNgayApDung() { return ngayApDung; }
    public void setNgayApDung(LocalDate ngayApDung) { this.ngayApDung = ngayApDung; }
    public double getHeSoGia() { return heSoGia; }
    public void setHeSoGia(double heSoGia) { this.heSoGia = heSoGia; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}