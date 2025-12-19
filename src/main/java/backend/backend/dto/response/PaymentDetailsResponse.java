package backend.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class PaymentDetailsResponse {
    Integer maDatPhong;
    String phongInfo;
    BigDecimal giaPhong;
    long soNgayThue;
    BigDecimal tongTienPhong;
    List<DatDichVuResponse> dichVuList;
    BigDecimal tongTienDichVu;
    BigDecimal tongTienThanhToan;
}
