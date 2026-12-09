package cm.recensepro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocalisationResponseDto {

    private Long id;
    private String region;
    private String departement;
    private String arrondissement;
    private String quartier;
}
