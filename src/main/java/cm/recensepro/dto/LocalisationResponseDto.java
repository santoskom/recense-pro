package cm.recensepro.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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

    // Même identifiant, sous le nom utilisé par l'application mobile Android
    @JsonProperty("localisationId")
    @Schema(description = "Identifiant (copie de id, pour l'application mobile)", example = "1")
    public Long getLocalisationId() {
        return id;
    }
}
