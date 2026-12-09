package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.ChiTietDonHang;
import websitegiadung.java.model.ChiTietDonHangId;

import java.util.List;

@Repository
public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHang, ChiTietDonHangId> {
    List<ChiTietDonHang> findByDonHang_MaDonHang(String maDonHang);
}