package websitegiadung.java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import websitegiadung.java.model.Voucher;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, String> {
}