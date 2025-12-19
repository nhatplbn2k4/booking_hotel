package backend.backend.mapper;

import backend.backend.dto.request.AnhPhongCreateRequest;
import backend.backend.dto.request.PhongUpdateRequest;
import backend.backend.dto.response.AnhPhongResponse;
import backend.backend.model.AnhPhong;
import backend.backend.model.Phong;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AnhPhongMapper {
    @Mapping(source = "phong.id", target = "maPhong")
    AnhPhongResponse toAnhPhongResponse(AnhPhong anhPhong);
    AnhPhong toAnhPhong(AnhPhongCreateRequest request, Phong phong);
}
