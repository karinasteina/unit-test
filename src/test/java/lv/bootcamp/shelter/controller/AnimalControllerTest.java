package lv.bootcamp.shelter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import lv.bootcamp.shelter.config.SecurityConfig;
import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.service.AnimalNotFoundException;
import lv.bootcamp.shelter.service.AnimalService;
import org.json.JSONArray;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Task: REST controller tests with MockMvc and @WebMvcTest.
 *
 * Stub the service with @MockitoBean. Use mockMvc.perform() to make requests
 * and chain .andExpect() calls to verify status, JSON content, and error responses.
 */
@WebMvcTest(AnimalController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class AnimalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AnimalService animalService;

    private AnimalResponse o1 = new AnimalResponse(2L, "Bob", AnimalType.DOG, "Labrador", 2, "Funny", AnimalStatus.AVAILABLE);
    private AnimalResponse o2 = new AnimalResponse(3L, "Anne", AnimalType.CAT, "Sphynx", 3, "Funny", AnimalStatus.AVAILABLE);
    private AnimalResponse o3 = new AnimalResponse(1L, "Rex", AnimalType.DOG, "Labrador", 1, "Funny", AnimalStatus.AVAILABLE);
    @Test
    void findAll_shouldReturnListOfAnimals() throws Exception {
        when(animalService.findAll()).thenReturn(List.of(o1, o2));
        mockMvc.perform(get("/api/animals"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(2))
                .andExpect(MockMvcResultMatchers.jsonPath("[0].name").value("Bob"))
                .andExpect(MockMvcResultMatchers.jsonPath("[1].name").value("Anne"));
    }

    @Test
    void findById_shouldReturn404WhenNotFound() throws Exception {
        when(animalService.findById(99L)).thenThrow(AnimalNotFoundException.class);
        mockMvc.perform(get("/api/animals/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_shouldReturn201WithCreatedAnimal() throws Exception {
        when(animalService.create(any()))
                .thenReturn(o3);
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(
                new AnimalCreateRequest("Rex", AnimalType.DOG, "Labrador",1, "Funny"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Rex"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void create_shouldReturn400WhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(
                new AnimalCreateRequest("", AnimalType.DOG, "Golden Retriever", 2, "Cute")
        ))).andExpect(status().isBadRequest());
    }

    @Test
    void create_shouldReturn400WhenTypeIsNull() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(
                new AnimalCreateRequest("Bobita", null, "Golden Retriever", 2, "Cute")
        ))).andExpect(status().isBadRequest());
    }
}
