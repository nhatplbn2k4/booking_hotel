package backend.backend.service;

import backend.backend.dto.request.AnhDichVuCreateRequest;
import backend.backend.dto.response.AnhDichVuResponse;
import backend.backend.mapper.AnhDichVuMapper;
import backend.backend.model.AnhDichVu;
import backend.backend.model.DichVu;
import backend.backend.repository.AnhDichVuRespository;
import backend.backend.repository.DichVuRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnhDichVuService {
    private final AnhDichVuRespository anhDichVuRespository;
    private final AnhDichVuMapper anhDichVuMapper;
    private final DichVuRepository dichVuRepository;
    public AnhDichVuResponse Create(AnhDichVuCreateRequest request) {
        DichVu dichVu=dichVuRepository.findById(request.getMaDV()).orElseThrow(() -> new RuntimeException("Dịch vụ không tồn tại"));
        AnhDichVu anhDichVu=anhDichVuMapper.toAnhDichVu(request,dichVu);
        anhDichVuRespository.save(anhDichVu);
        return anhDichVuMapper.toAnhDVResponse(anhDichVu);
    }
    public List<AnhDichVuResponse> GetAll(){
        return anhDichVuRespository.findAll().stream().map(anhDichVuMapper::toAnhDVResponse).toList();
    }
    @Transactional
    public String Delete(Integer maDV){
        List<AnhDichVu> danhSachAnh = anhDichVuRespository.findByDichVu_MaDV(maDV);
        if (danhSachAnh.isEmpty()) {
            return "Không tìm thấy ảnh nào cho dịch vụ có mã " + maDV;
        }
        anhDichVuRespository.deleteAllByDichVu_MaDV(maDV);
        return "Đã xoá ảnh của dịch vụ có mã " + maDV;
    }
}
