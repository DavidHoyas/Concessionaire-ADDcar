package es.etg.daw.dawes.addcar.coche.domain.model;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;

@Data
@Builder
@AllArgsConstructor
public class Coche {

    private static final int ANIO_ECO_HIBRIDO = 2006;
    private static final int ANIO_GASOLINA_C = 2006;
    private static final int ANIO_GASOLINA_B = 2000;
    private static final int ANIO_DIESEL_C = 2015;
    private static final int ANIO_DIESEL_B = 2005;

    private int id;
    private String marca;
    private String modelo;
    private String foto;
    private double precio;
    private int anio;
    private Combustion combustion;
    private Transmision transmision;
    private Traccion traccion;
    private TipoCarroceria tipoCarroceria;
    private String color;
    private double cilindrada;
    private int cv;
    private int stock;

    public EtiquetaAmbiental getEtiquetaAmbiental() {
        return switch (combustion) {
            case ELECTRICO -> EtiquetaAmbiental.CERO;
            case HIBRIDO, GLP, GNC -> anio >= ANIO_ECO_HIBRIDO
                    ? EtiquetaAmbiental.ECO
                    : etiquetaPorAnio(ANIO_GASOLINA_C, ANIO_GASOLINA_B);
            case GASOLINA -> etiquetaPorAnio(ANIO_GASOLINA_C, ANIO_GASOLINA_B);
            case DIESEL -> etiquetaPorAnio(ANIO_DIESEL_C, ANIO_DIESEL_B);
        };
    }

    private EtiquetaAmbiental etiquetaPorAnio(int anioC, int anioB) {
        if (anio >= anioC) {
            return EtiquetaAmbiental.C;
        } else if (anio >= anioB) {
            return EtiquetaAmbiental.B;
        }
        return EtiquetaAmbiental.SIN_ETIQUETA;
    }
}