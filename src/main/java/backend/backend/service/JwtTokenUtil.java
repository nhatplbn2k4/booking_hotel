package backend.backend.service;

import backend.backend.model.TaiKhoan;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;
import java.util.Date;
@Component
public class JwtTokenUtil {

    private final String jwtSecret = "A2w3YUBs9tP+1SbIVDMQ9C1l6b+KZJRCo3/qJjfGDHE=";
    private final long jwtExpirationMs = 86400000; // 1 ngày

    public String generateToken(TaiKhoan user) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("role", user.getRole().name())
                .claim("email", user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }
}