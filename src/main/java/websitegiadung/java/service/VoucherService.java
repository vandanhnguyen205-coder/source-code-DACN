package websitegiadung.java.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import websitegiadung.java.model.Voucher;
import websitegiadung.java.repository.VoucherRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VoucherService {

    @Autowired
    private VoucherRepository voucherRepository;

    public List<Voucher> getDanhSachVoucherKhaDung() {
        LocalDate homNay = LocalDate.now();
        return voucherRepository.findAll().stream()
                .filter(v -> Boolean.TRUE.equals(v.getTrangThai()))
                .filter(v -> v.getSoLuongConLai() != null && v.getSoLuongConLai() > 0)
                .filter(v -> v.getNgayHetHan() == null || !homNay.isAfter(v.getNgayHetHan()))
                .collect(Collectors.toList());
    }

    public double tinhTienGiamHopLe(String maVoucher, double tongTienHang) throws Exception {
        if (maVoucher == null || maVoucher.trim().isEmpty()) {
            return 0.0;
        }
        Voucher v = voucherRepository.findById(maVoucher.trim().toUpperCase()).orElse(null);
        if (v == null || !Boolean.TRUE.equals(v.getTrangThai())) {
            throw new Exception("Mã giảm giá '" + maVoucher + "' không tồn tại hoặc đã ngừng áp dụng!");
        }
        if (v.getSoLuongConLai() == null || v.getSoLuongConLai() <= 0) {
            throw new Exception("Mã giảm giá '" + maVoucher + "' đã hết lượt sử dụng!");
        }
        if (v.getNgayHetHan() != null && LocalDate.now().isAfter(v.getNgayHetHan())) {
            throw new Exception("Mã giảm giá '" + maVoucher + "' đã hết hạn sử dụng!");
        }
        double donToiThieu = v.getDonToiThieu() != null ? v.getDonToiThieu() : 0.0;
        if (tongTienHang < donToiThieu) {
            throw new Exception("Đơn hàng chưa đạt giá trị tối thiểu để áp dụng mã '" + v.getMaVoucher() + "'!");
        }

        double giam = 0.0;
        if ("PHAN_TRAM".equalsIgnoreCase(v.getLoaiGiam())) {
            giam = tongTienHang * (v.getGiaTriGiam() / 100.0);
        } else {
            giam = v.getGiaTriGiam();
        }
        return Math.min(giam, tongTienHang);
    }

    @Transactional(rollbackFor = Exception.class)
    public double suDungVoucher(String maVoucher, double tongTienHang) throws Exception {
        if (maVoucher == null || maVoucher.trim().isEmpty()) {
            return 0.0;
        }
        double tienGiam = tinhTienGiamHopLe(maVoucher, tongTienHang);
        Voucher v = voucherRepository.findById(maVoucher.trim().toUpperCase()).orElse(null);
        if (v != null && v.getSoLuongConLai() != null && v.getSoLuongConLai() > 0) {
            v.setSoLuongConLai(v.getSoLuongConLai() - 1);
            voucherRepository.save(v);
        }
        return tienGiam;
    }
}