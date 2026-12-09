package cm.recensepro.dto;

import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonRequestDto {

    @NotBlank(message = "Le numéro de CNI est obligatoire")
    @Size(min = 9, max = 20, message = "Le numéro de CNI doit contenir entre 9 et 20 caractères")
    private String numeroCni;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    @NotNull(message = "Le sexe est obligatoire (MASCULIN ou FEMININ)")
    private Sexe sexe;

    @Pattern(regexp = "^6\\d{8}$", message = "Le téléphone doit contenir 9 chiffres et commencer par 6")
    private String telephone;

    private String profession;

    private SituationMatrimoniale situationMatrimoniale;

    @Min(value = 0, message = "Le nombre d'enfants ne peut pas être négatif")
    private Integer nombreEnfants;

    @Valid
    @NotNull(message = "La localisation est obligatoire")
    private LocalisationRequestDto localisation;
}
