package ma.enset.transferservice.exception;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.axonframework.queryhandling.QueryExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({InvalidTransferDataException.class, InsufficientBalanceException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequest(RuntimeException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(TransferAccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(TransferAccessDeniedException ex) {
        return buildError(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler({BeneficiaryNotFoundException.class, TransferNotFoundException.class, AggregateNotFoundException.class})
    public ResponseEntity<Map<String, Object>> handleNotFound(RuntimeException ex) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidTransferStateTransitionException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(InvalidTransferStateTransitionException ex) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("Données de requête invalides.");
        return buildError(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler({CommandExecutionException.class, QueryExecutionException.class, CompletionException.class})
    public ResponseEntity<Map<String, Object>> handleAxonExecutionException(Throwable ex) {
        Throwable root = unwrap(ex);
        if (root instanceof BeneficiaryNotFoundException
                || root instanceof TransferNotFoundException
                || root instanceof AggregateNotFoundException
                || containsAny(ex.getMessage(), "Virement introuvable", "n'existe pas", "was not found in the Event Store")) {
            return buildError(HttpStatus.NOT_FOUND, root.getMessage());
        }
        if (root instanceof InvalidTransferStateTransitionException
                || containsAny(ex.getMessage(), "Transition d'état interdite")) {
            return buildError(HttpStatus.CONFLICT, root.getMessage());
        }
        if (root instanceof InvalidTransferDataException
                || root instanceof InsufficientBalanceException
                || ex instanceof CommandExecutionException) {
            return buildError(HttpStatus.BAD_REQUEST, root.getMessage());
        }
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, root.getMessage());
    }

    private static boolean containsAny(String text, String... tokens) {
        if (text == null) {
            return false;
        }
        for (String token : tokens) {
            if (text.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private static Throwable unwrap(Throwable ex) {
        Throwable current = ex;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }

    private static ResponseEntity<Map<String, Object>> buildError(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
