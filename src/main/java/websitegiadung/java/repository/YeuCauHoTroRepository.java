package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.YeuCauHoTro;
import java.util.List;

@Repository
public interface YeuCauHoTroRepository extends JpaRepository<YeuCauHoTro, String> {
    List<YeuCauHoTro> findAllByOrderByNgayTaoDesc();
    List<YeuCauHoTro> findBySoBaoHanh_SoDienThoaiKhachHangOrSoBaoHanh_MaSerialIgnoreCaseOrderByNgayTaoDesc(String sdt, String maSerial);
}