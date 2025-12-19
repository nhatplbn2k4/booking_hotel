package backend.backend.dto.response;

import backend.backend.enums.ReportType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RevenueReport {
    private ReportType reportType;
    private List<RevenueData> revenueData;
    private List<Object[]> roomPerformance;
}
