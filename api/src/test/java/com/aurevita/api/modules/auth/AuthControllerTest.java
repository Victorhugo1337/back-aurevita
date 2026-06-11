package com.aurevita.api.modules.auth;

import com.aurevita.api.modules.auth.dto.LoginRequest;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integração de autenticação contra o banco real (aurevita_brain).
 * Requer SQL Server rodando com seed da Aurevita.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired JsonMapper jsonMapper;

    private static final String ADMIN_EMAIL = "admin@aurevita.com";
    private static final String ADMIN_PASSWORD = "123@Mudar";
    private static final String DIST_EMAIL = "dist.capital@aurevita.com";

    @Test
    @DisplayName("Login ADMIN retorna token e IDs hierárquicos")
    void login_admin_returnsTokenAndProfile() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(login(ADMIN_EMAIL, ADMIN_PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.role").value("ADMIN"))
                .andExpect(jsonPath("$.data.email").value(ADMIN_EMAIL));
    }

    @Test
    @DisplayName("Login DISTRIBUTOR retorna idDistributor preenchido")
    void login_distributor_returnsHierarchyIds() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(login(DIST_EMAIL, ADMIN_PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("DISTRIBUTOR"))
                .andExpect(jsonPath("$.data.idDistributor").value(1));
    }

    @Test
    @DisplayName("GET /auth/me retorna perfil do token")
    void me_returnsAuthenticatedProfile() throws Exception {
        String token = extractToken(login(ADMIN_EMAIL, ADMIN_PASSWORD));

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(1))
                .andExpect(jsonPath("$.data.role").value("ADMIN"));
    }

    @Test
    @DisplayName("Senha incorreta retorna 401")
    void login_wrongPassword_returns401() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(login(ADMIN_EMAIL, "errada"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("E-mail vazio retorna 400")
    void login_blankEmail_returns400() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(login("", ADMIN_PASSWORD))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    private LoginRequest login(String email, String password) {
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(password);
        return req;
    }

    private String extractToken(LoginRequest req) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonMapper.builder().build()
                .readTree(result.getResponse().getContentAsString())
                .path("data").path("token").asString();
    }
}
