package websitegiadung.java.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import websitegiadung.java.model.SoBaoHanh;
import websitegiadung.java.model.YeuCauHoTro;
import websitegiadung.java.repository.SoBaoHanhRepository;
import websitegiadung.java.repository.YeuCauHoTroRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class YeuCauHoTroService {
    @Autowired
    private YeuCauHoTroRepository yeuCauHoTroRepository;

    @Autowired
    private SoBaoHanhRepository soBaoHanhRepository;

    public List<YeuCauHoTro> getAllYeuCau() {
        return yeuCauHoTroRepository.findAllByOrderByNgayTaoDesc();
    }

    public List<YeuCauHoTro> timTheoTuKhoa(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String kw = keyword.trim();
        return yeuCauHoTroRepository.findBySoBaoHanh_SoDienThoaiKhachHangOrSoBaoHanh_MaSerialIgnoreCaseOrderByNgayTaoDesc(kw, kw);
    }

    @Transactional
    public YeuCauHoTro taoYeuCauHoTro(String maSoBaoHanh, String moTaSuCo) {
        if (maSoBaoHanh == null || maSoBaoHanh.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn sổ bảo hành của thiết bị cần hỗ trợ!");
        }
        if (moTaSuCo == null || moTaSuCo.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mô tả sự cố thiết bị!");
        }
        SoBaoHanh sbh = soBaoHanhRepository.findById(maSoBaoHanh.trim()).orElse(null);
        if (sbh == null) {
            throw new IllegalArgumentException("Không tìm thấy sổ bảo hành hợp lệ!");
        }
        if (sbh.getNgayHetHan() != null && LocalDate.now().isAfter(sbh.getNgayHetHan())) {
            throw new IllegalStateException("Thiết bị đã hết hạn bảo hành miễn phí (" + sbh.getNgayHetHan() + "). Hệ thống từ chối tạo phiếu miễn phí và chuyển sang dịch vụ sửa chữa có phí!");
        }

        YeuCauHoTro yc = new YeuCauHoTro();
        yc.setMaYeuCau("YC" + System.currentTimeMillis());
        yc.setSoBaoHanh(sbh);
        yc.setNgayTao(LocalDateTime.now());
        yc.setMoTaSuCo(moTaSuCo.trim());
        yc.setTrangThai("PENDING");
        return yeuCauHoTroRepository.save(yc);
    }

    @Transactional
    public void capNhatTrangThai(String maYeuCau, String trangThaiMoi) {
        YeuCauHoTro yc = yeuCauHoTroRepository.findById(maYeuCau).orElse(null);
        if (yc != null && trangThaiMoi != null && !trangThaiMoi.isBlank()) {
            yc.setTrangThai(trangThaiMoi);
            yeuCauHoTroRepository.save(yc);
        }
    }
}