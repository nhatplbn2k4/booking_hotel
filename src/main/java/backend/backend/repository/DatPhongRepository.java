package backend.backend.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import backend.backend.enums.TrangThaiDatPhong;
import backend.backend.model.DatPhong;
import backend.backend.model.KhachHang;

@Repository
public interface DatPhongRepository extends JpaRepository<DatPhong,Integer> {
    Page<DatPhong> findByTrangThai(TrangThaiDatPhong trangThai, Pageable pageable);
    Page<DatPhong> findByKhachHang(KhachHang khachHang, Pageable pageable);
    List<DatPhong> findByKhachHangAndTrangThai(KhachHang khachHang, TrangThaiDatPhong trangThai);
    
    // Tìm đặt phòng theo trạng thái và ngày đặt trước một thời điểm cụ thể
    List<DatPhong> findByTrangThaiAndNgayDatBefore(TrangThaiDatPhong trangThai, LocalDateTime ngayDat);

    @Query("SELECT dp FROM DatPhong dp WHERE dp.phong.id = :roomId " +
            "AND ((dp.ngayDen <= :checkOut AND dp.ngayDi >= :checkIn) " +
            "AND dp.trangThai NOT IN ('CANCELLED','CHECKED_OUT'))")
    List<DatPhong> findByPhongIdAndDateRange(
            @Param("roomId") Integer roomId,
            @Param("checkIn") LocalDateTime checkIn,
            @Param("checkOut") LocalDateTime checkOut
    );

    @Query("SELECT dp FROM DatPhong dp WHERE dp.phong.id = :roomId ORDER BY dp.ngayDen")
    List<DatPhong> findByPhongId(@Param("roomId") Integer roomId);

}
