package websitegiadung.java.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import websitegiadung.java.model.SoBaoHanh;
import websitegiadung.java.model.YeuCauHoTro;
import websitegiadung.java.service.BaoHanhService;
import websitegiadung.java.service.YeuCauHoTroService;
import java.util.List;

@Controller
public class BaoHanhController {
    @Autowired
    private BaoHanhService baoHanhService;

    @Autowired
    private YeuCauHoTroService yeuCauHoTroService;

    @GetMapping({"/order/warranty", "/bao-hanh"})
    public String traCuuBaoHanh(@RequestParam(value = "keyword", required = false) String keyword,
                                HttpSession session,
                                Model model) {
        model.addAttribute("currentUser", session.getAttribute("user"));
        model.addAttribute("user", session.getAttribute("user"));
        if (keyword != null && !keyword.trim().isEmpty()) {
            List<SoBaoHanh> warranties = baoHanhService.traCuuBaoHanh(keyword);
            if (warranties.isEmpty()) {
                model.addAttribute("errorMsg", "Không tìm thấy sổ bảo hành điện tử nào khớp với SĐT hoặc Mã Serial: " + keyword);
            } else {
                model.addAttribute("warranties", warranties);
                model.addAttribute("ticketList", yeuCauHoTroService.timTheoTuKhoa(keyword));
            }
        }
        return "order/warranty";
    }

    @PostMapping("/order/warranty/gui-yeu-cau")
    public String guiYeuCauHoTro(@RequestParam("maSoBaoHanh") String maSoBaoHanh,
                                 @RequestParam("moTaSuCo") String moTaSuCo,
                                 @RequestParam(value = "keyword", required = false) String keyword,
                                 RedirectAttributes redirectAttributes) {
        try {
            YeuCauHoTro yc = yeuCauHoTroService.taoYeuCauHoTro(maSoBaoHanh, moTaSuCo);
            redirectAttributes.addFlashAttribute("successMsg", "Gửi yêu cầu hỗ trợ kỹ thuật thành công! Mã phiếu: " + yc.getMaYeuCau());
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        String query = (keyword != null && !keyword.trim().isEmpty()) ? "?keyword=" + keyword.trim() : "";
        return "redirect:/order/warranty" + query;
    }
}