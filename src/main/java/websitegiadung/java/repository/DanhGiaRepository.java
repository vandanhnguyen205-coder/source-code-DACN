package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.DanhGia;

import java.util.List;

@Repository
public interface DanhGiaRepository extends JpaRepository<DanhGia, Long> {
    List<DanhGia> findBySanPham_MaSanPhamOrderByNgayDanhGiaDesc(String maSanPham);

    @Query("SELECT AVG(d.soSao) FROM DanhGia d WHERE d.sanPham.maSanPham = :maSanPham")
    Double getDiemTrungBinhByMaSanPham(@Param("maSanPham") String maSanPham);
}