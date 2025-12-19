package backend.backend.service;

import backend.backend.dto.request.DichVuCreateRequest;
import backend.backend.dto.request.DichVuUpdateRequest;
import backend.backend.dto.response.DichVuResponse;
import backend.backend.dto.response.PaginationResponse;
import backend.backend.dto.response.PhongResponse;
import backend.backend.mapper.DichVuMapper;
import backend.backend.model.AnhDichVu;
import backend.backend.model.AnhPhong;
import backend.backend.model.DichVu;
import backend.backend.repository.AnhDichVuRespository;
import backend.backend.repository.DichVuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DichVuService {
    private final DichVuRepository dichvuRepository;
    private final DichVuMapper dichvuMapper;
    private final AnhDichVuRespository anhDichVuRespository;
    public PaginationResponse<DichVuResponse> getAllDichvu(Pageable pageable){
        Page<DichVu> page=dichvuRepository.findAll(pageable);
        List<DichVuResponse> content=page.getContent().stream()
                .map(dichVu -> {
                    DichVuResponse response = dichvuMapper.toDichVuResponse(dichVu);
                    List<String> images = anhDichVuRespository.findByDichVu_MaDV(dichVu.getMaDV())
                            .stream()
                            .map(AnhDichVu::getDuongDan)
                            .toList();
                    response.setAnhDV(images);
                    return response;
                })
                .toList();
        return  PaginationResponse.<DichVuResponse>builder()
                .content(content)
                .currentPage(page.getNumber() + 1) // Page index bắt đầu từ 0
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .build();
    }
    public DichVuResponse getDichvu(Integer id) {
        return dichvuRepository.findById(id).map(dichVu -> {
            DichVuResponse response = dichvuMapper.toDichVuResponse(dichVu);
            List<String> images = anhDichVuRespository.findByDichVu_MaDV(dichVu.getMaDV())
                    .stream()
                    .map(AnhDichVu::getDuongDan)
                    .toList();
            response.setAnhDV(images);
            return response;
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ với mã dịch vụ: " + id));
    }
    public DichVuResponse create(DichVuCreateRequest request) {
        DichVu dichvu=dichvuMapper.toDichVu(request);
        dichvuRepository.save(dichvu);
        return dichvuMapper.toDichVuResponse(dichvu);
    }
    public  DichVuResponse update(Integer id, DichVuUpdateRequest request) {
        return dichvuRepository.findById(id).map(dichVu -> {
            dichvuMapper.updateDichVu(request,dichVu);
            dichvuRepository.save(dichVu);
            return dichvuMapper.toDichVuResponse(dichVu);
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ với mã dịch vụ: " + id));
    }
    public String delete(Integer id) {
        dichvuRepository.deleteById(id);
        return "Xóa dịch vụ thành công";
    }
}
