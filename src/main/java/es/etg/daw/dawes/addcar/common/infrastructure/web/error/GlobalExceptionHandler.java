package es.etg.daw.dawes.addcar.common.infrastructure.web.error;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ProblemDetail;
import org.springframework.context.MessageSource;
import org.springframework.validation.FieldError;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import es.etg.daw.dawes.addcar.common.domain.error.EntityNotFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final String PROP_ERRORS = "errors";
  private static final String PROP_TIMESTAMP = "timestamp";
  private static final String LOG_INESPERADO = "Error inesperado";

  private final MessageSource messageSource;

  public GlobalExceptionHandler(MessageSource messageSource) {
    this.messageSource = messageSource;
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleValidationExceptions(MethodArgumentNotValidException ex) {
    Map<String, List<String>> errors = new HashMap<>();
    ex.getBindingResult().getAllErrors().forEach(error -> {
      String field = (error instanceof FieldError fe) ? fe.getField() : error.getObjectName();
      errors.computeIfAbsent(field, k -> new ArrayList<>())
          .add(error.getDefaultMessage());
    });

    ProblemDetail pd = buildProblem(ApiError.VALIDATION);
    pd.setProperty(PROP_ERRORS, errors);
    return pd;
  }

  @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class })
  public ProblemDetail handleBadRequest(Exception ex) {
    return buildProblem(ApiError.BAD_REQUEST);
  }

  @ExceptionHandler(EntityNotFoundException.class)
  public ProblemDetail handleEntityNotFound(EntityNotFoundException ex) {
    ProblemDetail pd = buildProblem(ApiError.NOT_FOUND);
    if (ex.getMessage() != null && !ex.getMessage().isBlank()) {
      pd.setDetail(ex.getMessage());
    }
    return pd;
  }

  @ExceptionHandler(NullPointerException.class)
  public ProblemDetail nullPointerHandler(NullPointerException nfe) {
    log.error(LOG_INESPERADO, nfe);
    return buildProblem(ApiError.INTERNAL);
  }

  @ExceptionHandler(Exception.class)
  public ProblemDetail handleGenericException(Exception ex) {
    log.error(LOG_INESPERADO, ex);
    return buildProblem(ApiError.GENERIC);
  }

  private ProblemDetail buildProblem(ApiError error) {
    ProblemDetail pd = ProblemDetail.forStatusAndDetail(
        error.getStatus(),
        getMessage(error.getDetailKey()));
    pd.setTitle(getMessage(error.getTitleKey()));
    pd.setProperty(PROP_TIMESTAMP, LocalDateTime.now());
    return pd;
  }

  private String getMessage(String key) {
    return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
  }
}