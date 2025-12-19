package backend.backend.model;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "dichvu")
public class DichVu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "madv")
    private Integer maDV;

    @Column(name = "tendv", length = 255)
     String tenDV;

    @Column(name = "gia", nullable = false, precision = 18, scale = 2)
     BigDecimal gia;

    @Column(name = "mota", columnDefinition = "nvarchar(max)")
     String moTa;

    @ManyToOne
    @JoinColumn(name = "MaKS", nullable = false)
    KhachSan khachSan;
}
