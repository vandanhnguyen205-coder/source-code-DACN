package websitegiadung.java.model;

import jakarta.persistence.*;

@Entity
@Table(name = "chi_tiet_don_hang")
public class ChiTietDonHang {

    @EmbeddedId
    private ChiTietDonHangId id = new ChiTietDonHangId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("maDonHang")
    @JoinColumn(name = "ma_don_hang")
    private DonHang donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("maSanPham")
    @JoinColumn(name = "ma_san_pham")
    private SanPham sanPham;

    @Column(name = "ma_serial", length = 50)
    private String maSerial;

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong = 1;

    @Column(name = "don_gia", nullable = false)
    private Double donGia;

    @Column(name = "thanh_tien", nullable = false)
    private Double thanhTien;

    public ChiTietDonHang() {}

    public ChiTietDonHangId getId() { return id; }
    public void setId(ChiTietDonHangId id) { this.id = id; }

    public DonHang getDonHang() { return donHang; }
    public void setDonHang(DonHang donHang) { this.donHang = donHang; }

    public SanPham getSanPham() { return sanPham; }
    public void setSanPham(SanPham sanPham) { this.sanPham = sanPham; }

    public String getMaSerial() { return maSerial; }
    public void setMaSerial(String maSerial) { this.maSerial = maSerial; }

    public Integer getSoLuong() { return soLuong; }
    public void setSoLuong(Integer soLuong) { this.soLuong = soLuong; }

    public Double getDonGia() { return donGia; }
    public void setDonGia(Double donGia) { this.donGia = donGia; }

    public Double getThanhTien() { return thanhTien; }
    public void setThanhTien(Double thanhTien) { this.thanhTien = thanhTien; }
}