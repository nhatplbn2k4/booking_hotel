package backend.backend.dto.response;

import backend.backend.enums.RoomStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PhongResponse {

    Integer id;
    String tenPhong;
    String loaiPhong;
    BigDecimal gia;
    RoomStatus tinhTrang;
    String tienNghiDiKem;
    String moTa;
    Integer maKS;
    List<String> anhPhong;
}
