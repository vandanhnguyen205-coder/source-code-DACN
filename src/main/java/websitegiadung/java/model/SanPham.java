package websitegiadung.java.model;

import jakarta.persistence.*;

@Entity
@Table(name = "san_pham")
public class SanPham {

    @Id
    @Column(name = "ma_san_pham", length = 30)
    private String maSanPham;

    @Column(name = "ten_san_pham", length = 120, nullable = false)
    private String tenSanPham;

    @Column(name = "thuong_hieu", length = 80)
    private String thuongHieu;

    @Column(name = "gia_ban", nullable = false)
    private Double giaBan;

    @Column(name = "so_luong_ton")
    private Integer soLuongTon = 0;

    @Column(name = "thoi_han_bao_hanh_thang")
    private Integer thoiHanBaoHanhThang = 12;

    @Column(name = "thong_so_ky_thuat_json", columnDefinition = "TEXT")
    private String thongSoKyThuatJson;

    @Column(name = "hinh_anh", length = 255)
    private String hinhAnh;

    @Column(name = "trang_thai")
    private Boolean trangThai = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_danh_muc", nullable = false)
    private DanhMuc danhMuc;

    public SanPham() {}

    public String getMaSanPham() { return maSanPham; }
    public void setMaSanPham(String maSanPham) { this.maSanPham = maSanPham; }

    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }

    public String getThuongHieu() { return thuongHieu; }
    public void setThuongHieu(String thuongHieu) { this.thuongHieu = thuongHieu; }

    public Double getGiaBan() { return giaBan; }
    public void setGiaBan(Double giaBan) { this.giaBan = giaBan; }

    public Integer getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(Integer soLuongTon) { this.soLuongTon = soLuongTon; }

    public Integer getThoiHanBaoHanhThang() { return thoiHanBaoHanhThang; }
    public void setThoiHanBaoHanhThang(Integer thoiHanBaoHanhThang) { this.thoiHanBaoHanhThang = thoiHanBaoHanhThang; }

    public String getThongSoKyThuatJson() { return thongSoKyThuatJson; }
    public void setThongSoKyThuatJson(String thongSoKyThuatJson) { this.thongSoKyThuatJson = thongSoKyThuatJson; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }

    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }

    public DanhMuc getDanhMuc() { return danhMuc; }
    public void setDanhMuc(DanhMuc danhMuc) { this.danhMuc = danhMuc; }
}
