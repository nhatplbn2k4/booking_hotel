package backend.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RoomPerformanceSummary {
    private List<RoomPerformanceEntry> roomPerformances = new ArrayList<>();
    private BigDecimal totalRevenue;
    private Long totalBookings;

    public void addRoomPerformanceEntry(RoomPerformanceEntry entry) {
        roomPerformances.add(entry);

        // Update totals
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;
        totalRevenue = totalRevenue.add(entry.getTotalRevenue());

        if (totalBookings == null) totalBookings = 0L;
        totalBookings += entry.getTotalBookings();
    }
}
