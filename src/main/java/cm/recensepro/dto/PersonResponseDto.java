package cm.recensepro.dto;

import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonResponseDto {

    private Long id;
    private String numeroCni;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private int age;
    private Sexe sexe;
    private String telephone;
    private String profession;
    private SituationMatrimoniale situationMatrimoniale;
    private Integer nombreEnfants;
    private LocalisationResponseDto localisation;
}
