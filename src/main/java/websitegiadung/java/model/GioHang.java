package websitegiadung.java.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gio_hang")
public class GioHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_gio_hang")
    private Long maGioHang;

    @Column(name = "ma_tai_khoan")
    private Long maTaiKhoan;

    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao = LocalDateTime.now();

    public GioHang() {}

    public GioHang(Long maTaiKhoan) {
        this.maTaiKhoan = maTaiKhoan;
    }

    public Long getMaGioHang() { return maGioHang; }
    public void setMaGioHang(Long maGioHang) { this.maGioHang = maGioHang; }

    public Long getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(Long maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
}