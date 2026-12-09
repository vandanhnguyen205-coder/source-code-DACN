package websitegiadung.java.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import websitegiadung.java.model.ChiTietGioHang;
import websitegiadung.java.service.GioHangService;

import java.util.List;

@Controller
@RequestMapping("/gio-hang")
public class GioHangController {

    @Autowired
    private GioHangService gioHangService;

    @GetMapping
    public String xemGioHang(HttpSession session, Model model) {
        List<ChiTietGioHang> danhSach = gioHangService.getGioHang(session);
        model.addAttribute("danhSachGioHang", danhSach);
        model.addAttribute("cartItems", danhSach);
        model.addAttribute("user", session.getAttribute("user"));
        return "cart/index";
    }

    @PostMapping("/them")
    public String themVaoGioHang(@RequestParam(value = "maSanPham", required = false) String maSanPham,
                                 @RequestParam(value = "sanPhamId", required = false) String sanPhamId,
                                 @RequestParam(value = "id", required = false) String id,
                                 @RequestParam(value = "soLuong", defaultValue = "1") int soLuong,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        String targetId = (maSanPham != null && !maSanPham.trim().isEmpty()) ? maSanPham : 
                         ((sanPhamId != null && !sanPhamId.trim().isEmpty()) ? sanPhamId : id);
        if (gioHangService.themVaoGio(session, targetId, soLuong)) {
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm sản phẩm vào giỏ hàng.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể thêm sản phẩm. Vui lòng kiểm tra sản phẩm, số lượng và tồn kho.");
        }
        return "redirect:/gio-hang";
    }

    @PostMapping("/cap-nhat")
    public String capNhatSoLuong(@RequestParam("maSanPham") String maSanPham,
                                 @RequestParam("soLuong") int soLuong,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (gioHangService.capNhatSoLuong(session, maSanPham, soLuong)) {
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật số lượng sản phẩm.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Số lượng không hợp lệ hoặc vượt quá tồn kho.");
        }
        return "redirect:/gio-hang";
    }

    @PostMapping("/xoa")
    public String xoaKhoiGio(@RequestParam("maSanPham") String maSanPham, HttpSession session) {
        gioHangService.xoaKhoiGio(session, maSanPham);
        return "redirect:/gio-hang";
    }
}