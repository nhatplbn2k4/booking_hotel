package backend.backend.dto.response;

import backend.backend.enums.TrangThaiDatPhong;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomBookingResponse {
    private Integer roomId;
    private String roomName;
    private List<BookingPeriod> bookings;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingPeriod {
        private Integer bookingId;
        private LocalDateTime checkInTime;
        private LocalDateTime checkOutTime;
        private TrangThaiDatPhong status;
    }
}
