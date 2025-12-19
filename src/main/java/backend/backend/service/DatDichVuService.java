package backend.backend.service;

import backend.backend.dto.request.DatDichVuRequest;
import backend.backend.dto.response.DatDichVuResponse;
import backend.backend.mapper.DatDichVuMapper;
import backend.backend.model.DatDichVu;
import backend.backend.model.DatPhong;
import backend.backend.model.DichVu;
import backend.backend.repository.DatDichVuRepository;
import backend.backend.repository.DatPhongRepository;
import backend.backend.repository.DichVuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DatDichVuService {
    private final DatDichVuMapper datDichVuMapper;
    private final DatDichVuRepository datDichVuRepository;
    private final DichVuRepository dichVuRepository;
    private final DatPhongRepository datPhongRepository;
    public List<DatDichVuResponse> getAllDatDichVu() {
        return datDichVuRepository.findAll().stream()
                .map(datDichVuMapper::toDatDichVuResponse)
                .toList();
    }
    public DatDichVuResponse getDatDichVu(Integer id) {
        return datDichVuRepository.findById(id)
                .map(datDichVuMapper::toDatDichVuResponse).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ với mã đặt dịch vụ: " + id));

    }
    public DatDichVuResponse Create(DatDichVuRequest request) {
        StringBuilder errors = new StringBuilder();
        if (request.getMaDV() == null) {
            errors.append("Mã dịch vụ (maDV) không được để trống; ");
        }

        if (request.getMaDP() == null) {
            errors.append("Mã đặt phòng (maDP) không được để trống; ");
        }

        if (request.getSoLuong() == null || request.getSoLuong() <= 0) {
            errors.append("Số lượng phải lớn hơn 0; ");
        }

        if (request.getThoiGianDat() == null) {
            errors.append("Thời gian đặt không được để trống; ");
        }

        if (!errors.isEmpty()) {
            throw new RuntimeException(errors.toString());
        }

        // Nếu không có lỗi, tiếp tục xử lý
        DichVu dichVu = dichVuRepository.findById(request.getMaDV())
                .orElseThrow(() -> new RuntimeException("Dịch vụ không tồn tại với ID: " + request.getMaDV()));

        DatPhong datPhong = datPhongRepository.findById(request.getMaDP())
                .orElseThrow(() -> new RuntimeException("Mã đặt phòng không tồn tại với ID: " + request.getMaDP()));

        DatDichVu datDichVu = datDichVuMapper.toDatDichVu(request, dichVu, datPhong);
        datDichVuRepository.save(datDichVu);
        return datDichVuMapper.toDatDichVuResponse(datDichVu);
    }

    public void deleteByMaDVAndMaDP(Integer maDV, Integer maDP) {
        DatDichVu datDichVu = datDichVuRepository
                .findByDichVu_MaDVAndDatPhong_MaDP(maDV, maDP)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy đặt dịch vụ với mã DV: " + maDV + " và mã ĐP: " + maDP
                ));
        datDichVuRepository.delete(datDichVu);
    }


}
