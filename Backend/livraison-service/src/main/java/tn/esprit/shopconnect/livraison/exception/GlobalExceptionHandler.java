package tn.esprit.shopconnect.livraison.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Transforme chaque exception en réponse HTTP claire (code + message),
 * au lieu d'une erreur 500 générique.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurResponse> introuvable(RessourceIntrouvableException e, HttpServletRequest req) {
        return construire(HttpStatus.NOT_FOUND, e.getMessage(), req);
    }

    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<ErreurResponse> conflit(ConflitException e, HttpServletRequest req) {
        return construire(HttpStatus.CONFLICT, e.getMessage(), req);
    }

    @ExceptionHandler({AccesInterditException.class, AccessDeniedException.class})
    public ResponseEntity<ErreurResponse> interdit(RuntimeException e, HttpServletRequest req) {
        return construire(HttpStatus.FORBIDDEN, e.getMessage(), req);
    }

    @ExceptionHandler(ServiceIndisponibleException.class)
    public ResponseEntity<ErreurResponse> indisponible(ServiceIndisponibleException e, HttpServletRequest req) {
        return construire(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage(), req);
    }

    /** Champs invalides (@NotBlank, @Positive...) → 400 avec la liste des erreurs. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurResponse> validation(MethodArgumentNotValidException e, HttpServletRequest req) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return construire(HttpStatus.BAD_REQUEST, message, req);
    }

    /** Deux mises à jour simultanées de la même donnée (verrou optimiste). */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErreurResponse> concurrence(OptimisticLockingFailureException e, HttpServletRequest req) {
        return construire(HttpStatus.CONFLICT, "La donnée vient d'être modifiée, réessayez", req);
    }

    /** Doublon (contrainte d'unicité) ou donnée liée à d'autres données. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurResponse> integrite(DataIntegrityViolationException e, HttpServletRequest req) {
        return construire(HttpStatus.CONFLICT, "Donnée en double ou liée à d'autres données", req);
    }

    private ResponseEntity<ErreurResponse> construire(HttpStatus statut, String message, HttpServletRequest req) {
        ErreurResponse corps = new ErreurResponse(LocalDateTime.now(), statut.value(),
                statut.getReasonPhrase(), message, req.getRequestURI());
        return ResponseEntity.status(statut).body(corps);
    }
}
