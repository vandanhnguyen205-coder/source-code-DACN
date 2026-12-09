package websitegiadung.java.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "voucher")
public class Voucher {

    @Id
    @Column(name = "ma_voucher", length = 30)
    private String maVoucher;

    @Column(name = "mo_ta", length = 200)
    private String moTa;

    @Column(name = "loai_giam", length = 20, nullable = false)
    private String loaiGiam = "TIEN_MAT"; // TIEN_MAT hoặc PHAN_TRAM

    @Column(name = "gia_tri_giam", nullable = false)
    private Double giaTriGiam = 0.0;

    @Column(name = "don_toi_thieu")
    private Double donToiThieu = 0.0;

    @Column(name = "so_luong_con_lai")
    private Integer soLuongConLai = 0;

    @Column(name = "ngay_het_han")
    private LocalDate ngayHetHan;

    @Column(name = "trang_thai")
    private Boolean trangThai = true;

    public Voucher() {}

    public String getMaVoucher() { return maVoucher; }
    public void setMaVoucher(String maVoucher) { this.maVoucher = maVoucher; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public String getLoaiGiam() { return loaiGiam; }
    public void setLoaiGiam(String loaiGiam) { this.loaiGiam = loaiGiam; }
    public Double getGiaTriGiam() { return giaTriGiam; }
    public void setGiaTriGiam(Double giaTriGiam) { this.giaTriGiam = giaTriGiam; }
    public Double getDonToiThieu() { return donToiThieu; }
    public void setDonToiThieu(Double donToiThieu) { this.donToiThieu = donToiThieu; }
    public Integer getSoLuongConLai() { return soLuongConLai; }
    public void setSoLuongConLai(Integer soLuongConLai) { this.soLuongConLai = soLuongConLai; }
    public LocalDate getNgayHetHan() { return ngayHetHan; }
    public void setNgayHetHan(LocalDate ngayHetHan) { this.ngayHetHan = ngayHetHan; }
    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }
}