package websitegiadung.java.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import websitegiadung.java.model.DanhGia;
import websitegiadung.java.repository.DanhGiaRepository;

import java.util.List;

@Service
public class DanhGiaService {

    @Autowired
    private DanhGiaRepository danhGiaRepository;

    public List<DanhGia> getDanhGiaBySanPham(String maSanPham) {
        return danhGiaRepository.findBySanPham_MaSanPhamOrderByNgayDanhGiaDesc(maSanPham);
    }

    public Double getDiemTrungBinh(String maSanPham) {
        Double avg = danhGiaRepository.getDiemTrungBinhByMaSanPham(maSanPham);
        return (avg != null) ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    public void luuDanhGia(DanhGia danhGia) {
        danhGiaRepository.save(danhGia);
    }
}