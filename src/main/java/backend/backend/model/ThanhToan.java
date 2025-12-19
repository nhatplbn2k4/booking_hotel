package backend.backend.model;

import backend.backend.enums.TrangThaiThanhToan;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "thanhtoan")
public class ThanhToan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "matt")
     Integer maTT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "madp", nullable = false)
     DatPhong datPhong;

    @Column(name = "tongtien", nullable = false, precision = 18, scale = 2)
     BigDecimal tongTien;

    @Column(name = "hinhthuc", length = 255, nullable = false)
     String hinhThuc;

    @Column(name = "trangthai", length = 100, nullable = false)
    @Enumerated(EnumType.STRING)
    TrangThaiThanhToan trangThai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manv")
     NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "makh")
     KhachHang khachHang;

    @Column(name = "thoigian", nullable = false)
     LocalDateTime thoiGian;

    @Column(name = "transaction_id", length = 255)
     String transactionId;

    @Column(name = "payment_id", length = 255)
    String paymentId;

    @Column(name = "ghichu", length = 500)
    String ghiChu;

    @Column(name = "return_url", length = 255)
    String returnUrl;

}
