package cm.recensepro.dto;

import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@Schema(description = "Formulaire de recensement envoyé par le citoyen (avec sa localisation)")
public class PersonRequestDto {

    @Schema(description = "Numéro de la carte nationale d'identité (unique)", example = "112233445",
            minLength = 9, maxLength = 20, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Le numéro de CNI est obligatoire")
    @Size(min = 9, max = 20, message = "Le numéro de CNI doit contenir entre 9 et 20 caractères")
    private String numeroCni;

    @Schema(description = "Nom de famille (enregistré en majuscules)", example = "Mballa",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @Schema(description = "Prénom(s)", example = "Jean Pierre", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @Schema(description = "Date de naissance au format aaaa-mm-jj, dans le passé", example = "1998-04-12",
            type = "string", format = "date", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    @Schema(description = "Sexe", example = "MASCULIN", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Le sexe est obligatoire (MASCULIN ou FEMININ)")
    private Sexe sexe;

    @Schema(description = "Téléphone camerounais : 9 chiffres commençant par 6", example = "677112233",
            pattern = "^6\\d{8}$")
    @Pattern(regexp = "^6\\d{8}$", message = "Le téléphone doit contenir 9 chiffres et commencer par 6")
    private String telephone;

    @Schema(description = "Profession (facultatif)", example = "Enseignant")
    private String profession;

    @Schema(description = "Situation matrimoniale", example = "MARIE")
    private SituationMatrimoniale situationMatrimoniale;

    @Schema(description = "Nombre d'enfants (0 par défaut)", example = "2", minimum = "0")
    @Min(value = 0, message = "Le nombre d'enfants ne peut pas être négatif")
    private Integer nombreEnfants;

    @Schema(description = "Lieu de résidence ; réutilisé s'il existe déjà, créé sinon",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    private LocalisationRequestDto localisation;

    @Schema(description = "Identifiant d'une localisation existante (utilisé par l'application mobile), "
            + "à la place de l'objet localisation", example = "1")
    @JsonProperty("localisationID")
    private Long localisationID;

    public PersonRequestDto(String numeroCni, String nom, String prenom, LocalDate dateNaissance,
                            Sexe sexe, String telephone, String profession,
                            SituationMatrimoniale situationMatrimoniale, Integer nombreEnfants,
                            LocalisationRequestDto localisation) {
        this.numeroCni = numeroCni;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.sexe = sexe;
        this.telephone = telephone;
        this.profession = profession;
        this.situationMatrimoniale = situationMatrimoniale;
        this.nombreEnfants = nombreEnfants;
        this.localisation = localisation;
    }

    // Il faut l'objet localisation (Postman, Swagger) ou son identifiant (application mobile)
    @JsonIgnore
    @AssertTrue(message = "La localisation est obligatoire")
    public boolean isLocalisationFournie() {
        return localisation != null || localisationID != null;
    }
}
