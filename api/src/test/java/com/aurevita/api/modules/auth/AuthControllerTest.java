package com.aurevita.api.modules.auth;

import com.aurevita.api.modules.auth.dto.LoginRequest;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testa o endpoint POST /auth/login contra o banco real (presence).
 * Altere email/senha para um usuario que existe no banco populado.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired JsonMapper jsonMapper;

    // Ajuste para um usuario que existe no banco presence
    private static final String EMAIL_VALIDO = "admin@presence.com.br";
    private static final String SENHA_VALIDA = "admin123";

    @Test
    void login_comCredenciaisValidas_retorna200EToken() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(EMAIL_VALIDO);
        req.setPassword(SENHA_VALIDA);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.email").value(EMAIL_VALIDO));
    }

    @Test
    void login_comSenhaErrada_retorna500() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(EMAIL_VALIDO);
        req.setPassword("senha-errada");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_semEmail_retorna400() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("");
        req.setPassword("qualquer");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}
