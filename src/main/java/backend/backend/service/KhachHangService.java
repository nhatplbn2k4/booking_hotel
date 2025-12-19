package backend.backend.service;

import backend.backend.dto.request.KHCreateRequestByMaTK;
import backend.backend.dto.request.PhongCreateRequest;
import backend.backend.dto.response.KhachHangResponse;
import backend.backend.dto.response.PhongResponse;
import backend.backend.mapper.KhachHangMapper;
import backend.backend.model.AnhPhong;
import backend.backend.model.KhachHang;
import backend.backend.model.Phong;
import backend.backend.model.TaiKhoan;
import backend.backend.repository.KhachHangRepository;
import backend.backend.repository.KhachSanRepository;
import backend.backend.repository.TaiKhoanRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KhachHangService {
    private final KhachHangMapper khachHangMapper;
    private final KhachHangRepository khachHangRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    public KhachHangResponse getkh(Integer maTK) {
        return khachHangRepository.findByTaiKhoan_MaTK(maTK).map(khachHangMapper::toKhachHangResponse).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng với mã tài khoản: " + maTK));
    }
    public KhachHangResponse getkh_MaKH(Integer maKH) {
        return khachHangRepository.findById(maKH).map(khachHangMapper::toKhachHangResponse).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng với mã khách hàng: " + maKH));
    }
    public KhachHangResponse create(KHCreateRequestByMaTK request) {
        TaiKhoan taiKhoan = taiKhoanRepository.findById(request.getMaTK())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản với mã: " + request.getMaTK()));

        KhachHang khachHang = KhachHang.builder()
                .hoTen(request.getHoTen())
                .ngaySinh(request.getNgaySinh())
                .email(request.getEmail())
                .sdt(request.getSdt())
                .gioiTinh(request.getGioiTinh())
                .taiKhoan(taiKhoan)
                .build();
        khachHangRepository.save(khachHang);
        return khachHangMapper.toKhachHangResponse(khachHang);
    }

}
