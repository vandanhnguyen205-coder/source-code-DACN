package websitegiadung.java.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import websitegiadung.java.model.KhachHang;
import websitegiadung.java.model.TaiKhoan;
import websitegiadung.java.model.VaiTro;
import websitegiadung.java.repository.KhachHangRepository;
import websitegiadung.java.repository.TaiKhoanRepository;

import java.util.List;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private boolean isBcryptHash(String password) {
        return password != null && (password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$"));
    }

    private boolean kiemTraMatKhau(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) return false;
        if (isBcryptHash(storedPassword)) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        return storedPassword.equals(rawPassword);
    }

    public boolean kiemTraTonTaiTenDangNhap(String tenDangNhap) {
        return taiKhoanRepository.existsByTenDangNhap(tenDangNhap);
    }

    public boolean kiemTraTonTaiEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return taiKhoanRepository.existsByEmail(email);
    }

    @Transactional
    public TaiKhoan dangKyTaiKhoan(String tenDangNhap, String matKhau, String hoTen, String email, String soDienThoai, String diaChi) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(tenDangNhap);
        tk.setMatKhau(passwordEncoder.encode(matKhau));
        tk.setHoTen(hoTen);
        tk.setEmail(email);
        tk.setSoDienThoai(soDienThoai);
        tk.setVaiTro(VaiTro.CUSTOMER);
        tk.setTrangThai(true);
        TaiKhoan savedTk = taiKhoanRepository.save(tk);

        KhachHang kh = new KhachHang();
        kh.setMaKH("KH" + System.currentTimeMillis());
        kh.setHoTen(hoTen);
        kh.setEmail(email);
        kh.setSoDienThoai(soDienThoai);
        kh.setDiaChi(diaChi);
        kh.setTaiKhoan(savedTk);
        khachHangRepository.save(kh);

        return savedTk;
    }

    @Transactional
    public TaiKhoan dangNhap(String tenDangNhap, String matKhau) {
        if (tenDangNhap == null || matKhau == null) return null;
        Optional<TaiKhoan> opt = taiKhoanRepository.findAll().stream()
                .filter(t -> tenDangNhap.equals(t.getTenDangNhap()))
                .findFirst();
        if (opt.isEmpty()) return null;

        TaiKhoan tk = opt.get();
        if (!kiemTraMatKhau(matKhau, tk.getMatKhau())) {
            return null;
        }
        // Tự động nâng cấp mật khẩu cũ chưa mã hóa sang BCrypt khi đăng nhập thành công
        if (!isBcryptHash(tk.getMatKhau())) {
            tk.setMatKhau(passwordEncoder.encode(matKhau));
            taiKhoanRepository.save(tk);
        }
        return tk;
    }

    public List<TaiKhoan> getAllTaiKhoan() {
        return taiKhoanRepository.findAll();
    }

    public TaiKhoan getTaiKhoanById(Long maTaiKhoan) {
        return taiKhoanRepository.findById(maTaiKhoan).orElse(null);
    }

    @Transactional
    public void toggleTrangThaiTaiKhoan(Long maTaiKhoan) {
        TaiKhoan tk = getTaiKhoanById(maTaiKhoan);
        if (tk != null && tk.getVaiTro() != VaiTro.ADMIN) {
            tk.setTrangThai(!Boolean.TRUE.equals(tk.getTrangThai()));
            taiKhoanRepository.save(tk);
        }
    }

    @Transactional
    public boolean doiMatKhau(Long maTaiKhoan, String matKhauCu, String matKhauMoi) {
        TaiKhoan tk = getTaiKhoanById(maTaiKhoan);
        if (tk != null && kiemTraMatKhau(matKhauCu, tk.getMatKhau())) {
            tk.setMatKhau(passwordEncoder.encode(matKhauMoi));
            taiKhoanRepository.save(tk);
            return true;
        }
        return false;
    }

    @Transactional
    public TaiKhoan capNhatHoSo(Long maTaiKhoan, String hoTen, String email, String soDienThoai, String diaChi) {
        TaiKhoan tk = getTaiKhoanById(maTaiKhoan);
        if (tk != null) {
            tk.setHoTen(hoTen);
            tk.setEmail(email);
            tk.setSoDienThoai(soDienThoai);
            taiKhoanRepository.save(tk);

            KhachHang kh = khachHangRepository.findAll().stream()
                    .filter(k -> k.getTaiKhoan() != null && k.getTaiKhoan().getMaTaiKhoan().equals(maTaiKhoan))
                    .findFirst()
                    .orElse(null);
            if (kh != null) {
                kh.setHoTen(hoTen);
                kh.setEmail(email);
                kh.setSoDienThoai(soDienThoai);
                kh.setDiaChi(diaChi);
                khachHangRepository.save(kh);
            }
        }
        return tk;
    }
}