package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.DanhMuc;

@Repository
public interface DanhMucRepository extends JpaRepository<DanhMuc, String> {
}
