
package com.chubb.policy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PolicyControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // Test 1: Get all policies with pagination
    @Test
    void testGetPolicies() throws Exception {

        mockMvc.perform(get("/api/v1/policies")
                .param("page", "0")
                .param("size", "5"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.totalElements").value(250));
    }

    // Test 2: Get existing policy by ID
    @Test
    void testGetPolicyById() throws Exception {

        mockMvc.perform(get(
                "/api/v1/policies/cda292a9-be30-4ef0-a696-9709fba17c8a"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value("cda292a9-be30-4ef0-a696-9709fba17c8a"))
                .andExpect(jsonPath("$.policyNumber").exists())
                .andExpect(jsonPath("$.policyholderName").exists());
    }

    // Test 3: Get nonexistent policy
    @Test
    void testGetPolicyByIdNotFound() throws Exception {

        mockMvc.perform(get(
                "/api/v1/policies/00000000-0000-0000-0000-000000000000"))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    // Test 4: Bulk flag policies for review
    @Test
    void testFlagPolicies() throws Exception {

        String requestBody = """
                {
                    "policyIds": [
                        "cda292a9-be30-4ef0-a696-9709fba17c8a",
                        "cfe8a214-4dec-4da9-bf1c-0c7f645770d0"
                    ]
                }
                """;

        mockMvc.perform(patch("/api/v1/policies/flag")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.flaggedCount").value(2))
                .andExpect(jsonPath("$.message").exists());
    }

    // Test 5: Get policy summary
    @Test
    void testGetPolicySummary() throws Exception {

        mockMvc.perform(get("/api/v1/policies/summary"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPolicies").value(250))
                .andExpect(jsonPath("$.countsByStatus.Active").exists())
                .andExpect(jsonPath("$.countsByStatus.Expired").exists())
                .andExpect(jsonPath("$.countsByStatus.Pending").exists())
                .andExpect(jsonPath("$.countsByStatus.Cancelled").exists())
                .andExpect(jsonPath("$.premiumByLineOfBusiness.Property").exists())
                .andExpect(jsonPath("$.premiumByLineOfBusiness.Casualty").exists())
                .andExpect(jsonPath("$.premiumByLineOfBusiness.Marine").exists())
                .andExpect(jsonPath("$.expiringSoonCount").exists());
    }
}
