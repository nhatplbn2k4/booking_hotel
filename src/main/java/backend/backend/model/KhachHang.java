package backend.backend.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "khachhang")
public class KhachHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "makh")
     Integer maKH;

    @Column(name = "hoten", length = 255, nullable = false)
     String hoTen;

    @Column(name = "ngaysinh")
     LocalDate ngaySinh;

    @Column(name = "gioitinh", length = 50)
     String gioiTinh;

    @Column(name = "email", length = 255)
     String email;

    @Column(name = "sdt", length = 50)
     String sdt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matk", nullable = false)
    TaiKhoan taiKhoan;
}
