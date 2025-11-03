package webs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.petclinic.entities.Specialty;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class SpecialtyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testListSpecialties() throws Exception {
        mockMvc.perform(get("/specialties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    public void testCreateSpecialty() throws Exception {
        Specialty specialty = new Specialty();
        specialty.setName("Cardiología");

        mockMvc.perform(post("/specialties")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(specialty)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Cardiología")));
    }

    @Test
    public void testUpdateSpecialty() throws Exception {
        Specialty specialty = new Specialty(1, "Neurología");

        mockMvc.perform(put("/specialties/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(specialty)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Neurología")));
    }

    @Test
    public void testDeleteSpecialty() throws Exception {
        mockMvc.perform(delete("/specialties/1"))
                .andExpect(status().isOk());
    }
}
