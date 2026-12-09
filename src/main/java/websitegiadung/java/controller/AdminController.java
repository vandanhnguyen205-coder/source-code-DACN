package websitegiadung.java.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import websitegiadung.java.model.DanhMuc;
import websitegiadung.java.model.DonHang;
import websitegiadung.java.model.SanPham;
import websitegiadung.java.model.TaiKhoan;
import websitegiadung.java.model.VaiTro;
import websitegiadung.java.service.AuthService;
import websitegiadung.java.service.DanhMucService;
import websitegiadung.java.service.DonHangService;
import websitegiadung.java.service.SanPhamService;
import websitegiadung.java.service.YeuCauHoTroService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private SanPhamService sanPhamService;

    @Autowired
    private DanhMucService danhMucService;

    @Autowired
    private DonHangService donHangService;

    @Autowired
    private AuthService authService;
    @Autowired
    private YeuCauHoTroService yeuCauHoTroService;

    private static final String UPLOAD_DIR = "uploads";

    private boolean isAdmin(HttpSession session) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        return user != null && user.getVaiTro() == VaiTro.ADMIN;
    }

    @GetMapping
    public String adminHome(HttpSession session) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        return "redirect:/admin/thong-ke";
    }

    // --- THỐNG KÊ & DASHBOARD ---
    @GetMapping("/thong-ke")
    public String thongKe(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        model.addAttribute("tongDoanhThu", donHangService.tinhTongDoanhThu());
        model.addAttribute("tongDonHang", donHangService.getAllDonHangs().size());
        model.addAttribute("donChoXuLy", donHangService.countDonHangByTrangThai("CHO_XU_LY"));
        model.addAttribute("donDaGiao", donHangService.countDonHangByTrangThai("DA_GIAO"));
        model.addAttribute("tongSanPham", sanPhamService.getAllSanPhams().size());
        model.addAttribute("tongTaiKhoan", authService.getAllTaiKhoan().size());

        // Danh sách sản phẩm sắp hết hàng (tồn kho <= 5)
        model.addAttribute("sanPhamSapHet", sanPhamService.getAllSanPhams().stream()
                .filter(sp -> sp.getSoLuongTon() != null && sp.getSoLuongTon() <= 5)
                .collect(Collectors.toList()));
        model.addAttribute("user", session.getAttribute("user"));
        return "admin/thong-ke";
    }

    // --- QUẢN LÝ TÀI KHOẢN ---
    @GetMapping("/tai-khoan")
    public String quanLyTaiKhoan(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        model.addAttribute("danhSachTaiKhoan", authService.getAllTaiKhoan());
        model.addAttribute("user", session.getAttribute("user"));
        return "admin/quan-ly-tai-khoan";
    }

    @GetMapping("/tai-khoan/khoa/{id}")
    public String toggleKhoaTaiKhoan(@PathVariable("id") Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        authService.toggleTrangThaiTaiKhoan(id);
        return "redirect:/admin/tai-khoan";
    }

    // --- QUẢN LÝ SẢN PHẨM ---
    @GetMapping("/san-pham")
    public String quanLySanPham(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        model.addAttribute("danhSachSanPham", sanPhamService.getAllSanPhams());
        model.addAttribute("user", session.getAttribute("user"));
        return "admin/quan-ly-san-pham";
    }

    @GetMapping("/san-pham/them")
    public String showFormThem(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        model.addAttribute("sanPham", new SanPham());
        model.addAttribute("danhSachDanhMuc", danhMucService.getAllDanhMuc());
        model.addAttribute("isEdit", false);
        return "admin/form-san-pham";
    }

    @PostMapping("/san-pham/luu")
    public String luuSanPham(@ModelAttribute("sanPham") SanPham sanPham,
                             @RequestParam("fileAnh") MultipartFile fileAnh,
                             HttpSession session) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        if (fileAnh != null && !fileAnh.isEmpty()) {
            try {
                File dir = new File(UPLOAD_DIR);
                if (!dir.exists()) dir.mkdirs();
                String fileName = UUID.randomUUID().toString() + "_" + fileAnh.getOriginalFilename();
                Path filePath = Paths.get(UPLOAD_DIR, fileName);
                Files.write(filePath, fileAnh.getBytes());
                if (sanPham.getMaSanPham() != null) {
                    SanPham spCu = sanPhamService.getSanPhamById(sanPham.getMaSanPham());
                    if (spCu != null && spCu.getHinhAnh() != null && spCu.getHinhAnh().startsWith("/uploads/")) {
                        xoaFileAnhFormat(spCu.getHinhAnh());
                    }
                }
                sanPham.setHinhAnh("/uploads/" + fileName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else if (sanPham.getMaSanPham() != null) {
            SanPham spCu = sanPhamService.getSanPhamById(sanPham.getMaSanPham());
            if (spCu != null) {
                sanPham.setHinhAnh(spCu.getHinhAnh());
            }
        }
        sanPhamService.saveSanPham(sanPham);
        return "redirect:/admin/san-pham";
    }

    @GetMapping("/san-pham/sua/{id}")
    public String showFormSua(@PathVariable("id") String id, HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        SanPham sp = sanPhamService.getSanPhamById(id);
        if (sp == null) return "redirect:/admin/san-pham";
        model.addAttribute("sanPham", sp);
        model.addAttribute("danhSachDanhMuc", danhMucService.getAllDanhMuc());
        model.addAttribute("isEdit", true);
        return "admin/form-san-pham";
    }

    @GetMapping("/san-pham/xoa/{id}")
    public String xoaSanPham(@PathVariable("id") String id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        SanPham sp = sanPhamService.getSanPhamById(id);
        if (sp != null) {
            String hinhAnhCu = sp.getHinhAnh();
            boolean daXoaCung = sanPhamService.xoaHoacAnSanPham(id);
            if (daXoaCung) {
                if (hinhAnhCu != null && hinhAnhCu.startsWith("/uploads/")) {
                    xoaFileAnhFormat(hinhAnhCu);
                }
                redirectAttributes.addFlashAttribute("successMessage", "Đã xóa vĩnh viễn sản phẩm thành công!");
            } else {
                redirectAttributes.addFlashAttribute("warningMessage", "Sản phẩm đã từng phát sinh đơn hàng nên đã chuyển sang trạng thái Ngừng kinh doanh (Ẩn)!");
            }
        }
        return "redirect:/admin/san-pham";
    }

    // --- QUẢN LÝ DANH MỤC ---
    @GetMapping("/danh-muc")
    public String quanLyDanhMuc(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        model.addAttribute("danhSachDanhMuc", danhMucService.getAllDanhMuc());
        model.addAttribute("user", session.getAttribute("user"));
        return "admin/quan-ly-danh-muc";
    }

    @GetMapping("/danh-muc/them")
    public String showFormThemDanhMuc(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        model.addAttribute("danhMuc", new DanhMuc());
        model.addAttribute("isEdit", false);
        return "admin/form-danh-muc";
    }

    @PostMapping("/danh-muc/luu")
    public String luuDanhMuc(@ModelAttribute("danhMuc") DanhMuc danhMuc, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        danhMucService.saveDanhMuc(danhMuc);
        return "redirect:/admin/danh-muc";
    }

    @GetMapping("/danh-muc/sua/{id}")
    public String showFormSuaDanhMuc(@PathVariable("id") String id, HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        DanhMuc dm = danhMucService.getDanhMucById(id);
        if (dm == null) return "redirect:/admin/danh-muc";
        model.addAttribute("danhMuc", dm);
        model.addAttribute("isEdit", true);
        return "admin/form-danh-muc";
    }

    @GetMapping("/danh-muc/xoa/{id}")
    public String xoaDanhMuc(@PathVariable("id") String id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        boolean dangChuaSanPham = sanPhamService.getAllSanPhams().stream()
                .anyMatch(sp -> sp.getDanhMuc() != null && id.equals(sp.getDanhMuc().getMaDanhMuc()));
        if (dangChuaSanPham) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa danh mục đang chứa sản phẩm!");
            return "redirect:/admin/danh-muc";
        }
        try {
            danhMucService.deleteDanhMuc(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa danh mục thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa danh mục này!");
        }
        return "redirect:/admin/danh-muc";
    }

    // --- QUẢN LÝ ĐƠN HÀNG ---
    @GetMapping("/don-hang")
    public String quanLyDonHang(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        model.addAttribute("danhSachDonHang", donHangService.getAllDonHangs());
        model.addAttribute("user", session.getAttribute("user"));
        return "admin/quan-ly-don-hang";
    }

    @GetMapping("/don-hang/{id}")
    public String chiTietDonHangAdmin(@PathVariable("id") String id, HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        DonHang dh = donHangService.getDonHangById(id);
        if (dh == null) return "redirect:/admin/don-hang";
        model.addAttribute("donHang", dh);
        model.addAttribute("chiTietList", donHangService.getChiTietByMaDonHang(id));
        model.addAttribute("user", session.getAttribute("user"));
        return "admin/chi-tiet-don-hang";
    }

    @PostMapping("/don-hang/cap-nhat-trang-thai")
    public String capNhatTrangThai(@RequestParam("maDonHang") String maDonHang,
                                   @RequestParam("trangThai") String trangThai,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        try {
            donHangService.capNhatTrangThai(maDonHang, trangThai);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật trạng thái đơn hàng thành công!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/don-hang/" + maDonHang;
    }

    // --- QUẢN LÝ YÊU CẦU HỖ TRỢ / BẢO HÀNH ---
    @GetMapping("/ho-tro")
    public String quanLyHoTro(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        model.addAttribute("danhSachYeuCau", yeuCauHoTroService.getAllYeuCau());
        model.addAttribute("user", session.getAttribute("user"));
        return "admin/quan-ly-ho-tro";
    }

    @PostMapping("/ho-tro/cap-nhat")
    public String capNhatTrangThaiHoTro(@RequestParam("maYeuCau") String maYeuCau,
                                       @RequestParam("trangThai") String trangThai,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return "redirect:/dang-nhap";
        yeuCauHoTroService.capNhatTrangThai(maYeuCau, trangThai);
        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật tiến độ phiếu hỗ trợ " + maYeuCau + " thành công!");
        return "redirect:/admin/ho-tro";
    }

    private void xoaFileAnhFormat(String duongDanAnh) {
        try {
            String fileName = duongDanAnh.replace("/uploads/", "");
            Path filePath = Paths.get(UPLOAD_DIR, fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}