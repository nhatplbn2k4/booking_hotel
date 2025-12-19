package backend.backend.controller;

import backend.backend.dto.request.KhachSanCreateRequest;
import backend.backend.dto.request.KhachSanUpdateRequest;
import backend.backend.dto.response.ApiResponse;
import backend.backend.dto.response.KhachSanResponse;
import backend.backend.service.KhachSanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static java.util.stream.DoubleStream.builder;

@RestController
@Slf4j
@RequestMapping("/hotels")
public class KhachSanController {
    @Autowired
    private KhachSanService khachSanService;
    @GetMapping
    ApiResponse<List<KhachSanResponse>> getAll() {
        return ApiResponse.<List<KhachSanResponse>>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(khachSanService.getAllks())
                .build();
    }
    @PostMapping
    ApiResponse<KhachSanResponse> Create(@RequestBody KhachSanCreateRequest request) {
        return ApiResponse.<KhachSanResponse>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .result(khachSanService.Create(request))
                .build();
    }
    @PutMapping("/{id}")
    ApiResponse<KhachSanResponse> Update(@PathVariable Integer id, @RequestBody KhachSanUpdateRequest request) {
        try {
            return  ApiResponse.<KhachSanResponse>builder()
                    .status(HttpStatus.OK.value())
                    .message("Cập nhật khách sạn thành công")
                    .time(LocalDateTime.now())
                    .result(khachSanService.Update(id,request))
                    .build();
        } catch (ResponseStatusException e) {
            return  ApiResponse.<KhachSanResponse>builder()
                    .status(e.getStatusCode().value())
                    .message(e.getReason())
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }
    @DeleteMapping("/{id}")
    ApiResponse<String> Delete(@PathVariable Integer id) {
        return ApiResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .message(khachSanService.Delete(id))
                .time(LocalDateTime.now())
                .result("Phòng có ID " + id + " đã bị xóa.")
                .build();
    }

}
