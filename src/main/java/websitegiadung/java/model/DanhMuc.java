package websitegiadung.java.model;

import jakarta.persistence.*;

@Entity
@Table(name = "danh_muc")
public class DanhMuc {

    @Id
    @Column(name = "ma_danh_muc", length = 30)
    private String maDanhMuc;

    @Column(name = "ten_danh_muc", length = 100, nullable = false)
    private String tenDanhMuc;

    @Column(name = "mo_ta", length = 250)
    private String moTa;

    public DanhMuc() {}

    public String getMaDanhMuc() { return maDanhMuc; }
    public void setMaDanhMuc(String maDanhMuc) { this.maDanhMuc = maDanhMuc; }

    public String getTenDanhMuc() { return tenDanhMuc; }
    public void setTenDanhMuc(String tenDanhMuc) { this.tenDanhMuc = tenDanhMuc; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
}
