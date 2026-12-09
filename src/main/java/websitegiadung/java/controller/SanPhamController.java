package websitegiadung.java.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import websitegiadung.java.model.DanhGia;
import websitegiadung.java.model.SanPham;
import websitegiadung.java.model.TaiKhoan;
import websitegiadung.java.service.DanhGiaService;
import websitegiadung.java.service.SanPhamService;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class SanPhamController {

    @Autowired
    private SanPhamService sanPhamService;

    @Autowired
    private DanhGiaService danhGiaService;

    @GetMapping("/san-pham/{id}")
    @SuppressWarnings("unchecked")
    public String chiTietSanPham(@PathVariable("id") String id, Model model, HttpSession session) {
        SanPham sp = sanPhamService.getSanPhamById(id);
        if (sp == null) {
            return "redirect:/";
        }

        Map<String, String> specsMap = new LinkedHashMap<>();
        if (sp.getThongSoKyThuatJson() != null && sp.getThongSoKyThuatJson().trim().startsWith("{")) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                specsMap = (Map<String, String>) mapper.readValue(sp.getThongSoKyThuatJson(), Map.class);
            } catch (Exception ignored) {
            }
        }

        model.addAttribute("sanPham", sp);
        model.addAttribute("specsMap", specsMap);
        model.addAttribute("danhGiaList", danhGiaService.getDanhGiaBySanPham(id));
        model.addAttribute("diemTB", danhGiaService.getDiemTrungBinh(id));
        model.addAttribute("user", session.getAttribute("user"));
        return "san-pham/chi-tiet";
    }

    @PostMapping("/san-pham/danh-gia")
    public String guiDanhGia(@RequestParam("maSanPham") String maSanPham,
                             @RequestParam("soSao") Integer soSao,
                             @RequestParam("binhLuan") String binhLuan,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("user");
        if (user == null) {
            return "redirect:/dang-nhap";
        }
        SanPham sp = sanPhamService.getSanPhamById(maSanPham);
        if (sp != null) {
            DanhGia dg = new DanhGia();
            dg.setSanPham(sp);
            dg.setTaiKhoan(user);
            dg.setSoSao(soSao);
            dg.setBinhLuan(binhLuan);
            dg.setNgayDanhGia(LocalDateTime.now());
            danhGiaService.luuDanhGia(dg);
            redirectAttributes.addFlashAttribute("successMessage", "Cảm ơn bạn đã gửi đánh giá cho sản phẩm!");
        }
        return "redirect:/san-pham/" + maSanPham;
    }

    @GetMapping("/so-sanh")
    @SuppressWarnings("unchecked")
    public String soSanhSanPham(@RequestParam(value = "ids", required = false) java.util.List<String> ids,
                                Model model,
                                HttpSession session) {
        model.addAttribute("user", session.getAttribute("user"));
        if (ids == null || ids.isEmpty()) {
            model.addAttribute("errorMessage", "Vui lòng chọn ít nhất 2 sản phẩm để tiến hành so sánh.");
            return "san-pham/so-sanh";
        }

        java.util.List<String> distinctIds = ids.stream()
                .distinct()
                .collect(java.util.stream.Collectors.toList());

        if (distinctIds.size() > 3) {
            model.addAttribute("errorMessage", "Chỉ được chọn tối đa 3 sản phẩm để so sánh cùng lúc!");
            return "san-pham/so-sanh";
        }
        if (distinctIds.size() < 2) {
            model.addAttribute("errorMessage", "Cần chọn ít nhất 2 sản phẩm khác nhau để so sánh!");
            return "san-pham/so-sanh";
        }

        java.util.List<SanPham> danhSachSanPham = distinctIds.stream()
                .map(id -> sanPhamService.getSanPhamById(id))
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());

        if (danhSachSanPham.size() < 2) {
            model.addAttribute("errorMessage", "Không tìm thấy đủ dữ liệu sản phẩm hợp lệ để so sánh!");
            return "san-pham/so-sanh";
        }

        String firstDanhMucId = danhSachSanPham.get(0).getDanhMuc() != null
                ? danhSachSanPham.get(0).getDanhMuc().getMaDanhMuc()
                : null;
        boolean cungDanhMuc = danhSachSanPham.stream().allMatch(sp ->
                sp.getDanhMuc() != null && java.util.Objects.equals(firstDanhMucId, sp.getDanhMuc().getMaDanhMuc()));

        if (!cungDanhMuc) {
            model.addAttribute("errorMessage", "Vui lòng chỉ chọn các sản phẩm thuộc cùng một danh mục để so sánh!");
            return "san-pham/so-sanh";
        }

        ObjectMapper mapper = new ObjectMapper();
        java.util.List<java.util.Map<String, String>> specsList = new java.util.ArrayList<>();
        java.util.Set<String> allSpecKeys = new java.util.LinkedHashSet<>();

        for (SanPham sp : danhSachSanPham) {
            java.util.Map<String, String> map = new java.util.LinkedHashMap<>();
            if (sp.getThongSoKyThuatJson() != null && !sp.getThongSoKyThuatJson().trim().isEmpty()) {
                try {
                    map = (java.util.Map<String, String>) mapper.readValue(sp.getThongSoKyThuatJson(), java.util.Map.class);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            specsList.add(map);
            allSpecKeys.addAll(map.keySet());
        }

        model.addAttribute("danhSachSanPham", danhSachSanPham);
        model.addAttribute("specsList", specsList);
        model.addAttribute("allSpecKeys", allSpecKeys);
        return "san-pham/so-sanh";
    }
}