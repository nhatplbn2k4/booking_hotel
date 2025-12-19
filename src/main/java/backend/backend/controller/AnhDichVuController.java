package backend.backend.controller;

import backend.backend.dto.request.AnhDichVuCreateRequest;
import backend.backend.dto.response.AnhDichVuResponse;
import backend.backend.dto.response.ApiResponse;
import backend.backend.service.AnhDichVuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/service-images")
public class AnhDichVuController {
    @Autowired
    AnhDichVuService anhDichVuService;
    @GetMapping
    public ApiResponse<List<AnhDichVuResponse>> GetAll(){
        return ApiResponse.<List<AnhDichVuResponse>>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .result(anhDichVuService.GetAll())
                .build();
    }
    @PostMapping
    public ApiResponse<AnhDichVuResponse> Create(@RequestBody AnhDichVuCreateRequest request) {
        return ApiResponse.<AnhDichVuResponse>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .message("Thêm ảnh thành công")
                .result(anhDichVuService.Create(request))
                .build();
    }
    @DeleteMapping("/{maDV}")
    public ApiResponse<String> Delete(@PathVariable Integer maDV) {
        return ApiResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .message(anhDichVuService.Delete(maDV))
                .result("Ảnh Dịch vụ có mã dịch vụ " + maDV + " đã bị xóa.")
                .build();
    }
}
