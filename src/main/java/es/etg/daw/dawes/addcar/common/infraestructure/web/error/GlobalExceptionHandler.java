package es.etg.daw.dawes.addcar.common.infraestructure.web.error;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import es.etg.daw.dawes.addcar.coche.domain.error.CocheInvalidoException;
import es.etg.daw.dawes.addcar.coche.domain.error.EntityNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, List<String>> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.computeIfAbsent(error.getField(), key -> new ArrayList<>())
                        .add(error.getDefaultMessage()));

        ProblemDetail problem = buildProblem(ApiError.VALIDATION);
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleEntityNotFound(EntityNotFoundException ex) {
        ProblemDetail problem = buildProblem(ApiError.NOT_FOUND);
        problem.setProperty("reason", ex.getMessage());
        return problem;
    }

    @ExceptionHandler(CocheInvalidoException.class)
    public ProblemDetail handleCocheInvalido(CocheInvalidoException ex) {
        ProblemDetail problem = buildProblem(ApiError.INVALID_OPERATION);
        problem.setProperty("reason", ex.getMessage());
        return problem;
    }

    @ExceptionHandler(NullPointerException.class)
    public ProblemDetail nullPointerHandler(NullPointerException ex) {
        return buildProblem(ApiError.INTERNAL);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(Exception ex) {
        return buildProblem(ApiError.GENERIC);
    }

    private ProblemDetail buildProblem(ApiError error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                error.getStatus(), getMessage(error.getDetailKey()));
        problem.setTitle(getMessage(error.getTitleKey()));
        problem.setProperty("timestamp", LocalDateTime.now());
        return problem;
    }

    private String getMessage(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
