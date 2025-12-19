package backend.backend.mapper;

import backend.backend.dto.request.TaiKhoanCreateRequest;
import backend.backend.dto.request.TaiKhoanUpdateRequest;
import backend.backend.dto.response.TaiKhoanResponse;
import backend.backend.model.TaiKhoan;
import backend.backend.service.TaiKhoanService;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface TaiKhoanMapper {
    TaiKhoanResponse toTaiKhoanResponse(TaiKhoan taiKhoan);
    TaiKhoan toTaiKhoan(TaiKhoanCreateRequest request);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    TaiKhoan toUpdate(TaiKhoanUpdateRequest request, @MappingTarget TaiKhoan taiKhoan);
}
