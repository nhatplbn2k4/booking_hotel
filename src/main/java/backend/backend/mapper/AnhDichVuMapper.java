package backend.backend.mapper;


import backend.backend.dto.request.AnhDichVuCreateRequest;
import backend.backend.dto.response.AnhDichVuResponse;
import backend.backend.model.AnhDichVu;
import backend.backend.model.DichVu;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AnhDichVuMapper {
    @Mapping(target = "maDV", source = "dichVu.maDV")
    AnhDichVuResponse toAnhDVResponse(AnhDichVu anhDichVu);
    AnhDichVu toAnhDichVu(AnhDichVuCreateRequest request, DichVu dichVu);
}
