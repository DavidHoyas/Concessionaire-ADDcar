package es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.doc;

import static es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto.CocheLimites.*;

public final class CocheSchemaDoc {

    private CocheSchemaDoc() {
    }

    public static final String REQUEST_NAME = "CocheRequest";
    public static final String REQUEST_DESCRIPTION = "Datos necesarios para crear o actualizar un coche en el catálogo";
    public static final String RESPONSE_NAME = "CocheResponse";
    public static final String RESPONSE_DESCRIPTION = "Representación de un coche devuelta por la API del concesionario";

    public static final String DESC_ID = "Identificador único del coche.";
    public static final String DESC_MARCA = "Marca del coche.";
    public static final String DESC_MODELO = "Modelo del coche.";
    public static final String DESC_FOTO = "URL http/https de la foto del coche (opcional).";
    public static final String DESC_PRECIO = "Precio del coche en euros, entre " + PRECIO_MIN + " y " + PRECIO_MAX + ".";
    public static final String DESC_ANIO = "Año de fabricación. Mínimo " + ANIO_MIN + " y no puede ser futuro.";
    public static final String DESC_COMBUSTION = "Tipo de combustión.";
    public static final String DESC_TRANSMISION = "Tipo de transmisión. Un coche eléctrico solo puede ser automático.";
    public static final String DESC_TRACCION = "Tipo de tracción.";
    public static final String DESC_CARROCERIA = "Tipo de carrocería.";
    public static final String DESC_COLOR = "Color del coche.";
    public static final String DESC_CILINDRADA = "Cilindrada en litros, entre " + CILINDRADA_MIN + " y "
            + CILINDRADA_MAX + ". Debe ser 0 en eléctricos y mayor que 0 en el resto.";
    public static final String DESC_CV = "Potencia en caballos de vapor, entre " + CV_MIN + " y " + CV_MAX + ".";
    public static final String DESC_STOCK = "Unidades disponibles en stock (mínimo " + STOCK_MIN + ").";
    public static final String DESC_ETIQUETA = "Etiqueta ambiental calculada a partir del combustible y el año.";

    public static final String EJ_ID = "1";
    public static final String EJ_MARCA = "Toyota";
    public static final String EJ_MODELO = "Corolla";
    public static final String EJ_FOTO = "https://cdn.ejemplo.es/coches/corolla.jpg";
    public static final String EJ_PRECIO = "24900.0";
    public static final String EJ_ANIO = "2021";
    public static final String EJ_COMBUSTION = "GASOLINA";
    public static final String EJ_TRANSMISION = "AUTOMATICA";
    public static final String EJ_TRACCION = "DELANTERA";
    public static final String EJ_CARROCERIA = "COMPACTO";
    public static final String EJ_COLOR = "Rojo";
    public static final String EJ_CILINDRADA = "1.8";
    public static final String EJ_CV = "140";
    public static final String EJ_STOCK = "5";
    public static final String EJ_ETIQUETA = "C";
}