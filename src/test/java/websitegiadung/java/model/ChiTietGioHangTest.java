package websitegiadung.java.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChiTietGioHangTest {

    @Test
    void thanhTienUsesGiaBanAndQuantity() {
        SanPham sanPham = new SanPham();
        sanPham.setGiaBan(1250.0);

        ChiTietGioHang item = new ChiTietGioHang(sanPham, 3);

        assertEquals(3750.0, item.getThanhTien());
    }

    @Test
    void thanhTienIsZeroWhenProductOrPriceIsMissing() {
        assertEquals(0.0, new ChiTietGioHang(null, 2).getThanhTien());

        SanPham sanPham = new SanPham();
        assertEquals(0.0, new ChiTietGioHang(sanPham, 2).getThanhTien());
    }
}
