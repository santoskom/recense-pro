package cm.recensepro.controller;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.exception.ErrorResponse;
import cm.recensepro.service.LocalisationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/localisations")
@RequiredArgsConstructor
@Tag(name = "Localisations", description = "Gestion des lieux de résidence (région, département, arrondissement, quartier)")
public class LocalisationController {

    private final LocalisationService localisationService;

    @Operation(summary = "Créer une localisation", description = "Refusé si une localisation identique existe déjà.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Localisation créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Localisation déjà existante",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<LocalisationResponseDto> create(@Valid @RequestBody LocalisationRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(localisationService.create(dto));
    }

    @Operation(summary = "Lister les localisations")
    @ApiResponse(responseCode = "200", description = "Liste des localisations")
    @GetMapping
    public ResponseEntity<List<LocalisationResponseDto>> getAll() {
        return ResponseEntity.ok(localisationService.getAll());
    }

    @Operation(summary = "Détail d'une localisation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Localisation trouvée"),
            @ApiResponse(responseCode = "404", description = "Localisation introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<LocalisationResponseDto> getById(
            @Parameter(description = "Identifiant de la localisation", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(localisationService.getById(id));
    }

    @Operation(summary = "Localisations d'une région", description = "Insensible à la casse.")
    @ApiResponse(responseCode = "200", description = "Localisations de la région")
    @GetMapping("/region/{region}")
    public ResponseEntity<List<LocalisationResponseDto>> getByRegion(
            @Parameter(description = "Nom de la région", example = "Centre") @PathVariable String region) {
        return ResponseEntity.ok(localisationService.getByRegion(region));
    }

    @Operation(summary = "Modifier une localisation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Localisation modifiée"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Localisation introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Une localisation identique existe déjà",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<LocalisationResponseDto> update(
            @Parameter(description = "Identifiant de la localisation", example = "1") @PathVariable Long id,
            @Valid @RequestBody LocalisationRequestDto dto) {
        return ResponseEntity.ok(localisationService.update(id, dto));
    }

    @Operation(summary = "Supprimer une localisation",
            description = "Possible uniquement si aucune personne n'y est recensée.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Localisation supprimée"),
            @ApiResponse(responseCode = "400", description = "Localisation encore habitée",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Localisation introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identifiant de la localisation", example = "1") @PathVariable Long id) {
        localisationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
