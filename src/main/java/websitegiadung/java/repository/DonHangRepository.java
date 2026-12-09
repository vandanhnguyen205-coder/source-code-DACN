package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.DonHang;

import java.util.List;

@Repository
public interface DonHangRepository extends JpaRepository<DonHang, String> {
    List<DonHang> findByKhachHang_TaiKhoan_MaTaiKhoanOrderByNgayDatDesc(Long maTaiKhoan);
    List<DonHang> findAllByOrderByNgayDatDesc();
}