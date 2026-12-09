package websitegiadung.java.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "so_bao_hanh")
public class SoBaoHanh {

    @Id
    @Column(name = "ma_so_bao_hanh", length = 50)
    private String maSoBaoHanh;

    @Column(name = "ma_don_hang", length = 30, nullable = false)
    private String maDonHang;

    @Column(name = "ma_san_pham", length = 30, nullable = false)
    private String maSanPham;

    @Column(name = "ten_san_pham", length = 120)
    private String tenSanPham;

    @Column(name = "ma_serial", length = 80, nullable = false)
    private String maSerial;

    @Column(name = "so_dien_thoai_khach_hang", length = 20, nullable = false)
    private String soDienThoaiKhachHang;

    @Column(name = "ngay_kich_hoat", nullable = false)
    private LocalDate ngayKichHoat;

    @Column(name = "ngay_het_han", nullable = false)
    private LocalDate ngayHetHan;

    @Column(name = "trang_thai", length = 20, nullable = false)
    private String trangThai = "ACTIVE";

    public SoBaoHanh() {}

    public String getMaSoBaoHanh() { return maSoBaoHanh; }
    public void setMaSoBaoHanh(String maSoBaoHanh) { this.maSoBaoHanh = maSoBaoHanh; }
    public String getMaDonHang() { return maDonHang; }
    public void setMaDonHang(String maDonHang) { this.maDonHang = maDonHang; }
    public String getMaSanPham() { return maSanPham; }
    public void setMaSanPham(String maSanPham) { this.maSanPham = maSanPham; }
    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }
    public String getMaSerial() { return maSerial; }
    public void setMaSerial(String maSerial) { this.maSerial = maSerial; }
    public String getSoDienThoaiKhachHang() { return soDienThoaiKhachHang; }
    public void setSoDienThoaiKhachHang(String soDienThoaiKhachHang) { this.soDienThoaiKhachHang = soDienThoaiKhachHang; }
    public LocalDate getNgayKichHoat() { return ngayKichHoat; }
    public void setNgayKichHoat(LocalDate ngayKichHoat) { this.ngayKichHoat = ngayKichHoat; }
    public LocalDate getNgayHetHan() { return ngayHetHan; }
    public void setNgayHetHan(LocalDate ngayHetHan) { this.ngayHetHan = ngayHetHan; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}