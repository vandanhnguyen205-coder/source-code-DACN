package websitegiadung.java.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import websitegiadung.java.model.*;
import websitegiadung.java.repository.*;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DonHangService {

    @Autowired
    private DonHangRepository donHangRepository;

    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private VoucherService voucherService;

    @Autowired
    private BaoHanhService baoHanhService;

    public List<DonHang> getDonHangByTaiKhoan(Long maTaiKhoan) {
        return donHangRepository.findByKhachHang_TaiKhoan_MaTaiKhoanOrderByNgayDatDesc(maTaiKhoan);
    }

    public List<DonHang> getAllDonHangs() {
        return donHangRepository.findAllByOrderByNgayDatDesc();
    }

    public DonHang getDonHangById(String maDonHang) {
        return donHangRepository.findById(maDonHang).orElse(null);
    }

    public List<ChiTietDonHang> getChiTietByMaDonHang(String maDonHang) {
        return chiTietDonHangRepository.findByDonHang_MaDonHang(maDonHang);
    }

    public Double tinhTongDoanhThu() {
        List<DonHang> list = donHangRepository.findAll();
        return list.stream()
                .filter(dh -> "DA_GIAO".equals(dh.getTrangThai()))
                .mapToDouble(dh -> (dh.getTongTien() != null ? dh.getTongTien() : 0.0)
                        + (dh.getPhuPhiGiaoHang() != null ? dh.getPhuPhiGiaoHang() : 0.0)
                        + (dh.getPhuPhiLapDat() != null ? dh.getPhuPhiLapDat() : 0.0))
                .sum();
    }

    public long countDonHangByTrangThai(String trangThai) {
        return donHangRepository.findAll().stream()
                .filter(dh -> trangThai.equals(dh.getTrangThai()))
                .count();
    }

    @Transactional(rollbackFor = Exception.class)
    public DonHang taoDonHang(KhachHang khachHang, List<GioHangItem> listCart, String diaChiGiaoHang) throws Exception {
        return taoDonHang(khachHang, listCart, diaChiGiaoHang, false, null);
    }

    @Transactional(rollbackFor = Exception.class)
    public DonHang taoDonHang(KhachHang khachHang, List<GioHangItem> listCart, String diaChiGiaoHang, boolean coLapDat, String maVoucher) throws Exception {
        if (listCart == null || listCart.isEmpty()) {
            throw new Exception("Giỏ hàng của bạn đang trống!");
        }
        for (GioHangItem item : listCart) {
            SanPham spInDb = sanPhamRepository.findById(item.getSanPham().getMaSanPham()).orElse(null);
            if (spInDb == null) {
                throw new Exception("Sản phẩm " + item.getSanPham().getTenSanPham() + " không tồn tại!");
            }
            if (spInDb.getSoLuongTon() < item.getSoLuong()) {
                throw new Exception("Sản phẩm '" + spInDb.getTenSanPham() + "' chỉ còn " + spInDb.getSoLuongTon() + " sản phẩm trong kho!");
            }
        }

        double tongTienHang = listCart.stream().mapToDouble(GioHangItem::getThanhTien).sum();
        double tienGiam = voucherService.suDungVoucher(maVoucher, tongTienHang);
        double tongTienSauGiam = Math.max(0.0, tongTienHang - tienGiam);
        double phiLapDat = coLapDat ? 200000.0 : 0.0;

        DonHang dh = new DonHang();
        dh.setMaDonHang("DH" + System.currentTimeMillis());
        dh.setKhachHang(khachHang);
        dh.setNgayDat(LocalDateTime.now());
        dh.setTongTien(tongTienSauGiam);
        dh.setPhuPhiGiaoHang(30000.0);
        dh.setPhuPhiLapDat(phiLapDat);
        dh.setMaVoucher(maVoucher != null && !maVoucher.trim().isEmpty() ? maVoucher.trim().toUpperCase() : null);
        dh.setTienGiam(tienGiam);
        dh.setTrangThai("CHO_XU_LY");
        dh.setDiaChiGiaoHang(diaChiGiaoHang);

        DonHang savedDh = donHangRepository.save(dh);

        for (GioHangItem item : listCart) {
            SanPham spInDb = sanPhamRepository.findById(item.getSanPham().getMaSanPham()).get();

            ChiTietDonHang ct = new ChiTietDonHang();
            ct.setId(new ChiTietDonHangId(savedDh.getMaDonHang(), spInDb.getMaSanPham()));
            ct.setDonHang(savedDh);
            ct.setSanPham(spInDb);
            ct.setSoLuong(item.getSoLuong());
            ct.setDonGia(spInDb.getGiaBan());
            ct.setThanhTien(item.getThanhTien());
            chiTietDonHangRepository.save(ct);

            spInDb.setSoLuongTon(spInDb.getSoLuongTon() - item.getSoLuong());
            sanPhamRepository.save(spInDb);
        }
        return savedDh;
    }

    @Transactional
    public boolean huyDonHang(String maDonHang, Long maTaiKhoan) {
        DonHang dh = getDonHangById(maDonHang);
        if (dh != null && "CHO_XU_LY".equals(dh.getTrangThai())) {
            if (maTaiKhoan == null || dh.getKhachHang().getTaiKhoan().getMaTaiKhoan().equals(maTaiKhoan)) {
                dh.setTrangThai("DA_HUY");
                donHangRepository.save(dh);

                List<ChiTietDonHang> listCT = getChiTietByMaDonHang(maDonHang);
                for (ChiTietDonHang ct : listCT) {
                    SanPham sp = ct.getSanPham();
                    sp.setSoLuongTon(sp.getSoLuongTon() + ct.getSoLuong());
                    sanPhamRepository.save(sp);
                }
                return true;
            }
        }
        return false;
    }

    /**
     * State Machine kiểm soát luồng chuyển đổi trạng thái hợp lệ:
     * CHO_XU_LY -> DANG_GIAO | DA_HUY
     * DANG_GIAO -> DA_GIAO | DA_HUY
     * DA_GIAO / DA_HUY -> Trạng thái kết thúc, không được phép chuyển tiếp
     */
    public boolean kiemTraChuyenTrangThaiHopLe(String trangThaiCu, String trangThaiMoi) {
        if (trangThaiCu == null || trangThaiMoi == null) return false;
        if (trangThaiCu.equals(trangThaiMoi)) return true;

        return switch (trangThaiCu) {
            case "CHO_XU_LY" -> "DANG_GIAO".equals(trangThaiMoi) || "DA_HUY".equals(trangThaiMoi);
            case "DANG_GIAO" -> "DA_GIAO".equals(trangThaiMoi) || "DA_HUY".equals(trangThaiMoi);
            default -> false;
        };
    }

    @Transactional(rollbackFor = Exception.class)
    public void capNhatTrangThai(String maDonHang, String trangThaiMoi) {
        DonHang dh = getDonHangById(maDonHang);
        if (dh == null) return;

        String trangThaiCu = dh.getTrangThai();
        if (trangThaiCu != null && trangThaiCu.equals(trangThaiMoi)) {
            return;
        }

        if (!kiemTraChuyenTrangThaiHopLe(trangThaiCu, trangThaiMoi)) {
            throw new IllegalStateException("Chuyển trạng thái không hợp lệ từ '" + trangThaiCu + "' sang '" + trangThaiMoi + "'!");
        }

        dh.setTrangThai(trangThaiMoi);
        donHangRepository.save(dh);

        List<ChiTietDonHang> listCT = getChiTietByMaDonHang(maDonHang);

        // Hoàn lại tồn kho nếu đơn bị hủy
        if ("DA_HUY".equals(trangThaiMoi)) {
            for (ChiTietDonHang ct : listCT) {
                SanPham sp = ct.getSanPham();
                sp.setSoLuongTon(sp.getSoLuongTon() + ct.getSoLuong());
                sanPhamRepository.save(sp);
            }
        }

        // Tự động kích hoạt Sổ bảo hành điện tử khi đơn hàng giao thành công
        if ("DA_GIAO".equals(trangThaiMoi)) {
            baoHanhService.kichHoatBaoHanhTuDong(dh, listCT);
        }
    }
}