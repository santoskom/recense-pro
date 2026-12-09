package cm.recensepro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Statistiques de recensement d'une région (bonus)")
public class StatistiquesRegionDto {

    @Schema(description = "Région", example = "Centre")
    private String region;

    @Schema(description = "Nombre total de personnes recensées", example = "4")
    private long total;

    @Schema(description = "Répartition par sexe", example = "{\"MASCULIN\": 2, \"FEMININ\": 2}")
    private Map<String, Long> parSexe;

    @Schema(description = "Répartition par tranche d'âge",
            example = "{\"0-14\": 0, \"15-24\": 1, \"25-34\": 2, \"35-49\": 1, \"50-64\": 0, \"65+\": 0}")
    private Map<String, Long> parTrancheAge;
}
