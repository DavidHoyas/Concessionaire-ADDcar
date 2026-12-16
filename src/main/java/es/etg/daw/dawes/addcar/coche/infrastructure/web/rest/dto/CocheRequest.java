package es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto;

import static es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.doc.CocheSchemaDoc.*;
import static es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto.CocheLimites.*;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

import es.etg.daw.dawes.addcar.coche.domain.model.Traccion;
import es.etg.daw.dawes.addcar.coche.domain.model.Combustion;
import es.etg.daw.dawes.addcar.coche.domain.model.Transmision;
import es.etg.daw.dawes.addcar.coche.domain.model.TipoCarroceria;
import es.etg.daw.dawes.addcar.coche.infrastructure.web.validation.CocheCoherente;

@CocheCoherente
@Schema(name = REQUEST_NAME, description = REQUEST_DESCRIPTION)
public record CocheRequest(

        @Schema(description = DESC_MARCA, example = EJ_MARCA, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = MSG_MARCA_NO_VACIA) String marca,

        @Schema(description = DESC_MODELO, example = EJ_MODELO, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = MSG_MODELO_NO_VACIO) String modelo,

        @Schema(description = DESC_FOTO, example = EJ_FOTO, nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @URL(regexp = REGEX_URL, message = MSG_FOTO_URL) String foto,

        @Schema(description = DESC_PRECIO, example = EJ_PRECIO, requiredMode = Schema.RequiredMode.REQUIRED)
        @DecimalMin(value = PRECIO_MIN, message = MSG_PRECIO_MIN)
        @DecimalMax(value = PRECIO_MAX, message = MSG_PRECIO_MAX) double precio,

        @Schema(description = DESC_ANIO, example = EJ_ANIO, requiredMode = Schema.RequiredMode.REQUIRED)
        @Min(value = ANIO_MIN, message = MSG_ANIO_MIN) int anio,

        @Schema(description = DESC_COMBUSTION, example = EJ_COMBUSTION, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = MSG_COMBUSTION_OBLIGATORIA) Combustion combustion,

        @Schema(description = DESC_TRANSMISION, example = EJ_TRANSMISION, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = MSG_TRANSMISION_OBLIGATORIA) Transmision transmision,

        @Schema(description = DESC_TRACCION, example = EJ_TRACCION, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = MSG_TRACCION_OBLIGATORIA) Traccion traccion,

        @Schema(description = DESC_CARROCERIA, example = EJ_CARROCERIA, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = MSG_CARROCERIA_OBLIGATORIA) TipoCarroceria tipoCarroceria,

        @Schema(description = DESC_COLOR, example = EJ_COLOR, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = MSG_COLOR_NO_VACIO) String color,

        @Schema(description = DESC_CILINDRADA, example = EJ_CILINDRADA, requiredMode = Schema.RequiredMode.REQUIRED)
        @DecimalMin(value = CILINDRADA_MIN, message = MSG_CILINDRADA_MIN)
        @DecimalMax(value = CILINDRADA_MAX, message = MSG_CILINDRADA_MAX) double cilindrada,

        @Schema(description = DESC_CV, example = EJ_CV, requiredMode = Schema.RequiredMode.REQUIRED)
        @Min(value = CV_MIN, message = MSG_CV_MIN) @Max(value = CV_MAX, message = MSG_CV_MAX) int cv,

        @Schema(description = DESC_STOCK, example = EJ_STOCK, requiredMode = Schema.RequiredMode.REQUIRED)
        @Min(value = STOCK_MIN, message = MSG_STOCK_MIN) int stock) {

    public static final String MSG_MARCA_NO_VACIA = "{coche.valid.marca.no_vacio}";
    public static final String MSG_MODELO_NO_VACIO = "{coche.valid.modelo.no_vacio}";
    public static final String MSG_FOTO_URL = "{coche.valid.foto.url}";
    public static final String MSG_PRECIO_MIN = "{coche.valid.precio.min}";
    public static final String MSG_PRECIO_MAX = "{coche.valid.precio.max}";
    public static final String MSG_ANIO_MIN = "{coche.valid.anio.min}";
    public static final String MSG_COMBUSTION_OBLIGATORIA = "{coche.valid.combustion.not_null}";
    public static final String MSG_TRANSMISION_OBLIGATORIA = "{coche.valid.transmision.not_null}";
    public static final String MSG_TRACCION_OBLIGATORIA = "{coche.valid.traccion.not_null}";
    public static final String MSG_CARROCERIA_OBLIGATORIA = "{coche.valid.tipo_carroceria.not_null}";
    public static final String MSG_COLOR_NO_VACIO = "{coche.valid.color.no_vacio}";
    public static final String MSG_CILINDRADA_MIN = "{coche.valid.cilindrada.min}";
    public static final String MSG_CILINDRADA_MAX = "{coche.valid.cilindrada.max}";
    public static final String MSG_CV_MIN = "{coche.valid.cv.min}";
    public static final String MSG_CV_MAX = "{coche.valid.cv.max}";
    public static final String MSG_STOCK_MIN = "{coche.valid.stock.min}";

    public static final String REGEX_URL = "^(http|https)://.*";
}