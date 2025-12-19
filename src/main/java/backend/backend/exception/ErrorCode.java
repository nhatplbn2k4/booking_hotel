package backend.backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION("Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR)
    ;
    private String message;
    private HttpStatusCode httpStatusCode;

    ErrorCode(String message, HttpStatusCode httpStatusCode){
        this.message = message;
        this.httpStatusCode = httpStatusCode;
    }

}
