package backend.backend.mapper;

import backend.backend.dto.request.PhongCreateRequest;
import backend.backend.dto.request.PhongUpdateRequest;
import backend.backend.dto.response.PhongResponse;
import backend.backend.model.Phong;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PhongMapper {

    PhongResponse toPhongResponse(Phong phong);
    @Mapping(target = "gia", source = "gia")
    @Mapping(target = "khachSan.maKS", source = "maKS")
    Phong toPhong(PhongCreateRequest request);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Phong updatePhong(PhongUpdateRequest request, @MappingTarget Phong phong);
}
