package com.klu.user_service.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.klu.user_service.entity.User;
import com.klu.user_service.service.AuthService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthController(authService))
                .build();
    }

    @Test
    void register_returns200WithSavedUser() throws Exception {
        User saved = new User("ravi", "ravi@shop.com", "ENCODED", "CUSTOMER");
        saved.setId(1L);
        when(authService.register(any(User.class))).thenReturn(saved);

        String json = "{\"username\":\"ravi\",\"email\":\"ravi@shop.com\","
                    + "\"password\":\"plain123\"}";

        mockMvc.perform(post("/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.email").value("ravi@shop.com"))
               .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void login_validCredentials_returnsToken() throws Exception {
        when(authService.login("ravi@shop.com", "plain123")).thenReturn("fake.jwt.token");

        String json = "{\"email\":\"ravi@shop.com\",\"password\":\"plain123\"}";

        mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
               .andExpect(status().isOk())
               .andExpect(content().string("fake.jwt.token"));
    }

    @Test
    void login_invalidCredentials_isNotAccepted() {
        when(authService.login(anyString(), anyString()))
                .thenThrow(new RuntimeException("Invalid email or password"));

        String json = "{\"email\":\"ravi@shop.com\",\"password\":\"wrong\"}";

        assertThrows(Exception.class, () ->
            mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json)));
    }
}