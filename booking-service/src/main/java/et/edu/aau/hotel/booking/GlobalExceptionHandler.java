package et.edu.aau.hotel.booking;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(Errors.NotFound.class)
    ProblemDetail notFound(Errors.NotFound ex) { return problem(HttpStatus.NOT_FOUND, ex.getMessage()); }
    @ExceptionHandler(Errors.Conflict.class)
    ProblemDetail conflict(Errors.Conflict ex) { return problem(HttpStatus.CONFLICT, ex.getMessage()); }
    @ExceptionHandler(Errors.Forbidden.class)
    ProblemDetail forbidden(Errors.Forbidden ex) { return problem(HttpStatus.FORBIDDEN, ex.getMessage()); }
    @ExceptionHandler(Errors.BadRequest.class)
    ProblemDetail badRequest(Errors.BadRequest ex) { return problem(HttpStatus.BAD_REQUEST, ex.getMessage()); }
    @ExceptionHandler(Errors.Unavailable.class)
    ProblemDetail unavailable(Errors.Unavailable ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }
    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    ProblemDetail clash(Exception ex) {
        return problem(HttpStatus.CONFLICT, "Someone else changed this room or booking, please try again");
    }
    private ProblemDetail problem(HttpStatus status, String detail) {
        return ProblemDetail.forStatusAndDetail(status, detail);
    }
}