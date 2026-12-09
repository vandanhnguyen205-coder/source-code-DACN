package websitegiadung.java.model;

public class ChiTietGioHang {
    private SanPham sanPham;
    private int soLuong;

    public ChiTietGioHang() {}

    public ChiTietGioHang(SanPham sanPham, int soLuong) {
        this.sanPham = sanPham;
        this.soLuong = soLuong;
    }

    public SanPham getSanPham() { return sanPham; }
    public void setSanPham(SanPham sanPham) { this.sanPham = sanPham; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public double getThanhTien() {
        if (sanPham == null || sanPham.getGiaBan() == null) return 0.0;
        return sanPham.getGiaBan() * soLuong;
    }
}