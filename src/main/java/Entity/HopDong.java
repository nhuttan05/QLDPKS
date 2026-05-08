package Entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import enums.TrangThaiHopDong;

public class HopDong {
    private long maHD;
    private String maNV;
    private String loaiHD;
    private LocalDate ngayKy;
    private LocalDate ngayHetHan;
    private BigDecimal luongCoBan;
    private TrangThaiHopDong trangThai;

    public HopDong() {}
    public long getMaHD() { return maHD; }
    public void setMaHD(long maHD) { this.maHD = maHD; }
    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }
    public String getLoaiHD() { return loaiHD; }
    public void setLoaiHD(String loaiHD) { this.loaiHD = loaiHD; }
    public LocalDate getNgayKy() { return ngayKy; }
    public void setNgayKy(LocalDate ngayKy) { this.ngayKy = ngayKy; }
    public LocalDate getNgayHetHan() { return ngayHetHan; }
    public void setNgayHetHan(LocalDate ngayHetHan) { this.ngayHetHan = ngayHetHan; }
    public BigDecimal getLuongCoBan() { return luongCoBan; }
    public void setLuongCoBan(BigDecimal luongCoBan) { this.luongCoBan = luongCoBan; }
    public TrangThaiHopDong getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiHopDong trangThai) { this.trangThai = trangThai; }
}