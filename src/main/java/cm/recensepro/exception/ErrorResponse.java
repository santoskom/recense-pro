package cm.recensepro.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Format uniforme des réponses d'erreur")
public class ErrorResponse {

    @Schema(description = "Date et heure de l'erreur", example = "2026-12-09T20:15:30")
    private LocalDateTime timestamp;

    @Schema(description = "Code HTTP", example = "400")
    private int status;

    @Schema(description = "Message lisible", example = "Données invalides")
    private String message;

    @Schema(description = "URL appelée", example = "/api/v1/persons")
    private String path;

    @Schema(description = "Détail par champ (erreurs de validation uniquement)",
            example = "{\"telephone\": \"Le téléphone doit contenir 9 chiffres et commencer par 6\"}")
    private Map<String, String> errors; // détail par champ (validation)
}
