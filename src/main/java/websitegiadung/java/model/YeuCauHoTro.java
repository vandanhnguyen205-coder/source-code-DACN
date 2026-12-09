package websitegiadung.java.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "yeu_cau_ho_tro")
public class YeuCauHoTro {
    @Id
    @Column(name = "ma_yeu_cau", length = 40)
    private String maYeuCau;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ma_so_bao_hanh", nullable = false)
    private SoBaoHanh soBaoHanh;

    @Column(name = "ngay_tao", nullable = false)
    private LocalDateTime ngayTao = LocalDateTime.now();

    @Column(name = "mo_ta_su_co", length = 500, nullable = false)
    private String moTaSuCo;

    @Column(name = "trang_thai", length = 30, nullable = false)
    private String trangThai = "PENDING";

    public YeuCauHoTro() {}

    public String getMaYeuCau() { return maYeuCau; }
    public void setMaYeuCau(String maYeuCau) { this.maYeuCau = maYeuCau; }
    public SoBaoHanh getSoBaoHanh() { return soBaoHanh; }
    public void setSoBaoHanh(SoBaoHanh soBaoHanh) { this.soBaoHanh = soBaoHanh; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
    public String getMoTaSuCo() { return moTaSuCo; }
    public void setMoTaSuCo(String moTaSuCo) { this.moTaSuCo = moTaSuCo; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}