package com.iglesia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Tests de integración para PersonController.
 * Verifica los endpoints POST y GET de /api/people
 */
@SpringBootTest
@AutoConfigureMockMvc
public class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private ChurchRepository churchRepository;

    /**
     * Test: Crear una persona (POST /api/people)
     * Verifica que se puede crear una persona válida
     */
    @Test
    public void testCreatePerson() throws Exception {
        //确保有一个church存在
        Church church = new Church();
        church.setName("Iglesia Test");
        church.setAddress("Direccion Test");
        church = churchRepository.save(church);

        // Crear persona usando PersonBuilder
        Person person = Person.builder()
                .firstName("Juan")
                .lastName("Perez")
                .document("12345678")
                .phone("+5911234567")
                .email("juan@test.com")
                .church(church)
                .build();

        mockMvc.perform(post("/api/people")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(person)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Juan"))
                .andExpect(jsonPath("$.lastName").value("Perez"))
                .andExpect(jsonPath("$.document").value("12345678"));
    }

    /**
     * Test: Listar todas las personas (GET /api/people)
     * Verifica que el endpoint retorna una lista
     */
    @Test
    public void testListPersons() throws Exception {
        //确保有一个church存在
        Church church = new Church();
        church.setName("Iglesia Test 2");
        church.setAddress("Direccion Test 2");
        church = churchRepository.save(church);

        // Crear una persona de prueba
        Person person = new Person();
        person.setFirstName("Maria");
        person.setLastName("Garcia");
        person.setChurch(church);
        personRepository.save(person);

        mockMvc.perform(get("/api/people"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    /**
     * Test: Validar que no se puede crear persona sin nombre
     * Verifica que la validación funciona
     */
    @Test
    public void testCreatePersonWithoutName() throws Exception {
        //确保有一个church存在
        Church church = new Church();
        church.setName("Iglesia Test 3");
        churchRepository.save(church);

        String json = "{\"lastName\": \" Lopez \", \"document\": \"87654321\"}";

        mockMvc.perform(post("/api/people")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }
}

