package backend.backend.exception;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@Data
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppException extends RuntimeException{
    HttpStatus status;
    String message;

//    public AppException(HttpStatus status, String message) {
//        super(message);
//        this.status = status;
//        this.message = message;
//    }
}
