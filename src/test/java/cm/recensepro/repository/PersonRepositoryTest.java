package cm.recensepro.repository;

import cm.recensepro.TestData;
import cm.recensepro.entity.Localisation;
import cm.recensepro.entity.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

/** Test d'intégration de la couche JPA sur une base H2 en mémoire. */
@DataJpaTest
class PersonRepositoryTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private LocalisationRepository localisationRepository;

    private Localisation sud;

    @BeforeEach
    void setUp() {
        sud = localisationRepository.save(new Localisation(null, "Sud", "Mvila", "Ebolowa 1er", "Nko'ovos"));
        Localisation littoral = localisationRepository.save(
                new Localisation(null, "Littoral", "Wouri", "Douala 5e", "Bonamoussadi"));

        personRepository.save(TestData.person(null, "112233445", sud));
        Person p2 = TestData.person(null, "223344556", sud);
        p2.setNom("ESSOMBA");
        personRepository.save(p2);
        Person p3 = TestData.person(null, "334455667", littoral);
        p3.setNom("NJOYA");
        personRepository.save(p3);
    }

    @Test
    @DisplayName("existsByNumeroCni : vrai pour une CNI enregistrée, faux sinon")
    void existsByNumeroCni() {
        assertThat(personRepository.existsByNumeroCni("112233445")).isTrue();
        assertThat(personRepository.existsByNumeroCni("000000000")).isFalse();
    }

    @Test
    @DisplayName("findByLocalisationRegionIgnoreCase : jointure Person -> Localisation, insensible à la casse")
    void findByLocalisationRegionIgnoreCase() {
        assertThat(personRepository.findByLocalisationRegionIgnoreCase("sud"))
                .extracting(Person::getNom)
                .containsExactlyInAnyOrder("MBALLA", "ESSOMBA");
        assertThat(personRepository.findByLocalisationRegionIgnoreCase("LITTORAL")).hasSize(1);
        assertThat(personRepository.findByLocalisationRegionIgnoreCase("Nord")).isEmpty();
    }

    @Test
    @DisplayName("méthodes complémentaires : recherche par nom, comptage, localisation habitée")
    void autresMethodes() {
        assertThat(personRepository.findByNomContainingIgnoreCase("mba")).hasSize(2); // MBALLA, ESSOMBA
        assertThat(personRepository.countByLocalisationRegionIgnoreCase("SUD")).isEqualTo(2);
        assertThat(personRepository.existsByLocalisationId(sud.getId())).isTrue();
        assertThat(personRepository.findByNumeroCni("334455667")).isPresent();
    }

    @Test
    @DisplayName("LocalisationRepository : retrouver une localisation exacte sans tenir compte de la casse")
    void localisationExacte() {
        assertThat(localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        "SUD", "mvila", "EBOLOWA 1ER", "nko'ovos"))
                .isPresent();
    }
}
