package es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto;

public final class CocheLimites {

    private CocheLimites() {
    }

    public static final String PRECIO_MIN = "0";
    public static final String PRECIO_MAX = "1000000";
    public static final String CILINDRADA_MIN = "0";
    public static final String CILINDRADA_MAX = "8";

    public static final long ANIO_MIN = 1900;
    public static final long CV_MIN = 1;
    public static final long CV_MAX = 2000;
    public static final long STOCK_MIN = 0;
}