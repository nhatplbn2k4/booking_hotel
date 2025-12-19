package backend.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public  class RoomPerformanceEntry {
    private Integer roomId;
    private String roomName;
    private Long totalBookings;
    private BigDecimal totalRevenue;
    private Double averageStay;
}