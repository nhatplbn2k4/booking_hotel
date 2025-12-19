package backend.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import backend.backend.dto.response.DatPhongResponse;
import backend.backend.model.DatPhong;
import backend.backend.model.KhachHang;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DatPhongMapper {

    @Mapping(source = "khachHang", target = "maKH", qualifiedByName = "khachHangId")
    @Mapping(source = "khachHang", target = "tenKH", qualifiedByName = "khachHangName")
    @Mapping(source = "phong.id", target = "maPhong")
    @Mapping(source = "phong.tenPhong", target = "tenPhong")
    DatPhongResponse toDatPhongResponse(DatPhong datPhong);

    @Named("khachHangId")
    default Integer khachHangId(KhachHang khachHang) {
        return khachHang != null ? khachHang.getMaKH() : null;
    }

    @Named("khachHangName")
    default String khachHangName(KhachHang khachHang) {
        return khachHang != null ? khachHang.getHoTen() : null;
    }
}
