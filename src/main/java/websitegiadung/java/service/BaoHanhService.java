package websitegiadung.java.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import websitegiadung.java.model.ChiTietDonHang;
import websitegiadung.java.model.DonHang;
import websitegiadung.java.model.SanPham;
import websitegiadung.java.model.SoBaoHanh;
import websitegiadung.java.repository.SoBaoHanhRepository;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
public class BaoHanhService {

    @Autowired
    private SoBaoHanhRepository soBaoHanhRepository;

    @Transactional
    public void kichHoatBaoHanhTuDong(DonHang dh, List<ChiTietDonHang> chiTietList) {
        if (dh == null || chiTietList == null || chiTietList.isEmpty()) return;
        if (soBaoHanhRepository.existsByMaDonHang(dh.getMaDonHang())) return;

        String sdt = "";
        if (dh.getKhachHang() != null) {
            if (dh.getKhachHang().getSoDienThoai() != null && !dh.getKhachHang().getSoDienThoai().isBlank()) {
                sdt = dh.getKhachHang().getSoDienThoai().trim();
            } else if (dh.getKhachHang().getTaiKhoan() != null && dh.getKhachHang().getTaiKhoan().getSoDienThoai() != null) {
                sdt = dh.getKhachHang().getTaiKhoan().getSoDienThoai().trim();
            }
        }

        LocalDate ngayKichHoat = LocalDate.now();
        for (ChiTietDonHang ct : chiTietList) {
            SanPham sp = ct.getSanPham();
            if (sp == null) continue;
            int soThang = sp.getThoiHanBaoHanhThang() != null ? sp.getThoiHanBaoHanhThang() : 12;
            int soLuong = ct.getSoLuong() != null ? ct.getSoLuong() : 1;

            for (int i = 1; i <= soLuong; i++) {
                SoBaoHanh sbh = new SoBaoHanh();
                sbh.setMaSoBaoHanh("BH-" + dh.getMaDonHang() + "-" + sp.getMaSanPham() + "-" + i);
                sbh.setMaDonHang(dh.getMaDonHang());
                sbh.setMaSanPham(sp.getMaSanPham());
                sbh.setTenSanPham(sp.getTenSanPham());
                sbh.setMaSerial("SR-" + sp.getMaSanPham() + "-" + dh.getMaDonHang().replace("DH", "") + "-" + i);
                sbh.setSoDienThoaiKhachHang(sdt);
                sbh.setNgayKichHoat(ngayKichHoat);
                sbh.setNgayHetHan(ngayKichHoat.plusMonths(soThang));
                sbh.setTrangThai("ACTIVE");
                soBaoHanhRepository.save(sbh);
            }
        }
    }

    public List<SoBaoHanh> traCuuBaoHanh(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<SoBaoHanh> list = soBaoHanhRepository.traCuuBaoHanh(keyword.trim());
        LocalDate homNay = LocalDate.now();
        for (SoBaoHanh sbh : list) {
            if (sbh.getNgayHetHan() != null && homNay.isAfter(sbh.getNgayHetHan())) {
                sbh.setTrangThai("EXPIRED");
            } else {
                sbh.setTrangThai("ACTIVE");
            }
        }
        return list;
    }
}