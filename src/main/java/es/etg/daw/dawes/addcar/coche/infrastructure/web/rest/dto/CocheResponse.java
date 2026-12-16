package es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto;

import static es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.doc.CocheSchemaDoc.*;

import io.swagger.v3.oas.annotations.media.Schema;

import es.etg.daw.dawes.addcar.coche.domain.model.Traccion;
import es.etg.daw.dawes.addcar.coche.domain.model.Combustion;
import es.etg.daw.dawes.addcar.coche.domain.model.Transmision;
import es.etg.daw.dawes.addcar.coche.domain.model.TipoCarroceria;
import es.etg.daw.dawes.addcar.coche.domain.model.EtiquetaAmbiental;

@Schema(name = RESPONSE_NAME, description = RESPONSE_DESCRIPTION)
public record CocheResponse(

        @Schema(description = DESC_ID, example = EJ_ID, accessMode = Schema.AccessMode.READ_ONLY)
        int id,

        @Schema(description = DESC_MARCA, example = EJ_MARCA)
        String marca,

        @Schema(description = DESC_MODELO, example = EJ_MODELO)
        String modelo,

        @Schema(description = DESC_FOTO, example = EJ_FOTO, nullable = true)
        String foto,

        @Schema(description = DESC_PRECIO, example = EJ_PRECIO)
        double precio,

        @Schema(description = DESC_ANIO, example = EJ_ANIO)
        int anio,

        @Schema(description = DESC_COMBUSTION, example = EJ_COMBUSTION)
        Combustion combustion,

        @Schema(description = DESC_TRANSMISION, example = EJ_TRANSMISION)
        Transmision transmision,

        @Schema(description = DESC_TRACCION, example = EJ_TRACCION)
        Traccion traccion,

        @Schema(description = DESC_CARROCERIA, example = EJ_CARROCERIA)
        TipoCarroceria tipoCarroceria,

        @Schema(description = DESC_COLOR, example = EJ_COLOR)
        String color,

        @Schema(description = DESC_CILINDRADA, example = EJ_CILINDRADA)
        double cilindrada,

        @Schema(description = DESC_CV, example = EJ_CV)
        int cv,

        @Schema(description = DESC_STOCK, example = EJ_STOCK)
        int stock,

        @Schema(description = DESC_ETIQUETA, example = EJ_ETIQUETA, accessMode = Schema.AccessMode.READ_ONLY)
        EtiquetaAmbiental etiquetaAmbiental) {
}