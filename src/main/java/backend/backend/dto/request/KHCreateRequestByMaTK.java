package backend.backend.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class KHCreateRequestByMaTK {
    String hoTen;
    LocalDate ngaySinh;
    String gioiTinh;
    String email;
    String sdt;
    Integer MaTK;
}
