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
@Table(name = "datdichvu")
public class DatDichVu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maddv")
     Integer maDDV;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "madv", nullable = false)
     DichVu dichVu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "madp", nullable = false)
    DatPhong datPhong;

    @Column(name = "soluong", nullable = false)
    Integer soLuong;

    @Column(name = "thoigiandat", nullable = false)
    LocalDateTime thoiGianDat;
}
