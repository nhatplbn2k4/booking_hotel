package backend.backend.controller;

import backend.backend.dto.request.AnhPhongCreateRequest;
import backend.backend.dto.response.AnhPhongResponse;
import backend.backend.dto.response.ApiResponse;
import backend.backend.service.AnhPhongService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/room-images")
public class AnhPhongController {
    @Autowired
    private AnhPhongService anhPhongService;
    @GetMapping
    public ApiResponse<List<AnhPhongResponse>> GetAll() {
        return ApiResponse.<List<AnhPhongResponse>>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(anhPhongService.GetAll())
                .build();
    }
    @GetMapping("/{id}")
    public ApiResponse<AnhPhongResponse> GetAnh(@PathVariable Integer id) {
        try {
            return ApiResponse.<AnhPhongResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .result(anhPhongService.GetAnh(id))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<AnhPhongResponse>builder()
                    .status(e.getStatusCode().value())
                    .time(LocalDateTime.now())
                    .message(e.getReason())
                    .result(null)
                    .build();
        }
    }
    @PostMapping
    public ApiResponse<AnhPhongResponse> Create(@RequestBody AnhPhongCreateRequest request) {
        return ApiResponse.<AnhPhongResponse>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .message("Thêm ảnh thành công")
                .result(anhPhongService.create(request))
                .build();
    }
    @DeleteMapping("/{maPhong}")
    public ApiResponse<String> delete(@PathVariable Integer maPhong) {
        return ApiResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .message(anhPhongService.delete(maPhong))
                .result("Ảnh phòng vụ có mã phòng " + maPhong + " đã bị xóa.")
                .build();
    }

}
