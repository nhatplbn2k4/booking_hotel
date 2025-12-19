package backend.backend.service;

import backend.backend.dto.request.KhachSanCreateRequest;
import backend.backend.dto.request.KhachSanUpdateRequest;
import backend.backend.dto.response.KhachSanResponse;
import backend.backend.mapper.KhachSanMapper;
import backend.backend.model.KhachSan;
import backend.backend.repository.KhachSanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KhachSanService {
    private final KhachSanRepository khachSanRepository;
    private final KhachSanMapper khachSanMapper;
    public List<KhachSanResponse> getAllks() {
        return khachSanRepository.findAll().stream().map(khachSanMapper::toKhachSanResponse).toList();
    }
    public KhachSanResponse Update(Integer id, KhachSanUpdateRequest request) {
        return khachSanRepository.findById(id).map(khachSan -> {
            khachSanMapper.toUpdateKS(request,khachSan);
            khachSanRepository.save(khachSan);
            return khachSanMapper.toKhachSanResponse(khachSan);
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách sạn với ID: " + id));
    }
    public KhachSanResponse Create(KhachSanCreateRequest request) {
        KhachSan khachSan=khachSanMapper.toCreate(request);
        khachSanRepository.save(khachSan);
        return khachSanMapper.toKhachSanResponse(khachSan);
    }
    public String Delete(Integer id) {
        khachSanRepository.deleteById(id);
        return "Xoá khách sạn thành công";
    }

}
