package backend.backend.model;

import java.time.LocalDateTime;

import backend.backend.enums.TrangThaiDatPhong;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "datphong")
public class DatPhong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "madp")
    Integer maDP;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "makh", nullable = true)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maphong", nullable = false)
    Phong phong;

    @Column(name = "ngaydat", nullable = false)
    LocalDateTime ngayDat;

    @Column(name = "ngayden", nullable = false)
    LocalDateTime ngayDen;

    @Column(name = "ngaydi", nullable = false)
    LocalDateTime ngayDi;

    @Column(name = "trangthai", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    TrangThaiDatPhong trangThai;
}
