package cm.recensepro.controller;

import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.dto.StatistiquesRegionDto;
import cm.recensepro.exception.ErrorResponse;
import cm.recensepro.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/v1/persons", "/api/v1/personnes"})
@RequiredArgsConstructor
@Tag(name = "Personnes", description = "Recensement des citoyens : inscription, consultation, recherches, modification")
public class PersonController {

    private final PersonService personService;

    // Se recenser
    @Operation(summary = "Se recenser",
            description = "Enregistre une nouvelle personne avec son lieu de résidence. La localisation est "
                    + "réutilisée si elle existe déjà (pas de doublon). Le nom est stocké en majuscules et l'âge est calculé.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Personne recensée"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou JSON illisible",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "CNI déjà recensée",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<PersonResponseDto> recenser(@Valid @RequestBody PersonRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personService.recenser(dto));
    }

    @Operation(summary = "Lister toutes les personnes", description = "Renvoie toutes les personnes recensées.")
    @ApiResponse(responseCode = "200", description = "Liste des personnes (éventuellement vide)")
    @GetMapping
    public ResponseEntity<List<PersonResponseDto>> getAll() {
        return ResponseEntity.ok(personService.getAll());
    }

    @Operation(summary = "Lister les personnes page par page (bonus)",
            description = "Exemple : /api/v1/persons/page?page=0&size=5&sort=nom,asc")
    @ApiResponse(responseCode = "200", description = "Une page de personnes avec les métadonnées de pagination")
    @GetMapping("/page")
    public ResponseEntity<Page<PersonResponseDto>> getPage(
            @ParameterObject @PageableDefault(size = 10, sort = "nom", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(personService.getPage(pageable));
    }

    @Operation(summary = "Statistiques d'une région (bonus)",
            description = "Répartition des personnes recensées par sexe et par tranche d'âge.")
    @ApiResponse(responseCode = "200", description = "Statistiques de la région")
    @GetMapping("/region/{region}/stats")
    public ResponseEntity<StatistiquesRegionDto> statistiques(
            @Parameter(description = "Nom de la région", example = "Centre") @PathVariable String region) {
        return ResponseEntity.ok(personService.getStatistiques(region));
    }

    @Operation(summary = "Détail d'une personne", description = "Recherche une personne par son identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Personne trouvée"),
            @ApiResponse(responseCode = "404", description = "Aucune personne avec cet id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<PersonResponseDto> getById(
            @Parameter(description = "Identifiant de la personne", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(personService.getById(id));
    }

    @Operation(summary = "Rechercher par numéro de CNI")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Personne trouvée"),
            @ApiResponse(responseCode = "404", description = "Aucune personne avec cette CNI",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/cni/{numeroCni}")
    public ResponseEntity<PersonResponseDto> getByCni(
            @Parameter(description = "Numéro de CNI", example = "112233445") @PathVariable String numeroCni) {
        return ResponseEntity.ok(personService.getByNumeroCni(numeroCni));
    }

    // Exemple : /api/v1/persons/search?nom=mba
    @Operation(summary = "Rechercher par nom",
            description = "Recherche partielle et insensible à la casse : « mba » trouve MBALLA et ESSOMBA.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Personnes correspondantes"),
            @ApiResponse(responseCode = "400", description = "Paramètre nom manquant",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<List<PersonResponseDto>> searchByNom(
            @Parameter(description = "Tout ou partie du nom", example = "mba") @RequestParam String nom) {
        return ResponseEntity.ok(personService.searchByNom(nom));
    }

    @Operation(summary = "Personnes d'une région", description = "Insensible à la casse (sud = Sud).")
    @ApiResponse(responseCode = "200", description = "Personnes résidant dans la région")
    @GetMapping("/region/{region}")
    public ResponseEntity<List<PersonResponseDto>> getByRegion(
            @Parameter(description = "Nom de la région", example = "Sud") @PathVariable String region) {
        return ResponseEntity.ok(personService.getByRegion(region));
    }

    @Operation(summary = "Nombre de recensés d'une région")
    @ApiResponse(responseCode = "200", description = "Objet { region, nombrePersonnes }")
    @GetMapping("/region/{region}/count")
    public ResponseEntity<Map<String, Object>> countByRegion(
            @Parameter(description = "Nom de la région", example = "Sud") @PathVariable String region) {
        return ResponseEntity.ok(Map.of(
                "region", region,
                "nombrePersonnes", personService.countByRegion(region)));
    }

    @Operation(summary = "Personnes d'une localisation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Personnes de la localisation"),
            @ApiResponse(responseCode = "404", description = "Localisation introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/localisation/{localisationId}")
    public ResponseEntity<List<PersonResponseDto>> getByLocalisation(
            @Parameter(description = "Identifiant de la localisation", example = "1") @PathVariable Long localisationId) {
        return ResponseEntity.ok(personService.getByLocalisation(localisationId));
    }

    @Operation(summary = "Modifier une personne",
            description = "Remplace les informations de la personne. Si la localisation change, elle est "
                    + "retrouvée ou créée automatiquement.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Personne modifiée"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Personne introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Nouvelle CNI déjà utilisée",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<PersonResponseDto> update(
            @Parameter(description = "Identifiant de la personne", example = "1") @PathVariable Long id,
            @Valid @RequestBody PersonRequestDto dto) {
        return ResponseEntity.ok(personService.update(id, dto));
    }

    @Operation(summary = "Supprimer une personne")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Personne supprimée"),
            @ApiResponse(responseCode = "404", description = "Personne introuvable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identifiant de la personne", example = "1") @PathVariable Long id) {
        personService.delete(id);
        return ResponseEntity.noContent().build(); // 204
    }
}
