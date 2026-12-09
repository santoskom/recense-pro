package cm.recensepro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Localisation renvoyée par l'API")
public class LocalisationResponseDto {

    @Schema(description = "Identifiant de la localisation", example = "1")
    private Long id;

    @Schema(description = "Région du Cameroun", example = "Sud")
    private String region;

    @Schema(description = "Département", example = "Mvila")
    private String departement;

    @Schema(description = "Arrondissement", example = "Ebolowa 1er")
    private String arrondissement;

    @Schema(description = "Quartier", example = "Nko'ovos")
    private String quartier;
}
