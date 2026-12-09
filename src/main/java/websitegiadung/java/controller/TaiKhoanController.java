package websitegiadung.java.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import websitegiadung.java.model.KhachHang;
import websitegiadung.java.model.TaiKhoan;
import websitegiadung.java.repository.KhachHangRepository;
import websitegiadung.java.service.AuthService;

@Controller
@RequestMapping("/tai-khoan")
public class TaiKhoanController {

    @Autowired
    private AuthService authService;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @GetMapping("/ho-so")
    public String showHoSo(HttpSession session, Model model) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) {
            return "redirect:/dang-nhap";
        }
        KhachHang kh = khachHangRepository.findAll().stream()
                .filter(k -> k.getTaiKhoan() != null && k.getTaiKhoan().getMaTaiKhoan().equals(user.getMaTaiKhoan()))
                .findFirst()
                .orElse(null);
        model.addAttribute("user", user);
        model.addAttribute("diaChi", kh != null ? kh.getDiaChi() : "");
        return "auth/ho-so";
    }

    @PostMapping("/ho-so/cap-nhat")
    public String capNhatHoSo(@RequestParam("hoTen") String hoTen,
                              @RequestParam("email") String email,
                              @RequestParam("soDienThoai") String soDienThoai,
                              @RequestParam("diaChi") String diaChi,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) return "redirect:/dang-nhap";

        TaiKhoan updatedUser = authService.capNhatHoSo(user.getMaTaiKhoan(), hoTen, email, soDienThoai, diaChi);
        session.setAttribute("user", updatedUser);
        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin thành công!");
        return "redirect:/tai-khoan/ho-so";
    }

    @GetMapping("/doi-mat-khau")
    public String showDoiMatKhau(HttpSession session, Model model) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) return "redirect:/dang-nhap";
        model.addAttribute("user", user);
        return "auth/doi-mat-khau";
    }

    @PostMapping("/doi-mat-khau")
    public String xuLyDoiMatKhau(@RequestParam("matKhauCu") String matKhauCu,
                                 @RequestParam("matKhauMoi") String matKhauMoi,
                                 @RequestParam("xacNhanMatKhau") String xacNhanMatKhau,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) return "redirect:/dang-nhap";

        if (!matKhauMoi.equals(xacNhanMatKhau)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu xác nhận không khớp!");
            return "redirect:/tai-khoan/doi-mat-khau";
        }

        boolean thanhCong = authService.doiMatKhau(user.getMaTaiKhoan(), matKhauCu, matKhauMoi);
        if (thanhCong) {
            TaiKhoan refreshedUser = authService.getTaiKhoanById(user.getMaTaiKhoan());
            session.setAttribute("user", refreshedUser);
            redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu hiện tại không đúng!");
        }
        return "redirect:/tai-khoan/doi-mat-khau";
    }
}