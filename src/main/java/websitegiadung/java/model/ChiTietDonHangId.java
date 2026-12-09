package websitegiadung.java.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ChiTietDonHangId implements Serializable {

    @Column(name = "ma_don_hang", length = 30)
    private String maDonHang;

    @Column(name = "ma_san_pham", length = 30)
    private String maSanPham;

    public ChiTietDonHangId() {}

    public ChiTietDonHangId(String maDonHang, String maSanPham) {
        this.maDonHang = maDonHang;
        this.maSanPham = maSanPham;
    }

    public String getMaDonHang() { return maDonHang; }
    public void setMaDonHang(String maDonHang) { this.maDonHang = maDonHang; }

    public String getMaSanPham() { return maSanPham; }
    public void setMaSanPham(String maSanPham) { this.maSanPham = maSanPham; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChiTietDonHangId that = (ChiTietDonHangId) o;
        return Objects.equals(maDonHang, that.maDonHang) && Objects.equals(maSanPham, that.maSanPham);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maDonHang, maSanPham);
    }
}