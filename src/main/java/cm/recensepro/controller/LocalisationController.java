package cm.recensepro.controller;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.service.LocalisationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/localisations")
@RequiredArgsConstructor
public class LocalisationController {

    private final LocalisationService localisationService;

    @PostMapping
    public ResponseEntity<LocalisationResponseDto> create(@Valid @RequestBody LocalisationRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(localisationService.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<LocalisationResponseDto>> getAll() {
        return ResponseEntity.ok(localisationService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocalisationResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(localisationService.getById(id));
    }

    @GetMapping("/region/{region}")
    public ResponseEntity<List<LocalisationResponseDto>> getByRegion(@PathVariable String region) {
        return ResponseEntity.ok(localisationService.getByRegion(region));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LocalisationResponseDto> update(@PathVariable Long id,
                                                          @Valid @RequestBody LocalisationRequestDto dto) {
        return ResponseEntity.ok(localisationService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        localisationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
