package backend.backend.auth;

import backend.backend.model.TaiKhoan;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class CustomUserPrincipal implements OAuth2User {
    private final TaiKhoan taiKhoan;
    private final Map<String, Object> attributes;
    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + taiKhoan.getRole().name()));
    }

    @Override
    public String getName() {
        return taiKhoan.getUsername();
    }
    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

}