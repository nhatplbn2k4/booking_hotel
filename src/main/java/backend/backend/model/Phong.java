package backend.backend.model;

import backend.backend.enums.RoomStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.configuration.SpringDocSecurityOAuth2EndpointUtils;

import java.math.BigDecimal;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "phong")
public class Phong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maphong")
    Integer id;

    @Column(name = "tenphong", nullable = false, length = 100)
    String tenPhong;

    @Column(name = "loaiphong", nullable = false, length = 100)
    String loaiPhong;

    @Column(name = "gia", nullable = false, precision = 10, scale = 2)
    BigDecimal gia;

    @Enumerated(EnumType.STRING)
    @Column(name = "tinhtrang", nullable = false, length = 50)
    RoomStatus tinhTrang;

    @Column(name = "tiennghidikem", nullable = false)
    String tienNghiDiKem;

    @Column(name = "mota", nullable = false)
    String moTa;

    @ManyToOne
    @JoinColumn(name = "MaKS", nullable = false)
    KhachSan khachSan;

}
