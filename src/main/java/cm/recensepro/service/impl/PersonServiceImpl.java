package cm.recensepro.service.impl;

import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.dto.StatistiquesRegionDto;
import cm.recensepro.entity.Localisation;
import cm.recensepro.entity.Person;
import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.exception.DuplicateResourceException;
import cm.recensepro.exception.ResourceNotFoundException;
import cm.recensepro.mapper.PersonMapper;
import cm.recensepro.repository.PersonRepository;
import cm.recensepro.service.LocalisationService;
import cm.recensepro.service.PersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private final LocalisationService localisationService; // on dépend de l'interface

    private Person findEntity(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Personne introuvable avec l'id " + id));
    }

    // Mobile : localisationID d'une localisation existante ; Postman/Swagger : objet localisation
    private Localisation localisationDe(PersonRequestDto dto) {
        if (dto.getLocalisationID() != null) {
            return localisationService.getEntity(dto.getLocalisationID());
        }
        return localisationService.findOrCreate(dto.getLocalisation());
    }

    private List<PersonResponseDto> toDtoList(List<Person> persons) {
        return persons.stream().map(PersonMapper::toDto).toList();
    }

    @Override
    public PersonResponseDto recenser(PersonRequestDto dto) {
        // Règle 1 : une personne ne se recense qu'une fois
        if (personRepository.existsByNumeroCni(dto.getNumeroCni().trim())) {
            throw new DuplicateResourceException(
                    "La personne avec la CNI " + dto.getNumeroCni() + " est déjà recensée");
        }
        // Règle 2 : on réutilise la localisation si elle existe déjà
        Localisation localisation = localisationDe(dto);
        Person saved = personRepository.save(PersonMapper.toEntity(dto, localisation));
        return PersonMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PersonResponseDto getById(Long id) {
        return PersonMapper.toDto(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PersonResponseDto getByNumeroCni(String numeroCni) {
        Person p = personRepository.findByNumeroCni(numeroCni)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune personne recensée avec la CNI " + numeroCni));
        return PersonMapper.toDto(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponseDto> getAll() {
        return toDtoList(personRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponseDto> searchByNom(String nom) {
        return toDtoList(personRepository.findByNomContainingIgnoreCase(nom));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponseDto> getByRegion(String region) {
        return toDtoList(personRepository.findByLocalisationRegionIgnoreCase(region));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonResponseDto> getByLocalisation(Long localisationId) {
        localisationService.getById(localisationId); // lève 404 si absente
        return toDtoList(personRepository.findByLocalisationId(localisationId));
    }

    @Override
    @Transactional(readOnly = true)
    public long countByRegion(String region) {
        return personRepository.countByLocalisationRegionIgnoreCase(region);
    }

    @Override
    public PersonResponseDto update(Long id, PersonRequestDto dto) {
        Person p = findEntity(id);
        String nouvelleCni = dto.getNumeroCni().trim();
        // Si la CNI change, elle ne doit pas appartenir à quelqu'un d'autre
        if (!p.getNumeroCni().equals(nouvelleCni) && personRepository.existsByNumeroCni(nouvelleCni)) {
            throw new DuplicateResourceException("La CNI " + nouvelleCni + " est déjà utilisée");
        }
        Localisation localisation = localisationDe(dto);
        PersonMapper.updateEntity(p, dto, localisation);
        return PersonMapper.toDto(personRepository.save(p));
    }

    @Override
    public void delete(Long id) {
        personRepository.delete(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PersonResponseDto> getPage(Pageable pageable) {
        return personRepository.findAll(pageable).map(PersonMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public StatistiquesRegionDto getStatistiques(String region) {
        List<PersonResponseDto> personnes = getByRegion(region);

        Map<String, Long> parSexe = new LinkedHashMap<>();
        for (Sexe s : Sexe.values()) {
            parSexe.put(s.name(), personnes.stream().filter(p -> p.getSexe() == s).count());
        }

        Map<String, Long> parTranche = new LinkedHashMap<>();
        for (String t : TRANCHES) {
            parTranche.put(t, 0L);
        }
        personnes.forEach(p -> parTranche.merge(trancheAge(p.getAge()), 1L, Long::sum));

        return new StatistiquesRegionDto(region, personnes.size(), parSexe, parTranche);
    }

    private static final List<String> TRANCHES = List.of("0-14", "15-24", "25-34", "35-49", "50-64", "65+");

    static String trancheAge(int age) {
        if (age < 15) return "0-14";
        if (age < 25) return "15-24";
        if (age < 35) return "25-34";
        if (age < 50) return "35-49";
        if (age < 65) return "50-64";
        return "65+";
    }
}
