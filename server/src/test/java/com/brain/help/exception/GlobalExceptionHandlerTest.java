package com.brain.help.exception;

import com.brain.help.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void deveTratarMethodArgumentNotValidMantendoPrimeiroErroPorCampo() throws NoSuchMethodException {
        Object target = new Object();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "dto");
        bindingResult.addError(new FieldError("dto", "email", "E-mail obrigatório"));
        bindingResult.addError(new FieldError("dto", "email", "Formato de e-mail inválido"));
        bindingResult.addError(new FieldError("dto", "senha", "Senha curta"));

        MethodParameter parameter = new MethodParameter(
                DummyController.class.getDeclaredMethod("endpoint", String.class), 0
        );
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/public/cadastrar/medico");

        ResponseEntity<ErrorResponseDTO> response = handler.handleValidation(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Dados inválidos", response.getBody().getMessage());
        assertEquals("/public/cadastrar/medico", response.getBody().getPath());
        assertNotNull(response.getBody().getErrors());
        assertEquals(2, response.getBody().getErrors().size());
        assertEquals("E-mail obrigatório", response.getBody().getErrors().get("email"));
        assertEquals("Senha curta", response.getBody().getErrors().get("senha"));
        assertNull(response.getBody().getCodigo());
    }

    @Test
    void deveTratarBusinessExceptionComBadRequest() {
        BusinessException ex = new BusinessException("Regra violada");
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/tarefas/finalizar/10");

        ResponseEntity<ErrorResponseDTO> response = handler.handleBusiness(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Regra violada", response.getBody().getMessage());
        assertNull(response.getBody().getErrors());
        assertEquals("/tarefas/finalizar/10", response.getBody().getPath());
        assertNull(response.getBody().getCodigo());
    }

    @Test
    void deveTratarNotFoundExceptionComNotFound() {
        NotFoundException ex = new NotFoundException("Tarefa não encontrada");
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/tarefas/buscar/99");

        ResponseEntity<ErrorResponseDTO> response = handler.handleNotFound(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Tarefa não encontrada", response.getBody().getMessage());
        assertNull(response.getBody().getErrors());
        assertEquals("/tarefas/buscar/99", response.getBody().getPath());
        assertNull(response.getBody().getCodigo());
    }

    @Test
    void deveTratarConflictExceptionComConflict() {
        ConflictException ex = new ConflictException("Email já cadastrado");
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/public/cadastrar/dependente");

        ResponseEntity<ErrorResponseDTO> response = handler.handleConflict(ex, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Email já cadastrado", response.getBody().getMessage());
        assertNull(response.getBody().getErrors());
        assertEquals("/public/cadastrar/dependente", response.getBody().getPath());
        assertNull(response.getBody().getCodigo());
    }

    @Test
    void deveTratarAuthorizationDeniedExceptionComForbidden() {
        AuthorizationDeniedException ex = new AuthorizationDeniedException("Acesso negado", () -> false);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/tarefas/buscar/todas");

        ResponseEntity<ErrorResponseDTO> response = handler.handleAuthorizationDenied(ex, request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Acesso negado", response.getBody().getMessage());
        assertNull(response.getBody().getErrors());
        assertEquals("/tarefas/buscar/todas", response.getBody().getPath());
        assertNull(response.getBody().getCodigo());
    }

    @Test
    void deveTratarExceptionGenericaComInternalServerError() {
        Exception ex = new RuntimeException("Falha inesperada");
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/vinculos/buscar/meus");

        ResponseEntity<ErrorResponseDTO> response = handler.handleGeneric(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Erro interno do servidor", response.getBody().getMessage());
        assertNull(response.getBody().getErrors());
        assertEquals("/vinculos/buscar/meus", response.getBody().getPath());
        assertNull(response.getBody().getCodigo());
    }

    private static class DummyController {
        @SuppressWarnings("unused")
        void endpoint(String body) {
        }
    }
}