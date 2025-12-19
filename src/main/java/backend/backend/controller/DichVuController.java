package backend.backend.controller;

import backend.backend.dto.request.DichVuCreateRequest;
import backend.backend.dto.request.DichVuUpdateRequest;
import backend.backend.dto.response.ApiResponse;
import backend.backend.dto.response.DichVuResponse;
import backend.backend.dto.response.PaginationResponse;
import backend.backend.dto.response.PhongResponse;
import backend.backend.service.DichVuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/services")
public class DichVuController {
    @Autowired
    private DichVuService dichvuService;

    @GetMapping
    ApiResponse<PaginationResponse<DichVuResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        Pageable pageable = PageRequest.of(page, size);
        return ApiResponse.<PaginationResponse<DichVuResponse>>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(dichvuService.getAllDichvu(pageable))
                .build();
    }
    @GetMapping("/{id}")
    ApiResponse<DichVuResponse> getDichvu(@PathVariable Integer id){
        try {
            return ApiResponse.<DichVuResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .result(dichvuService.getDichvu(id))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<DichVuResponse>builder()
                    .status(e.getStatusCode().value())
                    .message(e.getReason())
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }
    @PostMapping
    ApiResponse<DichVuResponse> Create(@RequestBody DichVuCreateRequest request){
        return ApiResponse.<DichVuResponse>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .result(dichvuService.create(request))
                .build();
    }
    @PutMapping("/{id}")
    ApiResponse<DichVuResponse> Update(@PathVariable Integer id,@RequestBody DichVuUpdateRequest request) {
        try {
            return ApiResponse.<DichVuResponse>builder()
                    .status(HttpStatus.OK.value())
                    .message("Cập nhật phòng thành công")
                    .time(LocalDateTime.now())
                    .result(dichvuService.update(id,request))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<DichVuResponse>builder()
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
                .message(dichvuService.delete(id))
                .time(LocalDateTime.now())
                .result("Dịch vụ có mã " + id + " đã bị xóa.")
                .build();
    }
}
