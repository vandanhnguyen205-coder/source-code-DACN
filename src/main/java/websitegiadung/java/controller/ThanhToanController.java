package websitegiadung.java.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import websitegiadung.java.model.*;
import websitegiadung.java.repository.KhachHangRepository;
import websitegiadung.java.service.DonHangService;
import websitegiadung.java.service.GioHangService;
import websitegiadung.java.service.VoucherService;

import java.util.List;

@Controller
public class ThanhToanController {

    @Autowired
    private DonHangService donHangService;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private GioHangService gioHangService;

    @Autowired
    private VoucherService voucherService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @GetMapping("/thanh-toan")
    public String showThanhToan(@RequestParam(value = "maVoucher", required = false) String maVoucher,
                                @RequestParam(value = "coLapDat", required = false, defaultValue = "false") boolean coLapDat,
                                HttpSession session,
                                Model model) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) {
            return "redirect:/dang-nhap?redirect=/thanh-toan";
        }
        List<GioHangItem> cart = gioHangService.getGioHangItems(session);
        if (cart == null || cart.isEmpty()) {
            return "redirect:/gio-hang";
        }

        double tongTienHang = cart.stream().mapToDouble(GioHangItem::getThanhTien).sum();
        double phiGiaoHang = 30000.0;
        double phiLapDat = coLapDat ? 200000.0 : 0.0;
        double tienGiam = 0.0;

        if (maVoucher != null && !maVoucher.trim().isEmpty()) {
            try {
                tienGiam = voucherService.tinhTienGiamHopLe(maVoucher, tongTienHang);
                model.addAttribute("voucherSuccess", "Áp dụng mã '" + maVoucher.trim().toUpperCase() + "' thành công!");
            } catch (Exception e) {
                model.addAttribute("voucherError", e.getMessage());
            }
        }

        double tongThanhToan = Math.max(0.0, tongTienHang - tienGiam) + phiGiaoHang + phiLapDat;

        model.addAttribute("cart", cart);
        model.addAttribute("tongTienHang", tongTienHang);
        model.addAttribute("phiGiaoHang", phiGiaoHang);
        model.addAttribute("phiLapDat", phiLapDat);
        model.addAttribute("coLapDat", coLapDat);
        model.addAttribute("maVoucher", maVoucher);
        model.addAttribute("tienGiam", tienGiam);
        model.addAttribute("danhSachVoucher", voucherService.getDanhSachVoucherKhaDung());
        model.addAttribute("tongThanhToan", tongThanhToan);
        model.addAttribute("user", user);
        return "thanh-toan/index";
    }

    @PostMapping("/dat-hang")
    public String datHang(@RequestParam("diaChiGiaoHang") String diaChiGiaoHang,
                          @RequestParam(value = "coLapDat", required = false, defaultValue = "false") boolean coLapDat,
                          @RequestParam(value = "maVoucher", required = false) String maVoucher,
                          HttpSession session,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) {
            return "redirect:/dang-nhap";
        }
        List<GioHangItem> cart = gioHangService.getGioHangItems(session);
        if (cart == null || cart.isEmpty()) {
            return "redirect:/gio-hang";
        }

        KhachHang kh = khachHangRepository.findAll().stream()
                .filter(k -> k.getTaiKhoan() != null && k.getTaiKhoan().getMaTaiKhoan().equals(user.getMaTaiKhoan()))
                .findFirst()
                .orElse(null);

        if (kh == null) {
            kh = new KhachHang();
            kh.setMaKH("KH" + System.currentTimeMillis());
            kh.setHoTen(user.getHoTen());
            kh.setEmail(user.getEmail());
            kh.setSoDienThoai(user.getSoDienThoai());
            kh.setTaiKhoan(user);
            khachHangRepository.save(kh);
        }

        try {
            DonHang dh = donHangService.taoDonHang(kh, cart, diaChiGiaoHang, coLapDat, maVoucher);
            transactionTemplate.executeWithoutResult(status -> {
                session.removeAttribute("cart");
                gioHangService.xoaTatCa(session);
            });
            redirectAttributes.addFlashAttribute("successMessage", "Đặt hàng thành công. Đơn hàng vừa tạo được hiển thị bên dưới.");
            redirectAttributes.addAttribute("maDonHangMoi", dh.getMaDonHang());
            return "redirect:/don-hang";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/gio-hang";
        }
    }
}