package websitegiadung.java.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import websitegiadung.java.model.TaiKhoan;
import websitegiadung.java.service.AuthService;

@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    @GetMapping("/dang-nhap")
    public String showDangNhapPage(@RequestParam(value = "success", required = false) String success,
                                   @RequestParam(value = "redirect", required = false) String redirectUrl,
                                   Model model) {
        if (success != null) {
            model.addAttribute("messageSuccess", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        }
        model.addAttribute("redirectUrl", redirectUrl);
        return "auth/dang-nhap";
    }

    @PostMapping("/dang-nhap")
    public String xuLyDangNhap(@RequestParam("tenDangNhap") String tenDangNhap,
                               @RequestParam("matKhau") String matKhau,
    @RequestParam(value = "redirect", required = false) String redirectUrl,
    HttpSession session,
    Model model) {
        TaiKhoan tk = authService.dangNhap(tenDangNhap, matKhau);
        if (tk == null) {
            model.addAttribute("error", "Tên đăng nhập hoặc mật khẩu không chính xác!");
            model.addAttribute("tenDangNhap", tenDangNhap);
            model.addAttribute("redirectUrl", redirectUrl);
            return "auth/dang-nhap";
        }

        if (!Boolean.TRUE.equals(tk.getTrangThai())) {
            model.addAttribute("error", "Tài khoản của bạn đã bị khóa!");
            model.addAttribute("redirectUrl", redirectUrl);
            return "auth/dang-nhap";
        }

        session.setAttribute("user", tk);

        if ("/thanh-toan".equals(redirectUrl)) {
            return "redirect:/thanh-toan";
        }
        if (tk.getVaiTro() != null && tk.getVaiTro().name().equals("ADMIN")) {
            return "redirect:/";
        }
        return "redirect:/";
    }

    @GetMapping("/dang-ky")
    public String showDangKyPage() {
        return "auth/dang-ky";
    }

    @PostMapping("/dang-ky")
    public String xuLyDangKy(@RequestParam("tenDangNhap") String tenDangNhap,
                              @RequestParam("matKhau") String matKhau,
                              @RequestParam("xacNhanMatKhau") String xacNhanMatKhau,
                              @RequestParam("hoTen") String hoTen,
                              @RequestParam(value = "email", required = false) String email,
                              @RequestParam(value = "soDienThoai", required = false) String soDienThoai,
                              @RequestParam(value = "diaChi", required = false) String diaChi,
                              Model model) {

        if (!matKhau.equals(xacNhanMatKhau)) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp!");
            model.addAttribute("tenDangNhap", tenDangNhap);
            model.addAttribute("hoTen", hoTen);
            model.addAttribute("email", email);
            model.addAttribute("soDienThoai", soDienThoai);
            model.addAttribute("diaChi", diaChi);
            return "auth/dang-ky";
        }

        // Kiểm tra trùng Tên đăng nhập trong bảng tai_khoan
        if (authService.kiemTraTonTaiTenDangNhap(tenDangNhap)) {
            model.addAttribute("error", "Tên đăng nhập '" + tenDangNhap + "' đã tồn tại! Vui lòng chọn tên khác.");
            model.addAttribute("hoTen", hoTen);
            model.addAttribute("email", email);
            model.addAttribute("soDienThoai", soDienThoai);
            model.addAttribute("diaChi", diaChi);
            return "auth/dang-ky";
        }

        // Kiểm tra trùng Email trong bảng tai_khoan
        if (email != null && !email.trim().isEmpty() && authService.kiemTraTonTaiEmail(email)) {
            model.addAttribute("error", "Email '" + email + "' đã được đăng ký!");
            model.addAttribute("tenDangNhap", tenDangNhap);
            model.addAttribute("hoTen", hoTen);
            model.addAttribute("soDienThoai", soDienThoai);
            model.addAttribute("diaChi", diaChi);
            return "auth/dang-ky";
        }

        authService.dangKyTaiKhoan(tenDangNhap, matKhau, hoTen, email, soDienThoai, diaChi);

        return "redirect:/dang-nhap?success=true";
    }

    @GetMapping("/dang-xuat")
    public String dangXuat(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}