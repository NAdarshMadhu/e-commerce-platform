package com.klu.user_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.klu.user_service.entity.User;
import com.klu.user_service.repository.UserRepository;

@SpringBootTest
class UserIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    private MockMvc mockMvc;

    private static final String REGISTER_JSON =
            "{\"username\":\"ravi\",\"email\":\"ravi@shop.com\",\"password\":\"plain123\"}";

    private static String loginJson(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        userRepository.deleteAll();
    }

    private void register() throws Exception {
        mockMvc.perform(post("/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(REGISTER_JSON))
               .andExpect(status().isOk());
    }

    @Test
    void registerThenLogin_returnsJwtToken() throws Exception {
        mockMvc.perform(post("/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(REGISTER_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.role").value("CUSTOMER"));

        String token = mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginJson("ravi@shop.com", "plain123")))
               .andExpect(status().isOk())
               .andReturn().getResponse().getContentAsString();

        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void register_storesPasswordAsBCryptHash() throws Exception {
        register();

        User stored = userRepository.findByEmail("ravi@shop.com").orElseThrow();

        assertNotEquals("plain123", stored.getPassword());
        assertTrue(stored.getPassword().startsWith("$2"));
    }

    @Test
    void login_wrongPassword_isRejected() throws Exception {
        register();

        assertThrows(Exception.class, () ->
            mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginJson("ravi@shop.com", "wrong-password"))));
    }

    @Test
    void login_unknownUser_isRejected() {
        assertThrows(Exception.class, () ->
            mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginJson("nobody@shop.com", "plain123"))));
    }

    @Test
    void register_duplicateEmail_isRejected() throws Exception {
        register();

        assertThrows(Exception.class, () ->
            mockMvc.perform(post("/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(REGISTER_JSON)));

        assertEquals(1, userRepository.count());
    }

    @Test
    void protectedPath_withoutToken_isBlocked() throws Exception {
        mockMvc.perform(get("/users"))
               .andExpect(status().is4xxClientError());
    }
}