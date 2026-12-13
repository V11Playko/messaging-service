package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SmsRequestDto {

    @NotBlank(message = "Field 'phone' it's required")
    private String phone;

    @NotBlank(message = "Field 'message' it's required")
    @Size(max = 160, message = "Field 'message' must have at most 160 characters")
    private String message;
}
