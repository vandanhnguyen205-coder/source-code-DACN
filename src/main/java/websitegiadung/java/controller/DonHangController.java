package websitegiadung.java.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import websitegiadung.java.model.DonHang;
import websitegiadung.java.model.TaiKhoan;
import websitegiadung.java.service.DonHangService;

@Controller
public class DonHangController {

    @Autowired
    private DonHangService donHangService;

    @GetMapping("/don-hang")
    public String danhSachDonHang(@RequestParam(value = "maDonHangMoi", required = false) String maDonHangMoi,
                                  HttpSession session,
                                  Model model) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) {
            return "redirect:/dang-nhap";
        }
        model.addAttribute("user", user);
        model.addAttribute("danhSachDonHang", donHangService.getDonHangByTaiKhoan(user.getMaTaiKhoan()));
        model.addAttribute("maDonHangMoi", maDonHangMoi);
        return "don-hang/danh-sach";
    }

    @GetMapping("/don-hang/{id}")
    public String chiTietDonHang(@PathVariable("id") String id,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) {
            return "redirect:/dang-nhap";
        }
        DonHang dh = donHangService.getDonHangById(id);
        if (dh == null || dh.getKhachHang() == null || dh.getKhachHang().getTaiKhoan() == null
                || !dh.getKhachHang().getTaiKhoan().getMaTaiKhoan().equals(user.getMaTaiKhoan())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy đơn hàng hợp lệ!");
            return "redirect:/don-hang";
        }
        model.addAttribute("user", user);
        model.addAttribute("donHang", dh);
        model.addAttribute("chiTietList", donHangService.getChiTietByMaDonHang(id));
        return "don-hang/chi-tiet";
    }

    @PostMapping("/don-hang/huy")
    public String huyDonHangPost(@RequestParam("maDonHang") String maDonHang,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) {
            return "redirect:/dang-nhap";
        }
        boolean daHuy = donHangService.huyDonHang(maDonHang, user.getMaTaiKhoan());
        if (daHuy) {
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đơn hàng " + maDonHang + " và hoàn lại tồn kho.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể hủy đơn hàng này (đơn đã được xử lý hoặc không hợp lệ).");
        }
        return "redirect:/don-hang";
    }

    @GetMapping("/don-hang/huy/{id}")
    public String huyDonHangGet(@PathVariable("id") String id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        return huyDonHangPost(id, session, redirectAttributes);
    }
}