package backend.backend.controller;

import backend.backend.dto.response.ApiResponse;
import backend.backend.dto.response.RevenueReport;
import backend.backend.dto.response.RoomPerformanceSummary;
import backend.backend.enums.ReportType;
import backend.backend.service.RevenueAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/revenue")
public class RevenueAnalysisController {

    @Autowired
    RevenueAnalysisService revenueAnalysisService;

    // Lấy báo cáo doanh thu theo ngày, tháng, năm
    @GetMapping("/report/{type}")
    public ApiResponse<RevenueReport> getRevenueReport(
            @PathVariable(required = false) ReportType type
    ) {

        if (type == null) {
            type = ReportType.MONTHLY;
        }
        return ApiResponse.<RevenueReport>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(revenueAnalysisService.generateRevenueReport(type))
                .build();
    }

    // Lấy báo cáo đặt phòng
    @GetMapping("/room-performance")
    public ApiResponse<RoomPerformanceSummary> getRoomPerformance() {
        return ApiResponse.<RoomPerformanceSummary>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(revenueAnalysisService.getRoomPerformanceSummary())
                .build();
    }
}
