package es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.controller;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import es.etg.daw.dawes.addcar.coche.domain.model.Coche;
import es.etg.daw.dawes.addcar.coche.infrastructure.mapper.CocheMapper;
import es.etg.daw.dawes.addcar.coche.application.command.EditCocheCommand;
import es.etg.daw.dawes.addcar.coche.application.service.EditCocheService;
import es.etg.daw.dawes.addcar.coche.application.service.FindCocheService;
import es.etg.daw.dawes.addcar.coche.application.service.CreateCocheService;
import es.etg.daw.dawes.addcar.coche.application.service.DeleteCocheService;
import es.etg.daw.dawes.addcar.coche.application.command.CreateCocheCommand;
import es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto.CocheRequest;
import es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto.CocheResponse;

@RestController
@RequestMapping(CocheController.RUTA_COCHES)
@RequiredArgsConstructor
public class CocheController {

  public static final String RUTA_COCHES = "/api/v1/coches";
  private static final String RUTA_ID = "/{id}";

  private final CreateCocheService createCocheService;
  private final DeleteCocheService deleteCocheService;
  private final FindCocheService findCocheService;
  private final EditCocheService editCocheService;

  private final CocheMapper cocheMapper;

  @PostMapping
  public ResponseEntity<CocheResponse> createCoche(@Valid @RequestBody CocheRequest request) {
    CreateCocheCommand command = cocheMapper.toCommand(request);
    Coche coche = createCocheService.createCoche(command);
    CocheResponse response = cocheMapper.toResponse(coche);

    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path(RUTA_ID)
        .buildAndExpand(coche.getId())
        .toUri();

    return ResponseEntity.created(location).body(response);
  }

  @GetMapping
  public ResponseEntity<List<CocheResponse>> allCoche() {
    List<CocheResponse> coches = findCocheService.findAll()
        .stream()
        .map(cocheMapper::toResponse)
        .toList();

    return ResponseEntity.ok(coches);
  }

  @DeleteMapping(RUTA_ID)
  public ResponseEntity<Void> deleteCoche(@PathVariable int id) {
    deleteCocheService.delete(id);
    return ResponseEntity.noContent().build();
  }

  @PutMapping(RUTA_ID)
  public ResponseEntity<CocheResponse> editCoche(
      @PathVariable int id,
      @Valid @RequestBody CocheRequest cocheRequest) {
    EditCocheCommand comando = cocheMapper.toCommand(id, cocheRequest);
    Coche coche = editCocheService.update(comando);
    return ResponseEntity.ok(cocheMapper.toResponse(coche));
  }
}