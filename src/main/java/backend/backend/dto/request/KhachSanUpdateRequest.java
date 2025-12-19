package backend.backend.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class KhachSanUpdateRequest {
    String name;
    String diaChi;
    String moTa;
    String sdt;
}
