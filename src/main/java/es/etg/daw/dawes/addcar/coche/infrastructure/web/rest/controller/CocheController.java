package es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.controller;

import static es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.doc.CocheApiDoc.*;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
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
import es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.doc.ApiResponse400;
import es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.doc.ApiResponse404;
import es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.doc.ApiResponse500;
import es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto.CocheRequest;
import es.etg.daw.dawes.addcar.coche.infrastructure.web.rest.dto.CocheResponse;

@RestController
@RequestMapping(CocheController.RUTA_COCHES)
@RequiredArgsConstructor
@Tag(name = TAG_NAME, description = TAG_DESCRIPTION)
public class CocheController {

  public static final String RUTA_COCHES = "/api/v1/coches";
  private static final String RUTA_ID = "/{id}";

  private final CreateCocheService createCocheService;
  private final DeleteCocheService deleteCocheService;
  private final FindCocheService findCocheService;
  private final EditCocheService editCocheService;

  private final CocheMapper cocheMapper;

  @Operation(summary = CREATE_SUMMARY, description = CREATE_DESCRIPTION)
  @ApiResponse(responseCode = HTTP_201, description = CREATE_201, content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CocheResponse.class)))
  @ApiResponse400
  @ApiResponse500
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

  @Operation(summary = LIST_SUMMARY, description = LIST_DESCRIPTION)
  @ApiResponse(responseCode = HTTP_200, description = LIST_200, content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = CocheResponse.class))))
  @ApiResponse500
  @GetMapping
  public ResponseEntity<List<CocheResponse>> allCoche() {
    List<CocheResponse> coches = findCocheService.findAll()
        .stream()
        .map(cocheMapper::toResponse)
        .toList();

    return ResponseEntity.ok(coches);
  }

  @Operation(summary = GET_SUMMARY, description = GET_DESCRIPTION)
  @ApiResponse(responseCode = HTTP_200, description = GET_200, content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CocheResponse.class)))
  @ApiResponse400
  @ApiResponse404
  @ApiResponse500
  @GetMapping(RUTA_ID)
  public ResponseEntity<CocheResponse> getCoche(
      @Parameter(description = PARAM_ID_DESCRIPTION, example = PARAM_ID_EXAMPLE) @PathVariable int id) {
    return ResponseEntity.ok(cocheMapper.toResponse(findCocheService.findById(id)));
  }

  @Operation(summary = DELETE_SUMMARY, description = DELETE_DESCRIPTION)
  @ApiResponse(responseCode = HTTP_204, description = DELETE_204, content = @Content)
  @ApiResponse400
  @ApiResponse404
  @ApiResponse500
  @DeleteMapping(RUTA_ID)
  public ResponseEntity<Void> deleteCoche(
      @Parameter(description = PARAM_ID_DESCRIPTION, example = PARAM_ID_EXAMPLE) @PathVariable int id) {
    deleteCocheService.delete(id);
    return ResponseEntity.noContent().build();
  }

  @Operation(summary = UPDATE_SUMMARY, description = UPDATE_DESCRIPTION)
  @ApiResponse(responseCode = HTTP_200, description = UPDATE_200, content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CocheResponse.class)))
  @ApiResponse400
  @ApiResponse404
  @ApiResponse500
  @PutMapping(RUTA_ID)
  public ResponseEntity<CocheResponse> editCoche(
      @Parameter(description = PARAM_ID_DESCRIPTION, example = PARAM_ID_EXAMPLE) @PathVariable int id,
      @Valid @RequestBody CocheRequest cocheRequest) {
    EditCocheCommand comando = cocheMapper.toCommand(id, cocheRequest);
    Coche coche = editCocheService.update(comando);
    return ResponseEntity.ok(cocheMapper.toResponse(coche));
  }
}