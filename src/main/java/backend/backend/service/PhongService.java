package backend.backend.service;

import backend.backend.dto.response.DatPhongResponse;
import backend.backend.dto.response.PaginationResponse;
import backend.backend.dto.response.RoomBookingResponse;
import backend.backend.model.AnhPhong;
import backend.backend.model.DatPhong;
import backend.backend.model.DichVu;
import backend.backend.model.Phong;
import backend.backend.repository.AnhPhongRepository;
import backend.backend.repository.DatPhongRepository;
import backend.backend.repository.DichVuRepository;
import backend.backend.repository.PhongRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import backend.backend.dto.request.PhongCreateRequest;
import backend.backend.dto.request.PhongUpdateRequest;
import backend.backend.dto.response.PhongResponse;
import backend.backend.mapper.PhongMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor

public class PhongService {
    private final PhongRepository phongRepository;
    private final DichVuRepository dichVuRepository;
    private final DatPhongRepository datPhongRepository;
    private final AnhPhongRepository anhPhongRepository;
    private final PhongMapper phongMapper;

    public PaginationResponse<PhongResponse> getAllPhong(Pageable pageable) {
        Page<Phong> page = phongRepository.findAll(pageable);
        List<PhongResponse> rooms = page.getContent()
                .stream()
                .map(phong -> {
                    PhongResponse response = phongMapper.toPhongResponse(phong);
                    List<String> images = anhPhongRepository.findByPhong_Id(phong.getId())
                            .stream()
                            .map(AnhPhong::getDuongDan)
                            .toList();
                    response.setAnhPhong(images);
                    return response;
                })
                .toList();

        // Trả về kết quả phân trang
        return PaginationResponse.<PhongResponse>builder()
                .content(rooms) // Trả về danh sách PhongResponse đã có ảnh
                .currentPage(page.getNumber() + 1) // Page index bắt đầu từ 0
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .build();
    }

    public PhongResponse create(PhongCreateRequest request) {
        System.out.println(request.getGia());
        Phong phong = phongMapper.toPhong(request);
        System.out.println(phong.getGia());
        phongRepository.save(phong);
        return phongMapper.toPhongResponse(phong);
    }

    public PhongResponse getPhong(Integer id) {
        return phongRepository.findById(id).map(phong -> {
            PhongResponse response = phongMapper.toPhongResponse(phong);
            List<String> images = anhPhongRepository.findByPhong_Id(phong.getId())
                    .stream()
                    .map(AnhPhong::getDuongDan)
                    .toList();
            response.setAnhPhong(images);
            return response;
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng với ID: " + id));
    }

    public PhongResponse update(Integer id,PhongUpdateRequest request) {
        return phongRepository.findById(id).map(phong -> {
            phongMapper.updatePhong(request, phong);
            phongRepository.save(phong);
            return phongMapper.toPhongResponse(phong);
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng với ID: " + id));
    }

    public String delete(Integer id) {
        phongRepository.deleteById(id);
        return "Xóa phòng thành công";

    }

    public List<PhongResponse> searchRoomsByDateAndType(LocalDateTime checkIn, LocalDateTime checkOut, String type) {
        List<Phong> matchingRooms;

        if (checkIn.isAfter(checkOut)) {
            throw new IllegalArgumentException("Check-in date must be before check-out date");
        }

        if (type != null && !type.isEmpty()) {
            matchingRooms = phongRepository.findByLoaiPhong(type);
        } else {
            matchingRooms = phongRepository.findAll();
        }

        //Lọc các phòng có sẵn trong phạm vi ngày được chỉ định
        return matchingRooms.stream()
                .filter( room-> isRoomAvailable(room.getId(), checkIn, checkOut))
                .map(phong -> {
                    PhongResponse response = phongMapper.toPhongResponse(phong);
                    List<String> images = anhPhongRepository.findByPhong_Id(phong.getId())
                            .stream()
                            .map(AnhPhong::getDuongDan)
                            .toList();
                    if (!images.isEmpty()) {
                        response.setAnhPhong(List.of(images.get(0)));
                    }
                    return response;
                })
                .collect(Collectors.toList());
    }

    private boolean isRoomAvailable(Integer roomId, LocalDateTime checkIn, LocalDateTime checkOut) {
        // Tìm các đặt phòng cho phòng này trùng với khoảng thời gian yêu cầu
        List<DatPhong> overlappingBookings = datPhongRepository.findByPhongIdAndDateRange(
                roomId,
                checkIn,
                checkOut
        );

        // Phòng có sẵn nếu không có đặt phòng trùng lặp
        return overlappingBookings.isEmpty();
    }


    public Phong getRoomById(Integer maPhong) {
        return phongRepository.findById(maPhong)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with ID: " + maPhong));
    }


    public Map<String, Object> getRoomDetailsWithService(Integer maPhong) {
        Phong room = getRoomById(maPhong);

        // Get available services for the hotel
        List<DichVu> availableServices = dichVuRepository.findByKhachSanMaKS(room.getKhachSan().getMaKS());

        Map<String, Object> details = new HashMap<>();
        details.put("room", room);
        details.put("availableServices", availableServices);

        return details;
    }
    public List<PhongResponse> getRepresentativeRoomsByType() {
        List<Phong> allRooms = phongRepository.findAll();

        // Dùng Map để gom theo loại phòng và lấy phòng đầu tiên mỗi loại
        Map<String, Phong> representativeMap = new HashMap<>();

        for (Phong room : allRooms) {
            String loai = room.getLoaiPhong();
            // Nếu chưa có loại phòng này thì thêm vào
            representativeMap.putIfAbsent(loai, room);
        }

        // Chuyển sang danh sách PhongResponse
        return representativeMap.values().stream()
                .map(phong -> {
                    PhongResponse response = phongMapper.toPhongResponse(phong);
                    // Lấy ảnh đầu tiên
                    List<String> images = anhPhongRepository.findByPhong_Id(phong.getId())
                            .stream()
                            .map(AnhPhong::getDuongDan)
                            .toList();
                    if (!images.isEmpty()) {
                        response.setAnhPhong(List.of(images.get(0)));
                    }
                    return response;
                })
                .collect(Collectors.toList());
    }

    public RoomBookingResponse getRoomBookingsById(Integer roomId) {
        // Get the room
        Phong room = phongRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with ID: " + roomId));

        // Find all bookings for this room
        List<DatPhong> bookings = datPhongRepository.findByPhongId(roomId);

        // Convert bookings to booking periods
        List<RoomBookingResponse.BookingPeriod> bookingPeriods = bookings.stream()
                .map(booking -> RoomBookingResponse.BookingPeriod.builder()
                        .bookingId(booking.getMaDP())
                        .checkInTime(booking.getNgayDen())
                        .checkOutTime(booking.getNgayDi())
                        .status(booking.getTrangThai())
                        .build())
                .toList();

        // Build the response
        return RoomBookingResponse.builder()
                .roomId(room.getId())
                .roomName(room.getTenPhong())
                .bookings(bookingPeriods)
                .build();
    }

}
