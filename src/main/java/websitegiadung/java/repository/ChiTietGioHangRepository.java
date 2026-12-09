package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.ChiTietGioHangEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChiTietGioHangRepository extends JpaRepository<ChiTietGioHangEntity, Long> {
    List<ChiTietGioHangEntity> findByMaGioHang(Long maGioHang);
    Optional<ChiTietGioHangEntity> findByMaGioHangAndMaSanPham(Long maGioHang, String maSanPham);
    void deleteByMaGioHang(Long maGioHang);
}