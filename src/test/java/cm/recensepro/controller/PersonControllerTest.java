package cm.recensepro.controller;

import cm.recensepro.TestData;
import cm.recensepro.dto.LocalisationResponseDto;
import cm.recensepro.dto.PersonRequestDto;
import cm.recensepro.dto.PersonResponseDto;
import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import cm.recensepro.exception.DuplicateResourceException;
import cm.recensepro.exception.ResourceNotFoundException;
import cm.recensepro.service.PersonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Test de la couche web seule : le service est remplacé par un mock. */
@WebMvcTest(PersonController.class)
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PersonService personService;

    private PersonResponseDto reponse() {
        return new PersonResponseDto(1L, "112233445", "MBALLA", "Jean Pierre", LocalDate.of(1998, 4, 12), 28,
                Sexe.MASCULIN, "677112233", "Enseignant", SituationMatrimoniale.MARIE, 2,
                new LocalisationResponseDto(1L, "Sud", "Mvila", "Ebolowa 1er", "Nko'ovos"));
    }

    @Test
    @DisplayName("POST /api/v1/persons -> 201 Created")
    void recenser_201() throws Exception {
        when(personService.recenser(any(PersonRequestDto.class))).thenReturn(reponse());

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TestData.personDto("112233445"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("MBALLA"))
                .andExpect(jsonPath("$.localisation.region").value("Sud"));
    }

    @Test
    @DisplayName("POST avec téléphone invalide et nom vide -> 400 avec le détail par champ")
    void recenser_400_validation() throws Exception {
        PersonRequestDto dto = TestData.personDto("112233445");
        dto.setTelephone("22233");
        dto.setNom("");

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Données invalides"))
                .andExpect(jsonPath("$.errors.telephone").exists())
                .andExpect(jsonPath("$.errors.nom").exists());
        verifyNoInteractions(personService);
    }

    @Test
    @DisplayName("POST avec sexe inconnu (HOMME) -> 400 corps illisible")
    void recenser_400_enumInvalide() throws Exception {
        String json = objectMapper.writeValueAsString(TestData.personDto("112233445"))
                .replace("\"MASCULIN\"", "\"HOMME\"");

        mockMvc.perform(post("/api/v1/persons").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.startsWith("Corps de la requête illisible")));
    }

    @Test
    @DisplayName("POST avec une CNI déjà recensée -> 409 Conflict")
    void recenser_409() throws Exception {
        when(personService.recenser(any())).thenThrow(
                new DuplicateResourceException("La personne avec la CNI 112233445 est déjà recensée"));

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TestData.personDto("112233445"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("GET /api/v1/persons/999 -> 404 Not Found")
    void getById_404() throws Exception {
        when(personService.getById(999L)).thenThrow(new ResourceNotFoundException("Personne introuvable avec l'id 999"));

        mockMvc.perform(get("/api/v1/persons/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/api/v1/persons/999"));
    }

    @Test
    @DisplayName("GET /api/v1/persons/search?nom=mba -> 200")
    void search_200() throws Exception {
        when(personService.searchByNom("mba")).thenReturn(List.of(reponse()));

        mockMvc.perform(get("/api/v1/persons/search").param("nom", "mba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("MBALLA"));
    }

    @Test
    @DisplayName("GET /api/v1/persons/region/sud/count -> 200")
    void count_200() throws Exception {
        when(personService.countByRegion("sud")).thenReturn(2L);

        mockMvc.perform(get("/api/v1/persons/region/sud/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombrePersonnes").value(2));
    }

    @Test
    @DisplayName("DELETE /api/v1/persons/1 -> 204 No Content")
    void delete_204() throws Exception {
        mockMvc.perform(delete("/api/v1/persons/1")).andExpect(status().isNoContent());
        verify(personService).delete(1L);
    }
}
