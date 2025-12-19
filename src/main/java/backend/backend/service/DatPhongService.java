package backend.backend.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import backend.backend.enums.TrangThaiThanhToan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import backend.backend.dto.request.KhachHangCreateRequest;
import backend.backend.dto.response.DatPhongResponse;
import backend.backend.dto.response.PaginationResponse;
import backend.backend.enums.RoleTaiKhoan;
import backend.backend.enums.RoomStatus;
import backend.backend.enums.TrangThaiDatPhong;
import backend.backend.exception.AppException;
import backend.backend.mapper.DatPhongMapper;
import backend.backend.model.DatDichVu;
import backend.backend.model.DatPhong;
import backend.backend.model.DichVu;
import backend.backend.model.KhachHang;
import backend.backend.model.Phong;
import backend.backend.model.TaiKhoan;
import backend.backend.model.ThanhToan;
import backend.backend.repository.DatDichVuRepository;
import backend.backend.repository.DatPhongRepository;
import backend.backend.repository.DichVuRepository;
import backend.backend.repository.KhachHangRepository;
import backend.backend.repository.PhongRepository;
import backend.backend.repository.TaiKhoanRepository;
import backend.backend.repository.ThanhToanRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DatPhongService {

    DatPhongRepository datPhongRepository;
    KhachHangRepository khachHangRepository;
    DatPhongMapper datPhongMapper;
    PhongRepository phongRepository;
    DatDichVuRepository datDichVuRepository;
    DichVuRepository dichVuRepository;
    ThanhToanRepository thanhToanRepository;
    TaiKhoanRepository taiKhoanRepository;

    public DatPhongResponse linkCustomerToBooking(Integer bookingId, Integer customerId) {
        // Find the booking
        DatPhong datPhong = datPhongRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy đặt phòng với mã: " + bookingId));

        // Find the customer
        KhachHang khachHang = khachHangRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy khách hàng với mã: " + customerId));

        // Link the customer to the booking
        datPhong.setKhachHang(khachHang);

        // Save the updated booking
        datPhongRepository.save(datPhong);

        // Return the updated booking response
        return datPhongMapper.toDatPhongResponse(datPhong);
    }

    public PaginationResponse<DatPhongResponse> getAllBookings(Pageable pageable) {
        Page<DatPhong> page = datPhongRepository.findAll(pageable);

        List<DatPhongResponse> content = page.getContent()
                .stream()
                .map(datPhongMapper::toDatPhongResponse)
                .toList();
        return PaginationResponse.<DatPhongResponse>builder()
                .content(content)
                .currentPage(page.getNumber() + 1) // Page index bắt đầu từ 0
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .build();
    }
    public DatPhongResponse getBookingById(Integer maDP) {
        DatPhong booking = datPhongRepository.findById(maDP)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Booking not found with ID: " + maDP));

        return datPhongMapper.toDatPhongResponse(booking);
    }

    public DatPhongResponse getBookingById2(Integer maDP) {
        DatPhong datPhong = datPhongRepository.findById(maDP)
                .orElseThrow(() -> new EntityNotFoundException("Booking with ID " + maDP + " not found"));

        return DatPhongResponse.from(datPhong);
    }

    public PaginationResponse<DatPhongResponse> getBookingsByStatus(TrangThaiDatPhong trangThai,Pageable pageable) {
        Page<DatPhong> page = datPhongRepository.findByTrangThai(trangThai, pageable);

        List<DatPhongResponse> content = page.getContent()
                .stream()
                .map(datPhongMapper::toDatPhongResponse)
                .toList();

        return PaginationResponse.<DatPhongResponse>builder()
                .content(content)
                .currentPage(page.getNumber() + 1)
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .build();
    }

    //Get booking history for a customer - Admin function
    public PaginationResponse<DatPhongResponse> getCustomerBookingHistory(Integer maKH,Pageable pageable) {
        KhachHang khachHang = khachHangRepository.findById(maKH)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Customer not found with ID: " + maKH));

        Page<DatPhong> page = datPhongRepository.findByKhachHang(khachHang, pageable);

        List<DatPhongResponse> content = page.getContent()
                .stream()
                .map(datPhongMapper::toDatPhongResponse)
                .toList();

        return PaginationResponse.<DatPhongResponse>builder()
                .content(content)
                .currentPage(page.getNumber() + 1)
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .build();
    }

    // Confirm a booking - Admin function
    @Transactional
    public DatPhongResponse confirmBooking(Integer maDP) {
        DatPhong booking = datPhongRepository.findById(maDP)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Booking not found with ID: " + maDP));

        if (booking.getTrangThai() != TrangThaiDatPhong.PENDING) {
            throw new AppException(HttpStatus.BAD_REQUEST,
                    "Booking cannot be confirmed because its status is: " + booking.getTrangThai());
        }

        booking.setTrangThai(TrangThaiDatPhong.CONFIRMED);
        DatPhong savedBooking = datPhongRepository.save(booking);

        return datPhongMapper.toDatPhongResponse(savedBooking);
    }

    //Cancel a booking - Admin function
    @Transactional
    public DatPhongResponse cancelBooking(Integer maDP) {
        DatPhong booking = datPhongRepository.findById(maDP)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Booking not found with ID: " + maDP));

        // Admin can cancel bookings that are pending or confirmed
        if (booking.getTrangThai() != TrangThaiDatPhong.PENDING &&
                booking.getTrangThai() != TrangThaiDatPhong.CONFIRMED) {
            throw new AppException(HttpStatus.BAD_REQUEST,
                    "Booking cannot be canceled because its status is: " + booking.getTrangThai());
        }

        Phong phong = booking.getPhong();
        phong.setTinhTrang(RoomStatus.AVAILABLE);
        phongRepository.save(phong);

        booking.setTrangThai(TrangThaiDatPhong.CANCELLED);
        DatPhong savedBooking = datPhongRepository.save(booking);

        return datPhongMapper.toDatPhongResponse(savedBooking);
    }


     //Check in a booking - Admin function
    @Transactional
    public DatPhongResponse checkInBooking(Integer maDP, String returnCode) {
        DatPhong booking = datPhongRepository.findById(maDP)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Booking not found with ID: " + maDP));

        if (booking.getTrangThai() != TrangThaiDatPhong.CONFIRMED) {
            throw new AppException(HttpStatus.BAD_REQUEST,
                    "Booking cannot be checked in because its status is: " + booking.getTrangThai());
        }
        ThanhToan thanhToan = thanhToanRepository.findByDatPhong(booking)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Payment not found for booking with ID: " + maDP));


        if(!thanhToan.getTransactionId().equals(returnCode)){
            throw new AppException(HttpStatus.BAD_REQUEST, "Invalid return code");
        }

        Phong phong = booking.getPhong();
        phong.setTinhTrang(RoomStatus.OCCUPIED);
        phongRepository.save(phong);

        booking.setTrangThai(TrangThaiDatPhong.CHECKED_IN);
        DatPhong savedBooking = datPhongRepository.save(booking);

        return datPhongMapper.toDatPhongResponse(savedBooking);
    }


     //Check out a booking - Admin function

    @Transactional
    public DatPhongResponse checkOutBooking(Integer maDP) {
        DatPhong booking = datPhongRepository.findById(maDP)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Booking not found with ID: " + maDP));

        if (booking.getTrangThai() != TrangThaiDatPhong.CHECKED_IN) {
            throw new AppException(HttpStatus.BAD_REQUEST,
                    "Booking cannot be checked out because its status is: " + booking.getTrangThai());
        }

        Phong phong = booking.getPhong();
        phong.setTinhTrang(RoomStatus.AVAILABLE);
        phongRepository.save(phong);

        booking.setTrangThai(TrangThaiDatPhong.CHECKED_OUT);
        DatPhong savedBooking = datPhongRepository.save(booking);

        return datPhongMapper.toDatPhongResponse(savedBooking);
    }


    @Transactional
    public DatPhong bookRoom(Integer roomId, Integer khachHangId, LocalDateTime checkIn, LocalDateTime checkOut) {
        // Validate input
        if (checkIn.isAfter(checkOut)) {
            throw new IllegalArgumentException("Check-in date must be before check-out date");
        }

        // Get entities
        Phong room = phongRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with ID: " + roomId));

        KhachHang customer = khachHangRepository.findById(khachHangId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found with ID: " + khachHangId));


        List<DatPhong> overlappingBookings = datPhongRepository.findByPhongIdAndDateRange(
                roomId,
                checkIn,
                checkOut
        );

        if (!overlappingBookings.isEmpty()) {
            throw new IllegalStateException("Room is not available for the selected dates");
        }

        // Create booking
        DatPhong booking = DatPhong.builder()
                .khachHang(customer)
                .phong(room)
                .ngayDat(LocalDateTime.now())
                .ngayDen(checkIn)
                .ngayDi(checkOut)
                .trangThai(TrangThaiDatPhong.PENDING)
                .build();

        return datPhongRepository.save(booking);
    }

    @Transactional
    public DatDichVu addServiceToBooking(Integer bookingId, Integer serviceId, Integer quantity) {
        // Validate input
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        // Get entities
        DatPhong booking = datPhongRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with ID: " + bookingId));

        DichVu service = dichVuRepository.findById(serviceId)
                .orElseThrow(() -> new EntityNotFoundException("Service not found with ID: " + serviceId));

        // Validate that service belongs to the same hotel as the booked room
        if (!service.getKhachSan().getMaKS().equals(booking.getPhong().getKhachSan().getMaKS())) {
            throw new IllegalArgumentException("Service is not available at this hotel");
        }

        // Create service booking
        DatDichVu serviceBooking = DatDichVu.builder()
                .dichVu(service)
                .datPhong(booking)
                .soLuong(quantity)
                .thoiGianDat(LocalDateTime.now())
                .build();

        return datDichVuRepository.save(serviceBooking);
    }

    @Transactional
    public List<DatDichVu> addMultipleServicesToBooking(Integer bookingId, Map<Integer, Integer> serviceQuantities) {
        List<DatDichVu> bookedServices = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : serviceQuantities.entrySet()) {
            Integer serviceId = entry.getKey();
            Integer quantity = entry.getValue();

            DatDichVu bookedService = addServiceToBooking(bookingId, serviceId, quantity);
            bookedServices.add(bookedService);
        }

        return bookedServices;
    }

    @Transactional
    public DatPhong createTemporaryBooking(Integer roomId, LocalDateTime checkIn, LocalDateTime checkOut) {
        // Validate input
        if (checkIn.isAfter(checkOut)) {
            throw new IllegalArgumentException("Check-in date must be before check-out date");
        }

        // Get room
        Phong room = phongRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with ID: " + roomId));

        // Check if room is available
        List<DatPhong> overlappingBookings = datPhongRepository.findByPhongIdAndDateRange(
                roomId,
                checkIn,
                checkOut
        );

        if (!overlappingBookings.isEmpty()) {
            throw new IllegalStateException("Room is not available for the selected dates");
        }

        // Create temporary booking without customer
        DatPhong booking = DatPhong.builder()
                .phong(room)
                .khachHang(null)
                .ngayDat(LocalDateTime.now())
                .ngayDen(checkIn)
                .ngayDi(checkOut)
                .trangThai(TrangThaiDatPhong.PENDING)
                .build();

        return datPhongRepository.save(booking);
    }

    @Transactional
    public DatPhong updateBookingCustomerInfo(Integer bookingId, KhachHangCreateRequest khachHangInfo) {
        DatPhong booking = datPhongRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with ID: " + bookingId));

        if (booking.getTrangThai() != TrangThaiDatPhong.PENDING &&
                booking.getTrangThai() != TrangThaiDatPhong.CONFIRMED) {
            throw new IllegalStateException("Booking cannot be updated because its status is: " + booking.getTrangThai());
        }

        KhachHang customer;
        TaiKhoan taiKhoan;

        // First check if an account with the provided email exists
        Optional<TaiKhoan> existingAccountByEmail = taiKhoanRepository.findByEmail(khachHangInfo.getEmail());

        if (khachHangInfo.getUsername() != null && !khachHangInfo.getUsername().isEmpty() &&
                khachHangInfo.getPassword() != null && !khachHangInfo.getPassword().isEmpty()) {

            if (existingAccountByEmail.isPresent()) {
                taiKhoan = existingAccountByEmail.get();
            } else {
                // Check if account with this username already exists
                Optional<TaiKhoan> existingAccountByUsername = taiKhoanRepository.findByUsername(khachHangInfo.getUsername());

                if (existingAccountByUsername.isPresent()) {
                    // Use existing account found by username
                    taiKhoan = existingAccountByUsername.get();
                } else {
                    // Create new account
                    taiKhoan = TaiKhoan.builder()
                            .email(khachHangInfo.getEmail())
                            .username(khachHangInfo.getUsername())
                            .password(new BCryptPasswordEncoder().encode(khachHangInfo.getPassword()))
                            .role(RoleTaiKhoan.GUEST)
                            .sdt(khachHangInfo.getSdt())
                            .build();

                    taiKhoan = taiKhoanRepository.save(taiKhoan);
                }
            }
        } else {

            if (existingAccountByEmail.isPresent()) {
                taiKhoan = existingAccountByEmail.get();
            } else {
                String guestUsername = "guest_" + System.currentTimeMillis() + "_" + Math.random();

                taiKhoan = TaiKhoan.builder()
                        .email(khachHangInfo.getEmail())
                        .username(guestUsername)
                        .password(new BCryptPasswordEncoder().encode("temp" + System.currentTimeMillis()))
                        .role(RoleTaiKhoan.GUEST)
                        .sdt(khachHangInfo.getSdt())
                        .build();

                taiKhoan = taiKhoanRepository.save(taiKhoan);
            }
        }

        Optional<KhachHang> existingCustomer = khachHangRepository.findByTaiKhoan(taiKhoan);
        if (existingCustomer.isPresent()) {
            customer = existingCustomer.get();

            customer.setHoTen(khachHangInfo.getHoTen());
            customer.setNgaySinh(khachHangInfo.getNgaySinh());
            customer.setGioiTinh(khachHangInfo.getGioiTinh());
            customer.setEmail(khachHangInfo.getEmail());
            customer.setSdt(khachHangInfo.getSdt());

            customer = khachHangRepository.save(customer);
        } else {

            customer = KhachHang.builder()
                    .hoTen(khachHangInfo.getHoTen())
                    .ngaySinh(khachHangInfo.getNgaySinh())
                    .gioiTinh(khachHangInfo.getGioiTinh())
                    .email(khachHangInfo.getEmail())
                    .sdt(khachHangInfo.getSdt())
                    .taiKhoan(taiKhoan)
                    .build();

            customer = khachHangRepository.save(customer);
        }


        booking.setKhachHang(customer);
        return datPhongRepository.save(booking);
    }

    @Transactional
    public DatPhongResponse finalizeBooking(Integer bookingId) {
        DatPhong booking = datPhongRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with ID: " + bookingId));


        Optional<ThanhToan> payments = thanhToanRepository.findByDatPhong(booking);
        boolean hasSuccessfulPayment = payments.stream()
                .anyMatch(p -> p.getTrangThai() == TrangThaiThanhToan.COMPLETED);

        if (hasSuccessfulPayment && booking.getKhachHang() != null) {
            booking.setTrangThai(TrangThaiDatPhong.CONFIRMED);
            datPhongRepository.save(booking);
        } else {
            throw new IllegalStateException("Booking cannot be finalized - payment or customer info missing");
        }
        return datPhongMapper.toDatPhongResponse(booking);
    }

    @Scheduled(fixedRate = 300000) // Chạy mỗi 5 phut
    public void cleanupTemporaryBookings() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(1);
        List<DatPhong> expiredBookings = datPhongRepository.findByTrangThaiAndNgayDatBefore(
            TrangThaiDatPhong.PENDING, cutoffTime);
        
        for (DatPhong booking : expiredBookings) {
            thanhToanRepository.deleteByMaDP(booking.getMaDP());
            datDichVuRepository.deleteByMaDP(booking.getMaDP());

            datPhongRepository.delete(booking);
        }
    }
    @Transactional
    public void deleteBooking(Integer maDP) {
        DatPhong booking = datPhongRepository.findById(maDP)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy mã đặt ph: " + maDP));

        // Check if the booking has associated payments or service bookings
        thanhToanRepository.deleteByMaDP(booking.getMaDP());
        datDichVuRepository.deleteByMaDP(booking.getMaDP());

        // If the room is occupied by this booking, set it back to available
        if (booking.getPhong().getTinhTrang() == RoomStatus.OCCUPIED) {
            Phong phong = booking.getPhong();
            phong.setTinhTrang(RoomStatus.AVAILABLE);
            phongRepository.save(phong);
        }

        // Delete the booking
        datPhongRepository.delete(booking);
    }
}
