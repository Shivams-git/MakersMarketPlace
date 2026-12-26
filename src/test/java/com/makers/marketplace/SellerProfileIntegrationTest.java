package com.makers.marketplace;

import com.makers.marketplace.domain.ProductStatus;
import com.makers.marketplace.domain.Role;
import com.makers.marketplace.dto.AuthDtos.AuthResponse;
import com.makers.marketplace.dto.ProductDtos.ProductCreateRequest;
import com.makers.marketplace.dto.ProductDtos.ProductResponse;
import com.makers.marketplace.dto.SellerProfileDtos.ReplaceRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SellerProfileIntegrationTest extends IntegrationTestSupport {

    @Test
    void createsAndSearchesProfilesAndPaginatesProductTagAndOwnerRoutes() throws Exception {
        AuthResponse seller = registerUser("maker@example.test", "Maker Name", "Maker Shop", Role.SELLER);
        String token = bearer(seller);
        long sellerId = seller.user().id();

        ReplaceRequest profile = new ReplaceRequest("Maker Shop", "maker@example.test",
                "Small batch pottery made in our local studio.", List.of("ceramics", "pottery"));
        mockMvc.perform(post("/api/seller/profile")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profile)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tags.length()").value(2));

        mockMvc.perform(get("/api/profiles/tag/ceramics").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(patch("/api/seller/profile")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/seller/profile")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tags\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags.length()").value(0))
                .andExpect(jsonPath("$.description").value("Small batch pottery made in our local studio."));

        ProductCreateRequest product = new ProductCreateRequest("Clay Bowl", "Handbuilt ceramic bowl",
                "ceramics", new BigDecimal("24.00"), 5, null, ProductStatus.PUBLISHED);
        var createdProduct = mockMvc.perform(post("/api/seller/products")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isCreated())
                .andReturn();
        ProductResponse productResponse = objectMapper.readValue(createdProduct.getResponse().getContentAsString(), ProductResponse.class);

        mockMvc.perform(patch("/api/seller/products/{id}", productResponse.id())
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/seller/products/{id}", productResponse.id())
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/tag/ceramics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
        mockMvc.perform(get("/api/products/owner/{id}", sellerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].sellerId").value(sellerId));
        mockMvc.perform(get("/api/products/owner/99999"))
                .andExpect(status().isNotFound());
    }
}
