package cm.recensepro.service;

import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.dto.StatistiquesRegionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PersonService {

    PersonResponseDto recenser(PersonRequestDto dto);

    PersonResponseDto getById(Long id);

    PersonResponseDto getByNumeroCni(String numeroCni);

    List<PersonResponseDto> getAll();

    List<PersonResponseDto> searchByNom(String nom);

    List<PersonResponseDto> getByRegion(String region);

    List<PersonResponseDto> getByLocalisation(Long localisationId);

    long countByRegion(String region);

    PersonResponseDto update(Long id, PersonRequestDto dto);

    void delete(Long id);

    // Bonus : pagination et tri
    Page<PersonResponseDto> getPage(Pageable pageable);

    // Bonus : répartition par sexe et par tranche d'âge pour une région
    StatistiquesRegionDto getStatistiques(String region);
}
