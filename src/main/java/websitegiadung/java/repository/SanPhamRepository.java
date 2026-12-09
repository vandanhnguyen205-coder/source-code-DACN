package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.SanPham;
import java.util.List;

@Repository
public interface SanPhamRepository extends JpaRepository<SanPham, String> {

    @Query("SELECT s FROM SanPham s LEFT JOIN FETCH s.danhMuc WHERE s.trangThai = true")
    List<SanPham> findAllActiveWithDanhMuc();

    @Query("SELECT s FROM SanPham s LEFT JOIN FETCH s.danhMuc WHERE s.trangThai = true AND s.danhMuc.maDanhMuc = :maDanhMuc")
    List<SanPham> findByDanhMuc(@Param("maDanhMuc") String maDanhMuc);

    @Query("SELECT s FROM SanPham s LEFT JOIN FETCH s.danhMuc WHERE s.trangThai = true AND LOWER(s.tenSanPham) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<SanPham> searchByName(@Param("keyword") String keyword);

    List<SanPham> findBySoLuongTonLessThanEqual(int soLuongTon);

    @Query("SELECT s FROM SanPham s WHERE s.thongSoKyThuatJson LIKE %:value%")
    List<SanPham> filterByJsonSpec(@Param("key") String key, @Param("value") String value);

    @Query("SELECT COUNT(c) FROM ChiTietDonHang c WHERE c.sanPham.maSanPham = :maSanPham")
    Long countOrdersByProductId(@Param("maSanPham") String maSanPham);
}
