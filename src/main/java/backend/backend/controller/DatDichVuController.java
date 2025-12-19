package backend.backend.controller;

import backend.backend.dto.request.DatDichVuRequest;
import backend.backend.dto.response.ApiResponse;
import backend.backend.dto.response.DatDichVuResponse;
import backend.backend.dto.response.TaiKhoanResponse;
import backend.backend.service.DatDichVuService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/bookservice")
public class DatDichVuController {
    @Autowired
    private DatDichVuService datDichVuService;
    @GetMapping
    ApiResponse<List<DatDichVuResponse>> getAllDatDV() {
        return ApiResponse.<List<DatDichVuResponse>>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datDichVuService.getAllDatDichVu())
                .build();
    }
    @GetMapping("/{id}")
    ApiResponse<DatDichVuResponse> getDatDV(@PathVariable Integer id) {
        try {
            return ApiResponse.<DatDichVuResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .result(datDichVuService.getDatDichVu(id))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<DatDichVuResponse>builder()
                    .status(e.getStatusCode().value())
                    .message(e.getReason())
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }
    @PostMapping
    ApiResponse<DatDichVuResponse> Create(@Valid  @RequestBody DatDichVuRequest request, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            return ApiResponse.<DatDichVuResponse>builder()
                    .status(HttpStatus.BAD_REQUEST.value())
                    .time(LocalDateTime.now())
                    .message(errorMessages.toString())
                    .result(null)
                    .build();
        }
        try {
            // ✅ Validate bằng StringBuilder trong service
            return ApiResponse.<DatDichVuResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .result(datDichVuService.Create(request))
                    .build();
        } catch (RuntimeException e) {
            return ApiResponse.<DatDichVuResponse>builder()
                    .status(HttpStatus.BAD_REQUEST.value())
                    .message(e.getMessage())
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }
    @DeleteMapping
    ApiResponse<String> deleteByMaDVAndMaDP(@RequestParam Integer maDV, @RequestParam Integer maDP) {
        try {
            datDichVuService.deleteByMaDVAndMaDP(maDV, maDP);
            return ApiResponse.<String>builder()
                    .status(HttpStatus.OK.value())
                    .message("Xóa đặt dịch vụ thành công với mã DV: " + maDV + " và mã ĐP: " + maDP)
                    .time(LocalDateTime.now())
                    .result("Success")
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<String>builder()
                    .status(e.getStatusCode().value())
                    .message(e.getReason())
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }

}
