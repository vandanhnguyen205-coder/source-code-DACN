package websitegiadung.java.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import websitegiadung.java.model.SanPham;
import websitegiadung.java.service.DanhMucService;
import websitegiadung.java.service.SanPhamService;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    private SanPhamService sanPhamService;

    @Autowired
    private DanhMucService danhMucService;

    @GetMapping("/")
    public String index(@RequestParam(value = "danhMuc", required = false) String danhMuc,
                        @RequestParam(value = "keyword", required = false) String keyword,
                        @RequestParam(value = "giaMin", required = false) Double giaMin,
                        @RequestParam(value = "giaMax", required = false) Double giaMax,
                        @RequestParam(value = "sort", required = false) String sort,
                        HttpSession session,
                        Model model) {

        List<SanPham> list = sanPhamService.getAllActiveProducts();

        if (danhMuc != null && !danhMuc.trim().isEmpty()) {
            list = list.stream()
                    .filter(sp -> sp.getDanhMuc() != null && danhMuc.equals(sp.getDanhMuc().getMaDanhMuc()))
                    .collect(Collectors.toList());
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.toLowerCase().trim();
            list = list.stream()
                    .filter(sp -> sp.getTenSanPham() != null && sp.getTenSanPham().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
        }

        if (giaMin != null) {
            list = list.stream().filter(sp -> sp.getGiaBan() != null && sp.getGiaBan() >= giaMin).collect(Collectors.toList());
        }

        if (giaMax != null) {
            list = list.stream().filter(sp -> sp.getGiaBan() != null && sp.getGiaBan() <= giaMax).collect(Collectors.toList());
        }

        if ("asc".equalsIgnoreCase(sort)) {
            list.sort(Comparator.comparing(SanPham::getGiaBan, Comparator.nullsLast(Comparator.naturalOrder())));
        } else if ("desc".equalsIgnoreCase(sort)) {
            list.sort(Comparator.comparing(SanPham::getGiaBan, Comparator.nullsLast(Comparator.reverseOrder())));
        }

        model.addAttribute("danhSachSanPham", list);
        model.addAttribute("danhSachDanhMuc", danhMucService.getAllDanhMuc());
        model.addAttribute("selectedDanhMuc", danhMuc);
        model.addAttribute("keyword", keyword);
        model.addAttribute("giaMin", giaMin);
        model.addAttribute("giaMax", giaMax);
        model.addAttribute("sort", sort);
        model.addAttribute("user", session.getAttribute("user"));

        return "home/index";
    }
}