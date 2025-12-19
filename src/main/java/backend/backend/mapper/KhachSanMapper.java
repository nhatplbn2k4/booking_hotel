package backend.backend.mapper;

import backend.backend.dto.request.KhachSanCreateRequest;
import backend.backend.dto.request.KhachSanUpdateRequest;
import backend.backend.dto.response.KhachSanResponse;
import backend.backend.model.KhachSan;
import backend.backend.repository.KhachSanRepository;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface KhachSanMapper {
    KhachSanResponse toKhachSanResponse(KhachSan khachSan);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    KhachSan toUpdateKS(KhachSanUpdateRequest request,@MappingTarget KhachSan khachSan);
    KhachSan toCreate(KhachSanCreateRequest request);

}
