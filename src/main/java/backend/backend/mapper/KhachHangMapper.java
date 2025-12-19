package backend.backend.mapper;

import backend.backend.dto.request.KHCreateRequestByMaTK;
import backend.backend.dto.response.KhachHangResponse;
import backend.backend.model.KhachHang;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface KhachHangMapper {
    KhachHangResponse toKhachHangResponse(KhachHang khachHang);
    KhachHang toCreate(KHCreateRequestByMaTK request);
}
