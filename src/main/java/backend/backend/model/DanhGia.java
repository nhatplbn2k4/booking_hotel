package backend.backend.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "danhgia")
public class DanhGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "madg")
    Integer maDG;

    @Column(name = "noidung", columnDefinition = "nvarchar(max)")
     String noiDung;

    @Column(name = "thoigian")
     LocalDateTime thoiGian;

    // Quan hệ với TaiKhoan (Many-to-One)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matk")
     TaiKhoan taiKhoan;

    // Quan hệ với Phong (Many-to-One)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maphong")
     Phong phong;
}
