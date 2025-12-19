package backend.backend.dto.response;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import backend.backend.enums.TrangThaiDatPhong;
import backend.backend.model.DatPhong;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DatPhongResponse {
    Integer maDP;
    Integer maKH;
    String tenKH;
    String email;
    String soDienThoai;
    Integer maPhong;
    String tenPhong;
    LocalDateTime ngayDat;
    LocalDateTime ngayDen;
    LocalDateTime ngayDi;
    TrangThaiDatPhong trangThai;

    public static DatPhongResponse from(DatPhong datPhong) {
        DatPhongResponse.DatPhongResponseBuilder builder = DatPhongResponse.builder()
                .maDP(datPhong.getMaDP())
                .maPhong(datPhong.getPhong().getId())
                .tenPhong(datPhong.getPhong().getTenPhong())
                .ngayDat(datPhong.getNgayDat())
                .ngayDen(datPhong.getNgayDen())
                .ngayDi(datPhong.getNgayDi())
                .trangThai(datPhong.getTrangThai());
        
        // Kiểm tra nếu khachHang không null mới lấy thông tin
        if (datPhong.getKhachHang() != null) {
            builder.maKH(datPhong.getKhachHang().getMaKH())
                   .tenKH(datPhong.getKhachHang().getHoTen())
                    .email(datPhong.getKhachHang().getEmail())
                    .soDienThoai(datPhong.getKhachHang().getSdt());
        }
        
        return builder.build();
    }
}
