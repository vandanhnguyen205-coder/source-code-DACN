package websitegiadung.java.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import websitegiadung.java.model.TaiKhoan;
import websitegiadung.java.service.DonHangService;

@Controller
@RequestMapping("/admin/quan-ly-don-hang")
public class AdminDonHangController {

    @Autowired
    private DonHangService donHangService;

    @GetMapping
    public String quanLyDonHang(HttpSession session, Model model) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null || user.getVaiTro() == null || !"ADMIN".equalsIgnoreCase(user.getVaiTro().name())) {
            return "redirect:/dang-nhap";
        }
        model.addAttribute("danhSachDonHang", donHangService.getAllDonHangs());
        model.addAttribute("user", user);
        return "admin/don-hang";
    }
}