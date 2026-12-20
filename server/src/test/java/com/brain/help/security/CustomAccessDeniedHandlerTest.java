package com.brain.help.security;

import com.brain.help.dto.ErrorResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class CustomAccessDeniedHandlerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CustomAccessDeniedHandler handler = new CustomAccessDeniedHandler(objectMapper);

    @Test
    void deveRetornarForbiddenComJsonDeErro() throws IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/tarefas/buscar/todas");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(request, response, new AccessDeniedException("Proibido"));

        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatus());
        assertTrue(response.getContentType().startsWith(MediaType.APPLICATION_JSON_VALUE));
        assertEquals("UTF-8", response.getCharacterEncoding());

        JsonNode body = objectMapper.readTree(response.getContentAsString());
        assertEquals("Acesso negado", body.get("message").asText());
        assertEquals("/tarefas/buscar/todas", body.get("path").asText());
        assertTrue(body.get("errors").isNull());
        assertTrue(body.get("codigo").isNull());
    }
}