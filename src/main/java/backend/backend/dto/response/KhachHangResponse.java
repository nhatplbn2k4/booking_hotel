package backend.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KhachHangResponse {
    Integer maKH;
    String hoTen;
    LocalDate ngaySinh;
    String gioiTinh;
    String email;
    String sdt;
    Integer maTK;
}
