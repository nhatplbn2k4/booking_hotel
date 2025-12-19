package backend.backend.service;

import backend.backend.dto.request.AnhPhongCreateRequest;
import backend.backend.dto.response.AnhPhongResponse;
import backend.backend.mapper.AnhPhongMapper;
import backend.backend.model.AnhDichVu;
import backend.backend.model.AnhPhong;
import backend.backend.model.Phong;
import backend.backend.repository.AnhPhongRepository;
import backend.backend.repository.PhongRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnhPhongService {
    private final AnhPhongMapper anhPhongMapper;
    private final AnhPhongRepository anhPhongRepository;
    private final PhongRepository phongRepository;
    public List<AnhPhongResponse> GetAll() {
        return anhPhongRepository.findAll().stream().map(anhPhongMapper::toAnhPhongResponse).toList();
    }
    public AnhPhongResponse GetAnh(Integer id) {
        return anhPhongRepository.findById(id).map(anhPhongMapper::toAnhPhongResponse).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy ảnh: "));
    }
    public AnhPhongResponse create(AnhPhongCreateRequest request) {
        Phong phong=phongRepository.findById(request.getMaPhong()).orElseThrow(() -> new RuntimeException("Phòng không tồn tại"));
        AnhPhong anhPhong=anhPhongMapper.toAnhPhong(request,phong);
        anhPhongRepository.save(anhPhong);
        return anhPhongMapper.toAnhPhongResponse(anhPhong);
    }
    @Transactional
    public String delete(Integer id) {
        List<AnhPhong> danhSachAnh = anhPhongRepository.findByPhong_Id(id);
        if (danhSachAnh.isEmpty()) {
            return "Không tìm thấy ảnh nào cho phòng có mã " + id;
        }
        anhPhongRepository.deleteAllByPhong_Id(id);
        return "Đã xoá ảnh của phòng có mã " + id;
    }


}
