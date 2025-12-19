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
@Table(name = "khachsan")
public class KhachSan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maks")
    private Integer maKS;

    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @Column(name = "diachi", columnDefinition = "nvarchar(max)", nullable = false)
    private String diaChi;

    @Column(name = "mota", columnDefinition = "nvarchar(max)")
    private String moTa;

    @Column(name = "sdt", length = 15)
    private String sdt;

}
