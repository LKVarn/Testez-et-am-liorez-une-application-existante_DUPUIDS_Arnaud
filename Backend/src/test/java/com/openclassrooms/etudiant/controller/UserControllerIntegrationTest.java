package com.openclassrooms.etudiant.controller;
 
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
 
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
 
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.etudiant.dto.LoginRequestDTO;
import com.openclassrooms.etudiant.dto.RegisterDTO;
import com.openclassrooms.etudiant.repository.UserRepository;
 
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {
 
    @Autowired
    private MockMvc mockMvc;
 
    @Autowired
    private ObjectMapper objectMapper;
 
    @Autowired
    private UserRepository userRepository;
 
    @Test
    void register_via_api_persists_user_in_h2() throws Exception {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setFirstName("Jean");
        registerDTO.setLastName("Dupont");
        registerDTO.setLogin("jean.dupont");
        registerDTO.setPassword("motdepasse");
 
        mockMvc.perform(post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerDTO)))
                .andExpect(status().isCreated());
 
        assertThat(userRepository.findByLogin("jean.dupont")).isPresent();
    }
 
    @Test
    void login_via_api_returns_jwt_after_register() throws Exception {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setFirstName("Alice");
        registerDTO.setLastName("Martin");
        registerDTO.setLogin("alice.martin");
        registerDTO.setPassword("secret123");
 
        mockMvc.perform(post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerDTO)))
                .andExpect(status().isCreated());
 
        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setLogin("alice.martin");
        loginRequest.setPassword("secret123");
 
        MvcResult loginResult = mockMvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();
 
        String token = loginResult.getResponse().getContentAsString();
        assertThat(token).isNotBlank();
    }
}