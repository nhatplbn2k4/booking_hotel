package backend.backend.auth;
import backend.backend.enums.ProviderTaiKhoan;
import backend.backend.enums.RoleTaiKhoan;
import backend.backend.model.TaiKhoan;
import backend.backend.repository.TaiKhoanRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import java.util.Map;
@Component
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    private final TaiKhoanRepository taiKhoanRepository;

    public CustomOAuth2UserService(TaiKhoanRepository taiKhoanRepository) {
        this.taiKhoanRepository = taiKhoanRepository;
    }
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        Map<String, Object> attributes = oAuth2User.getAttributes();

        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String facebookId = (String) attributes.get("id");

        TaiKhoan taiKhoan = taiKhoanRepository.findByEmail(email)
                .orElseGet(() -> {
                    TaiKhoan newUser = new TaiKhoan();
                    newUser.setEmail(email);
                    newUser.setUsername(name);
                    newUser.setProvider(ProviderTaiKhoan.FACEBOOK);
                    newUser.setProviderId(facebookId);
                    newUser.setRole(RoleTaiKhoan.GUEST);
                    return taiKhoanRepository.save(newUser);
                });

        return new CustomUserPrincipal(taiKhoan, attributes);
    }
}
