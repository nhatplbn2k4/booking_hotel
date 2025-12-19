package backend.backend.controller;
import backend.backend.auth.CustomUserPrincipal;
import backend.backend.model.TaiKhoan;
import backend.backend.repository.TaiKhoanRepository;

import backend.backend.service.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtTokenUtil jwtTokenUtil;
    private final TaiKhoanRepository taiKhoanRepository;

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(@AuthenticationPrincipal CustomUserPrincipal principal) {
        TaiKhoan user = taiKhoanRepository.findByUsername(principal.getName()).orElse(null);
        String token = jwtTokenUtil.generateToken(user);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);
        return response;
    }
}
