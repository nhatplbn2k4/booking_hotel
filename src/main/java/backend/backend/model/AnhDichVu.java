package backend.backend.model;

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
@Table(name = "anhdichvu")
public class AnhDichVu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maadv")
    private Integer maADV;

    // Quan hệ nhiều-1 với Phong
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "madv", nullable = false)
    private DichVu dichVu;

    @Column(name = "duongdan", nullable = false, columnDefinition = "nvarchar(max)")
    private String duongDan;
}
