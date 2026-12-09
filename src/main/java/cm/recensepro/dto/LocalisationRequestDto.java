package cm.recensepro.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocalisationRequestDto {

    @NotBlank(message = "La région est obligatoire")
    private String region;

    @NotBlank(message = "Le département est obligatoire")
    private String departement;

    @NotBlank(message = "L'arrondissement est obligatoire")
    private String arrondissement;

    @NotBlank(message = "Le quartier est obligatoire")
    private String quartier;
}
