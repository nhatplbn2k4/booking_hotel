package backend.backend.repository;

import backend.backend.model.DatPhong;
import backend.backend.model.Phong;
import backend.backend.model.ThanhToan;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ThanhToanRepository extends JpaRepository<ThanhToan, Integer> {
    @Query("SELECT " +
            "CAST(t.thoiGian AS DATE) as date, " +
            "SUM(t.tongTien) as totalRevenue " +
            "FROM ThanhToan t " +
            "WHERE t.trangThai = 'COMPLETED' " +
            "GROUP BY CAST(t.thoiGian AS DATE) " +
            "ORDER BY date")
    List<Object[]> getDailyRevenue();

    @Query("SELECT " +
            "DATEPART(YEAR, t.thoiGian) as year, " +
            "DATEPART(WEEK, t.thoiGian) as week, " +
            "SUM(t.tongTien) as totalRevenue " +
            "FROM ThanhToan t " +
            "WHERE t.trangThai = 'COMPLETED' " +
            "GROUP BY DATEPART(YEAR, t.thoiGian), DATEPART(WEEK, t.thoiGian) " +
            "ORDER BY year, week")
    List<Object[]> getWeeklyRevenue();

    @Query("SELECT " +
            "DATEPART(YEAR, t.thoiGian) as year, " +
            "DATEPART(MONTH, t.thoiGian) as month, " +
            "SUM(t.tongTien) as totalRevenue " +
            "FROM ThanhToan t " +
            "WHERE t.trangThai = 'COMPLETED' " +
            "GROUP BY DATEPART(YEAR, t.thoiGian), DATEPART(MONTH, t.thoiGian) " +
            "ORDER BY year, month")

    List<Object[]> getMonthlyRevenue();


    // Query to analyze room performance and bookings
    @Query(value = "SELECT " +
            "p.maphong AS roomId, " +
            "p.tenphong AS roomName, " +
            "COUNT(DISTINCT dp.madp) AS totalBookings, " +
            "COALESCE(SUM(tt.tongtien), 0) AS totalRevenue, " +
            "CAST(AVG(DATEDIFF(DAY, dp.ngayden, dp.ngaydi)) AS FLOAT) AS averageStay " +
            "FROM datphong dp " +
            "JOIN phong p ON dp.maphong = p.maphong " +
            "LEFT JOIN thanhtoan tt ON tt.madp = dp.madp " +
            "WHERE dp.trangthai = :completedStatus " +
            "GROUP BY p.maphong, p.tenphong " +
            "ORDER BY totalRevenue DESC",
            nativeQuery = true)
    List<Object[]> analyzeRoomPerformance(String completedStatus);


    Optional<ThanhToan> findByDatPhong(DatPhong datPhong);
    @Transactional
    @Modifying
    @Query("DELETE FROM ThanhToan t WHERE t.datPhong.maDP = :maDP")
    void deleteByMaDP(@Param("maDP") Integer maDP);
}
