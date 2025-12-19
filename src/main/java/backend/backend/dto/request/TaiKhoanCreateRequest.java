package backend.backend.dto.request;

import backend.backend.enums.ProviderTaiKhoan;
import backend.backend.enums.RoleTaiKhoan;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TaiKhoanCreateRequest {

    String email;

    String username;

    String password;
    String sdt;
    RoleTaiKhoan role;
    ProviderTaiKhoan provider;
    String providerId;
}
