package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.SoBaoHanh;

import java.util.List;

@Repository
public interface SoBaoHanhRepository extends JpaRepository<SoBaoHanh, String> {

    boolean existsByMaDonHang(String maDonHang);

    @Query("SELECT s FROM SoBaoHanh s WHERE s.soDienThoaiKhachHang = :kw OR UPPER(s.maSerial) = UPPER(:kw) OR UPPER(s.maSoBaoHanh) = UPPER(:kw) ORDER BY s.ngayKichHoat DESC")
    List<SoBaoHanh> traCuuBaoHanh(@Param("kw") String keyword);
}