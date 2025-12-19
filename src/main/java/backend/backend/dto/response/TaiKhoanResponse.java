package backend.backend.dto.response;

import backend.backend.enums.ProviderTaiKhoan;
import backend.backend.enums.RoleTaiKhoan;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.configuration.SpringDocSecurityOAuth2EndpointUtils;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TaiKhoanResponse {
    Integer maTK;
    String email;
    String username;
    String password;
    String sdt;
    RoleTaiKhoan role;
    ProviderTaiKhoan provider;
    String providerId;
    String redirectUrl;
    private String token;
}
