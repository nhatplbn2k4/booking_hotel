package backend.backend.mapper;

import backend.backend.dto.request.DichVuCreateRequest;
import backend.backend.dto.request.DichVuUpdateRequest;
import backend.backend.dto.request.PhongCreateRequest;
import backend.backend.dto.request.PhongUpdateRequest;
import backend.backend.dto.response.DichVuResponse;
import backend.backend.model.DichVu;
import backend.backend.model.Phong;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DichVuMapper {
    DichVuResponse toDichVuResponse(DichVu dichvu);
    @Mapping(target = "khachSan.maKS", source = "maKS")
    DichVu toDichVu(DichVuCreateRequest request);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    DichVu updateDichVu(DichVuUpdateRequest request, @MappingTarget DichVu dichvu);
}

