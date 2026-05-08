package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "LoaiPhong")
public class LoaiPhong implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaLoaiPhong")
    private String maLoaiPhong;

    @Column(name = "TenLoai")
    private String tenLoai;

    @Column(name = "MoTa")
    private String moTa;

    @Column(name = "DonGia")
    private BigDecimal donGia;

    @Column(name = "SucChua")
    private int sucChua;

    public LoaiPhong() {}

    public LoaiPhong(String maLoaiPhong, String tenLoai) {
        this.maLoaiPhong = maLoaiPhong;
        this.tenLoai = tenLoai;
        this.donGia = new BigDecimal("0"); 
        this.sucChua = 1;
    }
    
    public LoaiPhong(String maLoaiPhong, String tenLoai, BigDecimal donGia, int sucChua) {
        this.maLoaiPhong = maLoaiPhong;
        this.tenLoai = tenLoai;
        this.donGia = donGia;
        this.sucChua = sucChua;
    }

    public String getMaLoaiPhong() { return maLoaiPhong; }
    public void setMaLoaiPhong(String maLoaiPhong) { this.maLoaiPhong = maLoaiPhong; }
    public String getTenLoai() { return tenLoai; }
    public void setTenLoai(String tenLoai) { this.tenLoai = tenLoai; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public BigDecimal getDonGia() { return donGia; }
    public void setDonGia(BigDecimal donGia) { this.donGia = donGia; }
    public int getSucChua() { return sucChua; }
    public void setSucChua(int sucChua) { this.sucChua = sucChua; }

    @Override
    public String toString() {
        return tenLoai;
    }
}