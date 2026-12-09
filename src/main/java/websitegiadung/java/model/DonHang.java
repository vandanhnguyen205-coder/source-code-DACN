package websitegiadung.java.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "don_hang")
public class DonHang {
    @Id
    @Column(name = "ma_don_hang", length = 30)
    private String maDonHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_kh", nullable = false)
    private KhachHang khachHang;

    @Column(name = "ngay_dat")
    private LocalDateTime ngayDat = LocalDateTime.now();

    @Column(name = "tong_tien")
    private Double tongTien = 0.0;

    @Column(name = "phu_phi_lap_dat")
    private Double phuPhiLapDat = 0.0;

    @Column(name = "phu_phi_giao_hang")
    private Double phuPhiGiaoHang = 0.0;

    @Column(name = "ma_voucher", length = 30)
    private String maVoucher;

    @Column(name = "tien_giam")
    private Double tienGiam = 0.0;

    @Column(name = "trang_thai", length = 30)
    private String trangThai;

    @Column(name = "dia_chi_giao_hang", length = 250)
    private String diaChiGiaoHang;

    @OneToMany(mappedBy = "donHang", fetch = FetchType.LAZY)
    private List<ChiTietDonHang> chiTietDonHangs;

    public DonHang() {}

    public String getMaDonHang() { return maDonHang; }
    public void setMaDonHang(String maDonHang) { this.maDonHang = maDonHang; }
    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }
    public LocalDateTime getNgayDat() { return ngayDat; }
    public void setNgayDat(LocalDateTime ngayDat) { this.ngayDat = ngayDat; }
    public Double getTongTien() { return tongTien; }
    public void setTongTien(Double tongTien) { this.tongTien = tongTien; }
    public Double getPhuPhiLapDat() { return phuPhiLapDat; }
    public void setPhuPhiLapDat(Double phuPhiLapDat) { this.phuPhiLapDat = phuPhiLapDat; }
    public Double getPhuPhiGiaoHang() { return phuPhiGiaoHang; }
    public void setPhuPhiGiaoHang(Double phuPhiGiaoHang) { this.phuPhiGiaoHang = phuPhiGiaoHang; }
    public String getMaVoucher() { return maVoucher; }
    public void setMaVoucher(String maVoucher) { this.maVoucher = maVoucher; }
    public Double getTienGiam() { return tienGiam; }
    public void setTienGiam(Double tienGiam) { this.tienGiam = tienGiam; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getDiaChiGiaoHang() { return diaChiGiaoHang; }
    public void setDiaChiGiaoHang(String diaChiGiaoHang) { this.diaChiGiaoHang = diaChiGiaoHang; }
    public List<ChiTietDonHang> getChiTietDonHangs() { return chiTietDonHangs; }
    public void setChiTietDonHangs(List<ChiTietDonHang> chiTietDonHangs) { this.chiTietDonHangs = chiTietDonHangs; }
}
