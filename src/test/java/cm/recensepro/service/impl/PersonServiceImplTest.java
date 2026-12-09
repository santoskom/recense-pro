package cm.recensepro.service.impl;

import cm.recensepro.TestData;
import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.entity.Localisation;
import cm.recensepro.entity.Person;
import cm.recensepro.exception.DuplicateResourceException;
import cm.recensepro.exception.ResourceNotFoundException;
import cm.recensepro.repository.PersonRepository;
import cm.recensepro.service.LocalisationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import cm.recensepro.dto.StatistiquesRegionDto;
import cm.recensepro.entity.enums.Sexe;
import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires du service Person : Mockito pur, aucun contexte Spring. */
@ExtendWith(MockitoExtension.class)
class PersonServiceImplTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private LocalisationService localisationService;

    @InjectMocks
    private PersonServiceImpl personService;

    private final Localisation loc = TestData.loc(1L);

    @Test
    @DisplayName("recenser : une nouvelle personne est enregistrée, nom en majuscules et âge calculé")
    void recenser_ok() {
        PersonRequestDto dto = TestData.personDto("112233445");
        when(personRepository.existsByNumeroCni("112233445")).thenReturn(false);
        when(localisationService.findOrCreate(dto.getLocalisation())).thenReturn(loc);
        when(personRepository.save(any(Person.class))).thenAnswer(inv -> {
            Person p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PersonResponseDto res = personService.recenser(dto);

        assertThat(res.getId()).isEqualTo(10L);
        assertThat(res.getNom()).isEqualTo("MBALLA");
        assertThat(res.getAge()).isGreaterThanOrEqualTo(28);
        assertThat(res.getLocalisation().getId()).isEqualTo(1L);
        verify(personRepository).save(any(Person.class));
    }

    @Test
    @DisplayName("recenser : une CNI déjà recensée lève DuplicateResourceException")
    void recenser_cniEnDouble() {
        when(personRepository.existsByNumeroCni("112233445")).thenReturn(true);

        assertThatThrownBy(() -> personService.recenser(TestData.personDto("112233445")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("déjà recensée");
        verify(personRepository, never()).save(any());
        verifyNoInteractions(localisationService);
    }

    @Test
    @DisplayName("getById : une personne introuvable lève ResourceNotFoundException")
    void getById_introuvable() {
        when(personRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.getById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("getById : renvoie la personne existante")
    void getById_ok() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(TestData.person(1L, "112233445", loc)));

        assertThat(personService.getById(1L).getNumeroCni()).isEqualTo("112233445");
    }

    @Test
    @DisplayName("update : une CNI déjà prise par une autre personne lève DuplicateResourceException")
    void update_cniDejaPrise() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(TestData.person(1L, "112233445", loc)));
        when(personRepository.existsByNumeroCni("999888777")).thenReturn(true);

        assertThatThrownBy(() -> personService.update(1L, TestData.personDto("999888777")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(personRepository, never()).save(any());
    }

    @Test
    @DisplayName("update : garder sa propre CNI et changer de quartier associe la nouvelle localisation")
    void update_ok() {
        Person existante = TestData.person(1L, "112233445", loc);
        PersonRequestDto dto = TestData.personDto("112233445");
        dto.getLocalisation().setQuartier("Angalé");
        Localisation nouvelle = new Localisation(2L, "Sud", "Mvila", "Ebolowa 1er", "Angalé");
        when(personRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(localisationService.findOrCreate(dto.getLocalisation())).thenReturn(nouvelle);
        when(personRepository.save(existante)).thenReturn(existante);

        PersonResponseDto res = personService.update(1L, dto);

        assertThat(res.getLocalisation().getQuartier()).isEqualTo("Angalé");
        verify(personRepository, never()).existsByNumeroCni(any());
    }

    @Test
    @DisplayName("delete : supprime la personne existante")
    void delete_ok() {
        Person p = TestData.person(1L, "112233445", loc);
        when(personRepository.findById(1L)).thenReturn(Optional.of(p));

        personService.delete(1L);

        verify(personRepository).delete(p);
    }

    @Test
    @DisplayName("delete : une personne introuvable lève ResourceNotFoundException")
    void delete_introuvable() {
        when(personRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.delete(5L)).isInstanceOf(ResourceNotFoundException.class);
        verify(personRepository, never()).delete(any());
    }

    @Test
    @DisplayName("getByNumeroCni : trouvé puis introuvable")
    void getByCni() {
        when(personRepository.findByNumeroCni("112233445"))
                .thenReturn(Optional.of(TestData.person(1L, "112233445", loc)));
        when(personRepository.findByNumeroCni("000000000")).thenReturn(Optional.empty());

        assertThat(personService.getByNumeroCni("112233445").getId()).isEqualTo(1L);
        assertThatThrownBy(() -> personService.getByNumeroCni("000000000"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("recherches : liste, nom, région, localisation et comptage")
    void recherches() {
        Person p = TestData.person(1L, "112233445", loc);
        when(personRepository.findAll()).thenReturn(List.of(p));
        when(personRepository.findByNomContainingIgnoreCase("mba")).thenReturn(List.of(p));
        when(personRepository.findByLocalisationRegionIgnoreCase("sud")).thenReturn(List.of(p));
        when(personRepository.findByLocalisationId(1L)).thenReturn(List.of(p));
        when(personRepository.countByLocalisationRegionIgnoreCase("sud")).thenReturn(1L);

        assertThat(personService.getAll()).hasSize(1);
        assertThat(personService.searchByNom("mba")).extracting("nom").containsExactly("MBALLA");
        assertThat(personService.getByRegion("sud")).hasSize(1);
        assertThat(personService.getByLocalisation(1L)).hasSize(1);
        assertThat(personService.countByRegion("sud")).isEqualTo(1L);
        verify(localisationService).getById(1L); // contrôle d'existence de la localisation
    }

    @Test
    @DisplayName("bonus : pagination")
    void pagination() {
        PageRequest pr = PageRequest.of(0, 5);
        when(personRepository.findAll(pr)).thenReturn(new PageImpl<>(List.of(TestData.person(1L, "112233445", loc)), pr, 1));

        assertThat(personService.getPage(pr).getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("bonus : statistiques par sexe et par tranche d'âge")
    void statistiques() {
        Person femme = TestData.person(2L, "223344556", loc);
        femme.setSexe(Sexe.FEMININ);
        femme.setDateNaissance(LocalDate.now().minusYears(70));
        when(personRepository.findByLocalisationRegionIgnoreCase("Sud"))
                .thenReturn(List.of(TestData.person(1L, "112233445", loc), femme));

        StatistiquesRegionDto stats = personService.getStatistiques("Sud");

        assertThat(stats.getTotal()).isEqualTo(2);
        assertThat(stats.getParSexe()).containsEntry("MASCULIN", 1L).containsEntry("FEMININ", 1L);
        assertThat(stats.getParTrancheAge()).containsEntry("65+", 1L).containsEntry("25-34", 1L);
    }

    @Test
    @DisplayName("bonus : bornes des tranches d'âge")
    void tranches() {
        assertThat(PersonServiceImpl.trancheAge(0)).isEqualTo("0-14");
        assertThat(PersonServiceImpl.trancheAge(15)).isEqualTo("15-24");
        assertThat(PersonServiceImpl.trancheAge(34)).isEqualTo("25-34");
        assertThat(PersonServiceImpl.trancheAge(35)).isEqualTo("35-49");
        assertThat(PersonServiceImpl.trancheAge(64)).isEqualTo("50-64");
        assertThat(PersonServiceImpl.trancheAge(65)).isEqualTo("65+");
    }
}
