package backend.backend.controller;

import backend.backend.dto.request.PhongCreateRequest;
import backend.backend.dto.request.PhongUpdateRequest;
import backend.backend.dto.response.*;
import backend.backend.model.Phong;
import backend.backend.service.PhongService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@Slf4j
@RequestMapping("/rooms")
public class PhongController {
    @Autowired
    PhongService phongService;

    // API tìm kiếm phòng
    @GetMapping("/search")
    public ResponseEntity<List<PhongResponse>> searchRooms(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime checkOut,
            @RequestParam(required = false) String roomType) {

        List<PhongResponse> availableRooms = phongService.searchRoomsByDateAndType(checkIn, checkOut, roomType);
        return ResponseEntity.ok(availableRooms);
    }
    @GetMapping("/typeroom")
    public ResponseEntity<List<PhongResponse>> typeroom() {
        return ResponseEntity.ok(phongService.getRepresentativeRoomsByType());
    }

    // API đặt phòng
    @GetMapping("/{roomId}/details")
    public ResponseEntity<Map<String, Object>> getRoomDetails(@PathVariable Integer roomId) {
        Map<String, Object> roomDetails = phongService.getRoomDetailsWithService(roomId);
        return ResponseEntity.ok(roomDetails);
    }
    @GetMapping
    public ApiResponse<PaginationResponse<PhongResponse>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ApiResponse.<PaginationResponse<PhongResponse>>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(phongService.getAllPhong(pageable))
                .build();
    }
    @PostMapping
    ApiResponse<PhongResponse> create(@RequestBody PhongCreateRequest request){
        return ApiResponse.<PhongResponse>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .result(phongService.create(request))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<PhongResponse> getphong(@PathVariable Integer id) {
        try {
            return ApiResponse.<PhongResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .result(phongService.getPhong(id))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<PhongResponse>builder()
                    .status(e.getStatusCode().value())  // 404
                    .message(e.getReason())  // "Không tìm thấy phòng với ID: X"
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }

    @PutMapping("/{id}")
    ApiResponse<PhongResponse> Update(@PathVariable Integer id,@RequestBody PhongUpdateRequest request){
        try {
            return ApiResponse.<PhongResponse>builder()
                    .status(HttpStatus.OK.value())
                    .message("Cập nhật phòng thành công")
                    .time(LocalDateTime.now())
                    .result(phongService.update(id, request))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<PhongResponse>builder()
                    .status(e.getStatusCode().value())  // 404
                    .message(e.getReason())  // "Không tìm thấy phòng với ID: X"
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }

    @DeleteMapping("/{id}")
    ApiResponse<String> Delete(@PathVariable Integer id) {
        return ApiResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .message(phongService.delete(id))
                .time(LocalDateTime.now())
                .result("Phòng có ID " + id + " đã bị xóa.")
                .build();
    }

    @GetMapping("/{roomId}/bookings")
    @Operation(summary = "Get all bookings for a specific room")
    public ResponseEntity<RoomBookingResponse> getRoomBookings(
            @PathVariable Integer roomId) {

        RoomBookingResponse response = phongService.getRoomBookingsById(roomId);
        return ResponseEntity.ok(response);
    }

}
