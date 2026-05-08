package Entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "DiaChi")
public class DiaChi implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaDiaChi")
    private String maDiaChi;

    @Column(name = "SoNha")
    private String soNha;

    @Column(name = "Duong")
    private String duong;

    @Column(name = "QuanHuyen")
    private String quanHuyen;

    @Column(name = "TinhThanh")
    private String tinhThanh;

    public DiaChi() {}

    public String getMaDiaChi() { return maDiaChi; }
    public void setMaDiaChi(String maDiaChi) { this.maDiaChi = maDiaChi; }
    public String getSoNha() { return soNha; }
    public void setSoNha(String soNha) { this.soNha = soNha; }
    public String getDuong() { return duong; }
    public void setDuong(String duong) { this.duong = duong; }
    public String getQuanHuyen() { return quanHuyen; }
    public void setQuanHuyen(String quanHuyen) { this.quanHuyen = quanHuyen; }
    public String getTinhThanh() { return tinhThanh; }
    public void setTinhThanh(String tinhThanh) { this.tinhThanh = tinhThanh; }
}