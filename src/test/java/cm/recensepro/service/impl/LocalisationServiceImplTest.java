package cm.recensepro.service.impl;

import cm.recensepro.TestData;
import cm.recensepro.dto.LocalisationRequestDto;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.entity.Localisation;
import cm.recensepro.exception.BusinessException;
import cm.recensepro.exception.DuplicateResourceException;
import cm.recensepro.exception.ResourceNotFoundException;
import cm.recensepro.repository.LocalisationRepository;
import cm.recensepro.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalisationServiceImplTest {

    @Mock
    private LocalisationRepository localisationRepository;

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private LocalisationServiceImpl localisationService;

    private LocalisationRequestDto dto;

    @BeforeEach
    void setUp() {
        dto = TestData.locDto();
    }

    private void aucuneLocalisationIdentique() {
        when(localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        any(), any(), any(), any()))
                .thenReturn(Optional.empty());
    }

    private void localisationIdentique(Localisation l) {
        when(localisationRepository
                .findByRegionIgnoreCaseAndDepartementIgnoreCaseAndArrondissementIgnoreCaseAndQuartierIgnoreCase(
                        any(), any(), any(), any()))
                .thenReturn(Optional.of(l));
    }

    @Test
    @DisplayName("create : enregistre une nouvelle localisation")
    void create_ok() {
        aucuneLocalisationIdentique();
        when(localisationRepository.save(any(Localisation.class))).thenAnswer(inv -> {
            Localisation l = inv.getArgument(0);
            l.setId(1L);
            return l;
        });

        LocalisationResponseDto res = localisationService.create(dto);

        assertThat(res.getId()).isEqualTo(1L);
        assertThat(res.getQuartier()).isEqualTo("Nko'ovos");
    }

    @Test
    @DisplayName("create : une localisation identique lève DuplicateResourceException")
    void create_doublon() {
        localisationIdentique(TestData.loc(1L));

        assertThatThrownBy(() -> localisationService.create(dto))
                .isInstanceOf(DuplicateResourceException.class);
        verify(localisationRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete : refusé si des personnes habitent la localisation (BusinessException)")
    void delete_localisationHabitee() {
        when(localisationRepository.findById(1L)).thenReturn(Optional.of(TestData.loc(1L)));
        when(personRepository.existsByLocalisationId(1L)).thenReturn(true);

        assertThatThrownBy(() -> localisationService.delete(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Impossible de supprimer");
        verify(localisationRepository, never()).delete(any());
    }

    @Test
    @DisplayName("delete : supprime une localisation vide")
    void delete_ok() {
        Localisation l = TestData.loc(1L);
        when(localisationRepository.findById(1L)).thenReturn(Optional.of(l));
        when(personRepository.existsByLocalisationId(1L)).thenReturn(false);

        localisationService.delete(1L);

        verify(localisationRepository).delete(l);
    }

    @Test
    @DisplayName("getById : localisation introuvable -> ResourceNotFoundException")
    void getById_introuvable() {
        when(localisationRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> localisationService.getById(42L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findOrCreate : réutilise la localisation existante sans en créer une nouvelle")
    void findOrCreate_reutilise() {
        Localisation existante = TestData.loc(7L);
        localisationIdentique(existante);

        assertThat(localisationService.findOrCreate(dto)).isSameAs(existante);
        verify(localisationRepository, never()).save(any());
    }

    @Test
    @DisplayName("findOrCreate : crée la localisation si elle n'existe pas")
    void findOrCreate_cree() {
        aucuneLocalisationIdentique();
        when(localisationRepository.save(any(Localisation.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(localisationService.findOrCreate(dto).getRegion()).isEqualTo("Sud");
        verify(localisationRepository).save(any(Localisation.class));
    }

    @Test
    @DisplayName("update : refusé si une autre localisation identique existe")
    void update_doublon() {
        when(localisationRepository.findById(1L)).thenReturn(Optional.of(TestData.loc(1L)));
        localisationIdentique(TestData.loc(2L));

        assertThatThrownBy(() -> localisationService.update(1L, dto))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("update : met à jour la localisation")
    void update_ok() {
        Localisation l = TestData.loc(1L);
        when(localisationRepository.findById(1L)).thenReturn(Optional.of(l));
        aucuneLocalisationIdentique();
        when(localisationRepository.save(l)).thenReturn(l);
        dto.setQuartier("Angalé");

        assertThat(localisationService.update(1L, dto).getQuartier()).isEqualTo("Angalé");
    }

    @Test
    @DisplayName("getAll, getById et getByRegion")
    void lectures() {
        when(localisationRepository.findAll()).thenReturn(List.of(TestData.loc(1L)));
        when(localisationRepository.findById(1L)).thenReturn(Optional.of(TestData.loc(1L)));
        when(localisationRepository.findByRegionIgnoreCase("sud")).thenReturn(List.of(TestData.loc(1L)));

        assertThat(localisationService.getAll()).hasSize(1);
        assertThat(localisationService.getById(1L).getRegion()).isEqualTo("Sud");
        assertThat(localisationService.getByRegion("sud")).hasSize(1);
    }
}
