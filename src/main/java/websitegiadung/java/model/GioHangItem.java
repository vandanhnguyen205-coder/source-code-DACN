package websitegiadung.java.model;

public class GioHangItem {
    private SanPham sanPham;
    private int soLuong;

    public GioHangItem() {}

    public GioHangItem(SanPham sanPham, int soLuong) {
        this.sanPham = sanPham;
        this.soLuong = soLuong;
    }

    public SanPham getSanPham() { return sanPham; }
    public void setSanPham(SanPham sanPham) { this.sanPham = sanPham; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public Double getThanhTien() {
        if (sanPham == null || sanPham.getGiaBan() == null) return 0.0;
        return sanPham.getGiaBan() * soLuong;
    }
}