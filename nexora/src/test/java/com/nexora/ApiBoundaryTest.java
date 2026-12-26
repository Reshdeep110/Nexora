package com.nexora;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.nexora.controller.ProductController;
import com.nexora.exception.GlobalExceptionHandler;
import com.nexora.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ApiBoundaryTest {

  private final ProductService service = mock(ProductService.class);
  private final org.springframework.test.web.servlet.MockMvc mvc =
    MockMvcBuilders.standaloneSetup(new ProductController(service))
      .setControllerAdvice(new GlobalExceptionHandler())
      .build();

  @Test
  void doesNotLeakDetails() throws Exception {
    when(service.get(1L)).thenThrow(
      new RuntimeException("private SQL details")
    );
    mvc
      .perform(get("/api/v1/products/1"))
      .andExpect(status().isInternalServerError())
      .andExpect(
        jsonPath("$.message").value("An unexpected server error occurred")
      )
      .andExpect(jsonPath("$.success").value(false))
      .andExpect(
        content().string(
          org.hamcrest.Matchers.not(
            org.hamcrest.Matchers.containsString("private SQL")
          )
        )
      );
  }

  @Test
  void rejectsMalformedRequestBeforeService() throws Exception {
    mvc
      .perform(
        post("/api/v1/products").contentType("application/json").content("{")
      )
      .andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }
}
