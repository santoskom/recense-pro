package cm.recensepro.controller;

import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/persons")
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;

    // Se recenser
    @PostMapping
    public ResponseEntity<PersonResponseDto> recenser(@Valid @RequestBody PersonRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personService.recenser(dto));
    }

    @GetMapping
    public ResponseEntity<List<PersonResponseDto>> getAll() {
        return ResponseEntity.ok(personService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(personService.getById(id));
    }

    @GetMapping("/cni/{numeroCni}")
    public ResponseEntity<PersonResponseDto> getByCni(@PathVariable String numeroCni) {
        return ResponseEntity.ok(personService.getByNumeroCni(numeroCni));
    }

    // Exemple : /api/v1/persons/search?nom=mba
    @GetMapping("/search")
    public ResponseEntity<List<PersonResponseDto>> searchByNom(@RequestParam String nom) {
        return ResponseEntity.ok(personService.searchByNom(nom));
    }

    @GetMapping("/region/{region}")
    public ResponseEntity<List<PersonResponseDto>> getByRegion(@PathVariable String region) {
        return ResponseEntity.ok(personService.getByRegion(region));
    }

    @GetMapping("/region/{region}/count")
    public ResponseEntity<Map<String, Object>> countByRegion(@PathVariable String region) {
        return ResponseEntity.ok(Map.of(
                "region", region,
                "nombrePersonnes", personService.countByRegion(region)));
    }

    @GetMapping("/localisation/{localisationId}")
    public ResponseEntity<List<PersonResponseDto>> getByLocalisation(@PathVariable Long localisationId) {
        return ResponseEntity.ok(personService.getByLocalisation(localisationId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonResponseDto> update(@PathVariable Long id,
                                                    @Valid @RequestBody PersonRequestDto dto) {
        return ResponseEntity.ok(personService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        personService.delete(id);
        return ResponseEntity.noContent().build(); // 204
    }
}
