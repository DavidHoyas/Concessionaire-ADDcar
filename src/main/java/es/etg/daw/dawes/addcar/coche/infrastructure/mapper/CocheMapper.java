package es.etg.daw.dawes.addcar.coche.infrastructure.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import es.etg.daw.dawes.addcar.coche.domain.model.Coche;
import es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto.CocheRequest;
import es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto.CocheResponse;
import es.etg.daw.dawes.addcar.coche.application.command.EditCocheCommand;
import es.etg.daw.dawes.addcar.coche.application.command.CreateCocheCommand;

@Mapper(componentModel = "spring")
public interface CocheMapper {

    String ORIGEN_REQUEST = "request";
    String DESTINO_RAIZ = ".";

    CreateCocheCommand toCommand(CocheRequest request);

    CocheResponse toResponse(Coche coche);

    @Mapping(target = "id", source = "id")
    @Mapping(target = DESTINO_RAIZ, source = ORIGEN_REQUEST)
    EditCocheCommand toCommand(int id, CocheRequest request);
}