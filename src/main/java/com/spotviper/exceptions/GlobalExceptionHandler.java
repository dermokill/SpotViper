package com.spotviper.exceptions;

import com.spotviper.responsesdto.JsonResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Maps exceptions thrown from controllers/services to JSON responses.
 * Errors raised inside the security filter chain (missing/invalid token, wrong role) never reach
 * here; those are handled by JsonAuthenticationEntryPoint / JsonAccessDeniedHandler.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public JsonResponse handleBadCredentials(BadCredentialsException ex) {
        // Same message for unknown email and wrong password: no user enumeration
        System.out.println(ex.getMessage());
        return new JsonResponse("Invalid email or password");
    }

    @ExceptionHandler({EmailAlreadyUsedException.class, UsernameAlreadyUsedException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public JsonResponse handleAlreadyUsed(RuntimeException ex) {
        System.out.println(ex.getMessage());
        return new JsonResponse(ex.getMessage());
    }

    /** Safety net for races the exists-checks can't catch (two concurrent registrations, etc.). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public JsonResponse handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return new JsonResponse("Resource conflicts with existing data");
    }

//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    @ResponseStatus(HttpStatus.BAD_REQUEST)
//    public ValidationErrorResponse handleValidation(MethodArgumentNotValidException ex) {
//        Map<String, String> errors = new LinkedHashMap<>();
//        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
//            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
//        }
//        return new ValidationErrorResponse("Validation failed", errors);
//    }

    // For validation errors on DTOs RequestBody
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<JsonResponse> handleConstraintViolation(ConstraintViolationException ex) {
        System.out.println(ex.getMessage());
        return ResponseEntity.badRequest().body(
                new JsonResponse(ex.getConstraintViolations()
                        .stream()
                        .map(cv -> cv.getMessage())
                        .collect(Collectors.joining(" ; "))
                ));
    }

    //Applies to individual @RequestParam, @PathVariable, etc
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<JsonResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        System.out.println(ex.getMessage());
        String errorMessage = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(" ; "));
        return ResponseEntity.badRequest().body(new JsonResponse(errorMessage));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public JsonResponse handleUnreadable(HttpMessageNotReadableException ex) {
        System.out.println(ex.getMessage());
        return new JsonResponse("Malformed request body");
    }
}
