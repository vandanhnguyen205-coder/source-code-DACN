package websitegiadung.java.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import websitegiadung.java.model.DanhMuc;
import websitegiadung.java.repository.DanhMucRepository;

import java.util.List;

@Service
public class DanhMucService {

    @Autowired
    private DanhMucRepository danhMucRepository;

    public List<DanhMuc> getAllDanhMuc() {
        return danhMucRepository.findAll();
    }

    public DanhMuc getDanhMucById(String maDanhMuc) {
        return danhMucRepository.findById(maDanhMuc).orElse(null);
    }

    public void saveDanhMuc(DanhMuc danhMuc) {
        danhMucRepository.save(danhMuc);
    }

    public void deleteDanhMuc(String maDanhMuc) {
        danhMucRepository.deleteById(maDanhMuc);
    }
}