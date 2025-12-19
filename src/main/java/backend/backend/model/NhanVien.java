package backend.backend.model;

import backend.backend.enums.ChucVuNhanVien;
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
@Table(name = "nhanvien")
public class NhanVien {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "manv")
     Integer maNV;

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

    @Column(name = "ChucVu", length = 100)
    @Enumerated(EnumType.STRING)
     ChucVuNhanVien chucVu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maks", nullable = false)
     KhachSan khachSan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matk", nullable = false)
     TaiKhoan taiKhoan;
}
