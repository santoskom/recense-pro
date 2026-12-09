package cm.recensepro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lieu de résidence envoyé par le client")
public class LocalisationRequestDto {

    @Schema(description = "Région du Cameroun", example = "Sud", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "La région est obligatoire")
    private String region;

    @Schema(description = "Département", example = "Mvila", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Le département est obligatoire")
    private String departement;

    @Schema(description = "Arrondissement", example = "Ebolowa 1er", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "L'arrondissement est obligatoire")
    private String arrondissement;

    @Schema(description = "Quartier", example = "Nko'ovos", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Le quartier est obligatoire")
    private String quartier;
}
