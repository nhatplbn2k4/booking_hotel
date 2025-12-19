package backend.backend.service;

import backend.backend.dto.response.RevenueData;
import backend.backend.dto.response.RevenueReport;
import backend.backend.dto.response.RoomPerformanceEntry;
import backend.backend.dto.response.RoomPerformanceSummary;
import backend.backend.enums.ReportType;
import backend.backend.enums.TrangThaiDatPhong;
import backend.backend.enums.TrangThaiThanhToan;
import backend.backend.repository.ThanhToanRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RevenueAnalysisService {

    private final ThanhToanRepository thanhToanRepository;

    public RevenueAnalysisService(ThanhToanRepository thanhToanRepository) {
        this.thanhToanRepository = thanhToanRepository;
    }

    public RevenueReport generateRevenueReport(ReportType type) {
        RevenueReport report = new RevenueReport();
        report.setReportType(type);

        List<Object[]> rawData;
        switch (type) {
            case DAILY:
                rawData = thanhToanRepository.getDailyRevenue();
                List<RevenueData> dailyRevenueData = rawData.stream()
                        .map(d -> new RevenueData(((Number) d[1]).doubleValue(), (Date) d[0]))
                        .collect(Collectors.toList());
                report.setRevenueData(dailyRevenueData);
                break;

            case WEEKLY:
                rawData = thanhToanRepository.getWeeklyRevenue();
                List<RevenueData> weeklyRevenueData = rawData.stream()
                        .map(d -> new RevenueData(((Number) d[0]).intValue(), ((Number) d[1]).intValue(), ((Number) d[2]).doubleValue(), null))
                        .collect(Collectors.toList());
                report.setRevenueData(weeklyRevenueData);
                break;

            case MONTHLY:
                rawData = thanhToanRepository.getMonthlyRevenue();
                List<RevenueData> monthlyRevenueData = rawData.stream()
                        .map(d -> new RevenueData(((Number) d[0]).intValue(), ((Number) d[1]).intValue(), ((Number) d[2]).doubleValue(), null))
                        .collect(Collectors.toList());
                report.setRevenueData(monthlyRevenueData);
                break;

            default:
                throw new IllegalArgumentException("Invalid report type: " + type);
        }

        return report;
    }

    public RoomPerformanceSummary getRoomPerformanceSummary() {
        List<Object[]> performanceData = thanhToanRepository.analyzeRoomPerformance(TrangThaiDatPhong.CONFIRMED.name());
        RoomPerformanceSummary summary = new RoomPerformanceSummary();

        for (Object[] data : performanceData) {
            RoomPerformanceEntry entry = new RoomPerformanceEntry(
                    (Integer) data[0],    // roomId
                    (String) data[1],     // roomName
                    ((Number) data[2]).longValue(),  // totalBookings
                    new BigDecimal(data[3].toString()), // totalRevenue
                    data[4] != null ? ((Number) data[4]).doubleValue() : 0.0 // averageStay
            );
            summary.addRoomPerformanceEntry(entry);
        }

        return summary;
    }
}
