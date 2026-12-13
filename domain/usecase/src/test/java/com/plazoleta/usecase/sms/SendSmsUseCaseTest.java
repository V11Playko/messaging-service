package com.plazoleta.usecase.sms;

import com.plazoleta.model.exception.InvalidPhoneNumberException;
import com.plazoleta.model.sms.gateways.ISmsGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SendSmsUseCaseTest {

    @Mock
    private ISmsGateway smsGateway;

    @InjectMocks
    private SendSmsUseCase sendSmsUseCase;

    @Test
    void sendSms_shouldKeepTheNumber_whenItIsAlreadyInternational() {
        sendSmsUseCase.sendSms("+573001234567", "Your order is ready");

        verify(smsGateway).sendSms("+573001234567", "Your order is ready");
    }

    @Test
    void sendSms_shouldAddColombiaPrefix_whenNumberIsLocal() {
        sendSmsUseCase.sendSms("3001234567", "Your order is ready");

        verify(smsGateway).sendSms("+573001234567", "Your order is ready");
    }

    @Test
    void sendSms_shouldIgnoreSpacesAndDashes() {
        sendSmsUseCase.sendSms("300 123-4567", "Your order is ready");

        verify(smsGateway).sendSms("+573001234567", "Your order is ready");
    }

    @Test
    void sendSms_shouldThrow_whenNumberHasLetters() {
        assertThrows(InvalidPhoneNumberException.class,
                () -> sendSmsUseCase.sendSms("30012abc67", "Your order is ready"));

        verify(smsGateway, never()).sendSms(any(), any());
    }

    @Test
    void sendSms_shouldThrow_whenNumberIsTooShort() {
        assertThrows(InvalidPhoneNumberException.class,
                () -> sendSmsUseCase.sendSms("12345", "Your order is ready"));

        verify(smsGateway, never()).sendSms(any(), any());
    }

    @Test
    void sendSms_shouldThrow_whenNumberIsNull() {
        assertThrows(InvalidPhoneNumberException.class,
                () -> sendSmsUseCase.sendSms(null, "Your order is ready"));

        verify(smsGateway, never()).sendSms(any(), any());
    }
}
