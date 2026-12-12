package com.plazoleta.api.rest;

import com.plazoleta.api.exceptionhandler.ControllerAdvisor;
import com.plazoleta.model.exception.InvalidPhoneNumberException;
import com.plazoleta.model.exception.SmsSendFailedException;
import com.plazoleta.usecase.sms.SendSmsUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MessageRestControllerTest {

    @Mock
    private SendSmsUseCase sendSmsUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MessageRestController(sendSmsUseCase))
                .setControllerAdvice(new ControllerAdvisor())
                .build();
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder smsRequest(String body) {
        return post("/api/v1/messages/sms").contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void sendSms_shouldReturn200_whenRequestIsValid() throws Exception {
        mockMvc.perform(smsRequest("{\"phone\":\"3001234567\",\"message\":\"Your order is ready\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("SMS sent successfully"));

        verify(sendSmsUseCase).sendSms("3001234567", "Your order is ready");
    }

    @Test
    void sendSms_shouldReturn400_whenPhoneIsBlank() throws Exception {
        mockMvc.perform(smsRequest("{\"phone\":\"\",\"message\":\"Your order is ready\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.phone").value("Field 'phone' it's required"));

        verify(sendSmsUseCase, never()).sendSms(any(), any());
    }

    @Test
    void sendSms_shouldReturn400_whenMessageIsBlank() throws Exception {
        mockMvc.perform(smsRequest("{\"phone\":\"3001234567\",\"message\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Field 'message' it's required"));
    }

    @Test
    void sendSms_shouldReturn400_whenPhoneIsInvalid() throws Exception {
        doThrow(new InvalidPhoneNumberException()).when(sendSmsUseCase).sendSms(any(), any());

        mockMvc.perform(smsRequest("{\"phone\":\"123\",\"message\":\"Your order is ready\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid phone number"));
    }

    @Test
    void sendSms_shouldReturn502_whenProviderFails() throws Exception {
        doThrow(new SmsSendFailedException()).when(sendSmsUseCase).sendSms(any(), any());

        mockMvc.perform(smsRequest("{\"phone\":\"3001234567\",\"message\":\"Your order is ready\"}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("SMS could not be sent"));
    }
}
