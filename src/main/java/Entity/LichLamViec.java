package Entity;
import java.time.LocalDate;

public class LichLamViec {
    private long maLich;
    private String maNV;
    private LocalDate ngayLam;
    private int caLam;
    private String ghiChu;

    public LichLamViec() {}
    public long getMaLich() { return maLich; }
    public void setMaLich(long maLich) { this.maLich = maLich; }
    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }
    public LocalDate getNgayLam() { return ngayLam; }
    public void setNgayLam(LocalDate ngayLam) { this.ngayLam = ngayLam; }
    public int getCaLam() { return caLam; }
    public void setCaLam(int caLam) { this.caLam = caLam; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}