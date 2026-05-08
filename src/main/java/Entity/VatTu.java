package Entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "VatTu")
public class VatTu implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "MaVatTu")
    private String maVatTu;

    @Column(name = "TenVatTu")
    private String tenVatTu;

    @Column(name = "SoLuongTon")
    private int soLuongTon;

    @Column(name = "DonViTinh")
    private String donViTinh;

    @Column(name = "NguongCanhBao")
    private int nguongCanhBao;

    public VatTu() {}

    public String getMaVatTu() { return maVatTu; }
    public void setMaVatTu(String maVatTu) { this.maVatTu = maVatTu; }
    public String getTenVatTu() { return tenVatTu; }
    public void setTenVatTu(String tenVatTu) { this.tenVatTu = tenVatTu; }
    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) { this.soLuongTon = soLuongTon; }
    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }
    public int getNguongCanhBao() { return nguongCanhBao; }
    public void setNguongCanhBao(int nguongCanhBao) { this.nguongCanhBao = nguongCanhBao; }
}
