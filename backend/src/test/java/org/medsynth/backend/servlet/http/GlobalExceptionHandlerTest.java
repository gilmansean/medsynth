package org.medsynth.backend.servlet.http;

import org.junit.jupiter.api.Test;
import org.medsynth.backend.exception.InvalidRequestException;
import org.medsynth.backend.exception.ResourceNotFoundException;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void validationErrorsUseProblemDetailsWithFieldMap() {
        BindingResult bindingResult = Mockito.mock(BindingResult.class);
        Mockito.when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("patient", "firstName", "must not be blank"),
                new FieldError("patient", "age", "must be greater than or equal to 0")
        ));

        ResponseEntity<ProblemDetail> response = handler.handleValidationErrors(
                new MethodArgumentNotValidException(null, bindingResult)
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation failed", response.getBody().getTitle());
        assertEquals(
                Map.of(
                        "firstName", "must not be blank",
                        "age", "must be greater than or equal to 0"
                ),
                response.getBody().getProperties().get("errors")
        );
    }

    @Test
    void invalidRequestsUseBadRequestProblemDetails() {
        ResponseEntity<ProblemDetail> response = handler.handleInvalidRequest(
                new InvalidRequestException("invalid pagination")
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid request", response.getBody().getTitle());
        assertEquals("invalid pagination", response.getBody().getDetail());
    }

    @Test
    void missingResourcesUseNotFoundProblemDetails() {
        ResponseEntity<ProblemDetail> response = handler.handleNotFound(
                new ResourceNotFoundException("missing")
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Resource not found", response.getBody().getTitle());
    }
}
