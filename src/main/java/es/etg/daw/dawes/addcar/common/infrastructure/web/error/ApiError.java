package es.etg.daw.dawes.addcar.common.infrastructure.web.error;

import org.springframework.http.HttpStatus;

public enum ApiError {

    VALIDATION(HttpStatus.BAD_REQUEST, ApiError.PREFIX_VALIDATION),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, ApiError.PREFIX_BAD_REQUEST),
    NOT_FOUND(HttpStatus.NOT_FOUND, ApiError.PREFIX_NOT_FOUND),
    INTERNAL(HttpStatus.INTERNAL_SERVER_ERROR, ApiError.PREFIX_INTERNAL),
    GENERIC(HttpStatus.INTERNAL_SERVER_ERROR, ApiError.PREFIX_GENERIC);

    private static final String PREFIX_VALIDATION = "error.validation";
    private static final String PREFIX_BAD_REQUEST = "error.bad_request";
    private static final String PREFIX_NOT_FOUND = "error.not_found";
    private static final String PREFIX_INTERNAL = "error.internal";
    private static final String PREFIX_GENERIC = "error.generic";

    private static final String TITLE_SUFFIX = ".title";
    private static final String DETAIL_SUFFIX = ".detail";

    private final HttpStatus status;
    private final String prefix;

    ApiError(HttpStatus status, String prefix) {
        this.status = status;
        this.prefix = prefix;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitleKey() {
        return prefix + TITLE_SUFFIX;
    }

    public String getDetailKey() {
        return prefix + DETAIL_SUFFIX;
    }
}