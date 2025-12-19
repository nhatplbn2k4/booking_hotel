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
@Table(name = "anhphong")
public class AnhPhong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maap")
    private Integer maAP;

    // Quan hệ nhiều-1 với Phong
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maphong", nullable = false)
    private Phong phong;

    @Column(name = "duongdan", nullable = false, columnDefinition = "nvarchar(max)")
    private String duongDan;
}
