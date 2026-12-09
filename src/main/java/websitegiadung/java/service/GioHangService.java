package websitegiadung.java.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import websitegiadung.java.model.*;
import websitegiadung.java.repository.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class GioHangService {

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private GioHangRepository gioHangRepository;

    @Autowired
    private ChiTietGioHangRepository chiTietGioHangRepository;

    @Transactional
    @SuppressWarnings("unchecked")
    public List<ChiTietGioHang> getGioHang(HttpSession session) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        List<ChiTietGioHang> danhSach = new ArrayList<>();
        if (user != null) {
            List<ChiTietGioHang> sessionCart = (List<ChiTietGioHang>) session.getAttribute("GIO_HANG");
            Optional<GioHang> gioHangOpt = gioHangRepository.findByMaTaiKhoan(user.getMaTaiKhoan());
            if (sessionCart != null && !sessionCart.isEmpty()) {
                GioHang gioHang = gioHangOpt.orElseGet(() ->
                        gioHangRepository.save(new GioHang(user.getMaTaiKhoan())));
                for (ChiTietGioHang item : sessionCart) {
                    if (item.getSanPham() != null) {
                        themVaoGioDb(gioHang, item.getSanPham().getMaSanPham(), item.getSoLuong());
                    }
                }
                session.removeAttribute("GIO_HANG");
                gioHangOpt = Optional.of(gioHang);
            }
            if (gioHangOpt.isEmpty()) return danhSach;
            GioHang gioHang = gioHangOpt.get();
            List<ChiTietGioHangEntity> listEntities = chiTietGioHangRepository.findByMaGioHang(gioHang.getMaGioHang());
            for (ChiTietGioHangEntity entity : listEntities) {
                Optional<SanPham> spOpt = sanPhamRepository.findById(entity.getMaSanPham());
                spOpt.ifPresent(sanPham -> danhSach.add(new ChiTietGioHang(sanPham, entity.getSoLuong())));
            }
        } else {
            List<ChiTietGioHang> sessionCart = (List<ChiTietGioHang>) session.getAttribute("GIO_HANG");
            if (sessionCart != null) {
                danhSach.addAll(sessionCart);
            }
        }
        return danhSach;
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public boolean themVaoGio(HttpSession session, String maSanPham, int soLuong) {
        if (maSanPham == null || maSanPham.trim().isEmpty() || soLuong < 1) return false;
        Optional<SanPham> spOpt = sanPhamRepository.findById(maSanPham);
        if (spOpt.isEmpty()) return false;
        SanPham sanPham = spOpt.get();
        if (sanPham.getSoLuongTon() == null || sanPham.getSoLuongTon() < soLuong) return false;
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user != null) {
            GioHang gioHang = gioHangRepository.findByMaTaiKhoan(user.getMaTaiKhoan())
                    .orElseGet(() -> gioHangRepository.save(new GioHang(user.getMaTaiKhoan())));
            int currentQuantity = chiTietGioHangRepository
                    .findByMaGioHangAndMaSanPham(gioHang.getMaGioHang(), maSanPham)
                    .map(ChiTietGioHangEntity::getSoLuong)
                    .orElse(0);
            if (currentQuantity + soLuong > sanPham.getSoLuongTon()) return false;
            themVaoGioDb(gioHang, maSanPham, soLuong);
            return true;
        }
        List<ChiTietGioHang> sessionCart = (List<ChiTietGioHang>) session.getAttribute("GIO_HANG");
        if (sessionCart == null) {
            sessionCart = new ArrayList<>();
        }
        for (ChiTietGioHang item : sessionCart) {
            if (String.valueOf(item.getSanPham().getMaSanPham()).equals(maSanPham)) {
                if (item.getSoLuong() + soLuong > sanPham.getSoLuongTon()) return false;
                item.setSoLuong(item.getSoLuong() + soLuong);
                session.setAttribute("GIO_HANG", sessionCart);
                return true;
            }
        }
        sessionCart.add(new ChiTietGioHang(sanPham, soLuong));
        session.setAttribute("GIO_HANG", sessionCart);
        return true;
    }

    public List<GioHangItem> getGioHangItems(HttpSession session) {
        return getGioHang(session).stream()
                .map(item -> new GioHangItem(item.getSanPham(), item.getSoLuong()))
                .toList();
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public boolean capNhatSoLuong(HttpSession session, String maSanPham, int soLuong) {
        if (maSanPham == null || maSanPham.isBlank() || soLuong < 1) return false;
        Optional<SanPham> sanPhamOpt = sanPhamRepository.findById(maSanPham);
        if (sanPhamOpt.isEmpty()) return false;
        SanPham sanPham = sanPhamOpt.get();
        if (sanPham.getSoLuongTon() == null || soLuong > sanPham.getSoLuongTon()) return false;
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user != null) {
            Optional<GioHang> gioHangOpt = gioHangRepository.findByMaTaiKhoan(user.getMaTaiKhoan());
            if (gioHangOpt.isEmpty()) return false;
            Optional<ChiTietGioHangEntity> chiTietOpt = chiTietGioHangRepository
                    .findByMaGioHangAndMaSanPham(gioHangOpt.get().getMaGioHang(), maSanPham);
            if (chiTietOpt.isEmpty()) return false;
            ChiTietGioHangEntity chiTiet = chiTietOpt.get();
            chiTiet.setSoLuong(soLuong);
            chiTietGioHangRepository.save(chiTiet);
            return true;
        }
        List<ChiTietGioHang> sessionCart = (List<ChiTietGioHang>) session.getAttribute("GIO_HANG");
        if (sessionCart == null) return false;
        for (ChiTietGioHang item : sessionCart) {
            if (item.getSanPham() != null && maSanPham.equals(item.getSanPham().getMaSanPham())) {
                item.setSoLuong(soLuong);
                session.setAttribute("GIO_HANG", sessionCart);
                return true;
            }
        }
        return false;
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public void xoaKhoiGio(HttpSession session, String maSanPham) {
        if (maSanPham == null || maSanPham.isBlank()) return;
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user != null) {
            gioHangRepository.findByMaTaiKhoan(user.getMaTaiKhoan()).ifPresent(gioHang ->
                    chiTietGioHangRepository
                            .findByMaGioHangAndMaSanPham(gioHang.getMaGioHang(), maSanPham)
                            .ifPresent(chiTietGioHangRepository::delete));
        }
        List<ChiTietGioHang> sessionCart = (List<ChiTietGioHang>) session.getAttribute("GIO_HANG");
        if (sessionCart != null) {
            sessionCart.removeIf(item -> item.getSanPham() != null
                    && maSanPham.equals(item.getSanPham().getMaSanPham()));
            if (sessionCart.isEmpty()) {
                session.removeAttribute("GIO_HANG");
            } else {
                session.setAttribute("GIO_HANG", sessionCart);
            }
        }
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public void xoaTatCa(HttpSession session) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user != null) {
            gioHangRepository.findByMaTaiKhoan(user.getMaTaiKhoan()).ifPresent(gioHang ->
                    chiTietGioHangRepository.deleteByMaGioHang(gioHang.getMaGioHang()));
        }
        session.removeAttribute("GIO_HANG");
    }

    private void themVaoGioDb(GioHang gioHang, String maSanPham, int soLuong) {
        Optional<ChiTietGioHangEntity> ctOpt = chiTietGioHangRepository
                .findByMaGioHangAndMaSanPham(gioHang.getMaGioHang(), maSanPham);
        if (ctOpt.isPresent()) {
            ChiTietGioHangEntity ct = ctOpt.get();
            ct.setSoLuong(ct.getSoLuong() + soLuong);
            chiTietGioHangRepository.save(ct);
        } else {
            chiTietGioHangRepository.save(new ChiTietGioHangEntity(gioHang.getMaGioHang(), maSanPham, soLuong));
        }
    }
}