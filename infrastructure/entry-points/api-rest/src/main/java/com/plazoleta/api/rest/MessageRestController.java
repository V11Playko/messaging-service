package com.plazoleta.api.rest;

import com.plazoleta.api.dto.request.SmsRequestDto;
import com.plazoleta.usecase.sms.SendSmsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

import static com.plazoleta.api.config.Constants.RESPONSE_MESSAGE_KEY;
import static com.plazoleta.api.config.Constants.SMS_SENT_MESSAGE;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class MessageRestController {

    private final SendSmsUseCase sendSmsUseCase;

    @Operation(summary = "Send an SMS to a phone number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "SMS sent",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{\"message\": \"SMS sent successfully\"}"))),
            @ApiResponse(responseCode = "400", description = "Invalid request or phone number", content = @Content),
            @ApiResponse(responseCode = "502", description = "The SMS provider failed", content = @Content)
    })
    @PostMapping("/sms")
    public ResponseEntity<Map<String, String>> sendSms(@Valid @RequestBody SmsRequestDto smsRequestDto) {
        sendSmsUseCase.sendSms(smsRequestDto.getPhone(), smsRequestDto.getMessage());
        return ResponseEntity.ok(Collections.singletonMap(RESPONSE_MESSAGE_KEY, SMS_SENT_MESSAGE));
    }
}
