package backend.backend.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import backend.backend.dto.request.KhachHangCreateRequest;
import backend.backend.dto.response.ApiResponse;
import backend.backend.dto.response.DatDichVuResponse;
import backend.backend.dto.response.DatPhongResponse;
import backend.backend.dto.response.PaginationResponse;
import backend.backend.enums.TrangThaiDatPhong;
import backend.backend.model.DatDichVu;
import backend.backend.model.DatPhong;
import backend.backend.service.DatPhongService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Slf4j
@RequestMapping("/bookings")
public class DatPhongController {

    @Autowired
    DatPhongService datPhongService;


    @PutMapping("/bookings/{bookingId}/customer/{customerId}")
    public ApiResponse<DatPhongResponse> linkCustomerToBooking(
            @PathVariable Integer bookingId,
            @PathVariable Integer customerId) {
        try {
            return ApiResponse.<DatPhongResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .message("Liên kết khách hàng với đặt phòng thành công")
                    .result(datPhongService.linkCustomerToBooking(bookingId, customerId))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<DatPhongResponse>builder()
                    .status(e.getStatusCode().value())
                    .message(e.getReason())
                    .time(LocalDateTime.now())
                    .result(null)
                    .build();
        }
    }

    // Tạo đặt phòng tạm thời không cần thông tin khách hàng
    @PostMapping("/temporary")
    public ApiResponse<DatPhongResponse> createTemporaryBooking(
            @RequestParam Integer roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime checkOut) {
        
        DatPhong booking = datPhongService.createTemporaryBooking(roomId, checkIn, checkOut);
        DatPhongResponse response = DatPhongResponse.from(booking);
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .result(response)
                .build();
    }

    // Cập nhật thông tin khách hàng cho đặt phòng đã tạo
    @PutMapping("/{bookingId}/customer-info")
    public ApiResponse<DatPhongResponse> updateBookingCustomerInfo(
            @PathVariable Integer bookingId,
            @RequestBody KhachHangCreateRequest khachHangInfo) {
        
        DatPhong booking = datPhongService.updateBookingCustomerInfo(bookingId, khachHangInfo);
        DatPhongResponse response = DatPhongResponse.from(booking);
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(response)
                .build();
    }

    @PostMapping("/{bookingId}/finalize")
    public ApiResponse<DatPhongResponse> finalizeBooking(@PathVariable Integer bookingId) {
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.finalizeBooking(bookingId))
                .build();
    }

    //dat phong
    @PostMapping
    ApiResponse<DatPhongResponse> bookRoom(
            @RequestParam Integer roomId,
            @RequestParam Integer customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime checkOut) {

        DatPhong booking = datPhongService.bookRoom(roomId, customerId, checkIn, checkOut);
        DatPhongResponse response = DatPhongResponse.from(booking);
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .result(response)
                .build();
    }

    //them dich vụ cho 1 booking
    @PostMapping("/{bookingId}/services")
    public ApiResponse<DatDichVuResponse> addServiceToBooking(
            @PathVariable Integer bookingId,
            @RequestParam Integer serviceId,
            @RequestParam Integer quantity) {

        DatDichVu serviceBooking = datPhongService.addServiceToBooking(bookingId, serviceId, quantity);
        DatDichVuResponse response = DatDichVuResponse.convertToDTO(serviceBooking);
        return ApiResponse.<DatDichVuResponse>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .result(response)
                .build();
    }

    //them nhieu dich vu 1 luc
    @PostMapping("/{bookingId}/services/batch")
    public ApiResponse<List<DatDichVuResponse>> addMultipleServicesToBooking(
            @PathVariable Integer bookingId,
            @RequestBody Map<Integer, Integer> serviceQuantities) {

        List<DatDichVu> serviceBookings = datPhongService.addMultipleServicesToBooking(bookingId, serviceQuantities);
        List<DatDichVuResponse> responses = serviceBookings.stream().map(DatDichVuResponse::convertToDTO).toList();
        return ApiResponse.<List<DatDichVuResponse>>builder()
                .status(HttpStatus.CREATED.value())
                .time(LocalDateTime.now())
                .result(responses)
                .build();
    }

    //lay tat ca booking
    @GetMapping
    public ApiResponse<PaginationResponse<DatPhongResponse>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ApiResponse.<PaginationResponse<DatPhongResponse>>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.getAllBookings(pageable))
                .build();
    }

    //lay booking theo id
    @GetMapping("/{maDP}")
    public ApiResponse<DatPhongResponse> getBookingById(@PathVariable Integer maDP){
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.getBookingById(maDP))
                .build();
    }

    @GetMapping("/{maDP}/success")
    public ApiResponse<DatPhongResponse> getBookingById2(@PathVariable Integer maDP){
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.getBookingById2(maDP))
                .build();
    }

    //lay booking theo trang thai
    @GetMapping("/status")
    public ApiResponse<PaginationResponse<DatPhongResponse>> getBookingsByStatus(
            @RequestParam  TrangThaiDatPhong trangThai,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ApiResponse.<PaginationResponse<DatPhongResponse>>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.getBookingsByStatus(trangThai, pageable))
                .build();
    }

    //lay booking theo khach hang
    @GetMapping("/customer")
    public ApiResponse<PaginationResponse<DatPhongResponse>> getCustomerBookingHistory(
            @RequestParam Integer maKH,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ApiResponse.<PaginationResponse<DatPhongResponse>>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.getCustomerBookingHistory(maKH, pageable))
                .build();
    }

    //lay booking theo phong
    @PutMapping("/{maDP}/confirm")
    public ApiResponse<DatPhongResponse> confirmBooking(
            @PathVariable Integer maDP){
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.confirmBooking(maDP))
                .build();
    }

    //xac nhan booking
    @PutMapping("/{maDP}/cancel")
    public ApiResponse<DatPhongResponse> cancelBooking(
            @PathVariable Integer maDP){
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.cancelBooking(maDP))
                .build();
    }

    //checkin booking
    @PutMapping("/{maDP}/checkin/{maGD}")
    public ApiResponse<DatPhongResponse> checkInBooking(
            @PathVariable Integer maDP,
            @PathVariable String maGD){
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.checkInBooking(maDP, maGD))
                .build();
    }

    //checkout booking
    @PutMapping("/{maDP}/checkout")
    public ApiResponse<DatPhongResponse> checkOutBooking(
            @PathVariable Integer maDP){
        return ApiResponse.<DatPhongResponse>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(datPhongService.checkOutBooking(maDP))
                .build();
    }
    // Delete booking
    @DeleteMapping("/{maDP}")
    public ApiResponse<Void> deleteBooking(@PathVariable Integer maDP) {
        datPhongService.deleteBooking(maDP);
        return ApiResponse.<Void>builder()
                .status(HttpStatus.OK.value())
                .message("Xoá đặt phòng thành công")
                .time(LocalDateTime.now())
                .build();
    }
}
