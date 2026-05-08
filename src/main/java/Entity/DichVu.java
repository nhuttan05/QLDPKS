package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import enums.TrangThaiDichVu;

@Entity
@Table(name = "DichVu")
public class DichVu implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaDV")
    private String maDV;

    @Column(name = "TenDV")
    private String tenDV;

    @Column(name = "DonGia")
    private BigDecimal donGia;

    @Column(name = "MaLoaiDV")
    private String maLoaiDV;

    @Enumerated(EnumType.STRING)
    @Column(name = "TrangThai")
    private TrangThaiDichVu trangThai;

    @Column(name = "MoTa")
    private String moTa;

    public DichVu() {
    }

    public DichVu(String maDV, String tenDV, BigDecimal donGia, String maLoaiDV, TrangThaiDichVu trangThai, String moTa) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.donGia = donGia;
        this.maLoaiDV = maLoaiDV;
        this.trangThai = trangThai;
        this.moTa = moTa;
    }

    public String getMaDV() {
        return maDV;
    }

    public void setMaDV(String maDV) {
        this.maDV = maDV;
    }

    public String getTenDV() {
        return tenDV;
    }

    public void setTenDV(String tenDV) {
        this.tenDV = tenDV;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public String getMaLoaiDV() {
        return maLoaiDV;
    }

    public void setMaLoaiDV(String maLoaiDV) {
        this.maLoaiDV = maLoaiDV;
    }

    public TrangThaiDichVu getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiDichVu trangThai) {
        this.trangThai = trangThai;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getMaDichVu() {
        return maDV;
    }

    public String getTenDichVu() {
        return tenDV;
    }

    // --- PHẦN QUAN TRỌNG ĐÃ THÊM ĐỂ FIX LỖI HIỂN THỊ ---
    @Override
    public String toString() {
        return this.tenDV; // Trả về tên dịch vụ để hiển thị trên ComboBox
    }
}