package backend.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.sql.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RevenueData {
    int year;
    int weekOrMonth;
    double revenue;
    Date date;

    public RevenueData(double revenue, Date date) {
        this.revenue = revenue;
        this.date = date;
    }
}
