package websitegiadung.java.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import websitegiadung.java.model.SanPham;
import websitegiadung.java.repository.SanPhamRepository;

import java.util.List;

@Service
public class SanPhamService {

    @Autowired
    private SanPhamRepository sanPhamRepository;

    public List<SanPham> getAllActiveProducts() {
        return sanPhamRepository.findAllActiveWithDanhMuc();
    }

    public List<SanPham> getAllSanPhams() {
        return sanPhamRepository.findAll();
    }

    public List<SanPham> getProductsByDanhMuc(String maDanhMuc) {
        return sanPhamRepository.findByDanhMuc(maDanhMuc);
    }

    public List<SanPham> searchProducts(String keyword) {
        return sanPhamRepository.searchByName(keyword);
    }

    public SanPham getSanPhamById(String id) {
        return sanPhamRepository.findById(id).orElse(null);
    }

    public void saveSanPham(SanPham sanPham) {
        sanPhamRepository.save(sanPham);
    }

    public void deleteSanPham(String id) {
        xoaHoacAnSanPham(id);
    }

    /**
     * Trả về true nếu xóa cứng hoàn toàn khỏi CSDL,
     * Trả về false nếu sản phẩm đã từng có đơn hàng nên chuyển sang ngừng kinh doanh (trangThai = false).
     */
    @Transactional
    public boolean xoaHoacAnSanPham(String id) {
        SanPham sp = getSanPhamById(id);
        if (sp == null) return false;

        Long soDonHang = sanPhamRepository.countOrdersByProductId(id);
        if (soDonHang != null && soDonHang > 0) {
            sp.setTrangThai(false);
            sanPhamRepository.save(sp);
            return false;
        } else {
            sanPhamRepository.deleteById(id);
            return true;
        }
    }
}