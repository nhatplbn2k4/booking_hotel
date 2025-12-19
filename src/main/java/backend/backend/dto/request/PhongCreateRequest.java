package backend.backend.dto.request;

import backend.backend.enums.RoomStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhongCreateRequest {

    String tenPhong;
    String loaiPhong;
    BigDecimal gia;
    RoomStatus tinhTrang;
    String tienNghiDiKem;
    String moTa;
    Integer maKS;
}
