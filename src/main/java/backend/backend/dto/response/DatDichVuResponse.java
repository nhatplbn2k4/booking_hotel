package backend.backend.dto.response;

import backend.backend.model.DatDichVu;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DatDichVuResponse {
    Integer maDDV;
    Integer maBooking;
    Integer maDv;
    String tenDv;
    BigDecimal gia;
    BigDecimal thanhTien;
    Integer soLuong;
    LocalDateTime thoiGianDat;

    public static DatDichVuResponse convertToDTO(DatDichVu dichVu){
        return DatDichVuResponse.builder()
                .maDDV(dichVu.getMaDDV())
                .maBooking(dichVu.getDatPhong().getMaDP())
                .maDv(dichVu.getDichVu().getMaDV())
                .tenDv(dichVu.getDichVu().getTenDV())
                .gia(dichVu.getDichVu().getGia())
                .thanhTien(dichVu.getDichVu().getGia().multiply(BigDecimal.valueOf(dichVu.getSoLuong())))
                .soLuong(dichVu.getSoLuong())
                .thoiGianDat(dichVu.getThoiGianDat())
                .build();
    }
}
