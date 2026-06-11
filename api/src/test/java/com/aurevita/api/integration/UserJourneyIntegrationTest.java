package com.aurevita.api.integration;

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
 * Simula jornadas de usuário ADMIN e parceiro B2B contra API + banco real.
 */
@SpringBootTest
@AutoConfigureMockMvc
class UserJourneyIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired JsonMapper jsonMapper;

    private static final String PASSWORD = "123@Mudar";

    @Test
    @DisplayName("ADMIN: login → dashboard → produtos → pedido com itens")
    void adminJourney_dashboardProductsAndOrderDetail() throws Exception {
        String token = login("admin@aurevita.com");

        mockMvc.perform(get("/dashboard/summary")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalOrders").isNumber())
                .andExpect(jsonPath("$.data.recentOrders").isArray());

        mockMvc.perform(get("/products?page=0&size=5")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").exists());

        mockMvc.perform(get("/products/categories")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.chas").value("Chás"));

        mockMvc.perform(get("/orders/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items").isArray())
                .andExpect(jsonPath("$.data.items[0].productName").exists())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));
    }

    @Test
    @DisplayName("DISTRIBUTOR: vê subset de pedidos e 403 fora do escopo")
    void distributorJourney_scopedOrders() throws Exception {
        String token = login("dist.capital@aurevita.com");

        mockMvc.perform(post("/orders/search")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"page\":0,\"size\":50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());

        mockMvc.perform(get("/orders/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/orders/3")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ADMIN: network-summary disponível; parceiro recebe 403")
    void adminNetworkSummary_partnerForbidden() throws Exception {
        String adminToken = login("admin@aurevita.com");
        String distToken = login("dist.capital@aurevita.com");

        mockMvc.perform(get("/admin/network-summary")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.distributors").isNumber());

        mockMvc.perform(get("/admin/network-summary")
                        .header("Authorization", "Bearer " + distToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Rotas protegidas sem token retornam 401/403")
    void protectedRoutes_withoutToken_areRejected() throws Exception {
        mockMvc.perform(get("/dashboard/summary"))
                .andExpect(status().isForbidden());
    }

    private String login(String email) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(PASSWORD);

        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();

        return jsonMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("token").asString();
    }
}
