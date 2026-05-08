package Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal; 

@Entity
@Table(name = "Phong")
public class Phong implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaPhong")
    private String maPhong;

    @Column(name = "MaTrangThai")
    private String maTrangThai;

    @Column(name = "MaLoaiPhong")
    private String maLoaiPhong;

    @Column(name = "GiaTienMotDem")
    private BigDecimal giaTienMotDem; 

    @Column(name = "SucChua")
    private int sucChua;

    @Column(name = "MoTa")
    private String moTa;

    @Column(name = "Tang")
    private int tang;


    public Phong(String maPhong, String maTrangThai, String maLoaiPhong, BigDecimal giaTienMotDem, int sucChua, String moTa, int tang) {
        this.maPhong = maPhong;
        this.maTrangThai = maTrangThai;
        this.maLoaiPhong = maLoaiPhong;
        this.giaTienMotDem = giaTienMotDem;
        this.sucChua = sucChua;
        this.moTa = moTa;
        this.tang = tang;
    }

    
    public Phong() {
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public String getMaTrangThai() {
        return maTrangThai;
    }

    public void setMaTrangThai(String maTrangThai) {
        this.maTrangThai = maTrangThai;
    }

    public String getMaLoaiPhong() {
        return maLoaiPhong;
    }

    public void setMaLoaiPhong(String maLoaiPhong) {
        this.maLoaiPhong = maLoaiPhong;
    }

    public BigDecimal getGiaTienMotDem() {
        return giaTienMotDem;
    }

    public void setGiaTienMotDem(BigDecimal giaTienMotDem) {
        this.giaTienMotDem = giaTienMotDem;
    }

    public int getSucChua() {
        return sucChua;
    }

    public void setSucChua(int sucChua) {
        this.sucChua = sucChua;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public int getTang() { return tang; }
    public void setTang(int tang) { this.tang = tang; }


    @Override
    public String toString() {
        return "Phong{" +
                "maPhong='" + maPhong + '\'' +
                ", maTrangThai='" + maTrangThai + '\'' +
                ", maLoaiPhong='" + maLoaiPhong + '\'' +
                ", giaTienMotDem=" + giaTienMotDem +
                ", sucChua=" + sucChua +
                ", moTa='" + moTa + '\'' +
                ", tang=" + tang +
                '}';
    }

}