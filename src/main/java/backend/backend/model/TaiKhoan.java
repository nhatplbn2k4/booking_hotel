package backend.backend.model;

import backend.backend.enums.ProviderTaiKhoan;
import backend.backend.enums.RoleTaiKhoan;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "taikhoan", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username"),
        @UniqueConstraint(columnNames = "email")
})
public class TaiKhoan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "matk")
     Integer maTK;

    @Column(name = "email", length = 255, nullable = false)
     String email;

    @Column(name = "username", length = 255, nullable = false)
     String username;

    @Column(name = "password", length = 255, nullable = false)
     String password;

    @Column(name = "sdt", length = 50)
     String sdt;

    @Column(name = "role", length = 50, nullable = false)
    @Enumerated(EnumType.STRING)
     RoleTaiKhoan role;

    @Column(name = "provider", length = 50)
    @Enumerated(EnumType.STRING)
     ProviderTaiKhoan provider;

    @Column(name = "providerid", length = 255)
     String providerId;
}
