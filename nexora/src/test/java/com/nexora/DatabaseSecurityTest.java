package com.nexora;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "NEXORA_TEST_DATABASE", matches = "true")
class DatabaseSecurityTest {

  @Autowired
  MockMvc mvc;

  @Test
  void badBearerIsUnauthenticated() throws Exception {
    mvc
      .perform(get("/api/v1/orders").header("Authorization", "Bearer invalid"))
      .andExpect(status().isUnauthorized());
  }

  @Test
  void customerCannotSeeStaff() throws Exception {
    mvc
      .perform(get("/api/v1/admin/users").with(user("buyer").roles("CUSTOMER")))
      .andExpect(status().isForbidden());
  }

  @Test
  void managerCanReadStock() throws Exception {
    mvc
      .perform(
        get("/api/v1/inventory").with(
          user("manager").roles("INVENTORY_MANAGER")
        )
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.data.content").isArray());
  }
}
