package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.KhachHang;

@Repository
public interface KhachHangRepository extends JpaRepository<KhachHang, String> {
}