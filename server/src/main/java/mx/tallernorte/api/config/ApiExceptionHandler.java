package mx.tallernorte.api.config;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.MethodArgumentNotValidException;

/** Converts expected API errors into safe, consistent messages for the Vue Facade. */
@RestControllerAdvice
public class ApiExceptionHandler {
  /** Returns the explicit message and status for controlled validation and authorization failures. */
  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<Map<String, String>> handle(ResponseStatusException error) {
    return ResponseEntity.status(error.getStatusCode()).body(Map.of("message", error.getReason() == null ? "No fue posible completar la solicitud." : error.getReason()));
  }

  /** Returns a concise field-validation message for invalid multipart request parts. */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException error) {
    return ResponseEntity.badRequest().body(Map.of("message", error.getBindingResult().getFieldError() == null ? "Datos de cliente no válidos." : error.getBindingResult().getFieldError().getField() + " no es válido."));
  }
}
