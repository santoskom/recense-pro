package cm.recensepro;

import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.entity.Localisation;
import cm.recensepro.entity.Person;
import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;

import java.time.LocalDate;

/** Jeux de données réutilisés par les tests. */
public final class TestData {

    private TestData() { }

    public static LocalisationRequestDto locDto() {
        return new LocalisationRequestDto("Sud", "Mvila", "Ebolowa 1er", "Nko'ovos");
    }

    public static Localisation loc(Long id) {
        return new Localisation(id, "Sud", "Mvila", "Ebolowa 1er", "Nko'ovos");
    }

    public static PersonRequestDto personDto(String cni) {
        return new PersonRequestDto(cni, "Mballa", "Jean Pierre", LocalDate.of(1998, 4, 12),
                Sexe.MASCULIN, "677112233", "Enseignant", SituationMatrimoniale.MARIE, 2, locDto());
    }

    public static Person person(Long id, String cni, Localisation loc) {
        return new Person(id, cni, "MBALLA", "Jean Pierre", LocalDate.of(1998, 4, 12),
                Sexe.MASCULIN, "677112233", "Enseignant", SituationMatrimoniale.MARIE, 2, loc);
    }
}
