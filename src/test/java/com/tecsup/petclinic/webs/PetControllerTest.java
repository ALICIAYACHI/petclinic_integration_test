package com.tecsup.petclinic.webs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.tecsup.petclinic.dtos.PetDTO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para PetController
 * usando MockMvc y base de datos H2 (perfil test).
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")   // Usa application-test.yml (H2)
@Transactional            // Rollback automático tras cada test
@Rollback
public class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper; // ✅ Spring inyecta su propio mapper

    /**
     * Lista todos los pets
     */
    @Test
    public void testFindAllPets() throws Exception {
        this.mockMvc.perform(get("/pets"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andDo(print());
    }

    /**
     * Busca un pet existente por ID
     */
    @Test
    public void testFindPetOK() throws Exception {
        this.mockMvc.perform(get("/pets/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andDo(print())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").exists());
    }

    /**
     * Busca un pet inexistente
     */
    @Test
    public void testFindPetKO() throws Exception {
        this.mockMvc.perform(get("/pets/9999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Crea un nuevo pet
     */
    @Test
    public void testCreatePet() throws Exception {
        PetDTO newPet = new PetDTO();
        newPet.setName("Beethoven");
        newPet.setTypeId(1);
        newPet.setOwnerId(1);
        newPet.setBirthDate("2020-05-20");

        this.mockMvc.perform(post("/pets")
                        .content(objectMapper.writeValueAsString(newPet))
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Beethoven")))
                .andExpect(jsonPath("$.typeId", is(1)))
                .andExpect(jsonPath("$.ownerId", is(1)))
                .andExpect(jsonPath("$.birthDate", is("2020-05-20")));
    }

    /**
     * Elimina un pet existente
     */
    @Test
    public void testDeletePet() throws Exception {
        // Primero creamos un Pet
        PetDTO newPet = new PetDTO();
        newPet.setName("TemporalPet");
        newPet.setTypeId(1);
        newPet.setOwnerId(1);
        newPet.setBirthDate("2021-01-01");

        ResultActions creation = mockMvc.perform(post("/pets")
                        .content(objectMapper.writeValueAsString(newPet))
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        // Extraemos el ID del JSON
        String response = creation.andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.parse(response).read("$.id");

        // Eliminamos
        mockMvc.perform(delete("/pets/" + id))
                .andExpect(status().isOk());
    }

    /**
     * Elimina un pet inexistente
     */
    @Test
    public void testDeletePetKO() throws Exception {
        mockMvc.perform(delete("/pets/9999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Actualiza un pet existente
     */
    @Test
    public void testUpdatePet() throws Exception {
        // CREATE
        PetDTO newPet = new PetDTO();
        newPet.setName("InitialPet");
        newPet.setTypeId(1);
        newPet.setOwnerId(1);
        newPet.setBirthDate("2021-01-01");

        ResultActions creation = mockMvc.perform(post("/pets")
                        .content(objectMapper.writeValueAsString(newPet))
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = creation.andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.parse(response).read("$.id");

        // UPDATE
        PetDTO updatedPet = new PetDTO();
        updatedPet.setId(id);
        updatedPet.setName("UpdatedPet");
        updatedPet.setTypeId(2);
        updatedPet.setOwnerId(2);
        updatedPet.setBirthDate("2021-02-02");

        mockMvc.perform(put("/pets/" + id)
                        .content(objectMapper.writeValueAsString(updatedPet))
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        // VERIFY
        mockMvc.perform(get("/pets/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("UpdatedPet")))
                .andExpect(jsonPath("$.typeId", is(2)))
                .andExpect(jsonPath("$.ownerId", is(2)));
    }
}
