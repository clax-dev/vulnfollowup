package com.intermodular.vulnfollowup.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

// Convierte las excepciones en respuestas HTTP con el formato estándar ProblemDetail (RFC 9457):
// {"type", "title", "status", "detail", "instance"}. Así los clientes reciben siempre los errores igual.
// Hereda de ResponseEntityExceptionHandler, que ya resuelve los errores propios de Spring MVC
// (JSON mal formado, un parámetro con un tipo que no encaja como ?status=FOO...) con un 400.
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Lo que se pide en la URL no existe (/api/assets/99).
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // Un dato del cuerpo es incorrecto aunque tenga buen formato (un responsable que no existe, un vector que no encaja...).
    @ExceptionHandler(InvalidRequestException.class)
    public ProblemDetail handleInvalidRequest(InvalidRequestException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // La petición choca con lo que ya hay: CVE repetido o version antigua (lo detecta el service).
    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        log.warn("Conflicto: {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Dos guardados en el mismo instante: Hibernate ve que la version cambió entre la lectura y el UPDATE.
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(ObjectOptimisticLockingFailureException ex) {
        log.warn("Bloqueo optimista: dos usuarios han guardado el mismo registro a la vez");
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "El registro ha sido modificado por otro usuario. Vuelve a cargarlo antes de guardar tus cambios");
    }

    // La BD rechaza algo que el service no llegó a ver: por ejemplo, dos altas del mismo CVE a la vez (UNIQUE).
    // El mensaje original de la BD no se devuelve: muestra nombres de tablas y columnas.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("La BD ha rechazado una operación por una restricción de integridad");
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "La operación choca con datos que ya existen");
    }

    // Login incorrecto. El mismo mensaje si el usuario no existe que si la contraseña está mal,
    // para no dar pistas de qué usuarios existen. Nunca se registra la contraseña.
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
    }

    // Fallo nuestro (por ejemplo, el usuario autenticado no aparece en la BD). Al cliente no se le dan detalles internos;
    // en el log sí queda, para poder investigarlo.
    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleInternal(IllegalStateException ex) {
        log.error("Error interno", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor");
    }

    // @Valid ha encontrado campos que no cumplen sus reglas (@NotBlank, @Size...).
    // Se sustituye la respuesta por defecto para decir QUÉ campos fallan: {"errors": {"title": "must not be blank"}}.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Hay campos con valores no válidos");
        problem.setProperty("errors", errors);

        return ResponseEntity.badRequest().body(problem);
    }
}
