package websitegiadung.java.model;

import jakarta.persistence.*;

@Entity
@Table(name = "chi_tiet_gio_hang")
public class ChiTietGioHangEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_chi_tiet")
    private Long maChiTiet;

    @Column(name = "ma_gio_hang")
    private Long maGioHang;

    @Column(name = "ma_san_pham")
    private String maSanPham;

    @Column(name = "so_luong")
    private int soLuong;

    public ChiTietGioHangEntity() {}

    public ChiTietGioHangEntity(Long maGioHang, String maSanPham, int soLuong) {
        this.maGioHang = maGioHang;
        this.maSanPham = maSanPham;
        this.soLuong = soLuong;
    }

    public Long getMaChiTiet() { return maChiTiet; }
    public void setMaChiTiet(Long maChiTiet) { this.maChiTiet = maChiTiet; }

    public Long getMaGioHang() { return maGioHang; }
    public void setMaGioHang(Long maGioHang) { this.maGioHang = maGioHang; }

    public String getMaSanPham() { return maSanPham; }
    public void setMaSanPham(String maSanPham) { this.maSanPham = maSanPham; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
}