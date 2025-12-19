package backend.backend.mapper;

import backend.backend.dto.request.DatDichVuRequest;
import backend.backend.dto.response.DatDichVuResponse;
import backend.backend.model.DatDichVu;
import backend.backend.model.DatPhong;
import backend.backend.model.DichVu;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DatDichVuMapper {
    @Mapping(target = "maDv", source = "dichVu.maDV")
    @Mapping(target = "maBooking", source = "datPhong.maDP")
    DatDichVuResponse toDatDichVuResponse(DatDichVu datDichVu);
    DatDichVu toDatDichVu(DatDichVuRequest request, DichVu dichVu, DatPhong datPhong);

}
