package com.plazoleta.api.exceptionhandler;

import com.plazoleta.model.exception.InvalidPhoneNumberException;
import com.plazoleta.model.exception.SmsSendFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static com.plazoleta.api.config.Constants.INVALID_PHONE_MESSAGE;
import static com.plazoleta.api.config.Constants.RESPONSE_ERROR_MESSAGE_KEY;
import static com.plazoleta.api.config.Constants.SMS_SEND_FAILED_MESSAGE;

@ControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(InvalidPhoneNumberException.class)
    public ResponseEntity<Map<String, String>> handleInvalidPhoneNumberException(
            InvalidPhoneNumberException invalidPhoneNumberException) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, INVALID_PHONE_MESSAGE));
    }

    @ExceptionHandler(SmsSendFailedException.class)
    public ResponseEntity<Map<String, String>> handleSmsSendFailedException(
            SmsSendFailedException smsSendFailedException) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Collections.singletonMap(RESPONSE_ERROR_MESSAGE_KEY, SMS_SEND_FAILED_MESSAGE));
    }
}
