package backend.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VNPayResponse {
     String vnpTxnRef;
     String vnpAmount;
     String vnpResponseCode;
     String vnpTransactionNo;
     String vnpBankTranNo;
     String vnpBankCode;
     String vnpCardType;
     String vnpPayDate;
}
