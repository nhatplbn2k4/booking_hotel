package backend.backend.controller;

import backend.backend.dto.request.KHCreateRequestByMaTK;
import backend.backend.dto.response.ApiResponse;
import backend.backend.dto.response.KhachHangResponse;
import backend.backend.dto.response.PhongResponse;
import backend.backend.service.KhachHangService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@RestController
@Slf4j
@RequestMapping("/customers")
public class KhachhangController {
    @Autowired
    KhachHangService khachHangService;
    @GetMapping("byMaTK/{matk}")
    ApiResponse<KhachHangResponse> getkh(@PathVariable Integer matk) {
        try {
            return ApiResponse.<KhachHangResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .result(khachHangService.getkh(matk))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<KhachHangResponse>builder()
                    .status(e.getStatusCode().value())  // 404
                    .message(e.getReason())  // "Không tìm thấy phòng với ID: X"
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }
    @GetMapping("/byMaKH/{makh}")
    ApiResponse<KhachHangResponse> getkh_makh(@PathVariable Integer makh) {
        try {
            return ApiResponse.<KhachHangResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .result(khachHangService.getkh_MaKH(makh))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<KhachHangResponse>builder()
                    .status(e.getStatusCode().value())  // 404
                    .message(e.getReason())  // "Không tìm thấy phòng với ID: X"
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }
    @PostMapping
    ApiResponse<KhachHangResponse> Create(@RequestBody KHCreateRequestByMaTK request) {
        try {
            return ApiResponse.<KhachHangResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .message("Thêm khách hàng thành công")
                    .result(khachHangService.create(request))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<KhachHangResponse>builder()
                    .status(e.getStatusCode().value())  // 404
                    .message(e.getReason())  // "Không tìm thấy phòng với ID: X"
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }

}
